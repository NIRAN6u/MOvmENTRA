package com.example.studio

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.AutoFixHigh
import androidx.compose.material.icons.outlined.ClosedCaption
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.CropRotate
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FaceRetouchingNatural
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.HighQuality
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.MovieFilter
import androidx.compose.material.icons.outlined.NoiseAware
import androidx.compose.material.icons.outlined.RecordVoiceOver
import androidx.compose.material.icons.outlined.SmartToy
import androidx.compose.material.icons.outlined.SpaceBar
import androidx.compose.material.icons.outlined.Subtitles
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material.icons.outlined.Title
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.outlined.VolumeOff
import androidx.compose.material.icons.outlined.Whatshot
import com.example.R
import com.example.ui.theme.CobaltBlue
import com.example.ui.theme.EmberRed
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.Tangerine

object StudioCatalog {

  val captionPresets: List<String> = listOf(
    "Minimal",
    "Creator",
    "Podcast",
    "Gaming",
    "Cinematic Type",
    "Social Media",
    "Bold Viral",
    "Karaoke",
    "Interview",
  )

  val autoClipStages: List<Pair<String, String>> = listOf(
    "1. Video Understanding" to "Duration, audio streams, speakers, scenes, faces, pauses, and intensity.",
    "2. AI Transcription" to "Word-level timestamps, speaker turns, questions, emotion, and multilingual speech.",
    "3. Highlight Detection" to "Hooks, revelations, stories, humor, insights, twists, and memorable quotes.",
    "4. Context & Story Check" to "Verifies setup, answered questions, complete narrative arc, and clean endings.",
    "5. Viral Potential Score" to "Explainable breakdown across hook, curiosity, retention, emotion, and ending.",
    "6. Auto Clip Creation" to "15s–90s vertical 9:16 reframing, active-speaker track, captions, title & hashtags.",
    "7. AI Clip Review" to "Inspect scores, read rationale, edit timeline, regenerate, or export.",
  )

  val sampleDrafts: List<StudioProjectDraft> = listOf(
    StudioProjectDraft(
      id = "draft_night_avenue",
      title = "Night Avenue Cut",
      durationLabel = "01:42",
      formatLabel = "9:16 · 1080p",
      trackCount = 5,
      statusLabel = "Shell Ready",
      thumbnailRes = R.drawable.img_preview_frame,
      accentColor = EmberRed,
    ),
    StudioProjectDraft(
      id = "draft_creator_pod",
      title = "Creator Session Ep. 14",
      durationLabel = "24:18",
      formatLabel = "16:9 · 4K",
      trackCount = 4,
      statusLabel = "Auto-Clip Candidate",
      thumbnailRes = R.drawable.img_draft_podcast,
      accentColor = CobaltBlue,
    ),
  )

  val defaultLanes: List<TimelineLane> = listOf(
    TimelineLane("lane_vid", TrackKind.VIDEO, "A-Roll · Street Rain", 0.04f, 0.86f),
    TimelineLane("lane_cap", TrackKind.CAPTIONS, "Creator Animated Captions", 0.08f, 0.68f),
    TimelineLane("lane_nar1", TrackKind.NARRATION_PRIMARY, "Host Voiceover", 0.06f, 0.44f),
    TimelineLane("lane_nar2", TrackKind.NARRATION_SECONDARY, "Guest Response", 0.52f, 0.36f),
    TimelineLane("lane_mus", TrackKind.MUSIC, "Midnight Pulse Bed", 0.0f, 0.94f),
    TimelineLane("lane_fx", TrackKind.EFFECTS, "Light Leak + Shake", 0.38f, 0.24f),
  )

  val resolutionOptions = listOf("720p", "1080p", "1440p", "4K")
  val fpsOptions = listOf("24 FPS", "30 FPS", "60 FPS")
  val codecOptions = listOf("H.264", "H.265")

  val aiTools: List<AiToolItem> = listOf(
    AiToolItem(
      id = 1,
      name = "AI Auto Clipper",
      shortDescription = "7-stage long-video to short-form highlight engine with explainable scoring.",
      category = AiToolCategory.CLIPPING,
      processingMode = ProcessingMode.HYBRID,
      phaseLabel = "Phase 5",
      accentColor = EmberRed,
      inputs = "Long-form video (MP4/MOV)",
      outputs = "Ranked 15s–90s vertical 9:16 clips, captions, titles & hashtags",
      icon = Icons.Outlined.ContentCut,
    ),
    AiToolItem(
      id = 2,
      name = "AI Caption Generator",
      shortDescription = "Word-level transcription driving Normal and Animated subtitle modes.",
      category = AiToolCategory.COPY,
      processingMode = ProcessingMode.HYBRID,
      phaseLabel = "Phase 4",
      accentColor = CobaltBlue,
      inputs = "Video or audio track",
      outputs = "Timestamped SRT & animated word-synced caption tracks",
      icon = Icons.Outlined.ClosedCaption,
    ),
    AiToolItem(
      id = 3,
      name = "AI Voice Generator",
      shortDescription = "Clean studio voice synthesis directly from your narration script.",
      category = AiToolCategory.AUDIO,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = CobaltBlue,
      inputs = "Text narration script & tone preset",
      outputs = "Synced narration audio track",
      icon = Icons.Outlined.RecordVoiceOver,
    ),
    AiToolItem(
      id = 4,
      name = "AI Voice Enhancement",
      shortDescription = "Clarifies dialogue presence, warmth, and broadcast consistency.",
      category = AiToolCategory.AUDIO,
      processingMode = ProcessingMode.ON_DEVICE,
      phaseLabel = "Phase 6",
      accentColor = SkyBlue,
      inputs = "Recorded voice or dialogue stem",
      outputs = "Balanced, crisp voice track",
      icon = Icons.Outlined.Mic,
    ),
    AiToolItem(
      id = 5,
      name = "AI Noise Removal",
      shortDescription = "Strips wind, hum, traffic, and room hiss without clipping speech.",
      category = AiToolCategory.AUDIO,
      processingMode = ProcessingMode.ON_DEVICE,
      phaseLabel = "Phase 6",
      accentColor = Tangerine,
      inputs = "Noisy video or audio clip",
      outputs = "Cleaned dialogue stem",
      icon = Icons.Outlined.NoiseAware,
    ),
    AiToolItem(
      id = 6,
      name = "AI Background Removal",
      shortDescription = "Separates subject cleanly from background for compositing layers.",
      category = AiToolCategory.VISUAL,
      processingMode = ProcessingMode.ON_DEVICE,
      phaseLabel = "Phase 6",
      accentColor = EmberRed,
      inputs = "Foreground portrait or creator clip",
      outputs = "Masked transparent alpha layer",
      icon = Icons.Outlined.Layers,
    ),
    AiToolItem(
      id = 7,
      name = "AI Video Upscaling",
      shortDescription = "Sharpens soft 720p footage into cleaner 1080p or 4K exports.",
      category = AiToolCategory.VISUAL,
      processingMode = ProcessingMode.HYBRID,
      phaseLabel = "Phase 6",
      accentColor = EmberRed,
      inputs = "Low-resolution clip",
      outputs = "Enhanced high-resolution clip",
      icon = Icons.Outlined.HighQuality,
    ),
    AiToolItem(
      id = 8,
      name = "AI Video Stabilization",
      shortDescription = "Smooths handheld jitter while preserving intentional camera pans.",
      category = AiToolCategory.VISUAL,
      processingMode = ProcessingMode.ON_DEVICE,
      phaseLabel = "Phase 6",
      accentColor = SkyBlue,
      inputs = "Handheld video clip",
      outputs = "Stabilized footage layer",
      icon = Icons.Outlined.Videocam,
    ),
    AiToolItem(
      id = 9,
      name = "AI Scene Detection",
      shortDescription = "Detects shot cuts, lighting shifts, and transitions automatically.",
      category = AiToolCategory.CLIPPING,
      processingMode = ProcessingMode.ON_DEVICE,
      phaseLabel = "Phase 5",
      accentColor = EmberRed,
      inputs = "Long-form video",
      outputs = "Timeline markers & split clip boundaries",
      icon = Icons.Outlined.MovieFilter,
    ),
    AiToolItem(
      id = 10,
      name = "AI Highlight Detection",
      shortDescription = "Finds stories, emotional peaks, insights, and quotable moments.",
      category = AiToolCategory.CLIPPING,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 5",
      accentColor = EmberRed,
      inputs = "Transcript & audio intensity profile",
      outputs = "Scored highlight timestamps with explanations",
      icon = Icons.Outlined.Whatshot,
    ),
    AiToolItem(
      id = 11,
      name = "AI Hook Generator",
      shortDescription = "Crafts punchy opening hooks tailored to your clip's core payoff.",
      category = AiToolCategory.COPY,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = EmberRed,
      inputs = "Transcript excerpt or topic",
      outputs = "Ranked 3-second opening hook options",
      icon = Icons.Outlined.AutoAwesome,
    ),
    AiToolItem(
      id = 12,
      name = "AI Title Generator",
      shortDescription = "Generates clear, high-curiosity titles without clickbait fluff.",
      category = AiToolCategory.COPY,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = CobaltBlue,
      inputs = "Clip summary or transcript",
      outputs = "Multiple short-form title variants",
      icon = Icons.Outlined.Title,
    ),
    AiToolItem(
      id = 13,
      name = "AI Description Generator",
      shortDescription = "Writes platform-ready post descriptions matching clip context.",
      category = AiToolCategory.COPY,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = SkyBlue,
      inputs = "Video summary & target platform",
      outputs = "Formatted caption copy with CTA",
      icon = Icons.Outlined.Description,
    ),
    AiToolItem(
      id = 14,
      name = "AI Hashtag Generator",
      shortDescription = "Suggests focused niche and topic hashtags for discoverability.",
      category = AiToolCategory.COPY,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = Tangerine,
      inputs = "Title, niche & transcript keywords",
      outputs = "Curated hashtag sets",
      icon = Icons.Outlined.Tag,
    ),
    AiToolItem(
      id = 15,
      name = "AI Script Writer",
      shortDescription = "Turns rough notes into tight hook-body-outro creator scripts.",
      category = AiToolCategory.COPY,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = CobaltBlue,
      inputs = "Idea, duration target & tone",
      outputs = "Structured beat-by-beat video script",
      icon = Icons.Outlined.EditNote,
    ),
    AiToolItem(
      id = 16,
      name = "AI Video Summarizer",
      shortDescription = "Distills hour-long podcasts or talks into concise chapter takeaways.",
      category = AiToolCategory.COPY,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = SkyBlue,
      inputs = "Full video transcript",
      outputs = "Bullet summary & timestamped chapters",
      icon = Icons.Outlined.Summarize,
    ),
    AiToolItem(
      id = 17,
      name = "AI Translation & Dubbing",
      shortDescription = "Translates subtitles and adapts narration across languages.",
      category = AiToolCategory.COPY,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = CobaltBlue,
      inputs = "Source transcript & target language",
      outputs = "Translated SRT & optional dub script",
      icon = Icons.Outlined.Translate,
    ),
    AiToolItem(
      id = 18,
      name = "AI Speaker Detection",
      shortDescription = "Diarizes multi-person conversations and labels speaker turns.",
      category = AiToolCategory.CLIPPING,
      processingMode = ProcessingMode.HYBRID,
      phaseLabel = "Phase 5",
      accentColor = SkyBlue,
      inputs = "Multi-speaker audio track",
      outputs = "Color-coded Cobalt/Sky narration segments",
      icon = Icons.Outlined.FaceRetouchingNatural,
    ),
    AiToolItem(
      id = 19,
      name = "AI Smart Reframing",
      shortDescription = "Converts 16:9 video to vertical 9:16 keeping active speakers centered.",
      category = AiToolCategory.VISUAL,
      processingMode = ProcessingMode.ON_DEVICE,
      phaseLabel = "Phase 5",
      accentColor = EmberRed,
      inputs = "Horizontal footage",
      outputs = "Dynamic pan-and-scan 9:16 crop track",
      icon = Icons.Outlined.CropRotate,
    ),
    AiToolItem(
      id = 20,
      name = "AI Audio Cleanup",
      shortDescription = "One-pass level normalization, de-reverb, and plosive taming.",
      category = AiToolCategory.AUDIO,
      processingMode = ProcessingMode.ON_DEVICE,
      phaseLabel = "Phase 6",
      accentColor = Tangerine,
      inputs = "Raw speech or field recording",
      outputs = "Normalized clean audio clip",
      icon = Icons.Outlined.GraphicEq,
    ),
    AiToolItem(
      id = 21,
      name = "AI Thumbnail Generator",
      shortDescription = "Suggests peak expression frames paired with bold title layouts.",
      category = AiToolCategory.VISUAL,
      processingMode = ProcessingMode.HYBRID,
      phaseLabel = "Phase 6",
      accentColor = EmberRed,
      inputs = "Video timeline frames & title",
      outputs = "High-contrast cover frame concepts",
      icon = Icons.Outlined.Image,
    ),
    AiToolItem(
      id = 22,
      name = "AI B-Roll Suggestions",
      shortDescription = "Flags dialogue beats that benefit from visual cutaways.",
      category = AiToolCategory.VISUAL,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = CobaltBlue,
      inputs = "Transcript & scene pacing",
      outputs = "Timestamped visual B-roll cues",
      icon = Icons.Outlined.AutoFixHigh,
    ),
    AiToolItem(
      id = 23,
      name = "AI Silence Removal",
      shortDescription = "Detects dead air and long pauses for snappy jump-cut pacing.",
      category = AiToolCategory.AUDIO,
      processingMode = ProcessingMode.ON_DEVICE,
      phaseLabel = "Phase 5",
      accentColor = Tangerine,
      inputs = "Dialogue audio waveform",
      outputs = "Auto-trimmed ripple-cut suggestions",
      icon = Icons.Outlined.VolumeOff,
    ),
    AiToolItem(
      id = 24,
      name = "AI Music Suggestions",
      shortDescription = "Matches tempo, mood, and energy cues to your timeline structure.",
      category = AiToolCategory.AUDIO,
      processingMode = ProcessingMode.CLOUD_AI,
      phaseLabel = "Phase 6",
      accentColor = Tangerine,
      inputs = "Edit pacing, mood & duration",
      outputs = "Recommended BPM & track style cues",
      icon = Icons.Outlined.LibraryMusic,
    ),
  )

  fun menuActionsFor(
    context: DockMenuContext,
    activeWorkMode: StudioWorkMode,
    activeCaptionMode: CaptionMode,
    selectedCategory: EditorCategory,
  ): List<DockMenuAction> = when (context) {
    DockMenuContext.CREATE -> listOf(
      DockMenuAction(
        id = "create_new",
        title = "New Project",
        subtitle = "Blank 9:16, 16:9, or 1:1 canvas",
        icon = Icons.Outlined.Videocam,
        badgeColor = EmberRed,
      ),
      DockMenuAction(
        id = "create_autoclip",
        title = "AI Auto-Clip",
        subtitle = "Turn long videos into ranked shorts",
        icon = Icons.Outlined.SmartToy,
        badgeColor = EmberRed,
        trailingTag = "7-Stage",
      ),
      DockMenuAction(
        id = "create_import",
        title = "Import Media",
        subtitle = "Pick clips via zero-permission picker",
        icon = Icons.Outlined.Image,
        badgeColor = CobaltBlue,
      ),
      DockMenuAction(
        id = "create_voiceover",
        title = "Quick Voiceover",
        subtitle = "Capture narration onto Cobalt lane",
        icon = Icons.Outlined.Mic,
        badgeColor = Tangerine,
      ),
    )

    DockMenuContext.STUDIO_MODE -> StudioWorkMode.entries.map { mode ->
      DockMenuAction(
        id = "mode_${mode.name}",
        title = mode.label,
        subtitle = mode.subtitle,
        icon = mode.icon,
        badgeColor = mode.accentColor,
        isSelected = mode == activeWorkMode,
      )
    }

    DockMenuContext.HOME -> listOf(
      DockMenuAction(
        id = "home_open_latest",
        title = "Resume Night Avenue Cut",
        subtitle = "5 tracks · 01:42 · Ready in Edit shell",
        icon = Icons.Outlined.MovieFilter,
        badgeColor = EmberRed,
      ),
      DockMenuAction(
        id = "home_switch_compact",
        title = "Try Compact Context Dock",
        subtitle = "Preview reference morph state",
        icon = Icons.Outlined.SpaceBar,
        badgeColor = CobaltBlue,
      ),
      DockMenuAction(
        id = "home_toggle_empty",
        title = "Toggle Empty Draft State",
        subtitle = "Inspect first-launch studio guide",
        icon = Icons.Outlined.Layers,
        badgeColor = SkyBlue,
      ),
    )

    DockMenuContext.EDIT -> listOf(
      DockMenuAction(
        id = "edit_cat_basic",
        title = "Basic & Timeline",
        subtitle = "Split, ripple delete, snap & frame step",
        icon = Icons.Outlined.ContentCut,
        badgeColor = EmberRed,
        isSelected = selectedCategory == EditorCategory.BASIC || selectedCategory == EditorCategory.TIMELINE,
      ),
      DockMenuAction(
        id = "edit_cat_color",
        title = "Color Grading",
        subtitle = "Exposure, HSL, curves & LUT presets",
        icon = Icons.Outlined.AutoFixHigh,
        badgeColor = Tangerine,
        isSelected = selectedCategory == EditorCategory.COLOR,
      ),
      DockMenuAction(
        id = "edit_cat_captions",
        title = "Captions (${activeCaptionMode.label})",
        subtitle = "Switch Normal vs Animated engine",
        icon = Icons.Outlined.Subtitles,
        badgeColor = CobaltBlue,
        isSelected = selectedCategory == EditorCategory.TEXT,
      ),
      DockMenuAction(
        id = "edit_cat_audio",
        title = "Audio & Beat Sync",
        subtitle = "Ducking, EQ, voice enhance & stems",
        icon = Icons.Outlined.GraphicEq,
        badgeColor = Tangerine,
        isSelected = selectedCategory == EditorCategory.AUDIO,
      ),
    )

    DockMenuContext.AI_TOOLS -> listOf(
      DockMenuAction(
        id = "ai_filter_all",
        title = "All AI Tools",
        subtitle = "Browse complete 24-tool directory",
        icon = Icons.Outlined.AutoAwesome,
        badgeColor = EmberRed,
      ),
      DockMenuAction(
        id = "ai_filter_clipping",
        title = "Auto-Clipping Suite",
        subtitle = "Scene, speaker & highlight engines",
        icon = Icons.Outlined.ContentCut,
        badgeColor = EmberRed,
      ),
      DockMenuAction(
        id = "ai_filter_audio",
        title = "Audio Cleanup & Music",
        subtitle = "Noise removal, silence & BPM cues",
        icon = Icons.Outlined.GraphicEq,
        badgeColor = Tangerine,
      ),
      DockMenuAction(
        id = "ai_filter_copy",
        title = "Hooks, Titles & Scripts",
        subtitle = "Gemini-ready creator copy tools",
        icon = Icons.Outlined.EditNote,
        badgeColor = CobaltBlue,
      ),
    )

    DockMenuContext.PROFILE -> listOf(
      DockMenuAction(
        id = "profile_haptics",
        title = "Toggle Haptics",
        subtitle = "Instant tactile feedback on dock gestures",
        icon = Icons.Outlined.AutoAwesome,
        badgeColor = EmberRed,
      ),
      DockMenuAction(
        id = "profile_dock_preview",
        title = "Switch Dock Mode",
        subtitle = "Compare Primary vs Compact context pills",
        icon = Icons.Outlined.SpaceBar,
        badgeColor = CobaltBlue,
      ),
      DockMenuAction(
        id = "profile_about",
        title = "About MOvmENTRA",
        subtitle = "Version, architecture & Phase 1 notes",
        icon = Icons.Outlined.Description,
        badgeColor = SkyBlue,
      ),
    )

    DockMenuContext.NONE -> emptyList()
  }
}
