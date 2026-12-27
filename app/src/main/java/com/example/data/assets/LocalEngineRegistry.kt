package com.example.data.assets

/**
 * Authoritative registry of local rendering / processing engines actually bundled in this APK.
 * An asset may ONLY be flagged offline-compatible when its requiredEngineId is present here.
 */
object LocalEngineRegistry {
  const val ENGINE_FONT_COMPOSE = "font_compose_v1"
  const val ENGINE_CAPTION_PRESET = "caption_preset_v1"
  const val ENGINE_COLOR_MATRIX = "color_matrix_v1"
  const val ENGINE_EXPORT_SPEC = "export_spec_v1"
  const val ENGINE_SHADER_FX_PENDING = "media3_shader_fx_pending"
  const val ENGINE_AUDIO_DSP_PENDING = "audio_dsp_pending"
  const val ENGINE_VECTOR_MOTION_PENDING = "vector_motion_pending"

  private val implementedEngines: Set<String> = setOf(
    ENGINE_FONT_COMPOSE,
    ENGINE_CAPTION_PRESET,
    ENGINE_COLOR_MATRIX,
    ENGINE_EXPORT_SPEC,
  )

  fun isLocallySupported(engineId: String): Boolean = engineId in implementedEngines

  fun labelFor(engineId: String): String = when (engineId) {
    ENGINE_FONT_COMPOSE -> "Local Font Engine v1 (Active)"
    ENGINE_CAPTION_PRESET -> "Local Caption Style Engine v1 (Active)"
    ENGINE_COLOR_MATRIX -> "Local Color Matrix Preset v1 (Active)"
    ENGINE_EXPORT_SPEC -> "Local Export Profile v1 (Active)"
    ENGINE_SHADER_FX_PENDING -> "Media3 Effect Engine (Phase 3)"
    ENGINE_AUDIO_DSP_PENDING -> "Local Audio Mixer Engine (Phase 4)"
    ENGINE_VECTOR_MOTION_PENDING -> "Vector Motion Engine (Phase 3)"
    else -> "Unknown Engine"
  }
}
