package com.example.editor.timeline

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToLong

enum class TimelineTrackType(val label: String, val defaultColorHex: Long) {
  VIDEO("Video", 0xFF4B4B57L),
  OVERLAY("Overlay", 0xFFE0282EL),
  AUDIO("Audio", 0xFF3A86F0L),
  MUSIC("Music", 0xFFF47A3AL),
  CAPTION("Captions", 0xFFDADAE3L),
  EFFECT("Effects", 0xFFE0282EL),
}

data class TimelineTrackModel(
  val id: String,
  val projectId: String,
  val type: TimelineTrackType,
  val name: String,
  val orderIndex: Int,
  val isLocked: Boolean = false,
  val isVisible: Boolean = true,
  val isMuted: Boolean = false,
)

data class TimelineClipModel(
  val id: String,
  val trackId: String,
  val label: String,
  val mediaUri: String?,
  val mimeType: String? = null,
  val sourceDurationMs: Long,
  val sourceInMs: Long = 0L,
  val sourceOutMs: Long = sourceDurationMs,
  val timelineStartMs: Long = 0L,
  val speed: Float = 1f,
  val hasAudio: Boolean = false,
  val isMuted: Boolean = false,
  val colorHex: Long = 0xFF4B4B57L,
  val waveformPeaks: List<Float> = emptyList(),
) {
  val safeSpeed: Float
    get() = speed.coerceIn(0.25f, 4f)

  val timelineDurationMs: Long
    get() = ((sourceOutMs - sourceInMs).coerceAtLeast(33L) / safeSpeed).roundToLong().coerceAtLeast(33L)

  val timelineEndMs: Long
    get() = timelineStartMs + timelineDurationMs
}

data class TimelineMarkerModel(
  val id: String,
  val timeMs: Long,
  val label: String,
  val colorHex: Long = 0xFFF47A3AL,
)

data class TimelineDocument(
  val projectId: String,
  val fps: Int = 30,
  val tracks: List<TimelineTrackModel> = emptyList(),
  val clips: List<TimelineClipModel> = emptyList(),
  val markers: List<TimelineMarkerModel> = emptyList(),
  val snapEnabled: Boolean = true,
) {
  val frameDurationMs: Long
    get() = (1000.0 / fps.coerceIn(24, 60)).roundToLong()

  val totalDurationMs: Long
    get() {
      val clipMax = clips.maxOfOrNull { it.timelineEndMs } ?: 0L
      val markerMax = markers.maxOfOrNull { it.timeMs } ?: 0L
      return max(clipMax, markerMax)
    }

  fun trackById(id: String): TimelineTrackModel? = tracks.firstOrNull { it.id == id }

  fun clipById(id: String): TimelineClipModel? = clips.firstOrNull { it.id == id }

  fun clipsOnTrack(trackId: String): List<TimelineClipModel> =
    clips.filter { it.trackId == trackId }.sortedBy { it.timelineStartMs }

  fun primaryVideoClipAt(timeMs: Long): TimelineClipModel? {
    val videoTracks = tracks
      .filter { it.type == TimelineTrackType.VIDEO && it.isVisible }
      .sortedBy { it.orderIndex }
    for (track in videoTracks) {
      val hit = clipsOnTrack(track.id).firstOrNull { timeMs in it.timelineStartMs until it.timelineEndMs }
      if (hit != null) return hit
    }
    return null
  }

  fun snapToFrame(ms: Long): Long {
    val clamped = ms.coerceAtLeast(0L)
    val safeFps = fps.coerceIn(24, 60).toLong()
    val frameIndex = ((clamped * safeFps) + 500L) / 1000L
    return (frameIndex * 1000L) / safeFps
  }

  /**
   * Magnetic snapping to 0ms, playhead, timeline markers, and adjacent clip edges.
   */
  fun snapTime(
    candidateMs: Long,
    excludeClipId: String?,
    playheadMs: Long,
    thresholdMs: Long,
  ): Long {
    if (!snapEnabled || thresholdMs <= 0L) return candidateMs.coerceAtLeast(0L)
    val anchors = buildList {
      add(0L)
      add(playheadMs.coerceAtLeast(0L))
      markers.forEach { add(it.timeMs) }
      clips.forEach { clip ->
        if (clip.id != excludeClipId) {
          add(clip.timelineStartMs)
          add(clip.timelineEndMs)
        }
      }
    }
    val best = anchors.minByOrNull { abs(it - candidateMs) } ?: return candidateMs.coerceAtLeast(0L)
    return if (abs(best - candidateMs) <= thresholdMs) best else candidateMs.coerceAtLeast(0L)
  }
}

fun formatTimecodeMs(ms: Long, fps: Int = 30): String {
  val safe = ms.coerceAtLeast(0L)
  val totalSeconds = safe / 1000L
  val minutes = totalSeconds / 60L
  val seconds = totalSeconds % 60L
  val frames = ((safe % 1000L) * fps.coerceIn(24, 60)) / 1000L
  return String.format(java.util.Locale.US, "%02d:%02d:%02d", minutes, seconds, frames)
}
