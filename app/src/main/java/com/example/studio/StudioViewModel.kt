package com.example.studio

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.core.MovmentraContainer
import com.example.data.download.DownloadOutcome
import com.example.data.local.AssetRecordEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.StudioSettingsEntity
import com.example.data.local.TimelineTrackEntity
import com.example.editor.timeline.TimelineEditorState
import com.example.editor.timeline.TimelineSessionController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi

@OptIn(ExperimentalCoroutinesApi::class)
class StudioViewModel(
  private val container: MovmentraContainer? = null,
) : ViewModel() {
  private val repository = container?.repository
  private val storageAnalyzer = container?.storageAnalyzer
  private val networkMonitor = container?.networkMonitor

  private val _uiState = MutableStateFlow(StudioUiState())
  val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

  val timelineController = TimelineSessionController(container, viewModelScope)
  val timelineState: StateFlow<TimelineEditorState> = timelineController.state

  private val _pendingVideoImport = MutableStateFlow(false)
  val pendingVideoImport: StateFlow<Boolean> = _pendingVideoImport.asStateFlow()

  private var lastReconnectedId = 0L

  init {
    if (repository != null && networkMonitor != null && storageAnalyzer != null) {
      viewModelScope.launch {
        repository.seedIfNeeded()
        timelineController.loadProject(
          projectId = _uiState.value.activeProjectId,
          fps = parseFps(_uiState.value.preferences.preferredFps),
        )
        refreshStorage()
      }

      viewModelScope.launch {
        timelineController.state
          .map { it.lastActionMessage }
          .distinctUntilChanged()
          .collect { msg ->
            if (!msg.isNullOrBlank()) {
              _uiState.update { it.copy(statusMessage = msg) }
            }
          }
      }

      viewModelScope.launch {
        networkMonitor.state.collect { net ->
          val reconnected = net.reconnectedEventId > lastReconnectedId
          lastReconnectedId = net.reconnectedEventId
          _uiState.update { state ->
            val msg = if (reconnected && state.hasQueuedOfflineJobs) {
              "Back online — pending AI tasks are ready to retry."
            } else {
              state.statusMessage
            }
            state.copy(networkState = net, statusMessage = msg)
          }
        }
      }

      viewModelScope.launch {
        repository.projects.collect { entities ->
          if (entities.isNotEmpty()) {
            val mapped = entities.map { it.toDraftUi() }
            _uiState.update { state -> state.copy(drafts = mapped) }
          }
        }
      }

      viewModelScope.launch {
        _uiState
          .map { it.activeProjectId }
          .distinctUntilChanged()
          .flatMapLatest { projectId -> repository.observeTracks(projectId) }
          .collect { entities ->
            if (entities.isNotEmpty()) {
              _uiState.update { state ->
                state.copy(timelineLanes = entities.map { it.toLaneUi() })
              }
            }
          }
      }

      viewModelScope.launch {
        repository.assets.collect { list ->
          _uiState.update { it.copy(assets = list) }
        }
      }

      viewModelScope.launch {
        repository.aiJobs.collect { jobs ->
          _uiState.update { it.copy(aiJobs = jobs) }
        }
      }

      viewModelScope.launch {
        repository.exportHistory.collect { history ->
          _uiState.update { it.copy(exportHistory = history) }
        }
      }

      viewModelScope.launch {
        repository.settings.collect { saved ->
          if (saved != null) {
            val capMode = CaptionMode.entries.firstOrNull { it.name == saved.defaultCaptionMode }
              ?: CaptionMode.ANIMATED
            val routing = AiRoutingMode.entries.firstOrNull { it.name == saved.aiRoutingMode }
              ?: AiRoutingMode.AUTO
            _uiState.update { state ->
              state.copy(
                captionMode = capMode,
                preferences = StudioPreferences(
                  hapticsEnabled = saved.hapticsEnabled,
                  autoSaveEnabled = saved.autoSaveEnabled,
                  preferredResolution = saved.preferredResolution,
                  preferredFps = saved.preferredFps,
                  preferredCodec = saved.preferredCodec,
                  defaultCaptionMode = capMode,
                  dockSwipeSensitivity = saved.dockSwipeSensitivity,
                  aiRoutingMode = routing,
                ),
              )
            }
          }
        }
      }
    }
  }

  private fun persistPrefs(prefs: StudioPreferences) {
    val repo = repository ?: return
    viewModelScope.launch {
      repo.saveSettings(
        StudioSettingsEntity(
          hapticsEnabled = prefs.hapticsEnabled,
          autoSaveEnabled = prefs.autoSaveEnabled,
          preferredResolution = prefs.preferredResolution,
          preferredFps = prefs.preferredFps,
          preferredCodec = prefs.preferredCodec,
          defaultCaptionMode = prefs.defaultCaptionMode.name,
          dockSwipeSensitivity = prefs.dockSwipeSensitivity,
          aiRoutingMode = prefs.aiRoutingMode.name,
        ),
      )
    }
  }

  fun selectTab(tab: StudioTab) {
    _uiState.update { state ->
      if (state.secondaryOverlay != SecondaryOverlay.NONE) {
        return@update state.copy(
          activeTab = tab,
          secondaryOverlay = SecondaryOverlay.NONE,
          dockDisplayMode = if (tab == StudioTab.EDIT) DockDisplayMode.COMPACT_CONTEXT else state.dockDisplayMode,
          menuContext = DockMenuContext.NONE,
          statusMessage = null,
        )
      }
      if (state.activeTab == tab && state.dockDisplayMode == DockDisplayMode.PRIMARY_NAV) {
        val nextContext = when (tab) {
          StudioTab.HOME -> DockMenuContext.HOME
          StudioTab.EDIT -> DockMenuContext.EDIT
          StudioTab.AI_TOOLS -> DockMenuContext.AI_TOOLS
          StudioTab.PROFILE -> DockMenuContext.PROFILE
        }
        val toggled = if (state.menuContext == nextContext) DockMenuContext.NONE else nextContext
        state.copy(menuContext = toggled, statusMessage = null)
      } else {
        val nextDockMode = if (tab == StudioTab.EDIT) {
          DockDisplayMode.COMPACT_CONTEXT
        } else {
          state.dockDisplayMode
        }
        state.copy(
          activeTab = tab,
          dockDisplayMode = nextDockMode,
          menuContext = DockMenuContext.NONE,
          statusMessage = null,
        )
      }
    }
  }

  fun openAssetsDownloads() {
    _uiState.update {
      it.copy(
        secondaryOverlay = SecondaryOverlay.ASSETS_DOWNLOADS,
        menuContext = DockMenuContext.NONE,
      )
    }
  }

  fun openStorageManagement() {
    refreshStorage()
    _uiState.update {
      it.copy(
        secondaryOverlay = SecondaryOverlay.STORAGE_MANAGEMENT,
        menuContext = DockMenuContext.NONE,
      )
    }
  }

  fun closeSecondaryOverlay() {
    _uiState.update {
      it.copy(
        secondaryOverlay = SecondaryOverlay.NONE,
        pendingDeleteWarning = null,
      )
    }
  }

  fun refreshStorage() {
    val analyzer = storageAnalyzer ?: return
    viewModelScope.launch {
      val snapshot = analyzer.measure()
      _uiState.update { it.copy(storageSnapshot = snapshot) }
    }
  }

  fun clearTempRenderCache() {
    val analyzer = storageAnalyzer ?: return
    viewModelScope.launch {
      val freed = analyzer.clearTempRenderCache()
      refreshStorage()
      triggerShellNotice("Cleared ${com.example.data.storage.formatBytes(freed)} temp cache")
    }
  }

  fun downloadOrResumeAsset(assetId: String) {
    val repo = repository ?: return
    viewModelScope.launch {
      val result = repo.downloadOrResumeAsset(assetId)
      val msg = when (result) {
        is DownloadOutcome.Installed -> "Asset verified & installed offline"
        is DownloadOutcome.Paused -> "Download paused safely"
        DownloadOutcome.Cancelled -> "Download cancelled"
        is DownloadOutcome.Failed -> result.reason
      }
      refreshStorage()
      triggerShellNotice(msg)
    }
  }

  fun pauseAssetDownload(assetId: String) {
    repository?.pauseDownload(assetId)
  }

  fun cancelAssetDownload(assetId: String) {
    repository?.cancelDownload(assetId)
  }

  fun requestDeleteAsset(asset: AssetRecordEntity) {
    val repo = repository ?: return
    viewModelScope.launch {
      val usedBy = repo.getProjectTitlesUsingAsset(asset.assetId)
      _uiState.update { it.copy(pendingDeleteWarning = asset to usedBy) }
    }
  }

  fun confirmDeleteAsset(assetId: String) {
    val repo = repository ?: return
    viewModelScope.launch {
      repo.deleteDownloadedAsset(assetId)
      _uiState.update { it.copy(pendingDeleteWarning = null) }
      refreshStorage()
      triggerShellNotice("Asset removed from local storage")
    }
  }

  fun dismissDeleteWarning() {
    _uiState.update { it.copy(pendingDeleteWarning = null) }
  }

  fun verifyAsset(assetId: String) {
    val repo = repository ?: return
    viewModelScope.launch {
      val ok = repo.verifyAssetInstallation(assetId)
      triggerShellNotice(
        if (ok) "Asset verified for offline use" else "Verification failed — file missing or corrupted",
      )
    }
  }

  fun toggleCreateMenu() {
    _uiState.update { state ->
      val next = if (state.menuContext == DockMenuContext.CREATE) {
        DockMenuContext.NONE
      } else {
        DockMenuContext.CREATE
      }
      state.copy(menuContext = next, statusMessage = null)
    }
  }

  fun toggleStudioModeMenu() {
    _uiState.update { state ->
      val next = if (state.menuContext == DockMenuContext.STUDIO_MODE) {
        DockMenuContext.NONE
      } else {
        DockMenuContext.STUDIO_MODE
      }
      state.copy(menuContext = next, statusMessage = null)
    }
  }

  fun openMenuForCurrentTab() {
    _uiState.update { state ->
      val context = if (state.dockDisplayMode == DockDisplayMode.COMPACT_CONTEXT) {
        DockMenuContext.STUDIO_MODE
      } else {
        when (state.activeTab) {
          StudioTab.HOME -> DockMenuContext.HOME
          StudioTab.EDIT -> DockMenuContext.EDIT
          StudioTab.AI_TOOLS -> DockMenuContext.AI_TOOLS
          StudioTab.PROFILE -> DockMenuContext.PROFILE
        }
      }
      state.copy(menuContext = context, statusMessage = null)
    }
  }

  fun dismissMenu() {
    _uiState.update { state -> state.copy(menuContext = DockMenuContext.NONE) }
  }

  fun expandPrimaryNavDock() {
    _uiState.update { state ->
      state.copy(
        dockDisplayMode = DockDisplayMode.PRIMARY_NAV,
        menuContext = DockMenuContext.NONE,
      )
    }
  }

  fun toggleDockDisplayMode() {
    _uiState.update { state ->
      val nextMode = if (state.dockDisplayMode == DockDisplayMode.PRIMARY_NAV) {
        DockDisplayMode.COMPACT_CONTEXT
      } else {
        DockDisplayMode.PRIMARY_NAV
      }
      state.copy(
        dockDisplayMode = nextMode,
        menuContext = DockMenuContext.NONE,
      )
    }
  }

  fun handleDockMenuAction(actionId: String) {
    if (actionId == "create_new" && repository != null) {
      viewModelScope.launch {
        val s = _uiState.value.preferences
        val created = repository.createBlankProject(
          title = "Untitled Cut",
          resolution = s.preferredResolution,
          fps = s.preferredFps,
          codec = s.preferredCodec,
        )
        timelineController.loadProject(created.id, parseFps(s.preferredFps))
        _uiState.update { state ->
          state.copy(
            activeTab = StudioTab.EDIT,
            secondaryOverlay = SecondaryOverlay.NONE,
            dockDisplayMode = DockDisplayMode.COMPACT_CONTEXT,
            activeProjectId = created.id,
            activeProjectTitle = created.title,
            menuContext = DockMenuContext.NONE,
            statusMessage = "Created & autosaved offline in Room",
          )
        }
        refreshStorage()
      }
      return
    }

    _uiState.update { state ->
      when {
        actionId.startsWith("mode_") -> {
          val mode = StudioWorkMode.entries.firstOrNull { "mode_${it.name}" == actionId }
          state.copy(
            activeWorkMode = mode ?: state.activeWorkMode,
            menuContext = DockMenuContext.NONE,
            statusMessage = mode?.let { "Studio mode switched to ${it.label}" },
          )
        }
        actionId == "create_new" -> state.copy(
          activeTab = StudioTab.EDIT,
          secondaryOverlay = SecondaryOverlay.NONE,
          dockDisplayMode = DockDisplayMode.COMPACT_CONTEXT,
          activeProjectTitle = "Untitled Cut",
          menuContext = DockMenuContext.NONE,
          statusMessage = "Opened blank workspace shell",
        )
        actionId == "create_autoclip" -> state.copy(
          activeTab = StudioTab.AI_TOOLS,
          secondaryOverlay = SecondaryOverlay.NONE,
          selectedAiCategory = AiToolCategory.CLIPPING,
          inspectedAiTool = StudioCatalog.aiTools.first(),
          menuContext = DockMenuContext.NONE,
        )
        actionId == "create_import" -> {
          _pendingVideoImport.value = true
          state.copy(
            activeTab = StudioTab.EDIT,
            secondaryOverlay = SecondaryOverlay.NONE,
            dockDisplayMode = DockDisplayMode.COMPACT_CONTEXT,
            menuContext = DockMenuContext.NONE,
          )
        }
        actionId == "create_voiceover" -> state.copy(
          activeTab = StudioTab.EDIT,
          secondaryOverlay = SecondaryOverlay.NONE,
          dockDisplayMode = DockDisplayMode.COMPACT_CONTEXT,
          activeWorkMode = StudioWorkMode.NARRATION,
          selectedEditorCategory = EditorCategory.AUDIO,
          selectedTrackId = "lane_nar1",
          menuContext = DockMenuContext.NONE,
          statusMessage = "Narration lane highlighted",
        )
        actionId == "home_open_latest" -> state.copy(
          activeTab = StudioTab.EDIT,
          secondaryOverlay = SecondaryOverlay.NONE,
          dockDisplayMode = DockDisplayMode.COMPACT_CONTEXT,
          activeProjectTitle = state.drafts.firstOrNull()?.title ?: "Night Avenue Cut",
          menuContext = DockMenuContext.NONE,
        )
        actionId == "home_switch_compact" -> state.copy(
          dockDisplayMode = DockDisplayMode.COMPACT_CONTEXT,
          menuContext = DockMenuContext.NONE,
        )
        actionId == "home_toggle_empty" -> state.copy(
          showEmptyProjectsView = !state.showEmptyProjectsView,
          menuContext = DockMenuContext.NONE,
        )
        actionId == "edit_cat_basic" -> state.copy(
          selectedEditorCategory = EditorCategory.BASIC,
          selectedEditorTool = EditorCategory.BASIC.tools.first(),
          menuContext = DockMenuContext.NONE,
        )
        actionId == "edit_cat_color" -> state.copy(
          selectedEditorCategory = EditorCategory.COLOR,
          selectedEditorTool = EditorCategory.COLOR.tools.first(),
          menuContext = DockMenuContext.NONE,
        )
        actionId == "edit_cat_captions" -> state.copy(
          selectedEditorCategory = EditorCategory.TEXT,
          selectedEditorTool = "Animations",
          captionMode = if (state.captionMode == CaptionMode.NORMAL) CaptionMode.ANIMATED else CaptionMode.NORMAL,
          menuContext = DockMenuContext.NONE,
        )
        actionId == "edit_cat_audio" -> state.copy(
          selectedEditorCategory = EditorCategory.AUDIO,
          selectedEditorTool = "Beat Detect",
          selectedTrackId = "lane_mus",
          menuContext = DockMenuContext.NONE,
        )
        actionId == "ai_filter_all" -> state.copy(
          selectedAiCategory = AiToolCategory.ALL,
          menuContext = DockMenuContext.NONE,
        )
        actionId == "ai_filter_clipping" -> state.copy(
          selectedAiCategory = AiToolCategory.CLIPPING,
          menuContext = DockMenuContext.NONE,
        )
        actionId == "ai_filter_audio" -> state.copy(
          selectedAiCategory = AiToolCategory.AUDIO,
          menuContext = DockMenuContext.NONE,
        )
        actionId == "ai_filter_copy" -> state.copy(
          selectedAiCategory = AiToolCategory.COPY,
          menuContext = DockMenuContext.NONE,
        )
        actionId == "profile_haptics" -> {
          val updated = state.preferences.copy(hapticsEnabled = !state.preferences.hapticsEnabled)
          persistPrefs(updated)
          state.copy(preferences = updated, menuContext = DockMenuContext.NONE)
        }
        actionId == "profile_dock_preview" -> state.copy(
          dockDisplayMode = if (state.dockDisplayMode == DockDisplayMode.PRIMARY_NAV) {
            DockDisplayMode.COMPACT_CONTEXT
          } else {
            DockDisplayMode.PRIMARY_NAV
          },
          menuContext = DockMenuContext.NONE,
        )
        actionId == "profile_about" -> state.copy(
          showAboutDialog = true,
          menuContext = DockMenuContext.NONE,
        )
        else -> state.copy(menuContext = DockMenuContext.NONE)
      }
    }
  }

  fun openDraftInEdit(draft: StudioProjectDraft) {
    repository?.let { repo ->
      viewModelScope.launch { repo.markRecoveryPending(draft.id, true) }
    }
    timelineController.loadProject(
      projectId = draft.id,
      fps = parseFps(_uiState.value.preferences.preferredFps),
    )
    _uiState.update { state ->
      state.copy(
        activeTab = StudioTab.EDIT,
        secondaryOverlay = SecondaryOverlay.NONE,
        dockDisplayMode = DockDisplayMode.COMPACT_CONTEXT,
        activeProjectId = draft.id,
        activeProjectTitle = draft.title,
        menuContext = DockMenuContext.NONE,
        statusMessage = null,
      )
    }
  }

  fun consumePendingVideoImport() {
    _pendingVideoImport.value = false
  }

  private fun parseFps(label: String): Int =
    label.filter { it.isDigit() }.toIntOrNull()?.coerceIn(24, 60) ?: 30

  fun navigateBackFromEdit() {
    val activeId = _uiState.value.activeProjectId
    repository?.let { repo ->
      viewModelScope.launch { repo.markRecoveryPending(activeId, false) }
    }
    _uiState.update { state ->
      state.copy(
        activeTab = StudioTab.HOME,
        secondaryOverlay = SecondaryOverlay.NONE,
        dockDisplayMode = DockDisplayMode.PRIMARY_NAV,
        menuContext = DockMenuContext.NONE,
        isPreviewPlaying = false,
      )
    }
  }

  fun selectEditorCategory(category: EditorCategory) {
    _uiState.update { state ->
      state.copy(
        selectedEditorCategory = category,
        selectedEditorTool = category.tools.first(),
      )
    }
  }

  fun selectEditorTool(tool: String) {
    _uiState.update { state ->
      state.copy(
        selectedEditorTool = tool,
        statusMessage = "$tool selected — local engine connects in Phases 3–4",
      )
    }
  }

  fun selectTrack(trackId: String) {
    _uiState.update { state -> state.copy(selectedTrackId = trackId) }
  }

  fun toggleTrackLock(trackId: String) {
    val current = _uiState.value.timelineLanes.firstOrNull { it.id == trackId } ?: return
    val nextLocked = !current.isLocked
    if (repository != null) {
      viewModelScope.launch { repository.setTrackLocked(trackId, nextLocked) }
    }
    _uiState.update { state ->
      state.copy(
        timelineLanes = state.timelineLanes.map { lane ->
          if (lane.id == trackId) lane.copy(isLocked = nextLocked) else lane
        },
      )
    }
  }

  fun toggleTrackMute(trackId: String) {
    val current = _uiState.value.timelineLanes.firstOrNull { it.id == trackId } ?: return
    val nextMuted = !current.isMuted
    if (repository != null) {
      viewModelScope.launch { repository.setTrackMuted(trackId, nextMuted) }
    }
    _uiState.update { state ->
      state.copy(
        timelineLanes = state.timelineLanes.map { lane ->
          if (lane.id == trackId) lane.copy(isMuted = nextMuted) else lane
        },
      )
    }
  }

  fun selectCaptionMode(mode: CaptionMode) {
    val updated = _uiState.value.preferences.copy(defaultCaptionMode = mode)
    persistPrefs(updated)
    _uiState.update { state ->
      state.copy(
        captionMode = mode,
        preferences = updated,
      )
    }
  }

  fun selectCaptionPreset(preset: String) {
    _uiState.update { state -> state.copy(selectedCaptionPreset = preset) }
  }

  fun togglePreviewPlayback() {
    _uiState.update { state -> state.copy(isPreviewPlaying = !state.isPreviewPlaying) }
  }

  fun triggerShellNotice(message: String) {
    _uiState.update { state -> state.copy(statusMessage = message) }
  }

  fun clearStatusMessage() {
    _uiState.update { state -> state.copy(statusMessage = null) }
    timelineController.clearMessage()
  }

  fun updateAiSearchQuery(query: String) {
    _uiState.update { state -> state.copy(aiSearchQuery = query) }
  }

  fun selectAiCategory(category: AiToolCategory) {
    _uiState.update { state -> state.copy(selectedAiCategory = category) }
  }

  fun updateAiRoutingMode(mode: AiRoutingMode) {
    val updated = _uiState.value.preferences.copy(aiRoutingMode = mode)
    persistPrefs(updated)
    _uiState.update { state -> state.copy(preferences = updated) }
  }

  fun queueAiToolJob(tool: AiToolItem) {
    val repo = repository ?: return
    val s = _uiState.value
    val isOnline = s.networkState.isOnline && s.networkState.isValidated
    viewModelScope.launch {
      val job = repo.queueAiJob(
        projectId = s.activeProjectId,
        toolId = tool.id,
        toolName = tool.name,
        routingMode = s.preferences.aiRoutingMode.name,
        isOnline = isOnline,
      )
      _uiState.update { it.copy(inspectedAiTool = null) }
      triggerShellNotice(
        if (job.status == "QUEUED_OFFLINE") {
          "Queued offline in Room — will wait for internet"
        } else {
          "Saved in Room — Gemini backend activates in Phase 6"
        },
      )
    }
  }

  fun removeAiJob(jobId: String) {
    val repo = repository ?: return
    viewModelScope.launch { repo.removeAiJob(jobId) }
  }

  fun inspectAiTool(tool: AiToolItem?) {
    _uiState.update { state -> state.copy(inspectedAiTool = tool) }
  }

  fun setShowAboutDialog(show: Boolean) {
    _uiState.update { state -> state.copy(showAboutDialog = show) }
  }

  fun toggleHaptics(enabled: Boolean) {
    val updated = _uiState.value.preferences.copy(hapticsEnabled = enabled)
    persistPrefs(updated)
    _uiState.update { state -> state.copy(preferences = updated) }
  }

  fun toggleAutoSave(enabled: Boolean) {
    val updated = _uiState.value.preferences.copy(autoSaveEnabled = enabled)
    persistPrefs(updated)
    _uiState.update { state -> state.copy(preferences = updated) }
  }

  fun updateResolution(res: String) {
    val updated = _uiState.value.preferences.copy(preferredResolution = res)
    persistPrefs(updated)
    _uiState.update { state -> state.copy(preferences = updated) }
  }

  fun updateFps(fps: String) {
    val updated = _uiState.value.preferences.copy(preferredFps = fps)
    persistPrefs(updated)
    _uiState.update { state -> state.copy(preferences = updated) }
  }

  fun updateCodec(codec: String) {
    val updated = _uiState.value.preferences.copy(preferredCodec = codec)
    persistPrefs(updated)
    _uiState.update { state -> state.copy(preferences = updated) }
  }

  fun updateSwipeSensitivity(value: Float) {
    val updated = _uiState.value.preferences.copy(dockSwipeSensitivity = value.coerceIn(0.3f, 1f))
    persistPrefs(updated)
    _uiState.update { state -> state.copy(preferences = updated) }
  }

  fun toggleEmptyProjectsPreview() {
    _uiState.update { state -> state.copy(showEmptyProjectsView = !state.showEmptyProjectsView) }
  }

  private fun ProjectEntity.toDraftUi(): StudioProjectDraft = StudioProjectDraft(
    id = id,
    title = title,
    durationLabel = durationLabel,
    formatLabel = formatLabel,
    trackCount = trackCount,
    statusLabel = if (recoveryPending) "Recoverable" else statusLabel,
    thumbnailRes = if (thumbnailKey == "draft_podcast") R.drawable.img_draft_podcast else R.drawable.img_preview_frame,
    accentColor = Color(accentColorHex),
  )

  private fun TimelineTrackEntity.toLaneUi(): TimelineLane = TimelineLane(
    id = trackId,
    kind = TrackKind.entries.firstOrNull { it.name == kindName } ?: TrackKind.VIDEO,
    clipLabel = clipLabel,
    startFraction = startFraction,
    widthFraction = widthFraction,
    isLocked = isLocked,
    isMuted = isMuted,
  )
}

class StudioViewModelFactory(
  private val container: MovmentraContainer,
) : ViewModelProvider.Factory {
  @Suppress("UNCHECKED_CAST")
  override fun <T : ViewModel> create(modelClass: Class<T>): T {
    if (modelClass.isAssignableFrom(StudioViewModel::class.java)) {
      return StudioViewModel(container) as T
    }
    throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
  }
}
