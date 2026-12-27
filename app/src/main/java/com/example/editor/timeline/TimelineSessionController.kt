package com.example.editor.timeline

import android.graphics.Bitmap
import android.net.Uri
import com.example.core.MovmentraContainer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TimelineEditorState(
  val document: TimelineDocument = TimelineDocument(projectId = "draft_night_avenue"),
  val playheadMs: Long = 0L,
  val selectedClipId: String? = null,
  val selectedTrackId: String? = null,
  val zoomScale: Float = 1f, // 0.35f .. 5f
  val canUndo: Boolean = false,
  val canRedo: Boolean = false,
  val insertModeOverwrite: Boolean = false,
  val isAnalyzingMedia: Boolean = false,
  val lastActionMessage: String? = null,
  val thumbnailsByClipId: Map<String, List<Bitmap>> = emptyMap(),
) {
  val selectedClip: TimelineClipModel?
    get() = selectedClipId?.let { document.clipById(it) }

  val activeVideoClip: TimelineClipModel?
    get() = document.primaryVideoClipAt(playheadMs)
}

/**
 * Coordinates the pure-Kotlin TimelineEngine, bounded Undo/Redo stack, Room autosave,
 * and real LocalMediaAnalyzer thumbnail/waveform extraction.
 */
class TimelineSessionController(
  private val container: MovmentraContainer?,
  private val scope: CoroutineScope,
) {
  private val history = TimelineHistory(maxDepth = 100)
  private val _state = MutableStateFlow(TimelineEditorState())
  val state: StateFlow<TimelineEditorState> = _state.asStateFlow()

  fun loadProject(projectId: String, fps: Int = 30) {
    val repo = container?.repository ?: return
    scope.launch {
      history.clear()
      val doc = repo.loadTimelineDocument(projectId, fps)
      _state.value = TimelineEditorState(
        document = doc,
        selectedTrackId = doc.tracks.firstOrNull()?.id,
        selectedClipId = doc.clips.firstOrNull()?.id,
      )
      // Populate cached real thumbnails for existing media clips
      doc.clips.forEach { clip ->
        if (!clip.mediaUri.isNullOrBlank() && clip.mimeType?.startsWith("audio/") != true) {
          extractAndAttachThumbnails(clip)
        }
      }
    }
  }

  fun importMedia(uri: Uri, displayName: String, isAudioOnly: Boolean) {
    val analyzer = container?.mediaAnalyzer ?: return
    val current = _state.value
    val targetTrackType = if (isAudioOnly) TimelineTrackType.AUDIO else TimelineTrackType.VIDEO
    val targetTrack = current.selectedTrackId
      ?.let { current.document.trackById(it) }
      ?.takeIf { !it.isLocked && (isAudioOnly == (it.type == TimelineTrackType.AUDIO || it.type == TimelineTrackType.MUSIC)) }
      ?: current.document.tracks.firstOrNull { !it.isLocked && it.type == targetTrackType }
      ?: run {
        _state.update {
          it.copy(
            lastActionMessage = "Unlock or add a ${targetTrackType.label} track before importing.",
          )
        }
        return
      }

    _state.update { it.copy(isAnalyzingMedia = true, lastActionMessage = "Analyzing media…") }

    scope.launch {
      val probe = analyzer.probe(uri, displayName)
      val waveform = if (probe.hasAudio || isAudioOnly) {
        analyzer.extractWaveformPeaks(probe.uri, bucketCount = 64)
      } else {
        emptyList()
      }

      val clipId = "clip_${System.currentTimeMillis()}"
      val doc = _state.value.document
      val startMs = if (current.insertModeOverwrite) {
        _state.value.playheadMs
      } else {
        doc.clipsOnTrack(targetTrack.id).maxOfOrNull { it.timelineEndMs } ?: 0L
      }

      val newClip = TimelineClipModel(
        id = clipId,
        trackId = targetTrack.id,
        label = probe.displayName.substringBeforeLast('.').ifBlank { if (isAudioOnly) "Audio" else "Video" },
        mediaUri = probe.uri,
        mimeType = probe.mimeType,
        sourceDurationMs = probe.durationMs,
        sourceInMs = 0L,
        sourceOutMs = probe.durationMs,
        timelineStartMs = startMs,
        speed = 1f,
        hasAudio = probe.hasAudio || isAudioOnly,
        colorHex = targetTrack.type.defaultColorHex,
        waveformPeaks = waveform,
      )

      val cmd = if (current.insertModeOverwrite) {
        TimelineCommand.OverwriteClip(targetTrack.id, newClip)
      } else {
        TimelineCommand.InsertClip(targetTrack.id, newClip, rippleFollowing = false)
      }

      val applied = dispatch(cmd)
      _state.update {
        it.copy(
          isAnalyzingMedia = false,
          selectedClipId = if (applied) clipId else it.selectedClipId,
          selectedTrackId = targetTrack.id,
          playheadMs = if (applied) startMs else it.playheadMs,
        )
      }

      if (applied && !isAudioOnly && probe.hasVideo) {
        extractAndAttachThumbnails(newClip)
      }
    }
  }

  private fun extractAndAttachThumbnails(clip: TimelineClipModel) {
    val uri = clip.mediaUri ?: return
    val analyzer = container?.mediaAnalyzer ?: return
    scope.launch {
      val frames = analyzer.extractThumbnails(uri, clip.sourceDurationMs, count = 6)
      if (frames.isNotEmpty()) {
        _state.update { state ->
          state.copy(thumbnailsByClipId = state.thumbnailsByClipId + (clip.id to frames))
        }
      }
    }
  }

  fun dispatch(command: TimelineCommand): Boolean {
    val currentDoc = _state.value.document
    return when (val result = TimelineEngine.apply(currentDoc, command)) {
      is TimelineEditResult.Applied -> {
        history.record(currentDoc)
        val newDoc = result.document
        _state.update { state ->
          val validSelectedClip = state.selectedClipId?.takeIf { newDoc.clipById(it) != null }
          state.copy(
            document = newDoc,
            selectedClipId = validSelectedClip,
            canUndo = history.canUndo,
            canRedo = history.canRedo,
            lastActionMessage = result.description,
          )
        }
        autosave(newDoc)
        true
      }
      is TimelineEditResult.Rejected -> {
        _state.update { it.copy(lastActionMessage = result.reason) }
        false
      }
    }
  }

  fun undo() {
    val previous = history.undo(_state.value.document) ?: return
    _state.update {
      it.copy(
        document = previous,
        canUndo = history.canUndo,
        canRedo = history.canRedo,
        lastActionMessage = "Undone",
      )
    }
    autosave(previous)
  }

  fun redo() {
    val next = history.redo(_state.value.document) ?: return
    _state.update {
      it.copy(
        document = next,
        canUndo = history.canUndo,
        canRedo = history.canRedo,
        lastActionMessage = "Redone",
      )
    }
    autosave(next)
  }

  fun seekTo(timeMs: Long) {
    val maxMs = _state.value.document.totalDurationMs.coerceAtLeast(10_000L)
    _state.update { it.copy(playheadMs = timeMs.coerceIn(0L, maxMs)) }
  }

  fun stepFrame(direction: Int) {
    val step = _state.value.document.frameDurationMs * direction
    seekTo(_state.value.playheadMs + step)
  }

  fun selectClip(clipId: String?) {
    val trackId = clipId?.let { _state.value.document.clipById(it)?.trackId }
    _state.update {
      it.copy(
        selectedClipId = clipId,
        selectedTrackId = trackId ?: it.selectedTrackId,
      )
    }
  }

  fun selectTrack(trackId: String) {
    _state.update { it.copy(selectedTrackId = trackId) }
  }

  fun setZoom(zoom: Float) {
    _state.update { it.copy(zoomScale = zoom.coerceIn(0.35f, 5f)) }
  }

  fun toggleSnap() {
    val doc = _state.value.document
    val next = doc.copy(snapEnabled = !doc.snapEnabled)
    _state.update {
      it.copy(
        document = next,
        lastActionMessage = if (next.snapEnabled) "Magnetic snap ON" else "Magnetic snap OFF",
      )
    }
  }

  fun toggleOverwriteMode() {
    _state.update {
      val next = !it.insertModeOverwrite
      it.copy(
        insertModeOverwrite = next,
        lastActionMessage = if (next) "Overwrite edit mode" else "Insert edit mode",
      )
    }
  }

  fun splitSelectedAtPlayhead() {
    val s = _state.value
    val clip = s.selectedClip
      ?: s.document.clips.firstOrNull { s.playheadMs in it.timelineStartMs until it.timelineEndMs }
    if (clip == null) {
      _state.update { it.copy(lastActionMessage = "Select a clip or move playhead over one.") }
      return
    }
    val rightId = "clip_${System.currentTimeMillis()}_r"
    val ok = dispatch(TimelineCommand.SplitClipAt(clip.id, s.playheadMs, rightId))
    if (ok) {
      // Carry thumbnails to split child
      s.thumbnailsByClipId[clip.id]?.let { frames ->
        _state.update { st -> st.copy(thumbnailsByClipId = st.thumbnailsByClipId + (rightId to frames)) }
      }
    }
  }

  fun duplicateSelected() {
    val clip = _state.value.selectedClip ?: return
    val copyId = "clip_${System.currentTimeMillis()}_cp"
    val ok = dispatch(TimelineCommand.DuplicateClip(clip.id, copyId))
    if (ok) {
      _state.value.thumbnailsByClipId[clip.id]?.let { frames ->
        _state.update { st -> st.copy(thumbnailsByClipId = st.thumbnailsByClipId + (copyId to frames)) }
      }
      _state.update { it.copy(selectedClipId = copyId) }
    }
  }

  fun deleteSelected(ripple: Boolean) {
    val clip = _state.value.selectedClip ?: return
    dispatch(TimelineCommand.DeleteClip(clip.id, ripple = ripple))
  }

  fun trimSelectedEdge(isStartEdge: Boolean, deltaMs: Long, ripple: Boolean = false) {
    val clip = _state.value.selectedClip ?: return
    val deltaSrc = (deltaMs * clip.safeSpeed).toLong()
    if (isStartEdge) {
      val newIn = (clip.sourceInMs + deltaSrc).coerceIn(0L, clip.sourceOutMs - 66L)
      val appliedDeltaTimeline = ((newIn - clip.sourceInMs) / clip.safeSpeed).toLong()
      dispatch(
        TimelineCommand.TrimClip(
          clipId = clip.id,
          newSourceInMs = newIn,
          newSourceOutMs = clip.sourceOutMs,
          newTimelineStartMs = (clip.timelineStartMs + appliedDeltaTimeline).coerceAtLeast(0L),
          rippleFollowing = ripple,
        ),
      )
    } else {
      val newOut = (clip.sourceOutMs + deltaSrc).coerceIn(clip.sourceInMs + 66L, clip.sourceDurationMs)
      dispatch(
        TimelineCommand.TrimClip(
          clipId = clip.id,
          newSourceInMs = clip.sourceInMs,
          newSourceOutMs = newOut,
          newTimelineStartMs = clip.timelineStartMs,
          rippleFollowing = ripple,
        ),
      )
    }
  }

  fun moveSelectedClip(deltaMs: Long) {
    val s = _state.value
    val clip = s.selectedClip ?: return
    val targetMs = (clip.timelineStartMs + deltaMs).coerceAtLeast(0L)
    dispatch(
      TimelineCommand.MoveClip(
        clipId = clip.id,
        targetTrackId = clip.trackId,
        newTimelineStartMs = targetMs,
        playheadMs = s.playheadMs,
      ),
    )
  }

  fun moveClipToTime(clipId: String, newStartMs: Long) {
    val s = _state.value
    val clip = s.document.clipById(clipId) ?: return
    dispatch(
      TimelineCommand.MoveClip(
        clipId = clip.id,
        targetTrackId = clip.trackId,
        newTimelineStartMs = newStartMs.coerceAtLeast(0L),
        playheadMs = s.playheadMs,
      ),
    )
  }

  fun setSelectedClipSpeed(speed: Float) {
    val clip = _state.value.selectedClip ?: return
    dispatch(TimelineCommand.SetClipSpeed(clip.id, speed))
  }

  fun toggleTrackLock(trackId: String) {
    dispatch(TimelineCommand.ToggleTrackLock(trackId))
  }

  fun toggleTrackVisibility(trackId: String) {
    dispatch(TimelineCommand.ToggleTrackVisibility(trackId))
  }

  fun toggleTrackMute(trackId: String) {
    dispatch(TimelineCommand.ToggleTrackMute(trackId))
  }

  fun addMarkerAtPlayhead() {
    val ms = _state.value.playheadMs
    val idx = _state.value.document.markers.size + 1
    dispatch(
      TimelineCommand.AddMarker(
        TimelineMarkerModel(
          id = "m_${System.currentTimeMillis()}",
          timeMs = ms,
          label = "M$idx",
        ),
      ),
    )
  }

  fun removeMarker(markerId: String) {
    dispatch(TimelineCommand.RemoveMarker(markerId))
  }

  fun addTrack(type: TimelineTrackType) {
    val doc = _state.value.document
    val count = doc.tracks.count { it.type == type } + 1
    dispatch(
      TimelineCommand.AddTrack(
        TimelineTrackModel(
          id = "${doc.projectId}_${type.name.lowercase()}_${System.currentTimeMillis()}",
          projectId = doc.projectId,
          type = type,
          name = "${type.label} $count",
          orderIndex = doc.tracks.size,
        ),
      ),
    )
  }

  fun clearMessage() {
    _state.update { it.copy(lastActionMessage = null) }
  }

  private fun autosave(doc: TimelineDocument) {
    val repo = container?.repository ?: return
    scope.launch {
      repo.saveTimelineDocument(doc)
    }
  }
}
