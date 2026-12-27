package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
  @PrimaryKey val id: String,
  val title: String,
  val durationMs: Long,
  val durationLabel: String,
  val formatLabel: String,
  val aspectRatio: String,
  val resolution: String,
  val fps: String,
  val codec: String,
  val trackCount: Int,
  val statusLabel: String,
  val thumbnailKey: String,
  val accentColorHex: Long,
  val isAutosaved: Boolean = true,
  val recoveryPending: Boolean = false,
  val lastOpenedAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "timeline_tracks")
data class TimelineTrackEntity(
  @PrimaryKey val trackId: String,
  val projectId: String,
  val kindName: String,
  val clipLabel: String,
  val startFraction: Float,
  val widthFraction: Float,
  val isLocked: Boolean,
  val isMuted: Boolean,
  val orderIndex: Int,
  val isVisible: Boolean = true,
)

@Entity(tableName = "timeline_clips")
data class TimelineClipEntity(
  @PrimaryKey val clipId: String,
  val projectId: String,
  val trackId: String,
  val label: String,
  val mediaUri: String?,
  val mimeType: String?,
  val sourceDurationMs: Long,
  val sourceInMs: Long,
  val sourceOutMs: Long,
  val timelineStartMs: Long,
  val speed: Float,
  val hasAudio: Boolean,
  val isMuted: Boolean,
  val colorHex: Long,
  val waveformCsv: String = "",
)

@Entity(tableName = "timeline_markers")
data class TimelineMarkerEntity(
  @PrimaryKey val markerId: String,
  val projectId: String,
  val timeMs: Long,
  val label: String,
  val colorHex: Long,
)

@Entity(tableName = "assets")
data class AssetRecordEntity(
  @PrimaryKey val assetId: String,
  val name: String,
  val categoryName: String,
  val description: String,
  val version: String,
  val remoteUrl: String?,
  val localPath: String?,
  val sizeBytes: Long,
  val downloadedBytes: Long = 0L,
  val sha256: String?,
  val downloadStatus: String,
  val installStatus: String,
  val offlineCompatible: Boolean,
  val requiredEngineId: String,
  val isBundled: Boolean,
  val previewAccentHex: Long,
  val downloadedAt: Long? = null,
)

@Entity(
  tableName = "project_asset_refs",
  primaryKeys = ["projectId", "assetId"],
)
data class ProjectAssetRefEntity(
  val projectId: String,
  val assetId: String,
)

@Entity(tableName = "download_history")
data class DownloadHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val assetId: String,
  val assetName: String,
  val event: String,
  val bytesTransferred: Long,
  val errorMessage: String? = null,
  val timestamp: Long = System.currentTimeMillis(),
)

@Entity(tableName = "export_history")
data class ExportHistoryEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val projectId: String,
  val projectTitle: String,
  val outputUri: String,
  val resolution: String,
  val fps: String,
  val codec: String,
  val sizeBytes: Long,
  val status: String,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "ai_jobs")
data class AiJobEntity(
  @PrimaryKey val jobId: String,
  val projectId: String,
  val toolId: Int,
  val toolName: String,
  val processingMode: String,
  val status: String,
  val note: String,
  val createdAt: Long = System.currentTimeMillis(),
  val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "studio_settings")
data class StudioSettingsEntity(
  @PrimaryKey val id: Int = 1,
  val hapticsEnabled: Boolean = true,
  val autoSaveEnabled: Boolean = true,
  val preferredResolution: String = "1080p",
  val preferredFps: String = "30 FPS",
  val preferredCodec: String = "H.264",
  val defaultCaptionMode: String = "ANIMATED",
  val dockSwipeSensitivity: Float = 0.65f,
  val aiRoutingMode: String = "AUTO",
  val updatedAt: Long = System.currentTimeMillis(),
)
