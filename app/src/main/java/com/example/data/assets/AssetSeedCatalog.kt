package com.example.data.assets

import com.example.data.local.AssetRecordEntity
import com.example.data.local.ProjectAssetRefEntity
import com.example.data.local.ProjectEntity
import com.example.data.local.TimelineTrackEntity

enum class AssetCategory(val label: String) {
  ALL("All (15)"),
  VIDEO_FILTERS("Video Filters"),
  COLOR_PRESETS("Color Presets"),
  LUTS("LUTs"),
  TRANSITIONS("Transitions"),
  VIDEO_EFFECTS("Video Effects"),
  ANIMATED_TEXT("Animated Text"),
  CAPTION_STYLES("Caption Styles"),
  FONTS("Fonts"),
  STICKERS("Stickers"),
  OVERLAYS("Overlays"),
  SOUND_EFFECTS("Sound Effects"),
  BACKGROUND_MUSIC("Music"),
  MOTION_GRAPHICS("Motion Graphics"),
  INTRO_OUTRO("Intro & Outro"),
  EXPORT_PRESETS("Export Presets"),
}

object AssetStatusConstants {
  const val DL_BUNDLED = "BUNDLED"
  const val DL_NOT_DOWNLOADED = "NOT_DOWNLOADED"
  const val DL_DOWNLOADING = "DOWNLOADING"
  const val DL_PAUSED = "PAUSED"
  const val DL_COMPLETED = "COMPLETED"
  const val DL_FAILED = "FAILED"
  const val DL_REMOTE_REQUIRED = "REMOTE_URL_REQUIRED"

  const val INSTALL_INSTALLED = "INSTALLED"
  const val INSTALL_NOT_INSTALLED = "NOT_INSTALLED"
  const val INSTALL_REMOVED = "REMOVED"
  const val INSTALL_FAILED = "FAILED"
}

/**
 * Honest starter seed records:
 * - Only genuinely bundled resources & active local engines are marked offlineCompatible = true + INSTALLED.
 * - Remote downloadable packs clearly indicate REMOTE_URL_REQUIRED until a live HTTPS CDN manifest is supplied.
 */
object AssetSeedCatalog {
  fun starterProjects(): List<ProjectEntity> = listOf(
    ProjectEntity(
      id = "draft_night_avenue",
      title = "Night Avenue Cut",
      durationMs = 102_000L,
      durationLabel = "01:42",
      formatLabel = "9:16 · 1080p",
      aspectRatio = "9:16",
      resolution = "1080p",
      fps = "30 FPS",
      codec = "H.264",
      trackCount = 6,
      statusLabel = "Offline Ready",
      thumbnailKey = "preview_frame",
      accentColorHex = 0xFFE0282EL,
      isAutosaved = true,
      recoveryPending = false,
    ),
    ProjectEntity(
      id = "draft_creator_pod",
      title = "Creator Session Ep. 14",
      durationMs = 1_458_000L,
      durationLabel = "24:18",
      formatLabel = "16:9 · 4K",
      aspectRatio = "16:9",
      resolution = "4K",
      fps = "30 FPS",
      codec = "H.265",
      trackCount = 4,
      statusLabel = "Auto-Clip Candidate",
      thumbnailKey = "draft_podcast",
      accentColorHex = 0xFF3A86F0L,
      isAutosaved = true,
      recoveryPending = false,
    ),
  )

  fun starterTracks(): List<TimelineTrackEntity> = listOf(
    TimelineTrackEntity("lane_vid", "draft_night_avenue", "VIDEO", "A-Roll · Street Rain", 0.04f, 0.86f, false, false, 0),
    TimelineTrackEntity("lane_cap", "draft_night_avenue", "CAPTIONS", "Creator Animated Captions", 0.08f, 0.68f, false, false, 1),
    TimelineTrackEntity("lane_nar1", "draft_night_avenue", "NARRATION_PRIMARY", "Host Voiceover", 0.06f, 0.44f, false, false, 2),
    TimelineTrackEntity("lane_nar2", "draft_night_avenue", "NARRATION_SECONDARY", "Guest Response", 0.52f, 0.36f, false, false, 3),
    TimelineTrackEntity("lane_mus", "draft_night_avenue", "MUSIC", "Midnight Pulse Bed", 0.0f, 0.94f, false, false, 4),
    TimelineTrackEntity("lane_fx", "draft_night_avenue", "EFFECTS", "Light Leak + Shake", 0.38f, 0.24f, false, false, 5),
  )

  fun starterProjectRefs(): List<ProjectAssetRefEntity> = listOf(
    ProjectAssetRefEntity("draft_night_avenue", "asset_font_space_grotesk"),
    ProjectAssetRefEntity("draft_night_avenue", "asset_caption_creator"),
    ProjectAssetRefEntity("draft_night_avenue", "asset_color_onyx_contrast"),
    ProjectAssetRefEntity("draft_creator_pod", "asset_caption_minimal"),
  )

  fun starterAssets(): List<AssetRecordEntity> = listOf(
    // --- Bundled & genuinely available offline right now ---
    bundled(
      id = "asset_font_space_grotesk",
      name = "Space Grotesk Display",
      category = AssetCategory.FONTS,
      desc = "Geometric display typeface bundled locally in res/font for titles and headers.",
      sizeBytes = 112_000L,
      engine = LocalEngineRegistry.ENGINE_FONT_COMPOSE,
      accent = 0xFF3A86F0L,
    ),
    bundled(
      id = "asset_font_jakarta",
      name = "Plus Jakarta Sans",
      category = AssetCategory.FONTS,
      desc = "Clean UI & subtitle body typeface bundled locally inside MOvmENTRA.",
      sizeBytes = 128_000L,
      engine = LocalEngineRegistry.ENGINE_FONT_COMPOSE,
      accent = 0xFF6FB0FFL,
    ),
    bundled(
      id = "asset_font_jetbrains",
      name = "JetBrains Mono",
      category = AssetCategory.FONTS,
      desc = "Tabular monospace typeface for timecodes, FPS badges, and spec overlays.",
      sizeBytes = 148_000L,
      engine = LocalEngineRegistry.ENGINE_FONT_COMPOSE,
      accent = 0xFF6FB0FFL,
    ),
    bundled(
      id = "asset_caption_creator",
      name = "Creator Animated Style",
      category = AssetCategory.CAPTION_STYLES,
      desc = "Active-word Ember Red highlight preset bundled locally for Normal & Animated modes.",
      sizeBytes = 24_000L,
      engine = LocalEngineRegistry.ENGINE_CAPTION_PRESET,
      accent = 0xFFE0282EL,
    ),
    bundled(
      id = "asset_caption_minimal",
      name = "Minimal Subtitle Pack",
      category = AssetCategory.CAPTION_STYLES,
      desc = "Clean Snow White sentence-level subtitle preset with balanced dark backing.",
      sizeBytes = 18_000L,
      engine = LocalEngineRegistry.ENGINE_CAPTION_PRESET,
      accent = 0xFF3A86F0L,
    ),
    bundled(
      id = "asset_color_onyx_contrast",
      name = "Onyx Contrast Preset",
      category = AssetCategory.COLOR_PRESETS,
      desc = "Balanced dark-shadow lift and crisp highlight curve ready for local matrix grading.",
      sizeBytes = 14_000L,
      engine = LocalEngineRegistry.ENGINE_COLOR_MATRIX,
      accent = 0xFFF47A3AL,
    ),
    bundled(
      id = "asset_filter_ember_warm",
      name = "Ember Warm Tone",
      category = AssetCategory.VIDEO_FILTERS,
      desc = "Subtle warm highlight roll-off tuned for night street footage.",
      sizeBytes = 16_000L,
      engine = LocalEngineRegistry.ENGINE_COLOR_MATRIX,
      accent = 0xFFE0282EL,
    ),
    bundled(
      id = "asset_export_social_1080",
      name = "9:16 Social 1080p",
      category = AssetCategory.EXPORT_PRESETS,
      desc = "H.264 30 FPS vertical preset tuned for reliable mid-range encoding.",
      sizeBytes = 4_096L,
      engine = LocalEngineRegistry.ENGINE_EXPORT_SPEC,
      accent = 0xFF3A86F0L,
    ),

    // --- Remote downloadable pack catalog (honest REMOTE_URL_REQUIRED until CDN is wired) ---
    remotePending(
      id = "asset_lut_street_teal",
      name = "Street Night .cube LUTs",
      category = AssetCategory.LUTS,
      desc = "6 curated 33-point .cube lookup tables for night city footage.",
      sizeBytes = 3_400_000L,
      engine = LocalEngineRegistry.ENGINE_COLOR_MATRIX,
      accent = 0xFFF47A3AL,
    ),
    remotePending(
      id = "asset_trans_whip_pack",
      name = "Smooth Slide & Zoom Pack",
      category = AssetCategory.TRANSITIONS,
      desc = "Motion-compensated slide, zoom, and cross-blur transition recipes.",
      sizeBytes = 5_200_000L,
      engine = LocalEngineRegistry.ENGINE_SHADER_FX_PENDING,
      accent = 0xFFE0282EL,
    ),
    remotePending(
      id = "asset_fx_light_leaks",
      name = "Organic Light Leaks Vol. 1",
      category = AssetCategory.VIDEO_EFFECTS,
      desc = "Warm Tangerine & Ember edge glow blend overlays.",
      sizeBytes = 18_400_000L,
      engine = LocalEngineRegistry.ENGINE_SHADER_FX_PENDING,
      accent = 0xFFF47A3AL,
    ),
    remotePending(
      id = "asset_text_kinetic_titles",
      name = "Kinetic Title Templates",
      category = AssetCategory.ANIMATED_TEXT,
      desc = "Bounce, typewriter, and pop-up lower-third motion recipes.",
      sizeBytes = 4_100_000L,
      engine = LocalEngineRegistry.ENGINE_CAPTION_PRESET,
      accent = 0xFF3A86F0L,
    ),
    remotePending(
      id = "asset_stickers_creator",
      name = "Creator Callout Stickers",
      category = AssetCategory.STICKERS,
      desc = "Minimal arrows, badges, and glass pointer overlays (PNG/WebP).",
      sizeBytes = 6_800_000L,
      engine = LocalEngineRegistry.ENGINE_VECTOR_MOTION_PENDING,
      accent = 0xFF6FB0FFL,
    ),
    remotePending(
      id = "asset_overlays_grain_grid",
      name = "Subtle Texture Overlays",
      category = AssetCategory.OVERLAYS,
      desc = "Clean subtle texture and framing guide overlays.",
      sizeBytes = 12_600_000L,
      engine = LocalEngineRegistry.ENGINE_SHADER_FX_PENDING,
      accent = 0xFFA1A1A8L,
    ),
    remotePending(
      id = "asset_sfx_whoosh_pack",
      name = "Transition SFX Pack",
      category = AssetCategory.SOUND_EFFECTS,
      desc = "Clean whooshes, clicks, risers, and subtle hits in lossless WAV.",
      sizeBytes = 14_200_000L,
      engine = LocalEngineRegistry.ENGINE_AUDIO_DSP_PENDING,
      accent = 0xFFF47A3AL,
    ),
    remotePending(
      id = "asset_music_pulse_beds",
      name = "Studio Beat Beds Vol. 1",
      category = AssetCategory.BACKGROUND_MUSIC,
      desc = "Royalty-free instrumental stems tagged with BPM markers.",
      sizeBytes = 28_500_000L,
      engine = LocalEngineRegistry.ENGINE_AUDIO_DSP_PENDING,
      accent = 0xFFF47A3AL,
    ),
    remotePending(
      id = "asset_motion_lower_thirds",
      name = "Glass Lower-Third Pack",
      category = AssetCategory.MOTION_GRAPHICS,
      desc = "Minimal Onyx & Ember Red speaker name banners for podcasts.",
      sizeBytes = 7_900_000L,
      engine = LocalEngineRegistry.ENGINE_VECTOR_MOTION_PENDING,
      accent = 0xFF3A86F0L,
    ),
    remotePending(
      id = "asset_intro_outro_minimal",
      name = "Clean Intro & Outro Pack",
      category = AssetCategory.INTRO_OUTRO,
      desc = "5-second modular openers and end-cards synced to MOvmENTRA theme.",
      sizeBytes = 16_000_000L,
      engine = LocalEngineRegistry.ENGINE_VECTOR_MOTION_PENDING,
      accent = 0xFFE0282EL,
    ),
  )

  private fun bundled(
    id: String,
    name: String,
    category: AssetCategory,
    desc: String,
    sizeBytes: Long,
    engine: String,
    accent: Long,
  ) = AssetRecordEntity(
    assetId = id,
    name = name,
    categoryName = category.name,
    description = desc,
    version = "1.0.0",
    remoteUrl = null,
    localPath = "res://bundled/$id",
    sizeBytes = sizeBytes,
    downloadedBytes = sizeBytes,
    sha256 = null,
    downloadStatus = AssetStatusConstants.DL_BUNDLED,
    installStatus = AssetStatusConstants.INSTALL_INSTALLED,
    offlineCompatible = LocalEngineRegistry.isLocallySupported(engine),
    requiredEngineId = engine,
    isBundled = true,
    previewAccentHex = accent,
    downloadedAt = 0L,
  )

  private fun remotePending(
    id: String,
    name: String,
    category: AssetCategory,
    desc: String,
    sizeBytes: Long,
    engine: String,
    accent: Long,
  ) = AssetRecordEntity(
    assetId = id,
    name = name,
    categoryName = category.name,
    description = desc,
    version = "1.0.0",
    remoteUrl = null, // No fake URLs — honest state until CDN host is provided
    localPath = null,
    sizeBytes = sizeBytes,
    downloadedBytes = 0L,
    sha256 = null,
    downloadStatus = AssetStatusConstants.DL_REMOTE_REQUIRED,
    installStatus = AssetStatusConstants.INSTALL_NOT_INSTALLED,
    offlineCompatible = LocalEngineRegistry.isLocallySupported(engine),
    requiredEngineId = engine,
    isBundled = false,
    previewAccentHex = accent,
    downloadedAt = null,
  )
}
