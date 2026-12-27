package com.example.editor.timeline

import kotlin.math.roundToLong

sealed interface TimelineCommand {
  val label: String

  data class InsertClip(
    val trackId: String,
    val clip: TimelineClipModel,
    val rippleFollowing: Boolean = false,
  ) : TimelineCommand {
    override val label: String = "Insert ${clip.label}"
  }

  data class OverwriteClip(
    val trackId: String,
    val clip: TimelineClipModel,
  ) : TimelineCommand {
    override val label: String = "Overwrite ${clip.label}"
  }

  data class TrimClip(
    val clipId: String,
    val newSourceInMs: Long,
    val newSourceOutMs: Long,
    val newTimelineStartMs: Long,
    val rippleFollowing: Boolean = false,
  ) : TimelineCommand {
    override val label: String = "Trim clip"
  }

  data class SplitClipAt(
    val clipId: String,
    val splitTimeMs: Long,
    val rightClipId: String,
  ) : TimelineCommand {
    override val label: String = "Split at playhead"
  }

  data class DeleteClip(
    val clipId: String,
    val ripple: Boolean = true,
  ) : TimelineCommand {
    override val label: String = if (ripple) "Ripple delete" else "Delete clip"
  }

  data class DuplicateClip(
    val clipId: String,
    val copyClipId: String,
  ) : TimelineCommand {
    override val label: String = "Duplicate clip"
  }

  data class MoveClip(
    val clipId: String,
    val targetTrackId: String,
    val newTimelineStartMs: Long,
    val playheadMs: Long = 0L,
    val snapThresholdMs: Long = 180L,
  ) : TimelineCommand {
    override val label: String = "Move clip"
  }

  data class SetClipSpeed(
    val clipId: String,
    val newSpeed: Float,
  ) : TimelineCommand {
    override val label: String = "Change speed"
  }

  data class AddTrack(
    val track: TimelineTrackModel,
  ) : TimelineCommand {
    override val label: String = "Add ${track.type.label} track"
  }

  data class ToggleTrackLock(val trackId: String) : TimelineCommand {
    override val label: String = "Toggle track lock"
  }

  data class ToggleTrackVisibility(val trackId: String) : TimelineCommand {
    override val label: String = "Toggle track visibility"
  }

  data class ToggleTrackMute(val trackId: String) : TimelineCommand {
    override val label: String = "Toggle track mute"
  }

  data class AddMarker(val marker: TimelineMarkerModel) : TimelineCommand {
    override val label: String = "Add marker"
  }

  data class RemoveMarker(val markerId: String) : TimelineCommand {
    override val label: String = "Remove marker"
  }
}

sealed interface TimelineEditResult {
  data class Applied(val document: TimelineDocument, val description: String) : TimelineEditResult
  data class Rejected(val reason: String) : TimelineEditResult
}

/**
 * Pure Kotlin non-destructive multitrack editing engine.
 * Never touches source files on disk; transforms immutable TimelineDocument graphs cleanly.
 */
object TimelineEngine {
  fun apply(doc: TimelineDocument, command: TimelineCommand): TimelineEditResult {
    return when (command) {
      is TimelineCommand.InsertClip -> {
        val track = doc.trackById(command.trackId)
          ?: return TimelineEditResult.Rejected("Target track not found.")
        if (track.isLocked) return TimelineEditResult.Rejected("Track '${track.name}' is locked.")

        val placed = command.clip.copy(
          trackId = command.trackId,
          timelineStartMs = doc.snapToFrame(command.clip.timelineStartMs),
        )
        val updatedClips = doc.clips.map { existing ->
          if (command.rippleFollowing &&
            existing.trackId == command.trackId &&
            existing.timelineStartMs >= placed.timelineStartMs
          ) {
            existing.copy(timelineStartMs = existing.timelineStartMs + placed.timelineDurationMs)
          } else {
            existing
          }
        } + placed
        TimelineEditResult.Applied(doc.copy(clips = updatedClips), command.label)
      }

      is TimelineCommand.OverwriteClip -> {
        val track = doc.trackById(command.trackId)
          ?: return TimelineEditResult.Rejected("Target track not found.")
        if (track.isLocked) return TimelineEditResult.Rejected("Track '${track.name}' is locked.")

        val incoming = command.clip.copy(
          trackId = command.trackId,
          timelineStartMs = doc.snapToFrame(command.clip.timelineStartMs),
        )
        val oStart = incoming.timelineStartMs
        val oEnd = incoming.timelineEndMs

        val nextClips = buildList {
          doc.clips.forEach { existing ->
            if (existing.trackId != command.trackId) {
              add(existing)
            } else {
              val eStart = existing.timelineStartMs
              val eEnd = existing.timelineEndMs
              when {
                // Fully outside overwrite span
                eEnd <= oStart || eStart >= oEnd -> add(existing)
                // Completely covered -> dropped non-destructively from edit
                eStart >= oStart && eEnd <= oEnd -> Unit
                // Overwrite trims right edge of existing clip
                eStart < oStart && eEnd <= oEnd -> {
                  val cutTimelineMs = eEnd - oStart
                  val cutSourceMs = (cutTimelineMs * existing.safeSpeed).roundToLong()
                  val newOut = (existing.sourceOutMs - cutSourceMs).coerceAtLeast(existing.sourceInMs + 33L)
                  add(existing.copy(sourceOutMs = newOut))
                }
                // Overwrite trims left edge of existing clip
                eStart >= oStart && eEnd > oEnd -> {
                  val cutTimelineMs = oEnd - eStart
                  val cutSourceMs = (cutTimelineMs * existing.safeSpeed).roundToLong()
                  val newIn = (existing.sourceInMs + cutSourceMs).coerceAtMost(existing.sourceOutMs - 33L)
                  add(existing.copy(sourceInMs = newIn, timelineStartMs = oEnd))
                }
                // Overwrite punches hole in middle -> split into left & right fragments
                else -> {
                  val leftCutSrc = ((oStart - eStart) * existing.safeSpeed).roundToLong()
                  val rightOffsetSrc = ((oEnd - eStart) * existing.safeSpeed).roundToLong()
                  add(
                    existing.copy(
                      sourceOutMs = (existing.sourceInMs + leftCutSrc).coerceAtLeast(existing.sourceInMs + 33L),
                    ),
                  )
                  add(
                    existing.copy(
                      id = "${existing.id}_r",
                      sourceInMs = (existing.sourceInMs + rightOffsetSrc).coerceAtMost(existing.sourceOutMs - 33L),
                      timelineStartMs = oEnd,
                    ),
                  )
                }
              }
            }
          }
          add(incoming)
        }
        TimelineEditResult.Applied(doc.copy(clips = nextClips), command.label)
      }

      is TimelineCommand.TrimClip -> {
        val clip = doc.clipById(command.clipId)
          ?: return TimelineEditResult.Rejected("Clip not found.")
        val track = doc.trackById(clip.trackId)
        if (track?.isLocked == true) return TimelineEditResult.Rejected("Track '${track.name}' is locked.")

        val clampedIn = command.newSourceInMs.coerceIn(0L, clip.sourceDurationMs - 33L)
        val clampedOut = command.newSourceOutMs.coerceIn(clampedIn + 33L, clip.sourceDurationMs)
        val clampedStart = doc.snapToFrame(command.newTimelineStartMs.coerceAtLeast(0L))
        val trimmed = clip.copy(
          sourceInMs = clampedIn,
          sourceOutMs = clampedOut,
          timelineStartMs = clampedStart,
        )
        val endDelta = trimmed.timelineEndMs - clip.timelineEndMs

        val updated = doc.clips.map { existing ->
          when {
            existing.id == clip.id -> trimmed
            command.rippleFollowing &&
              existing.trackId == clip.trackId &&
              existing.timelineStartMs >= clip.timelineEndMs -> {
              existing.copy(timelineStartMs = (existing.timelineStartMs + endDelta).coerceAtLeast(0L))
            }
            else -> existing
          }
        }
        TimelineEditResult.Applied(doc.copy(clips = updated), command.label)
      }

      is TimelineCommand.SplitClipAt -> {
        val clip = doc.clipById(command.clipId)
          ?: return TimelineEditResult.Rejected("Select a clip to split.")
        val track = doc.trackById(clip.trackId)
        if (track?.isLocked == true) return TimelineEditResult.Rejected("Track '${track.name}' is locked.")

        val snappedSplit = doc.snapToFrame(command.splitTimeMs)
        val minEdge = doc.frameDurationMs.coerceAtLeast(33L)
        if (snappedSplit <= clip.timelineStartMs + minEdge || snappedSplit >= clip.timelineEndMs - minEdge) {
          return TimelineEditResult.Rejected("Move playhead inside the clip before splitting.")
        }

        val elapsedTimelineMs = snappedSplit - clip.timelineStartMs
        val sourceSplitMs = (clip.sourceInMs + (elapsedTimelineMs * clip.safeSpeed).roundToLong())
          .coerceIn(clip.sourceInMs + 33L, clip.sourceOutMs - 33L)

        val left = clip.copy(sourceOutMs = sourceSplitMs)
        val right = clip.copy(
          id = command.rightClipId,
          sourceInMs = sourceSplitMs,
          timelineStartMs = snappedSplit,
        )
        val updated = doc.clips.flatMap { existing ->
          if (existing.id == clip.id) listOf(left, right) else listOf(existing)
        }
        TimelineEditResult.Applied(doc.copy(clips = updated), command.label)
      }

      is TimelineCommand.DeleteClip -> {
        val clip = doc.clipById(command.clipId)
          ?: return TimelineEditResult.Rejected("Clip not found.")
        val track = doc.trackById(clip.trackId)
        if (track?.isLocked == true) return TimelineEditResult.Rejected("Track '${track.name}' is locked.")

        val gap = clip.timelineDurationMs
        val updated = doc.clips
          .filterNot { it.id == clip.id }
          .map { existing ->
            if (command.ripple &&
              existing.trackId == clip.trackId &&
              existing.timelineStartMs >= clip.timelineEndMs
            ) {
              existing.copy(timelineStartMs = (existing.timelineStartMs - gap).coerceAtLeast(0L))
            } else {
              existing
            }
          }
        TimelineEditResult.Applied(doc.copy(clips = updated), command.label)
      }

      is TimelineCommand.DuplicateClip -> {
        val clip = doc.clipById(command.clipId)
          ?: return TimelineEditResult.Rejected("Clip not found.")
        val track = doc.trackById(clip.trackId)
        if (track?.isLocked == true) return TimelineEditResult.Rejected("Track '${track.name}' is locked.")

        val copyStart = clip.timelineEndMs
        val copy = clip.copy(
          id = command.copyClipId,
          label = "${clip.label} (Copy)",
          timelineStartMs = copyStart,
        )
        val shifted = doc.clips.map { existing ->
          if (existing.trackId == clip.trackId && existing.timelineStartMs >= copyStart) {
            existing.copy(timelineStartMs = existing.timelineStartMs + copy.timelineDurationMs)
          } else {
            existing
          }
        } + copy
        TimelineEditResult.Applied(doc.copy(clips = shifted), command.label)
      }

      is TimelineCommand.MoveClip -> {
        val clip = doc.clipById(command.clipId)
          ?: return TimelineEditResult.Rejected("Clip not found.")
        val srcTrack = doc.trackById(clip.trackId)
        val dstTrack = doc.trackById(command.targetTrackId)
          ?: return TimelineEditResult.Rejected("Target track not found.")
        if (srcTrack?.isLocked == true || dstTrack.isLocked) {
          return TimelineEditResult.Rejected("Cannot move clip on a locked track.")
        }

        val snapped = doc.snapTime(
          candidateMs = command.newTimelineStartMs.coerceAtLeast(0L),
          excludeClipId = clip.id,
          playheadMs = command.playheadMs,
          thresholdMs = command.snapThresholdMs,
        )
        val aligned = doc.snapToFrame(snapped)
        val updated = doc.clips.map { existing ->
          if (existing.id == clip.id) existing.copy(trackId = dstTrack.id, timelineStartMs = aligned)
          else existing
        }
        TimelineEditResult.Applied(doc.copy(clips = updated), command.label)
      }

      is TimelineCommand.SetClipSpeed -> {
        val clip = doc.clipById(command.clipId)
          ?: return TimelineEditResult.Rejected("Clip not found.")
        val track = doc.trackById(clip.trackId)
        if (track?.isLocked == true) return TimelineEditResult.Rejected("Track '${track.name}' is locked.")

        val clamped = command.newSpeed.coerceIn(0.25f, 4f)
        val updated = doc.clips.map { if (it.id == clip.id) it.copy(speed = clamped) else it }
        TimelineEditResult.Applied(doc.copy(clips = updated), command.label)
      }

      is TimelineCommand.AddTrack -> {
        TimelineEditResult.Applied(doc.copy(tracks = doc.tracks + command.track), command.label)
      }

      is TimelineCommand.ToggleTrackLock -> {
        val updated = doc.tracks.map { if (it.id == command.trackId) it.copy(isLocked = !it.isLocked) else it }
        TimelineEditResult.Applied(doc.copy(tracks = updated), command.label)
      }

      is TimelineCommand.ToggleTrackVisibility -> {
        val updated = doc.tracks.map { if (it.id == command.trackId) it.copy(isVisible = !it.isVisible) else it }
        TimelineEditResult.Applied(doc.copy(tracks = updated), command.label)
      }

      is TimelineCommand.ToggleTrackMute -> {
        val updated = doc.tracks.map { if (it.id == command.trackId) it.copy(isMuted = !it.isMuted) else it }
        TimelineEditResult.Applied(doc.copy(tracks = updated), command.label)
      }

      is TimelineCommand.AddMarker -> {
        val snapped = doc.snapToFrame(command.marker.timeMs)
        val next = doc.markers + command.marker.copy(timeMs = snapped)
        TimelineEditResult.Applied(doc.copy(markers = next.sortedBy { it.timeMs }), command.label)
      }

      is TimelineCommand.RemoveMarker -> {
        val next = doc.markers.filterNot { it.id == command.markerId }
        TimelineEditResult.Applied(doc.copy(markers = next), command.label)
      }
    }
  }
}

/**
 * Snapshot-based undo/redo manager bounded to maxDepth steps.
 */
class TimelineHistory(private val maxDepth: Int = 100) {
  private val undoStack = ArrayDeque<TimelineDocument>()
  private val redoStack = ArrayDeque<TimelineDocument>()

  val canUndo: Boolean get() = undoStack.isNotEmpty()
  val canRedo: Boolean get() = redoStack.isNotEmpty()

  fun record(previousDoc: TimelineDocument) {
    if (undoStack.size >= maxDepth) {
      undoStack.removeFirst()
    }
    undoStack.addLast(previousDoc)
    redoStack.clear()
  }

  fun undo(currentDoc: TimelineDocument): TimelineDocument? {
    if (undoStack.isEmpty()) return null
    val previous = undoStack.removeLast()
    redoStack.addLast(currentDoc)
    return previous
  }

  fun redo(currentDoc: TimelineDocument): TimelineDocument? {
    if (redoStack.isEmpty()) return null
    val next = redoStack.removeLast()
    undoStack.addLast(currentDoc)
    return next
  }

  fun clear() {
    undoStack.clear()
    redoStack.clear()
  }
}
