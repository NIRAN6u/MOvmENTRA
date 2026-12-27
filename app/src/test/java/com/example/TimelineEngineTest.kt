package com.example

import com.example.editor.timeline.TimelineClipModel
import com.example.editor.timeline.TimelineCommand
import com.example.editor.timeline.TimelineDocument
import com.example.editor.timeline.TimelineEditResult
import com.example.editor.timeline.TimelineEngine
import com.example.editor.timeline.TimelineHistory
import com.example.editor.timeline.TimelineMarkerModel
import com.example.editor.timeline.TimelineTrackModel
import com.example.editor.timeline.TimelineTrackType
import com.example.editor.timeline.formatTimecodeMs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TimelineEngineTest {

  private fun baseDoc(
    tracks: List<TimelineTrackModel> = listOf(
      TimelineTrackModel("v1", "p1", TimelineTrackType.VIDEO, "Video 1", 0),
      TimelineTrackModel("a1", "p1", TimelineTrackType.AUDIO, "Audio 1", 1),
    ),
    clips: List<TimelineClipModel> = emptyList(),
    markers: List<TimelineMarkerModel> = emptyList(),
    snapEnabled: Boolean = true,
  ): TimelineDocument = TimelineDocument(
    projectId = "p1",
    fps = 30,
    tracks = tracks,
    clips = clips,
    markers = markers,
    snapEnabled = snapEnabled,
  )

  private fun clip(
    id: String,
    trackId: String = "v1",
    sourceDurMs: Long = 10_000L,
    inMs: Long = 0L,
    outMs: Long = sourceDurMs,
    startMs: Long = 0L,
    speed: Float = 1f,
  ) = TimelineClipModel(
    id = id,
    trackId = trackId,
    label = id,
    mediaUri = "content://test/$id",
    sourceDurationMs = sourceDurMs,
    sourceInMs = inMs,
    sourceOutMs = outMs,
    timelineStartMs = startMs,
    speed = speed,
  )

  private fun applyOk(doc: TimelineDocument, cmd: TimelineCommand): TimelineDocument {
    val result = TimelineEngine.apply(doc, cmd)
    assertTrue("Expected Applied but got $result", result is TimelineEditResult.Applied)
    return (result as TimelineEditResult.Applied).document
  }

  @Test
  fun insertClip_withRipple_shiftsFollowingClips() {
    val doc = baseDoc(
      clips = listOf(
        clip("c1", startMs = 0L, sourceDurMs = 2_000L),
        clip("c2", startMs = 2_000L, sourceDurMs = 3_000L),
      ),
    )
    val inserted = clip("new", startMs = 2_000L, sourceDurMs = 1_500L)
    val next = applyOk(doc, TimelineCommand.InsertClip("v1", inserted, rippleFollowing = true))

    val c2 = next.clipById("c2")
    assertNotNull(c2)
    assertEquals(doc.snapToFrame(2_000L) + inserted.timelineDurationMs, c2!!.timelineStartMs)
    assertEquals(3, next.clips.size)
  }

  @Test
  fun overwriteClip_middlePunch_splitsExistingIntoLeftAndRight() {
    val doc = baseDoc(
      clips = listOf(clip("c1", startMs = 0L, sourceDurMs = 10_000L)),
    )
    val incoming = clip("ov", startMs = 3_000L, sourceDurMs = 2_000L)
    val next = applyOk(doc, TimelineCommand.OverwriteClip("v1", incoming))

    val left = next.clipById("c1")
    val right = next.clipById("c1_r")
    val ov = next.clipById("ov")
    assertNotNull(left)
    assertNotNull(right)
    assertNotNull(ov)
    assertEquals(ov!!.timelineStartMs.toDouble(), left!!.timelineEndMs.toDouble(), 40.0)
    assertEquals(ov.timelineEndMs, right!!.timelineStartMs)
  }

  @Test
  fun overwriteClip_partialLeftAndRight_andFullCover() {
    val doc = baseDoc(
      clips = listOf(
        clip("left", startMs = 0L, sourceDurMs = 3_000L),
        clip("mid", startMs = 3_000L, sourceDurMs = 2_000L),
        clip("right", startMs = 5_000L, sourceDurMs = 3_000L),
      ),
    )
    val incoming = clip("ov", startMs = 2_000L, sourceDurMs = 4_000L)
    val next = applyOk(doc, TimelineCommand.OverwriteClip("v1", incoming))

    assertNull("Middle clip should be fully covered and removed", next.clipById("mid"))
    val left = next.clipById("left")!!
    val right = next.clipById("right")!!
    val ov = next.clipById("ov")!!
    assertEquals(ov.timelineStartMs.toDouble(), left.timelineEndMs.toDouble(), 40.0)
    assertEquals(ov.timelineEndMs, right.timelineStartMs)
  }

  @Test
  fun trimClip_withRipple_adjustsFollowingClips() {
    val doc = baseDoc(
      clips = listOf(
        clip("c1", startMs = 0L, sourceDurMs = 5_000L),
        clip("c2", startMs = 5_000L, sourceDurMs = 2_000L),
      ),
    )
    val next = applyOk(
      doc,
      TimelineCommand.TrimClip(
        clipId = "c1",
        newSourceInMs = 0L,
        newSourceOutMs = 3_000L,
        newTimelineStartMs = 0L,
        rippleFollowing = true,
      ),
    )
    assertEquals(3_000L, next.clipById("c1")!!.timelineEndMs)
    assertEquals(3_000L, next.clipById("c2")!!.timelineStartMs)
  }

  @Test
  fun splitClipAt_validMiddle_createsTwoAdjacentClips_andRejectsEdge() {
    val doc = baseDoc(
      clips = listOf(clip("c1", startMs = 0L, sourceDurMs = 6_000L)),
    )
    val edgeResult = TimelineEngine.apply(doc, TimelineCommand.SplitClipAt("c1", 10L, "c1_r"))
    assertTrue(edgeResult is TimelineEditResult.Rejected)

    val split = applyOk(doc, TimelineCommand.SplitClipAt("c1", 2_000L, "c1_r"))
    val left = split.clipById("c1")!!
    val right = split.clipById("c1_r")!!
    assertEquals(left.timelineEndMs.toDouble(), right.timelineStartMs.toDouble(), 40.0)
    assertEquals(left.sourceOutMs, right.sourceInMs)
  }

  @Test
  fun deleteClip_rippleClosesGap_nonRippleLeavesGap() {
    val doc = baseDoc(
      clips = listOf(
        clip("c1", startMs = 0L, sourceDurMs = 2_000L),
        clip("c2", startMs = 2_000L, sourceDurMs = 2_000L),
        clip("c3", startMs = 4_000L, sourceDurMs = 2_000L),
      ),
    )
    val nonRipple = applyOk(doc, TimelineCommand.DeleteClip("c2", ripple = false))
    assertEquals(4_000L, nonRipple.clipById("c3")!!.timelineStartMs)

    val ripple = applyOk(doc, TimelineCommand.DeleteClip("c2", ripple = true))
    assertEquals(2_000L, ripple.clipById("c3")!!.timelineStartMs)
  }

  @Test
  fun duplicateClip_placesCopyAfterAndShiftsFollowing() {
    val doc = baseDoc(
      clips = listOf(
        clip("c1", startMs = 0L, sourceDurMs = 2_000L),
        clip("c2", startMs = 2_000L, sourceDurMs = 2_000L),
      ),
    )
    val next = applyOk(doc, TimelineCommand.DuplicateClip("c1", "c1_copy"))
    val copy = next.clipById("c1_copy")!!
    assertEquals(2_000L, copy.timelineStartMs)
    assertEquals(4_000L, next.clipById("c2")!!.timelineStartMs)
  }

  @Test
  fun moveClip_snapsToMarkerPlayheadAndAdjacentClip() {
    val doc = baseDoc(
      clips = listOf(
        clip("c1", startMs = 0L, sourceDurMs = 2_000L),
        clip("c2", startMs = 5_000L, sourceDurMs = 2_000L),
      ),
      markers = listOf(TimelineMarkerModel("m1", 3_500L, "M1")),
    )
    // Near marker at 3500ms within 180ms threshold
    val nearMarker = applyOk(
      doc,
      TimelineCommand.MoveClip("c2", "v1", newTimelineStartMs = 3_590L, playheadMs = 0L, snapThresholdMs = 180L),
    )
    assertEquals(doc.snapToFrame(3_500L), nearMarker.clipById("c2")!!.timelineStartMs)

    // Near playhead at 4100ms
    val nearPlayhead = applyOk(
      doc,
      TimelineCommand.MoveClip("c2", "v1", newTimelineStartMs = 4_020L, playheadMs = 4_100L, snapThresholdMs = 180L),
    )
    assertEquals(doc.snapToFrame(4_100L), nearPlayhead.clipById("c2")!!.timelineStartMs)

    // Near c1 end at 2000ms
    val nearClip = applyOk(
      doc,
      TimelineCommand.MoveClip("c2", "v1", newTimelineStartMs = 2_120L, playheadMs = 9_000L, snapThresholdMs = 180L),
    )
    assertEquals(doc.snapToFrame(2_000L), nearClip.clipById("c2")!!.timelineStartMs)
  }

  @Test
  fun setClipSpeed_updatesTimelineDuration_andClampsBounds() {
    val doc = baseDoc(clips = listOf(clip("c1", sourceDurMs = 4_000L)))
    val doubleSpeed = applyOk(doc, TimelineCommand.SetClipSpeed("c1", 2f))
    assertEquals(2_000L, doubleSpeed.clipById("c1")!!.timelineDurationMs)

    val clamped = applyOk(doc, TimelineCommand.SetClipSpeed("c1", 20f))
    assertEquals(4f, clamped.clipById("c1")!!.safeSpeed)
  }

  @Test
  fun lockedTrack_rejectsMutations() {
    val doc = baseDoc(
      tracks = listOf(TimelineTrackModel("v1", "p1", TimelineTrackType.VIDEO, "Video 1", 0, isLocked = true)),
      clips = listOf(clip("c1", startMs = 0L, sourceDurMs = 4_000L)),
    )
    assertTrue(TimelineEngine.apply(doc, TimelineCommand.InsertClip("v1", clip("c2"))) is TimelineEditResult.Rejected)
    assertTrue(TimelineEngine.apply(doc, TimelineCommand.DeleteClip("c1")) is TimelineEditResult.Rejected)
    assertTrue(TimelineEngine.apply(doc, TimelineCommand.SplitClipAt("c1", 2_000L, "c1_r")) is TimelineEditResult.Rejected)
    assertTrue(TimelineEngine.apply(doc, TimelineCommand.DuplicateClip("c1", "c1_cp")) is TimelineEditResult.Rejected)
    assertTrue(TimelineEngine.apply(doc, TimelineCommand.SetClipSpeed("c1", 1.5f)) is TimelineEditResult.Rejected)
  }

  @Test
  fun markersAndTimecode_workCorrectly() {
    val doc = baseDoc()
    val withMarker = applyOk(doc, TimelineCommand.AddMarker(TimelineMarkerModel("m1", 65_500L, "Drop")))
    assertEquals(1, withMarker.markers.size)
    val removed = applyOk(withMarker, TimelineCommand.RemoveMarker("m1"))
    assertTrue(removed.markers.isEmpty())

    assertEquals("01:05:15", formatTimecodeMs(65_500L, fps = 30))
    assertEquals("00:00:00", formatTimecodeMs(-100L, fps = 30))
  }

  @Test
  fun timelineHistory_undoRedoRoundTrip() {
    val history = TimelineHistory(maxDepth = 3)
    val d0 = baseDoc()
    val d1 = applyOk(d0, TimelineCommand.AddMarker(TimelineMarkerModel("m1", 1_000L, "M1")))
    history.record(d0)
    val d2 = applyOk(d1, TimelineCommand.AddMarker(TimelineMarkerModel("m2", 2_000L, "M2")))
    history.record(d1)

    assertTrue(history.canUndo)
    assertFalse(history.canRedo)

    val undo1 = history.undo(d2)!!
    assertEquals(1, undo1.markers.size)
    assertTrue(history.canRedo)

    val undo2 = history.undo(undo1)!!
    assertEquals(0, undo2.markers.size)
    assertFalse(history.canUndo)

    val redo1 = history.redo(undo2)!!
    assertEquals(1, redo1.markers.size)
  }
}
