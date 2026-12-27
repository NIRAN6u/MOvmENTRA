package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ProjectDao {
  @Query("SELECT * FROM projects ORDER BY lastOpenedAt DESC")
  fun observeProjects(): Flow<List<ProjectEntity>>

  @Query("SELECT COUNT(*) FROM projects")
  suspend fun countProjects(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProjects(projects: List<ProjectEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertProject(project: ProjectEntity)

  @Query("UPDATE projects SET recoveryPending = :pending, updatedAt = :updatedAt WHERE id = :projectId")
  suspend fun setRecoveryPending(projectId: String, pending: Boolean, updatedAt: Long = System.currentTimeMillis())

  @Query("SELECT * FROM timeline_tracks WHERE projectId = :projectId ORDER BY orderIndex ASC")
  fun observeTracks(projectId: String): Flow<List<TimelineTrackEntity>>

  @Query("SELECT COUNT(*) FROM timeline_tracks")
  suspend fun countTracks(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertTracks(tracks: List<TimelineTrackEntity>)

  @Query("UPDATE timeline_tracks SET isLocked = :locked WHERE trackId = :trackId")
  suspend fun setTrackLocked(trackId: String, locked: Boolean)

  @Query("UPDATE timeline_tracks SET isMuted = :muted WHERE trackId = :trackId")
  suspend fun setTrackMuted(trackId: String, muted: Boolean)

  @Query("SELECT * FROM studio_settings WHERE id = 1")
  fun observeSettings(): Flow<StudioSettingsEntity?>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSettings(settings: StudioSettingsEntity)
}

@Dao
interface TimelineDao {
  @Query("SELECT * FROM timeline_tracks WHERE projectId = :projectId ORDER BY orderIndex ASC")
  suspend fun getTracksForProject(projectId: String): List<TimelineTrackEntity>

  @Query("SELECT * FROM timeline_clips WHERE projectId = :projectId ORDER BY timelineStartMs ASC")
  suspend fun getClipsForProject(projectId: String): List<TimelineClipEntity>

  @Query("SELECT * FROM timeline_markers WHERE projectId = :projectId ORDER BY timeMs ASC")
  suspend fun getMarkersForProject(projectId: String): List<TimelineMarkerEntity>

  @Query("DELETE FROM timeline_tracks WHERE projectId = :projectId")
  suspend fun deleteTracksForProject(projectId: String)

  @Query("DELETE FROM timeline_clips WHERE projectId = :projectId")
  suspend fun deleteClipsForProject(projectId: String)

  @Query("DELETE FROM timeline_markers WHERE projectId = :projectId")
  suspend fun deleteMarkersForProject(projectId: String)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertTracks(tracks: List<TimelineTrackEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertClips(clips: List<TimelineClipEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertMarkers(markers: List<TimelineMarkerEntity>)
}

@Dao
interface AssetDao {
  @Query("SELECT * FROM assets ORDER BY categoryName ASC, name ASC")
  fun observeAssets(): Flow<List<AssetRecordEntity>>

  @Query("SELECT COUNT(*) FROM assets")
  suspend fun countAssets(): Int

  @Query("SELECT * FROM assets WHERE assetId = :assetId LIMIT 1")
  suspend fun getAsset(assetId: String): AssetRecordEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAssets(assets: List<AssetRecordEntity>)

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAsset(asset: AssetRecordEntity)

  @Query(
    "UPDATE assets SET downloadStatus = :downloadStatus, installStatus = :installStatus, " +
      "downloadedBytes = :downloadedBytes, localPath = :localPath, sha256 = :sha256, downloadedAt = :downloadedAt " +
      "WHERE assetId = :assetId",
  )
  suspend fun updateAssetState(
    assetId: String,
    downloadStatus: String,
    installStatus: String,
    downloadedBytes: Long,
    localPath: String?,
    sha256: String?,
    downloadedAt: Long?,
  )

  @Query("UPDATE assets SET downloadStatus = :downloadStatus, downloadedBytes = :downloadedBytes WHERE assetId = :assetId")
  suspend fun updateDownloadProgress(assetId: String, downloadStatus: String, downloadedBytes: Long)

  @Query("SELECT p.title FROM projects p INNER JOIN project_asset_refs r ON p.id = r.projectId WHERE r.assetId = :assetId")
  suspend fun getProjectTitlesUsingAsset(assetId: String): List<String>

  @Query("SELECT * FROM project_asset_refs")
  fun observeAllRefs(): Flow<List<ProjectAssetRefEntity>>

  @Insert(onConflict = OnConflictStrategy.IGNORE)
  suspend fun insertRefs(refs: List<ProjectAssetRefEntity>)
}

@Dao
interface HistoryDao {
  @Query("SELECT * FROM download_history ORDER BY timestamp DESC LIMIT 40")
  fun observeDownloadHistory(): Flow<List<DownloadHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertDownloadEvent(entry: DownloadHistoryEntity)

  @Query("SELECT * FROM export_history ORDER BY createdAt DESC LIMIT 30")
  fun observeExportHistory(): Flow<List<ExportHistoryEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExportEntry(entry: ExportHistoryEntity)

  @Query("SELECT * FROM ai_jobs ORDER BY updatedAt DESC LIMIT 40")
  fun observeAiJobs(): Flow<List<AiJobEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertAiJob(job: AiJobEntity)

  @Query("UPDATE ai_jobs SET status = :status, note = :note, updatedAt = :updatedAt WHERE jobId = :jobId")
  suspend fun updateAiJobStatus(jobId: String, status: String, note: String, updatedAt: Long = System.currentTimeMillis())

  @Query("DELETE FROM ai_jobs WHERE jobId = :jobId")
  suspend fun deleteAiJob(jobId: String)
}
