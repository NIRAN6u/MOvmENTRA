package com.example.studio

import androidx.annotation.DrawableRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.Timeline
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmberRed
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.Tangerine

enum class StudioTab(
  val label: String,
  val outlinedIcon: ImageVector,
  val filledIcon: ImageVector,
) {
  HOME("Home", Icons.Outlined.Home, Icons.Rounded.Home),
  EDIT("Edit", Icons.Outlined.ContentCut, Icons.Rounded.ContentCut),
  AI_TOOLS("AI Tools", Icons.Outlined.AutoAwesome, Icons.Rounded.AutoAwesome),
  PROFILE("Profile", Icons.Outlined.Person, Icons.Rounded.Person),
}

enum class DockDisplayMode {
  /** Wide 4-tab frosted glass capsule + detached Ember Red Create (+) pill (ref 00:05). */
  PRIMARY_NAV,

  /** Compact circular glass buttons + horizontally stretched active context pill (ref 00:03). */
  COMPACT_CONTEXT,
}

enum class DockMenuContext {
  NONE,
  CREATE,
  HOME,
  EDIT,
  AI_TOOLS,
  PROFILE,
  STUDIO_MODE,
}

enum class StudioWorkMode(
  val label: String,
  val subtitle: String,
  val accentColor: Color,
  val icon: ImageVector,
) {
  AUTO_CLIP(
    label = "AI Auto-Clip",
    subtitle = "Highlight detection ready",
    accentColor = EmberRed,
    icon = Icons.Outlined.SmartToy,
  ),
  MULTITRACK(
    label = "Multitrack Cut",
    subtitle = "Timeline precision mode",
    accentColor = CobaltBlue,
    icon = Icons.Outlined.Timeline,
  ),
  NARRATION(
    label = "Narration Mix",
    subtitle = "Voice & caption lane focus",
    accentColor = SkyBlue,
    icon = Icons.Outlined.GraphicEq,
  ),
  MUSIC_SYNC(
    label = "Music & Beat",
    subtitle = "Audio waveform & ducking",
    accentColor = Tangerine,
    icon = Icons.Outlined.GraphicEq,
  ),
}

data class DockMenuAction(
  val id: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
  val badgeColor: Color,
  val isSelected: Boolean = false,
  val trailingTag: String? = null,
)

enum class EditorCategory(
  val title: String,
  val shortLabel: String,
  val accentColor: Color,
  val tools: List<String>,
) {
  BASIC(
    title = "Basic Editing",
    shortLabel = "Basic",
    accentColor = EmberRed,
    tools = listOf(
      "Trim & Split",
      "Cut & Delete",
      "Merge Clips",
      "Crop & Resize",
      "Rotate & Flip",
      "Speed",
      "Reverse",
      "Freeze Frame",
      "Duplicate",
      "Replace",
      "Extract Audio",
      "Aspect Ratio",
      "Canvas BG",
      "Stabilize",
    ),
  ),
  TIMELINE(
    title = "Timeline Engine",
    shortLabel = "Timeline",
    accentColor = EmberRed,
    tools = listOf(
      "Multitrack",
      "Frame Step",
      "Drag & Drop",
      "Magnetic Snap",
      "Split Playhead",
      "Ripple Delete",
      "Undo / Redo",
      "Zoom",
      "Track Lock",
      "Visibility",
      "Waveforms",
      "Keyframes",
      "Group Clips",
      "Markers",
    ),
  ),
  COLOR(
    title = "Color Grading",
    shortLabel = "Color",
    accentColor = Tangerine,
    tools = listOf(
      "Brightness",
      "Contrast",
      "Saturation",
      "Exposure",
      "Temperature",
      "Tint",
      "Highlights",
      "Shadows",
      "Sharpen",
      "Fade",
      "Vignette",
      "HSL",
      "LUTs",
      "Presets",
    ),
  ),
  TRANSITIONS(
    title = "Transitions & Effects",
    shortLabel = "Effects",
    accentColor = EmberRed,
    tools = listOf(
      "Fade In/Out",
      "Crossfade",
      "Dissolve",
      "Blur",
      "Zoom",
      "Slide",
      "Spin",
      "Glitch",
      "Motion Blur",
      "Light Leaks",
      "Shake",
      "Duration",
    ),
  ),
  AUDIO(
    title = "Audio Editing",
    shortLabel = "Audio",
    accentColor = Tangerine,
    tools = listOf(
      "Volume",
      "Audio Fade",
      "Noise Reduce",
      "Voice Enhance",
      "Equalizer",
      "Ducking",
      "BG Music",
      "Voiceover",
      "SFX",
      "Sync Audio",
      "Beat Detect",
      "Multi-Track",
    ),
  ),
  TEXT(
    title = "Text & Graphics",
    shortLabel = "Text",
    accentColor = CobaltBlue,
    tools = listOf(
      "Custom Text",
      "Fonts",
      "Size & Weight",
      "Text Color",
      "Stroke",
      "Shadow",
      "Box BG",
      "Alignment",
      "Transform",
      "Animations",
      "Lower Thirds",
      "Titles",
      "Stickers",
      "Emoji",
      "Shapes",
      "PNG Overlay",
    ),
  ),
  ADVANCED(
    title = "Advanced Compositing",
    shortLabel = "Advanced",
    accentColor = SkyBlue,
    tools = listOf(
      "Picture-in-Pic",
      "Masking",
      "Chroma Key",
      "Blend Modes",
      "Motion Track",
      "Object Track",
      "Keyframes",
      "Speed Ramp",
      "Multi-Layer",
      "Transform",
    ),
  ),
}

enum class CaptionMode(val label: String, val description: String) {
  NORMAL("Normal", "Sentence & word-level subtitles, SRT import/export, multilingual"),
  ANIMATED("Animated", "Word highlight, karaoke, pop/bounce/typewriter, multi-color"),
}

enum class TrackKind(val label: String, val color: Color) {
  VIDEO("Video", Color(0xFF45454F)),
  CAPTIONS("Captions", Color(0xFFD9D9E3)),
  NARRATION_PRIMARY("Narration 1", CobaltBlue),
  NARRATION_SECONDARY("Narration 2", SkyBlue),
  MUSIC("Music", Tangerine),
  EFFECTS("Effects", EmberRed),
}

data class TimelineLane(
  val id: String,
  val kind: TrackKind,
  val clipLabel: String,
  val startFraction: Float,
  val widthFraction: Float,
  val isLocked: Boolean = false,
  val isMuted: Boolean = false,
)

enum class ProcessingMode(val label: String) {
  ON_DEVICE("On-Device"),
  CLOUD_AI("Cloud AI"),
  HYBRID("Hybrid"),
}

enum class AiToolCategory(val label: String) {
  ALL("All (24)"),
  CLIPPING("Clipping"),
  AUDIO("Audio"),
  COPY("Copy & Text"),
  VISUAL("Visual"),
}

data class AiToolItem(
  val id: Int,
  val name: String,
  val shortDescription: String,
  val category: AiToolCategory,
  val processingMode: ProcessingMode,
  val phaseLabel: String,
  val accentColor: Color,
  val inputs: String,
  val outputs: String,
  val icon: ImageVector,
)

data class StudioProjectDraft(
  val id: String,
  val title: String,
  val durationLabel: String,
  val formatLabel: String,
  val trackCount: Int,
  val statusLabel: String,
  @param:DrawableRes val thumbnailRes: Int,
  val accentColor: Color,
)

enum class SecondaryOverlay {
  NONE,
  ASSETS_DOWNLOADS,
  STORAGE_MANAGEMENT,
}

enum class AiRoutingMode(val label: String, val note: String) {
  LOCAL("Local", "On-device heuristics only. Lower semantic depth than Gemini."),
  ONLINE("Online", "Requires validated internet & Gemini cloud AI."),
  AUTO("Auto", "Uses Gemini when online; falls back to local analysis offline."),
}

data class StudioPreferences(
  val hapticsEnabled: Boolean = true,
  val autoSaveEnabled: Boolean = true,
  val preferredResolution: String = "1080p",
  val preferredFps: String = "30 FPS",
  val preferredCodec: String = "H.264",
  val defaultCaptionMode: CaptionMode = CaptionMode.ANIMATED,
  val dockSwipeSensitivity: Float = 0.65f,
  val aiRoutingMode: AiRoutingMode = AiRoutingMode.AUTO,
)

data class StudioUiState(
  val activeTab: StudioTab = StudioTab.HOME,
  val secondaryOverlay: SecondaryOverlay = SecondaryOverlay.NONE,
  val dockDisplayMode: DockDisplayMode = DockDisplayMode.PRIMARY_NAV,
  val menuContext: DockMenuContext = DockMenuContext.NONE,
  val activeWorkMode: StudioWorkMode = StudioWorkMode.AUTO_CLIP,
  val activeProjectId: String = "draft_night_avenue",
  val activeProjectTitle: String = "Night Avenue Cut",
  val selectedEditorCategory: EditorCategory = EditorCategory.BASIC,
  val selectedEditorTool: String = "Trim & Split",
  val selectedTrackId: String = "lane_vid",
  val captionMode: CaptionMode = CaptionMode.ANIMATED,
  val selectedCaptionPreset: String = "Creator",
  val isPreviewPlaying: Boolean = false,
  val showEmptyProjectsView: Boolean = false,
  val aiSearchQuery: String = "",
  val selectedAiCategory: AiToolCategory = AiToolCategory.ALL,
  val inspectedAiTool: AiToolItem? = null,
  val showAboutDialog: Boolean = false,
  val statusMessage: String? = null,
  val networkState: com.example.core.network.NetworkState = com.example.core.network.NetworkState(),
  val preferences: StudioPreferences = StudioPreferences(),
  val drafts: List<StudioProjectDraft> = StudioCatalog.sampleDrafts,
  val timelineLanes: List<TimelineLane> = StudioCatalog.defaultLanes,
  val assets: List<com.example.data.local.AssetRecordEntity> = emptyList(),
  val aiJobs: List<com.example.data.local.AiJobEntity> = emptyList(),
  val exportHistory: List<com.example.data.local.ExportHistoryEntity> = emptyList(),
  val storageSnapshot: com.example.data.storage.StorageSnapshot? = null,
  val pendingDeleteWarning: Pair<com.example.data.local.AssetRecordEntity, List<String>>? = null,
) {
  val isMenuExpanded: Boolean
    get() = menuContext != DockMenuContext.NONE

  val hasQueuedOfflineJobs: Boolean
    get() = aiJobs.any { it.status == "QUEUED_OFFLINE" }
}

/**
 * Clean Phase 2+ contract for local Room database project persistence.
 */
interface ProjectRepositoryContract {
  suspend fun observeDrafts(): List<StudioProjectDraft>
  suspend fun saveDraft(draft: StudioProjectDraft)
}

/**
 * Clean Phase 5+ contract for Firebase AI Logic (Gemini) pipeline integration.
 * No mock AI outputs are returned in Phase 1.
 */
interface AiPipelineContract {
  val supportedModels: List<String>
  val requiresAppCheck: Boolean
}
