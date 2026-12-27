package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.studio.SecondaryOverlay
import com.example.studio.StudioTab
import com.example.studio.StudioViewModel
import com.example.ui.components.LiquidGlassDockSystem
import com.example.ui.components.StudioAmbientBackground
import com.example.ui.screens.AiToolsScreen
import com.example.ui.screens.AssetsDownloadsScreen
import com.example.ui.screens.EditScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StorageManagementScreen
import com.example.ui.theme.EmberRed
import com.example.ui.theme.GlassBorderBright
import com.example.ui.theme.ScrimBackdrop
import com.example.ui.theme.SnowWhite
import kotlinx.coroutines.delay

@Composable
fun StudioShell(
  viewModel: StudioViewModel,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val timelineState by viewModel.timelineState.collectAsStateWithLifecycle()
  val pendingVideoImport by viewModel.pendingVideoImport.collectAsStateWithLifecycle()

  // Handle system back cleanly: menu -> overlay -> secondary tab -> Home
  BackHandler(
    enabled = state.isMenuExpanded ||
      state.secondaryOverlay != SecondaryOverlay.NONE ||
      state.activeTab != StudioTab.HOME,
  ) {
    when {
      state.isMenuExpanded -> viewModel.dismissMenu()
      state.secondaryOverlay != SecondaryOverlay.NONE -> viewModel.closeSecondaryOverlay()
      state.activeTab != StudioTab.HOME -> viewModel.navigateBackFromEdit()
    }
  }

  LaunchedEffect(state.statusMessage) {
    if (state.statusMessage != null) {
      delay(2600L)
      viewModel.clearStatusMessage()
    }
  }

  val backdropBlur by animateDpAsState(
    targetValue = if (state.isMenuExpanded) 10.dp else 0.dp,
    animationSpec = spring(dampingRatio = 0.88f, stiffness = 360f),
    label = "backdrop_blur",
  )
  val scrimAlpha by animateFloatAsState(
    targetValue = if (state.isMenuExpanded) 1f else 0f,
    animationSpec = tween(durationMillis = 200),
    label = "scrim_alpha",
  )

  StudioAmbientBackground(modifier = modifier.fillMaxSize()) {
    val viewportModifier = if (backdropBlur > 0.2.dp) {
      Modifier
        .fillMaxSize()
        .blur(backdropBlur)
    } else {
      Modifier.fillMaxSize()
    }

    Box(modifier = viewportModifier) {
      AnimatedContent(
        targetState = state.secondaryOverlay to state.activeTab,
        transitionSpec = {
          fadeIn(tween(210)) togetherWith fadeOut(tween(150))
        },
        label = "studio_tab_viewport",
      ) { (overlay, tab) ->
        when (overlay) {
          SecondaryOverlay.ASSETS_DOWNLOADS -> AssetsDownloadsScreen(
            assets = state.assets,
            networkState = state.networkState,
            pendingDeleteWarning = state.pendingDeleteWarning,
            onBack = viewModel::closeSecondaryOverlay,
            onDownloadOrResume = viewModel::downloadOrResumeAsset,
            onPauseDownload = viewModel::pauseAssetDownload,
            onCancelDownload = viewModel::cancelAssetDownload,
            onRequestDelete = viewModel::requestDeleteAsset,
            onConfirmDelete = viewModel::confirmDeleteAsset,
            onDismissDeleteWarning = viewModel::dismissDeleteWarning,
            onVerifyAsset = viewModel::verifyAsset,
            onOpenStorage = viewModel::openStorageManagement,
          )

          SecondaryOverlay.STORAGE_MANAGEMENT -> StorageManagementScreen(
            snapshot = state.storageSnapshot,
            onBack = viewModel::closeSecondaryOverlay,
            onRefresh = viewModel::refreshStorage,
            onClearTempCache = viewModel::clearTempRenderCache,
            onOpenAssets = viewModel::openAssetsDownloads,
          )

          SecondaryOverlay.NONE -> when (tab) {
            StudioTab.HOME -> HomeScreen(
              state = state,
              onOpenDraft = viewModel::openDraftInEdit,
              onOpenCreateMenu = viewModel::toggleCreateMenu,
              onOpenAutoClip = { viewModel.handleDockMenuAction("create_autoclip") },
              onOpenAssets = viewModel::openAssetsDownloads,
              onToggleDockMode = viewModel::toggleDockDisplayMode,
              onToggleEmptyView = viewModel::toggleEmptyProjectsPreview,
              onQuickAction = viewModel::triggerShellNotice,
            )

            StudioTab.EDIT -> EditScreen(
              state = state,
              timelineState = timelineState,
              pendingVideoImport = pendingVideoImport,
              onConsumePendingVideoImport = viewModel::consumePendingVideoImport,
              onBack = viewModel::navigateBackFromEdit,
              onExportNotice = {
                viewModel.triggerShellNotice(
                  "Media3 Transformer MP4 export (${state.preferences.preferredResolution} · ${state.preferences.preferredCodec}) ships in Priority 7",
                )
              },
              onTogglePlay = viewModel::togglePreviewPlayback,
              onStopPlayback = {
                if (state.isPreviewPlaying) viewModel.togglePreviewPlayback()
              },
              onUndo = viewModel.timelineController::undo,
              onRedo = viewModel.timelineController::redo,
              onImportMedia = viewModel.timelineController::importMedia,
              onStepFrame = viewModel.timelineController::stepFrame,
              onSeek = viewModel.timelineController::seekTo,
              onSelectTrack = viewModel.timelineController::selectTrack,
              onSelectClip = viewModel.timelineController::selectClip,
              onSetZoom = viewModel.timelineController::setZoom,
              onToggleSnap = viewModel.timelineController::toggleSnap,
              onToggleOverwrite = viewModel.timelineController::toggleOverwriteMode,
              onAddMarker = viewModel.timelineController::addMarkerAtPlayhead,
              onRemoveMarker = viewModel.timelineController::removeMarker,
              onAddTrack = viewModel.timelineController::addTrack,
              onToggleTrackLock = viewModel.timelineController::toggleTrackLock,
              onToggleTrackVisibility = viewModel.timelineController::toggleTrackVisibility,
              onToggleTrackMute = viewModel.timelineController::toggleTrackMute,
              onSplitAtPlayhead = viewModel.timelineController::splitSelectedAtPlayhead,
              onDuplicateSelected = viewModel.timelineController::duplicateSelected,
              onDeleteSelected = viewModel.timelineController::deleteSelected,
              onTrimSelectedEdge = viewModel.timelineController::trimSelectedEdge,
              onMoveClipToTime = viewModel.timelineController::moveClipToTime,
              onSetSelectedSpeed = viewModel.timelineController::setSelectedClipSpeed,
              onSelectCategory = viewModel::selectEditorCategory,
              onSelectTool = viewModel::selectEditorTool,
              onSelectCaptionMode = viewModel::selectCaptionMode,
              onSelectCaptionPreset = viewModel::selectCaptionPreset,
              onNotice = viewModel::triggerShellNotice,
            )

            StudioTab.AI_TOOLS -> AiToolsScreen(
              state = state,
              onSearchChange = viewModel::updateAiSearchQuery,
              onSelectCategory = viewModel::selectAiCategory,
              onUpdateRoutingMode = viewModel::updateAiRoutingMode,
              onQueueToolJob = viewModel::queueAiToolJob,
              onInspectTool = viewModel::inspectAiTool,
            )

            StudioTab.PROFILE -> ProfileScreen(
              state = state,
              onToggleHaptics = viewModel::toggleHaptics,
              onToggleAutoSave = viewModel::toggleAutoSave,
              onUpdateResolution = viewModel::updateResolution,
              onUpdateFps = viewModel::updateFps,
              onUpdateCodec = viewModel::updateCodec,
              onUpdateCaptionMode = viewModel::selectCaptionMode,
              onUpdateSwipeSensitivity = viewModel::updateSwipeSensitivity,
              onToggleDockMode = viewModel::toggleDockDisplayMode,
              onOpenAssets = viewModel::openAssetsDownloads,
              onOpenStorage = viewModel::openStorageManagement,
              onShowAbout = viewModel::setShowAboutDialog,
            )
          }
        }
      }
    }

    if (scrimAlpha > 0.01f) {
      val scrimInteraction = remember { MutableInteractionSource() }
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(ScrimBackdrop.copy(alpha = 0.56f * scrimAlpha))
          .clickable(
            interactionSource = scrimInteraction,
            indication = null,
            onClick = viewModel::dismissMenu,
          ),
      )
    }

    AnimatedVisibility(
      visible = state.statusMessage != null,
      enter = fadeIn(tween(180)) + slideInVertically { -it / 2 },
      exit = fadeOut(tween(160)) + slideOutVertically { -it / 2 },
      modifier = Modifier
        .align(Alignment.TopCenter)
        .windowInsetsPadding(WindowInsets.statusBars)
        .padding(top = 12.dp, start = 20.dp, end = 20.dp),
    ) {
      Row(
        modifier = Modifier
          .clip(CircleShape)
          .background(Color(0xF01C1C22))
          .border(1.dp, GlassBorderBright, CircleShape)
          .clickable(onClick = viewModel::clearStatusMessage)
          .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Outlined.AutoAwesome,
          contentDescription = null,
          tint = EmberRed,
          modifier = Modifier.size(16.dp),
        )
        Text(
          text = state.statusMessage.orEmpty(),
          style = MaterialTheme.typography.labelLarge.copy(color = SnowWhite),
          maxLines = 2,
        )
      }
    }

    LiquidGlassDockSystem(
      state = state,
      onSelectTab = viewModel::selectTab,
      onToggleCreateMenu = viewModel::toggleCreateMenu,
      onToggleStudioModeMenu = viewModel::toggleStudioModeMenu,
      onOpenCurrentMenu = viewModel::openMenuForCurrentTab,
      onDismissMenu = viewModel::dismissMenu,
      onExpandPrimaryNav = viewModel::expandPrimaryNavDock,
      onMenuActionClick = viewModel::handleDockMenuAction,
      modifier = Modifier.align(Alignment.BottomCenter),
    )
  }
}
