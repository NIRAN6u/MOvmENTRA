package com.example.data.storage

import android.content.Context
import android.os.StatFs
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class StorageBucket(
  val id: String,
  val label: String,
  val subtitle: String,
  val bytes: Long,
  val isClearable: Boolean = false,
)

data class StorageSnapshot(
  val deviceTotalBytes: Long,
  val deviceAvailableBytes: Long,
  val buckets: List<StorageBucket>,
) {
  val totalAppBytes: Long get() = buckets.sumOf { it.bytes }
  val usedDeviceBytes: Long get() = (deviceTotalBytes - deviceAvailableBytes).coerceAtLeast(0L)
  val usedDeviceFraction: Float
    get() = if (deviceTotalBytes <= 0L) 0f
    else (usedDeviceBytes.toFloat() / deviceTotalBytes.toFloat()).coerceIn(0f, 1f)
}

/**
 * Real persistent storage manager backed by app-private directories and Android StatFs.
 * Never deletes original user videos or saved Room project records automatically.
 */
class StorageAnalyzer(context: Context) {
  private val appContext = context.applicationContext
  private val rootDir = File(appContext.filesDir, "movmentra")

  val projectsDir = File(rootDir, "projects")
  val mediaRefsDir = File(rootDir, "media_refs")
  val exportsDir = File(rootDir, "exports")
  val filtersDir = File(rootDir, "assets/filters")
  val effectsDir = File(rootDir, "assets/effects")
  val fontsCaptionsDir = File(rootDir, "assets/fonts_captions")
  val aiModelsDir = File(rootDir, "ai_models")
  val renderCacheDir = File(appContext.cacheDir, "render_temp")

  fun ensureDirectories() {
    listOf(
      projectsDir,
      mediaRefsDir,
      exportsDir,
      filtersDir,
      effectsDir,
      fontsCaptionsDir,
      aiModelsDir,
      renderCacheDir,
    ).forEach { dir ->
      if (!dir.exists()) dir.mkdirs()
    }
  }

  fun directoryForAssetCategory(categoryName: String): File {
    ensureDirectories()
    return when (categoryName) {
      "VIDEO_FILTERS", "COLOR_PRESETS", "LUTS" -> filtersDir
      "TRANSITIONS", "VIDEO_EFFECTS", "OVERLAYS", "STICKERS", "MOTION_GRAPHICS", "INTRO_OUTRO" -> effectsDir
      "FONTS", "CAPTION_STYLES", "ANIMATED_TEXT", "EXPORT_PRESETS" -> fontsCaptionsDir
      "SOUND_EFFECTS", "BACKGROUND_MUSIC" -> File(rootDir, "assets/audio").also { it.mkdirs() }
      else -> File(rootDir, "assets/other").also { it.mkdirs() }
    }
  }

  suspend fun measure(): StorageSnapshot = withContext(Dispatchers.IO) {
    ensureDirectories()
    val stat = StatFs(appContext.filesDir.absolutePath)
    val dbBytes = appContext.getDatabasePath("movmentra_studio.db").let { db ->
      val wal = File(db.path + "-wal")
      val shm = File(db.path + "-shm")
      safeSize(db) + safeSize(wal) + safeSize(shm)
    }

    val buckets = listOf(
      StorageBucket(
        id = "projects",
        label = "Project Storage",
        subtitle = "Room database, timeline state & autosave backups",
        bytes = dbBytes + directorySize(projectsDir),
      ),
      StorageBucket(
        id = "media_refs",
        label = "Original Media",
        subtitle = "Zero-copy media references imported by you",
        bytes = directorySize(mediaRefsDir),
      ),
      StorageBucket(
        id = "exports",
        label = "Exported Videos",
        subtitle = "Rendered local clips saved inside studio storage",
        bytes = directorySize(exportsDir),
      ),
      StorageBucket(
        id = "filters",
        label = "Downloaded Filters & LUTs",
        subtitle = "Color grading presets and .cube LUT files",
        bytes = directorySize(filtersDir),
      ),
      StorageBucket(
        id = "effects",
        label = "Downloaded Effects & Media",
        subtitle = "Transitions, stickers, overlays & motion packs",
        bytes = directorySize(effectsDir) + directorySize(File(rootDir, "assets/audio")),
      ),
      StorageBucket(
        id = "fonts_captions",
        label = "Fonts & Caption Packs",
        subtitle = "Offline typography & animated subtitle presets",
        bytes = directorySize(fontsCaptionsDir),
      ),
      StorageBucket(
        id = "ai_models",
        label = "AI Models",
        subtitle = "Explicitly downloaded local models only (no auto-download)",
        bytes = directorySize(aiModelsDir),
      ),
      StorageBucket(
        id = "render_cache",
        label = "Temporary Render Files",
        subtitle = "Safe-to-clear scratch & partial download cache",
        bytes = directorySize(renderCacheDir),
        isClearable = true,
      ),
    )

    StorageSnapshot(
      deviceTotalBytes = stat.totalBytes,
      deviceAvailableBytes = stat.availableBytes,
      buckets = buckets,
    )
  }

  suspend fun hasEnoughSpace(requiredBytes: Long, safetyBufferBytes: Long = 24L * 1024L * 1024L): Boolean =
    withContext(Dispatchers.IO) {
      val stat = StatFs(appContext.filesDir.absolutePath)
      stat.availableBytes >= (requiredBytes + safetyBufferBytes)
    }

  suspend fun clearTempRenderCache(): Long = withContext(Dispatchers.IO) {
    ensureDirectories()
    val freed = directorySize(renderCacheDir)
    renderCacheDir.listFiles()?.forEach { child ->
      child.deleteRecursively()
    }
    freed
  }

  private fun safeSize(file: File): Long = if (file.exists() && file.isFile) file.length() else 0L

  private fun directorySize(dir: File): Long {
    if (!dir.exists()) return 0L
    var total = 0L
    dir.walkTopDown().forEach { f ->
      if (f.isFile) total += f.length()
    }
    return total
  }
}

fun formatBytes(bytes: Long): String {
  if (bytes <= 0L) return "0 B"
  val units = arrayOf("B", "KB", "MB", "GB", "TB")
  var value = bytes.toDouble()
  var unitIndex = 0
  while (value >= 1024.0 && unitIndex < units.lastIndex) {
    value /= 1024.0
    unitIndex++
  }
  return if (unitIndex == 0) {
    "${value.toLong()} B"
  } else {
    String.format(java.util.Locale.US, "%.1f %s", value, units[unitIndex])
  }
}
