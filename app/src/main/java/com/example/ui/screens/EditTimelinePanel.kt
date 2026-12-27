package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.ZoomIn
import androidx.compose.material.icons.rounded.ZoomOut
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.editor.timeline.TimelineClipModel
import com.example.editor.timeline.TimelineEditorState
import com.example.editor.timeline.TimelineMarkerModel
import com.example.editor.timeline.TimelineTrackModel
import com.example.editor.timeline.TimelineTrackType
import com.example.editor.timeline.formatTimecodeMs
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmberRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.Graphite
import com.example.ui.theme.Onyx
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SnowWhite
import com.example.ui.theme.Tangerine
import com.example.ui.theme.TimecodeTextStyle
import kotlin.math.roundToLong

private val TrackRowHeight = 48.dp
private val TrackHeaderWidth = 78.dp
private val BasePxPerSecondDp = 52f

@Composable
fun MultitrackTimelinePanel(
  timelineState: TimelineEditorState,
  onSelectTrack: (String) -> Unit,
  onSelectClip: (String?) -> Unit,
  onSeek: (Long) -> Unit,
  onSetZoom: (Float) -> Unit,
  onToggleSnap: () -> Unit,
  onToggleOverwrite: () -> Unit,
  onAddMarker: () -> Unit,
  onRemoveMarker: (String) -> Unit,
  onAddTrack: (TimelineTrackType) -> Unit,
  onToggleTrackLock: (String) -> Unit,
  onToggleTrackVisibility: (String) -> Unit,
  onToggleTrackMute: (String) -> Unit,
  onSplitAtPlayhead: () -> Unit,
  onDuplicateSelected: () -> Unit,
  onDeleteSelected: (ripple: Boolean) -> Unit,
  onTrimSelectedEdge: (isStartEdge: Boolean, deltaMs: Long) -> Unit,
  onMoveClipToTime: (String, Long) -> Unit,
  onSetSelectedSpeed: (Float) -> Unit,
  modifier: Modifier = Modifier,
) {
  val doc = timelineState.document
  val tracks = doc.tracks
  val selectedTrack = timelineState.selectedTrackId?.let { doc.trackById(it) } ?: tracks.firstOrNull()
  val selectedClip = timelineState.selectedClip
  val scrollState = rememberScrollState()
  val density = LocalDensity.current

  val dpPerSecond = (BasePxPerSecondDp * timelineState.zoomScale).dp
  val pxPerMs = with(density) { dpPerSecond.toPx() / 1000f }.coerceAtLeast(0.01f)
  val totalTimelineMs = maxOf(doc.totalDurationMs + 5_000L, timelineState.playheadMs + 5_000L, 15_000L)
  val contentWidthDp: Dp = (dpPerSecond * (totalTimelineMs / 1000f)).coerceAtLeast(320.dp)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    GlassCard(
      modifier = Modifier.fillMaxWidth(),
      shape = RoundedCornerShape(22.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        // Timeline Header: Selected track toggles + zoom + markers
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f),
          ) {
            if (selectedTrack != null) {
              Box(
                modifier = Modifier
                  .size(8.dp)
                  .clip(CircleShape)
                  .background(Color(selectedTrack.type.defaultColorHex)),
              )
              Text(
                text = selectedTrack.name,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            } else {
              Text(
                text = "Timeline",
                style = MaterialTheme.typography.titleSmall,
              )
            }
          }

          Row(verticalAlignment = Alignment.CenterVertically) {
            if (selectedTrack != null) {
              IconButton(
                onClick = { onToggleTrackVisibility(selectedTrack.id) },
                modifier = Modifier.testTag("timeline_track_visibility_btn"),
              ) {
                Icon(
                  imageVector = if (selectedTrack.isVisible) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                  contentDescription = stringResource(R.string.cd_toggle_visibility),
                  tint = if (selectedTrack.isVisible) AshGrey else EmberRed,
                  modifier = Modifier.size(18.dp),
                )
              }
              IconButton(
                onClick = { onToggleTrackMute(selectedTrack.id) },
                modifier = Modifier.testTag("timeline_track_mute_btn"),
              ) {
                Icon(
                  imageVector = if (selectedTrack.isMuted) {
                    Icons.AutoMirrored.Rounded.VolumeOff
                  } else {
                    Icons.AutoMirrored.Rounded.VolumeUp
                  },
                  contentDescription = stringResource(R.string.cd_toggle_mute),
                  tint = if (selectedTrack.isMuted) EmberRed else AshGrey,
                  modifier = Modifier.size(18.dp),
                )
              }
              IconButton(
                onClick = { onToggleTrackLock(selectedTrack.id) },
                modifier = Modifier.testTag("timeline_track_lock_btn"),
              ) {
                Icon(
                  imageVector = if (selectedTrack.isLocked) Icons.Rounded.Lock else Icons.Rounded.LockOpen,
                  contentDescription = stringResource(R.string.cd_toggle_lock),
                  tint = if (selectedTrack.isLocked) Tangerine else AshGrey,
                  modifier = Modifier.size(18.dp),
                )
              }
            }
          }
        }

        // Mode & Zoom Strip
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          GlassFilterChip(
            label = if (doc.snapEnabled) "Snap On" else "Snap Off",
            selected = doc.snapEnabled,
            accentColor = Tangerine,
            onClick = onToggleSnap,
            modifier = Modifier.testTag("timeline_snap_toggle"),
          )
          GlassFilterChip(
            label = if (timelineState.insertModeOverwrite) "Overwrite" else "Insert",
            selected = timelineState.insertModeOverwrite,
            accentColor = CobaltBlue,
            onClick = onToggleOverwrite,
            modifier = Modifier.testTag("timeline_insert_mode_toggle"),
          )
          GlassFilterChip(
            label = "Marker",
            selected = false,
            accentColor = Tangerine,
            leadingIcon = Icons.Rounded.BookmarkAdd,
            onClick = onAddMarker,
            modifier = Modifier.testTag("timeline_add_marker_btn"),
          )
          IconButton(
            onClick = { onSetZoom(timelineState.zoomScale - 0.35f) },
            modifier = Modifier.testTag("timeline_zoom_out_btn"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ZoomOut,
              contentDescription = stringResource(R.string.cd_zoom_out),
              tint = SnowWhite,
              modifier = Modifier.size(18.dp),
            )
          }
          Text(
            text = String.format(java.util.Locale.US, "%.1fx", timelineState.zoomScale),
            style = TimecodeTextStyle.copy(fontSize = 10.sp, color = AshGrey),
          )
          IconButton(
            onClick = { onSetZoom(timelineState.zoomScale + 0.35f) },
            modifier = Modifier.testTag("timeline_zoom_in_btn"),
          ) {
            Icon(
              imageVector = Icons.Rounded.ZoomIn,
              contentDescription = stringResource(R.string.cd_zoom_in),
              tint = SnowWhite,
              modifier = Modifier.size(18.dp),
            )
          }
        }

        // Scrollable Multitrack Lanes + Fixed Track Headers
        Row(modifier = Modifier.fillMaxWidth()) {
          // Fixed Track Headers
          Column(modifier = Modifier.width(TrackHeaderWidth)) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .height(28.dp),
              contentAlignment = Alignment.CenterStart,
            ) {
              Text(
                text = "TRACKS",
                style = TimecodeTextStyle.copy(fontSize = 9.sp, color = AshGrey),
              )
            }
            tracks.forEach { track ->
              val isSelected = track.id == selectedTrack?.id
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .height(TrackRowHeight)
                  .clip(RoundedCornerShape(8.dp))
                  .background(if (isSelected) Color.White.copy(alpha = 0.08f) else Color.Transparent)
                  .clickable { onSelectTrack(track.id) }
                  .padding(horizontal = 6.dp)
                  .testTag("timeline_header_${track.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
              ) {
                Box(
                  modifier = Modifier
                    .width(3.dp)
                    .height(22.dp)
                    .clip(CircleShape)
                    .background(Color(track.type.defaultColorHex)),
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = track.name,
                    style = MaterialTheme.typography.labelMedium.copy(
                      color = if (isSelected) SnowWhite else AshGrey,
                      fontSize = 10.sp,
                      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  if (track.isLocked || track.isMuted || !track.isVisible) {
                    Text(
                      text = buildString {
                        if (track.isLocked) append("L ")
                        if (track.isMuted) append("M ")
                        if (!track.isVisible) append("H")
                      }.trim(),
                      style = TimecodeTextStyle.copy(fontSize = 8.sp, color = Tangerine),
                      maxLines = 1,
                    )
                  }
                }
              }
              Spacer(modifier = Modifier.height(4.dp))
            }
          }

          Spacer(modifier = Modifier.width(6.dp))

          // Horizontally Scrollable Ruler + Clip Lanes + Playhead
          Box(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(scrollState),
          ) {
            Box(modifier = Modifier.width(contentWidthDp)) {
              Column {
                // Ruler with tap/scrub seeking and markers
                TimelineRuler(
                  totalMs = totalTimelineMs,
                  dpPerSecond = dpPerSecond,
                  pxPerMs = pxPerMs,
                  markers = doc.markers,
                  onSeek = onSeek,
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                )

                // Track clip rows
                tracks.forEach { track ->
                  val clips = doc.clipsOnTrack(track.id)
                  TrackClipLane(
                    track = track,
                    clips = clips,
                    selectedClipId = timelineState.selectedClipId,
                    isTrackSelected = track.id == selectedTrack?.id,
                    dpPerSecond = dpPerSecond,
                    pxPerMs = pxPerMs,
                    thumbnailsByClipId = timelineState.thumbnailsByClipId,
                    onSelectTrack = { onSelectTrack(track.id) },
                    onSelectClip = onSelectClip,
                    onSeek = onSeek,
                    onMoveClipToTime = onMoveClipToTime,
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                }
              }

              // Vertical Playhead Indicator
              val playheadOffsetDp = (dpPerSecond * (timelineState.playheadMs / 1000f))
              val totalLinesHeight = 28.dp + ((TrackRowHeight + 4.dp) * tracks.size)
              Box(
                modifier = Modifier
                  .offset(x = playheadOffsetDp)
                  .width(2.dp)
                  .height(totalLinesHeight)
                  .background(EmberRed),
              )
              Box(
                modifier = Modifier
                  .offset(x = (playheadOffsetDp - 5.dp).coerceAtLeast(0.dp))
                  .size(12.dp)
                  .clip(CircleShape)
                  .background(EmberRed)
                  .border(1.dp, SnowWhite, CircleShape),
              )
            }
          }
        }

        // Active markers chips (if any) so user can seek or delete precisely
        if (doc.markers.isNotEmpty()) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            doc.markers.forEach { marker ->
              Row(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Tangerine.copy(alpha = 0.16f))
                  .border(0.75.dp, Tangerine.copy(alpha = 0.5f), CircleShape)
                  .clickable { onSeek(marker.timeMs) }
                  .padding(start = 10.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = "${marker.label} · ${formatTimecodeMs(marker.timeMs, doc.fps)}",
                  style = TimecodeTextStyle.copy(fontSize = 10.sp, color = SnowWhite),
                )
                IconButton(
                  onClick = { onRemoveMarker(marker.id) },
                ) {
                  Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Remove marker ${marker.label}",
                    tint = AshGrey,
                    modifier = Modifier.size(14.dp),
                  )
                }
              }
            }
          }
        }

        // Add Track row
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Add Track:",
            style = MaterialTheme.typography.labelMedium.copy(color = AshGrey, fontSize = 10.sp),
            modifier = Modifier.padding(end = 2.dp),
          )
          TimelineTrackType.entries.forEach { type ->
            GlassFilterChip(
              label = type.label,
              selected = false,
              accentColor = Color(type.defaultColorHex),
              leadingIcon = Icons.Rounded.Add,
              onClick = { onAddTrack(type) },
              modifier = Modifier.testTag("add_track_${type.name.lowercase()}"),
            )
          }
        }
      }
    }

    // Selected Clip Action Bar (real engine actions!)
    if (selectedClip != null) {
      val frameMs = doc.frameDurationMs
      GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        borderColor = EmberRed.copy(alpha = 0.4f),
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = selectedClip.label,
              style = MaterialTheme.typography.titleSmall,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Text(
              text = "${formatTimecodeMs(selectedClip.timelineStartMs, doc.fps)} – ${formatTimecodeMs(selectedClip.timelineEndMs, doc.fps)}",
              style = TimecodeTextStyle.copy(fontSize = 10.sp, color = AshGrey),
            )
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            GlassFilterChip(
              label = "Split",
              selected = false,
              accentColor = EmberRed,
              leadingIcon = Icons.Rounded.ContentCut,
              onClick = onSplitAtPlayhead,
              modifier = Modifier.testTag("clip_split_btn"),
            )
            GlassFilterChip(
              label = "Trim In −",
              selected = false,
              accentColor = CobaltBlue,
              onClick = { onTrimSelectedEdge(true, -frameMs * 5) },
            )
            GlassFilterChip(
              label = "Trim In +",
              selected = false,
              accentColor = CobaltBlue,
              onClick = { onTrimSelectedEdge(true, frameMs * 5) },
            )
            GlassFilterChip(
              label = "Trim Out −",
              selected = false,
              accentColor = CobaltBlue,
              onClick = { onTrimSelectedEdge(false, -frameMs * 5) },
            )
            GlassFilterChip(
              label = "Trim Out +",
              selected = false,
              accentColor = CobaltBlue,
              onClick = { onTrimSelectedEdge(false, frameMs * 5) },
            )
            GlassFilterChip(
              label = "Duplicate",
              selected = false,
              accentColor = SkyBlue,
              leadingIcon = Icons.Rounded.ContentCopy,
              onClick = onDuplicateSelected,
              modifier = Modifier.testTag("clip_duplicate_btn"),
            )
            GlassFilterChip(
              label = "Ripple Del",
              selected = false,
              accentColor = EmberRed,
              leadingIcon = Icons.Rounded.DeleteSweep,
              onClick = { onDeleteSelected(true) },
              modifier = Modifier.testTag("clip_ripple_delete_btn"),
            )
            GlassFilterChip(
              label = "Delete",
              selected = false,
              accentColor = AshGrey,
              leadingIcon = Icons.Rounded.Delete,
              onClick = { onDeleteSelected(false) },
              modifier = Modifier.testTag("clip_delete_btn"),
            )
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Speed:",
              style = MaterialTheme.typography.labelMedium.copy(color = AshGrey, fontSize = 10.sp),
            )
            listOf(0.5f, 1f, 1.5f, 2f).forEach { speed ->
              GlassFilterChip(
                label = "${speed}×",
                selected = kotlin.math.abs(selectedClip.safeSpeed - speed) < 0.05f,
                accentColor = Tangerine,
                onClick = { onSetSelectedSpeed(speed) },
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TimelineRuler(
  totalMs: Long,
  dpPerSecond: Dp,
  pxPerMs: Float,
  markers: List<TimelineMarkerModel>,
  onSeek: (Long) -> Unit,
  modifier: Modifier = Modifier,
) {
  val totalSeconds = (totalMs / 1000L).toInt()
  val stepSeconds = when {
    dpPerSecond >= 90.dp -> 1
    dpPerSecond >= 40.dp -> 2
    else -> 5
  }

  Box(
    modifier = modifier
      .clip(RoundedCornerShape(6.dp))
      .background(Color.White.copy(alpha = 0.04f))
      .pointerInput(pxPerMs) {
        detectTapGestures { offset ->
          onSeek((offset.x / pxPerMs).roundToLong().coerceAtLeast(0L))
        }
      }
      .pointerInput(pxPerMs) {
        detectHorizontalDragGestures { change, _ ->
          change.consume()
          onSeek((change.position.x / pxPerMs).roundToLong().coerceAtLeast(0L))
        }
      },
  ) {
    Canvas(modifier = Modifier.fillMaxSize()) {
      for (sec in 0..totalSeconds) {
        val x = sec * 1000f * pxPerMs
        val isMajor = sec % stepSeconds == 0
        drawLine(
          color = if (isMajor) Color.White.copy(alpha = 0.42f) else Color.White.copy(alpha = 0.16f),
          start = Offset(x, if (isMajor) size.height * 0.45f else size.height * 0.7f),
          end = Offset(x, size.height),
          strokeWidth = if (isMajor) 2f else 1f,
        )
      }
    }

    for (sec in 0..totalSeconds step stepSeconds) {
      val labelOffset = dpPerSecond * sec
      Text(
        text = String.format(java.util.Locale.US, "%02d:%02d", sec / 60, sec % 60),
        style = TimecodeTextStyle.copy(fontSize = 8.sp, color = AshGrey),
        modifier = Modifier
          .offset(x = labelOffset + 3.dp, y = 2.dp),
      )
    }

    markers.forEach { marker ->
      val xDp = dpPerSecond * (marker.timeMs / 1000f)
      Box(
        modifier = Modifier
          .offset(x = (xDp - 5.dp).coerceAtLeast(0.dp), y = 14.dp)
          .size(10.dp)
          .rotate(45f)
          .background(Color(marker.colorHex))
          .border(1.dp, SnowWhite, RoundedCornerShape(1.dp))
          .clickable { onSeek(marker.timeMs) },
      )
    }
  }
}

@Composable
private fun TrackClipLane(
  track: TimelineTrackModel,
  clips: List<TimelineClipModel>,
  selectedClipId: String?,
  isTrackSelected: Boolean,
  dpPerSecond: Dp,
  pxPerMs: Float,
  thumbnailsByClipId: Map<String, List<android.graphics.Bitmap>>,
  onSelectTrack: () -> Unit,
  onSelectClip: (String?) -> Unit,
  onSeek: (Long) -> Unit,
  onMoveClipToTime: (String, Long) -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(TrackRowHeight)
      .clip(RoundedCornerShape(8.dp))
      .background(Color.White.copy(alpha = if (isTrackSelected) 0.07f else 0.03f))
      .border(
        width = if (isTrackSelected) 0.9.dp else 0.5.dp,
        color = if (isTrackSelected) GlassBorderBright else GlassBorder,
        shape = RoundedCornerShape(8.dp),
      )
      .pointerInput(pxPerMs, track.id) {
        detectTapGestures { offset ->
          onSelectTrack()
          onSeek((offset.x / pxPerMs).roundToLong().coerceAtLeast(0L))
        }
      },
  ) {
    clips.forEach { clip ->
      var dragDeltaPx by remember(clip.id) { mutableFloatStateOf(0f) }
      val isSelected = clip.id == selectedClipId
      val clipStartDp = dpPerSecond * (clip.timelineStartMs / 1000f)
      val clipWidthDp = (dpPerSecond * (clip.timelineDurationMs / 1000f)).coerceAtLeast(36.dp)
      val dragOffsetDp = with(LocalDensity.current) { dragDeltaPx.toDp() }
      val thumbs = thumbnailsByClipId[clip.id].orEmpty()
      val baseColor = Color(clip.colorHex)
      val fillAlpha = when {
        !track.isVisible -> 0.16f
        track.isMuted -> 0.34f
        else -> 0.78f
      }

      Box(
        modifier = Modifier
          .offset(x = (clipStartDp + dragOffsetDp).coerceAtLeast(0.dp))
          .width(clipWidthDp)
          .fillMaxHeight()
          .padding(vertical = 3.dp)
          .clip(RoundedCornerShape(7.dp))
          .background(baseColor.copy(alpha = fillAlpha))
          .border(
            width = if (isSelected) 1.5.dp else 0.75.dp,
            color = if (isSelected) EmberRed else Color.White.copy(alpha = 0.25f),
            shape = RoundedCornerShape(7.dp),
          )
          .clickable { onSelectClip(clip.id) }
          .pointerInput(clip.id, track.isLocked, pxPerMs) {
            if (!track.isLocked) {
              detectHorizontalDragGestures(
                onDragEnd = {
                  val deltaMs = (dragDeltaPx / pxPerMs).roundToLong()
                  dragDeltaPx = 0f
                  if (deltaMs != 0L) {
                    onMoveClipToTime(clip.id, clip.timelineStartMs + deltaMs)
                  }
                },
                onDragCancel = { dragDeltaPx = 0f },
                onHorizontalDrag = { change, dragAmount ->
                  change.consume()
                  dragDeltaPx += dragAmount
                },
              )
            }
          }
          .testTag("timeline_clip_${clip.id}"),
      ) {
        // Real cached filmstrip thumbnails
        if (thumbs.isNotEmpty() && track.isVisible) {
          Row(modifier = Modifier.fillMaxSize()) {
            thumbs.forEach { bmp ->
              Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .weight(1f)
                  .fillMaxHeight(),
              )
            }
          }
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(Color.Black.copy(alpha = 0.30f)),
          )
        }

        // Real PCM audio waveform bars (only rendered when extracted peaks exist)
        if (clip.waveformPeaks.isNotEmpty()) {
          Canvas(
            modifier = Modifier
              .fillMaxSize()
              .padding(horizontal = 4.dp, vertical = 6.dp),
          ) {
            val peaks = clip.waveformPeaks
            val barSpace = size.width / peaks.size.coerceAtLeast(1)
            val barWidth = (barSpace * 0.6f).coerceAtLeast(1.5f)
            val centerY = size.height / 2f
            peaks.forEachIndexed { idx, amp ->
              val h = (amp.coerceIn(0.05f, 1f) * size.height * 0.9f)
              val x = idx * barSpace + barSpace * 0.2f
              drawLine(
                color = if (track.isMuted) AshGrey.copy(alpha = 0.4f) else SnowWhite.copy(alpha = 0.85f),
                start = Offset(x, centerY - h / 2f),
                end = Offset(x, centerY + h / 2f),
                strokeWidth = barWidth,
              )
            }
          }
        }

        Text(
          text = clip.label,
          style = MaterialTheme.typography.labelMedium.copy(
            color = if (track.type == TimelineTrackType.CAPTION) Onyx else SnowWhite,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
          ),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier
            .align(Alignment.TopStart)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        )

        if (clip.safeSpeed != 1f) {
          Text(
            text = "${clip.safeSpeed}×",
            style = TimecodeTextStyle.copy(fontSize = 8.sp, color = Tangerine),
            modifier = Modifier
              .align(Alignment.BottomEnd)
              .padding(horizontal = 5.dp, vertical = 2.dp)
              .clip(RoundedCornerShape(4.dp))
              .background(Graphite.copy(alpha = 0.8f))
              .padding(horizontal = 3.dp, vertical = 1.dp),
          )
        }
      }
    }
  }
}
