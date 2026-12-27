package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.AudioFile
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.editor.media.TimelineVideoPlayer
import com.example.editor.timeline.TimelineEditorState
import com.example.editor.timeline.TimelineTrackType
import com.example.editor.timeline.formatTimecodeMs
import com.example.studio.CaptionMode
import com.example.studio.EditorCategory
import com.example.studio.StudioCatalog
import com.example.studio.StudioUiState
import com.example.ui.components.EmberActionButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassFilterChip
import com.example.ui.components.StatusPill
import com.example.ui.theme.AshGrey
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmberRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.Graphite
import com.example.ui.theme.Onyx
import com.example.ui.theme.SnowWhite
import com.example.ui.theme.TimecodeTextStyle

@Composable
fun EditScreen(
  state: StudioUiState,
  timelineState: TimelineEditorState,
  pendingVideoImport: Boolean,
  onConsumePendingVideoImport: () -> Unit,
  onBack: () -> Unit,
  onExportNotice: () -> Unit,
  onTogglePlay: () -> Unit,
  onStopPlayback: () -> Unit,
  onUndo: () -> Unit,
  onRedo: () -> Unit,
  onImportMedia: (Uri, String, Boolean) -> Unit,
  onStepFrame: (Int) -> Unit,
  onSeek: (Long) -> Unit,
  onSelectTrack: (String) -> Unit,
  onSelectClip: (String?) -> Unit,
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
  onDeleteSelected: (Boolean) -> Unit,
  onTrimSelectedEdge: (Boolean, Long) -> Unit,
  onMoveClipToTime: (String, Long) -> Unit,
  onSetSelectedSpeed: (Float) -> Unit,
  onSelectCategory: (EditorCategory) -> Unit,
  onSelectTool: (String) -> Unit,
  onSelectCaptionMode: (CaptionMode) -> Unit,
  onSelectCaptionPreset: (String) -> Unit,
  onNotice: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val doc = timelineState.document
  val activeVideoClip = timelineState.activeVideoClip
  val activeVideoTrackMuted = activeVideoClip
    ?.let { doc.trackById(it.trackId)?.isMuted }
    ?: false

  val videoPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.PickVisualMedia(),
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      val name = resolveDisplayName(context, uri) ?: "Video Clip"
      onImportMedia(uri, name, false)
    }
  }

  val audioPicker = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument(),
  ) { uri ->
    if (uri != null) {
      runCatching {
        context.contentResolver.takePersistableUriPermission(
          uri,
          Intent.FLAG_GRANT_READ_URI_PERMISSION,
        )
      }
      val name = resolveDisplayName(context, uri) ?: "Audio Clip"
      onImportMedia(uri, name, true)
    }
  }

  LaunchedEffect(pendingVideoImport) {
    if (pendingVideoImport) {
      onConsumePendingVideoImport()
      videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
    }
  }

  // Stop playback automatically if playhead leaves active video clip
  LaunchedEffect(activeVideoClip?.id, state.isPreviewPlaying) {
    if (state.isPreviewPlaying && activeVideoClip?.mediaUri == null) {
      onStopPlayback()
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 600.dp)
        .windowInsetsPadding(WindowInsets.statusBars),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 126.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Top Editor Bar: Back, Project Name, Real Undo/Redo, Export
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          IconButton(
            onClick = {
              onStopPlayback()
              onBack()
            },
            modifier = Modifier.testTag("edit_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
              contentDescription = stringResource(R.string.cd_back),
              tint = SnowWhite,
            )
          }

          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = state.activeProjectTitle,
              style = MaterialTheme.typography.titleMedium,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
            Text(
              text = "${doc.fps} FPS · ${doc.clips.size} clips · Local Room",
              style = TimecodeTextStyle.copy(fontSize = 10.sp, color = AshGrey),
              maxLines = 1,
            )
          }

          IconButton(
            onClick = onUndo,
            enabled = timelineState.canUndo,
            modifier = Modifier.testTag("edit_undo_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Undo,
              contentDescription = stringResource(R.string.cd_undo),
              tint = if (timelineState.canUndo) SnowWhite else AshGrey.copy(alpha = 0.4f),
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            onClick = onRedo,
            enabled = timelineState.canRedo,
            modifier = Modifier.testTag("edit_redo_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Rounded.Redo,
              contentDescription = stringResource(R.string.cd_redo),
              tint = if (timelineState.canRedo) SnowWhite else AshGrey.copy(alpha = 0.4f),
              modifier = Modifier.size(20.dp),
            )
          }

          Box(
            modifier = Modifier
              .clip(CircleShape)
              .background(EmberRed)
              .clickable(onClick = onExportNotice)
              .padding(horizontal = 14.dp, vertical = 9.dp)
              .testTag("edit_export_button"),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
              Icon(
                imageVector = Icons.Rounded.Upload,
                contentDescription = stringResource(R.string.cd_export),
                tint = SnowWhite,
                modifier = Modifier.size(15.dp),
              )
              Text(
                text = "Export",
                style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
              )
            }
          }
        }
      }

      // Main Preview Canvas (Real Media3 ExoPlayer when clip exists; clean import canvas when empty)
      item {
        GlassCard(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f),
          shape = RoundedCornerShape(24.dp),
          borderColor = GlassBorderBright,
        ) {
          if (activeVideoClip?.mediaUri != null) {
            TimelineVideoPlayer(
              activeClip = activeVideoClip,
              playheadMs = timelineState.playheadMs,
              isPlaying = state.isPreviewPlaying,
              isTrackMuted = activeVideoTrackMuted || activeVideoClip.isMuted,
              onPositionTick = onSeek,
              onPlaybackEnded = onStopPlayback,
              modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            )
          } else {
            Column(
              modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF0E0E11))
                .padding(20.dp),
              verticalArrangement = Arrangement.Center,
              horizontalAlignment = Alignment.CenterHorizontally,
            ) {
              if (timelineState.isAnalyzingMedia) {
                CircularProgressIndicator(
                  color = EmberRed,
                  strokeWidth = 2.5.dp,
                  modifier = Modifier.size(30.dp),
                )
                Text(
                  text = "Analyzing media metadata & waveform…",
                  style = MaterialTheme.typography.bodySmall.copy(color = AshGrey),
                  modifier = Modifier.padding(top = 12.dp),
                )
              } else {
                Text(
                  text = if (doc.clips.isEmpty()) "No media on timeline" else "No video clip at playhead",
                  style = MaterialTheme.typography.titleMedium,
                )
                Text(
                  text = "Import via zero-permission Photo Picker or SAF.",
                  style = MaterialTheme.typography.bodySmall.copy(color = AshGrey),
                  modifier = Modifier.padding(top = 4.dp, bottom = 14.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  EmberActionButton(
                    label = "Import Video",
                    icon = Icons.Rounded.VideoLibrary,
                    onClick = {
                      videoPicker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                      )
                    },
                    modifier = Modifier.testTag("edit_import_video_button"),
                  )
                  GlassFilterChip(
                    label = "Audio",
                    selected = false,
                    accentColor = CobaltBlue,
                    leadingIcon = Icons.Rounded.AudioFile,
                    onClick = { audioPicker.launch(arrayOf("audio/*")) },
                    modifier = Modifier.testTag("edit_import_audio_button"),
                  )
                }
              }
            }
          }

          // Top status pill over preview
          if (activeVideoClip?.mediaUri != null) {
            Row(
              modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              StatusPill(
                label = if (state.isPreviewPlaying) "Media3 Playing" else "Media3 Ready",
                accentColor = if (state.isPreviewPlaying) EmberRed else CobaltBlue,
              )
              Box(
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Color.Black.copy(alpha = 0.6f))
                  .border(0.75.dp, GlassBorder, CircleShape)
                  .padding(horizontal = 10.dp, vertical = 4.dp),
              ) {
                Text(
                  text = "${activeVideoClip.safeSpeed}×",
                  style = TimecodeTextStyle.copy(fontSize = 10.sp),
                )
              }
            }

            // Caption Mode Preview Overlay
            Box(
              modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 14.dp, start = 20.dp, end = 20.dp),
            ) {
              AnimatedContent(
                targetState = state.captionMode,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                label = "caption_preview_mode",
              ) { mode ->
                if (mode == CaptionMode.ANIMATED) {
                  Row(
                    modifier = Modifier
                      .clip(RoundedCornerShape(12.dp))
                      .background(Color.Black.copy(alpha = 0.62f))
                      .border(0.75.dp, EmberRed.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                      .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                  ) {
                    Text(
                      text = activeVideoClip.label.uppercase(),
                      style = MaterialTheme.typography.titleSmall.copy(color = SnowWhite, fontSize = 11.sp),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                      text = "LIVE",
                      style = MaterialTheme.typography.titleSmall.copy(
                        color = EmberRed,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                      ),
                    )
                  }
                } else {
                  Box(
                    modifier = Modifier
                      .clip(RoundedCornerShape(8.dp))
                      .background(Color.Black.copy(alpha = 0.72f))
                      .padding(horizontal = 12.dp, vertical = 4.dp),
                  ) {
                    Text(
                      text = activeVideoClip.label,
                      style = MaterialTheme.typography.bodyMedium.copy(color = SnowWhite, fontSize = 11.sp),
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Real Transport Deck + Quick Media Import Chips
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Text(
              text = formatTimecodeMs(timelineState.playheadMs, doc.fps),
              style = TimecodeTextStyle,
            )
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              IconButton(
                onClick = { onStepFrame(-1) },
                modifier = Modifier.testTag("edit_prev_frame_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SkipPrevious,
                  contentDescription = stringResource(R.string.cd_prev_frame),
                  tint = SnowWhite,
                  modifier = Modifier.size(22.dp),
                )
              }
              Box(
                modifier = Modifier
                  .size(48.dp)
                  .clip(CircleShape)
                  .background(SnowWhite)
                  .clickable {
                    if (activeVideoClip?.mediaUri != null) {
                      onTogglePlay()
                    } else {
                      onNotice("Import a video clip to play preview.")
                    }
                  }
                  .testTag("edit_play_pause_button"),
                contentAlignment = Alignment.Center,
              ) {
                Icon(
                  imageVector = if (state.isPreviewPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                  contentDescription = stringResource(R.string.cd_play_pause),
                  tint = Onyx,
                  modifier = Modifier.size(24.dp),
                )
              }
              IconButton(
                onClick = { onStepFrame(1) },
                modifier = Modifier.testTag("edit_next_frame_button"),
              ) {
                Icon(
                  imageVector = Icons.Rounded.SkipNext,
                  contentDescription = stringResource(R.string.cd_next_frame),
                  tint = SnowWhite,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
            Text(
              text = formatTimecodeMs(doc.totalDurationMs, doc.fps),
              style = TimecodeTextStyle.copy(color = AshGrey),
            )
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            GlassFilterChip(
              label = "Add Video",
              selected = false,
              accentColor = EmberRed,
              leadingIcon = Icons.Rounded.VideoLibrary,
              onClick = {
                videoPicker.launch(
                  PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly),
                )
              },
              modifier = Modifier.testTag("edit_quick_add_video"),
            )
            GlassFilterChip(
              label = "Add Audio",
              selected = false,
              accentColor = CobaltBlue,
              leadingIcon = Icons.Rounded.AudioFile,
              onClick = { audioPicker.launch(arrayOf("audio/*")) },
              modifier = Modifier.testTag("edit_quick_add_audio"),
            )
          }
        }
      }

      // Real Multitrack Timeline Engine UI
      item {
        MultitrackTimelinePanel(
          timelineState = timelineState,
          onSelectTrack = onSelectTrack,
          onSelectClip = onSelectClip,
          onSeek = onSeek,
          onSetZoom = onSetZoom,
          onToggleSnap = onToggleSnap,
          onToggleOverwrite = onToggleOverwrite,
          onAddMarker = onAddMarker,
          onRemoveMarker = onRemoveMarker,
          onAddTrack = onAddTrack,
          onToggleTrackLock = onToggleTrackLock,
          onToggleTrackVisibility = onToggleTrackVisibility,
          onToggleTrackMute = onToggleTrackMute,
          onSplitAtPlayhead = onSplitAtPlayhead,
          onDuplicateSelected = onDuplicateSelected,
          onDeleteSelected = onDeleteSelected,
          onTrimSelectedEdge = onTrimSelectedEdge,
          onMoveClipToTime = onMoveClipToTime,
          onSetSelectedSpeed = onSetSelectedSpeed,
        )
      }

      // Caption Mode Preferences (engine & SRT/VTT editor ship in Priority 2)
      item {
        GlassCard(
          modifier = Modifier.fillMaxWidth(),
          shape = RoundedCornerShape(22.dp),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = Icons.Rounded.Subtitles,
                  contentDescription = null,
                  tint = CobaltBlue,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Caption Engine Modes",
                  style = MaterialTheme.typography.titleSmall,
                )
              }
              StatusPill(label = "Priority 2", accentColor = AshGrey, showDot = false)
            }
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              CaptionMode.entries.forEach { mode ->
                val selected = mode == state.captionMode
                Column(
                  modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                      if (selected) CobaltBlue.copy(alpha = 0.2f) else Graphite.copy(alpha = 0.72f),
                    )
                    .border(
                      1.dp,
                      if (selected) CobaltBlue.copy(alpha = 0.7f) else GlassBorder,
                      RoundedCornerShape(16.dp),
                    )
                    .clickable { onSelectCaptionMode(mode) }
                    .padding(12.dp)
                    .testTag("caption_mode_${mode.name.lowercase()}"),
                  verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                  Text(
                    text = mode.label,
                    style = MaterialTheme.typography.titleSmall.copy(
                      color = if (selected) SnowWhite else AshGrey,
                    ),
                  )
                  Text(
                    text = mode.description,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                  )
                }
              }
            }

            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              StudioCatalog.captionPresets.forEach { preset ->
                GlassFilterChip(
                  label = preset,
                  selected = preset == state.selectedCaptionPreset,
                  accentColor = CobaltBlue,
                  onClick = { onSelectCaptionPreset(preset) },
                )
              }
            }
          }
        }
      }

      // 7-Category Studio Toolkit (upcoming engines clearly scoped)
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Editing Toolkit",
            style = MaterialTheme.typography.titleLarge,
          )
          Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            EditorCategory.entries.forEach { category ->
              GlassFilterChip(
                label = category.shortLabel,
                selected = category == state.selectedEditorCategory,
                accentColor = category.accentColor,
                onClick = { onSelectCategory(category) },
                modifier = Modifier.testTag("editor_cat_${category.name.lowercase()}"),
              )
            }
          }

          GlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = state.selectedEditorCategory.title,
                  style = MaterialTheme.typography.titleSmall,
                )
                Text(
                  text = "${state.selectedEditorCategory.tools.size} tools",
                  style = MaterialTheme.typography.labelMedium,
                )
              }
              Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                state.selectedEditorCategory.tools.forEach { tool ->
                  GlassFilterChip(
                    label = tool,
                    selected = tool == state.selectedEditorTool,
                    accentColor = state.selectedEditorCategory.accentColor,
                    onClick = { onSelectTool(tool) },
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

private fun resolveDisplayName(context: android.content.Context, uri: Uri): String? {
  return runCatching {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
      if (cursor.moveToFirst()) {
        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
        if (idx >= 0) cursor.getString(idx) else null
      } else {
        null
      }
    }
  }.getOrNull()
}
