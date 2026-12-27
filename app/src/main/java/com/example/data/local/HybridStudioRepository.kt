package com.example.data.local

import com.example.data.assets.AssetSeedCatalog
import com.example.data.assets.AssetStatusConstants
import com.example.data.download.AssetDownloadManager
import com.example.data.download.DownloadOutcome
import kotlinx.coroutines.flow.Flow

/**
 * Single offline-first repository uniting Room persistence with the real OkHttp AssetDownloadManager.
 */
class HybridStudioRepository(
  private val db: MovmentraDatabase,
  private val downloadManager: AssetDownloadManager,
) {
  private val projectDao = db.projectDao()
  private val timelineDao = db.timelineDao()
  private val assetDao = db.assetDao()
  private val historyDao = db.historyDao()

  val projects: Flow<List<ProjectEntity>> = projectDao.observeProjects()
  val assets: Flow<List<AssetRecordEntity>> = assetDao.observeAssets()
  val assetRefs: Flow<List<ProjectAssetRefEntity>> = assetDao.observeAllRefs()
  val settings: Flow<StudioSettingsEntity?> = projectDao.observeSettings()
  val downloadHistory: Flow<List<DownloadHistoryEntity>> = historyDao.observeDownloadHistory()
  val exportHistory: Flow<List<ExportHistoryEntity>> = historyDao.observeExportHistory()
  val aiJobs: Flow<List<AiJobEntity>> = historyDao.observeAiJobs()

  fun observeTracks(projectId: String): Flow<List<TimelineTrackEntity>> = projectDao.observeTracks(projectId)

  suspend fun seedIfNeeded() {
    if (projectDao.countProjects() == 0) {
      projectDao.upsertProjects(AssetSeedCatalog.starterProjects())
    }
    if (projectDao.countTracks() == 0) {
      projectDao.upsertTracks(AssetSeedCatalog.starterTracks())
    }
    if (assetDao.countAssets() == 0) {
      assetDao.upsertAssets(AssetSeedCatalog.starterAssets())
    }
    assetDao.insertRefs(AssetSeedCatalog.starterProjectRefs())
  }

  suspend fun saveSettings(settings: StudioSettingsEntity) {
    projectDao.upsertSettings(settings.copy(updatedAt = System.currentTimeMillis()))
  }

  suspend fun createBlankProject(title: String, resolution: String, fps: String, codec: String): ProjectEntity {
    val id = "proj_${System.currentTimeMillis()}"
    val entity = ProjectEntity(
      id = id,
      title = title,
      durationMs = 0L,
      durationLabel = "00:00",
      formatLabel = "9:16 · $resolution",
      aspectRatio = "9:16",
      resolution = resolution,
      fps = fps,
      codec = codec,
      trackCount = 1,
      statusLabel = "Saved Offline",
      thumbnailKey = "preview_frame",
      accentColorHex = 0xFFE0282EL,
      isAutosaved = true,
      recoveryPending = false,
    )
    projectDao.upsertProject(entity)
    projectDao.upsertTracks(
      listOf(
        TimelineTrackEntity(
          trackId = "${id}_vid",
          projectId = id,
          kindName = "VIDEO",
          clipLabel = "Empty Video Lane",
          startFraction = 0.0f,
          widthFraction = 0.35f,
          isLocked = false,
          isMuted = false,
          orderIndex = 0,
        ),
      ),
    )
    return entity
  }

  suspend fun markRecoveryPending(projectId: String, pending: Boolean) {
    projectDao.setRecoveryPending(projectId, pending)
  }

  suspend fun setTrackLocked(trackId: String, locked: Boolean) {
    projectDao.setTrackLocked(trackId, locked)
  }

  suspend fun setTrackMuted(trackId: String, muted: Boolean) {
    projectDao.setTrackMuted(trackId, muted)
  }

  suspend fun loadTimelineDocument(
    projectId: String,
    fps: Int = 30,
  ): com.example.editor.timeline.TimelineDocument {
    val dbTracks = timelineDao.getTracksForProject(projectId)
    val tracks = if (dbTracks.isNotEmpty()) {
      dbTracks.map { e ->
        val t = when (e.kindName) {
          "OVERLAY" -> com.example.editor.timeline.TimelineTrackType.OVERLAY
          "AUDIO", "NARRATION_PRIMARY", "NARRATION_SECONDARY" -> com.example.editor.timeline.TimelineTrackType.AUDIO
          "MUSIC" -> com.example.editor.timeline.TimelineTrackType.MUSIC
          "CAPTION", "CAPTIONS" -> com.example.editor.timeline.TimelineTrackType.CAPTION
          "EFFECT", "EFFECTS" -> com.example.editor.timeline.TimelineTrackType.EFFECT
          else -> com.example.editor.timeline.TimelineTrackType.VIDEO
        }
        com.example.editor.timeline.TimelineTrackModel(
          id = e.trackId,
          projectId = e.projectId,
          type = t,
          name = e.clipLabel.ifBlank { t.label },
          orderIndex = e.orderIndex,
          isLocked = e.isLocked,
          isVisible = e.isVisible,
          isMuted = e.isMuted,
        )
      }
    } else {
      listOf(
        com.example.editor.timeline.TimelineTrackModel(
          id = "${projectId}_v1",
          projectId = projectId,
          type = com.example.editor.timeline.TimelineTrackType.VIDEO,
          name = "Video 1",
          orderIndex = 0,
        ),
        com.example.editor.timeline.TimelineTrackModel(
          id = "${projectId}_ov1",
          projectId = projectId,
          type = com.example.editor.timeline.TimelineTrackType.OVERLAY,
          name = "Overlay",
          orderIndex = 1,
        ),
        com.example.editor.timeline.TimelineTrackModel(
          id = "${projectId}_a1",
          projectId = projectId,
          type = com.example.editor.timeline.TimelineTrackType.AUDIO,
          name = "Narration",
          orderIndex = 2,
        ),
        com.example.editor.timeline.TimelineTrackModel(
          id = "${projectId}_m1",
          projectId = projectId,
          type = com.example.editor.timeline.TimelineTrackType.MUSIC,
          name = "Music",
          orderIndex = 3,
        ),
        com.example.editor.timeline.TimelineTrackModel(
          id = "${projectId}_c1",
          projectId = projectId,
          type = com.example.editor.timeline.TimelineTrackType.CAPTION,
          name = "Captions",
          orderIndex = 4,
        ),
        com.example.editor.timeline.TimelineTrackModel(
          id = "${projectId}_fx1",
          projectId = projectId,
          type = com.example.editor.timeline.TimelineTrackType.EFFECT,
          name = "Effects",
          orderIndex = 5,
        ),
      )
    }

    val clips = timelineDao.getClipsForProject(projectId).map { e ->
      val peaks = if (e.waveformCsv.isBlank()) emptyList()
      else e.waveformCsv.split(',').mapNotNull { it.toFloatOrNull() }
      com.example.editor.timeline.TimelineClipModel(
        id = e.clipId,
        trackId = e.trackId,
        label = e.label,
        mediaUri = e.mediaUri,
        mimeType = e.mimeType,
        sourceDurationMs = e.sourceDurationMs,
        sourceInMs = e.sourceInMs,
        sourceOutMs = e.sourceOutMs,
        timelineStartMs = e.timelineStartMs,
        speed = e.speed,
        hasAudio = e.hasAudio,
        isMuted = e.isMuted,
        colorHex = e.colorHex,
        waveformPeaks = peaks,
      )
    }

    val markers = timelineDao.getMarkersForProject(projectId).map { m ->
      com.example.editor.timeline.TimelineMarkerModel(
        id = m.markerId,
        timeMs = m.timeMs,
        label = m.label,
        colorHex = m.colorHex,
      )
    }

    return com.example.editor.timeline.TimelineDocument(
      projectId = projectId,
      fps = fps,
      tracks = tracks,
      clips = clips,
      markers = markers,
    )
  }

  suspend fun saveTimelineDocument(doc: com.example.editor.timeline.TimelineDocument) {
    timelineDao.deleteTracksForProject(doc.projectId)
    timelineDao.deleteClipsForProject(doc.projectId)
    timelineDao.deleteMarkersForProject(doc.projectId)

    timelineDao.insertTracks(
      doc.tracks.mapIndexed { idx, t ->
        TimelineTrackEntity(
          trackId = t.id,
          projectId = doc.projectId,
          kindName = t.type.name,
          clipLabel = t.name,
          startFraction = 0f,
          widthFraction = 1f,
          isLocked = t.isLocked,
          isMuted = t.isMuted,
          orderIndex = idx,
          isVisible = t.isVisible,
        )
      },
    )

    timelineDao.insertClips(
      doc.clips.map { c ->
        TimelineClipEntity(
          clipId = c.id,
          projectId = doc.projectId,
          trackId = c.trackId,
          label = c.label,
          mediaUri = c.mediaUri,
          mimeType = c.mimeType,
          sourceDurationMs = c.sourceDurationMs,
          sourceInMs = c.sourceInMs,
          sourceOutMs = c.sourceOutMs,
          timelineStartMs = c.timelineStartMs,
          speed = c.safeSpeed,
          hasAudio = c.hasAudio,
          isMuted = c.isMuted,
          colorHex = c.colorHex,
          waveformCsv = c.waveformPeaks.joinToString(",") {
            String.format(java.util.Locale.US, "%.2f", it)
          },
        )
      },
    )

    timelineDao.insertMarkers(
      doc.markers.map { m ->
        TimelineMarkerEntity(
          markerId = m.id,
          projectId = doc.projectId,
          timeMs = m.timeMs,
          label = m.label,
          colorHex = m.colorHex,
        )
      },
    )
  }

  suspend fun getProjectTitlesUsingAsset(assetId: String): List<String> =
    assetDao.getProjectTitlesUsingAsset(assetId)

  suspend fun downloadOrResumeAsset(assetId: String): DownloadOutcome {
    val asset = assetDao.getAsset(assetId)
      ?: return DownloadOutcome.Failed("Asset record not found in local database.")
    if (asset.isBundled) {
      return DownloadOutcome.Failed("Bundled assets are already installed offline.")
    }
    if (asset.remoteUrl.isNullOrBlank()) {
      assetDao.updateDownloadProgress(assetId, AssetStatusConstants.DL_REMOTE_REQUIRED, 0L)
      historyDao.insertDownloadEvent(
        DownloadHistoryEntity(
          assetId = asset.assetId,
          assetName = asset.name,
          event = "REMOTE_REQUIRED",
          bytesTransferred = 0L,
          errorMessage = "Configure HTTPS CDN host URL to download this pack.",
        ),
      )
      return DownloadOutcome.Failed("Remote HTTPS asset URL is not configured for ${asset.name}.")
    }

    assetDao.updateDownloadProgress(assetId, AssetStatusConstants.DL_DOWNLOADING, asset.downloadedBytes)
    val outcome = downloadManager.download(
      assetId = asset.assetId,
      categoryName = asset.categoryName,
      remoteUrl = asset.remoteUrl,
      expectedSizeBytes = asset.sizeBytes,
      expectedSha256 = asset.sha256,
      onProgress = { written, _ ->
        // Fine-grained updates handled on caller coroutine / state where desired
      },
    )

    when (outcome) {
      is DownloadOutcome.Installed -> {
        assetDao.updateAssetState(
          assetId = asset.assetId,
          downloadStatus = AssetStatusConstants.DL_COMPLETED,
          installStatus = AssetStatusConstants.INSTALL_INSTALLED,
          downloadedBytes = outcome.bytesWritten,
          localPath = outcome.localPath,
          sha256 = outcome.sha256,
          downloadedAt = System.currentTimeMillis(),
        )
        historyDao.insertDownloadEvent(
          DownloadHistoryEntity(
            assetId = asset.assetId,
            assetName = asset.name,
            event = "INSTALLED",
            bytesTransferred = outcome.bytesWritten,
          ),
        )
      }
      is DownloadOutcome.Paused -> {
        assetDao.updateDownloadProgress(asset.assetId, AssetStatusConstants.DL_PAUSED, outcome.bytesSoFar)
        historyDao.insertDownloadEvent(
          DownloadHistoryEntity(
            assetId = asset.assetId,
            assetName = asset.name,
            event = "PAUSED",
            bytesTransferred = outcome.bytesSoFar,
          ),
        )
      }
      DownloadOutcome.Cancelled -> {
        assetDao.updateDownloadProgress(asset.assetId, AssetStatusConstants.DL_NOT_DOWNLOADED, 0L)
        historyDao.insertDownloadEvent(
          DownloadHistoryEntity(
            assetId = asset.assetId,
            assetName = asset.name,
            event = "CANCELLED",
            bytesTransferred = 0L,
          ),
        )
      }
      is DownloadOutcome.Failed -> {
        assetDao.updateDownloadProgress(asset.assetId, AssetStatusConstants.DL_FAILED, asset.downloadedBytes)
        historyDao.insertDownloadEvent(
          DownloadHistoryEntity(
            assetId = asset.assetId,
            assetName = asset.name,
            event = "FAILED",
            bytesTransferred = asset.downloadedBytes,
            errorMessage = outcome.reason,
          ),
        )
      }
    }
    return outcome
  }

  fun pauseDownload(assetId: String) = downloadManager.pause(assetId)

  fun cancelDownload(assetId: String) = downloadManager.cancel(assetId)

  suspend fun deleteDownloadedAsset(assetId: String): Boolean {
    val asset = assetDao.getAsset(assetId) ?: return false
    if (asset.isBundled) return false
    downloadManager.deleteAssetFile(asset.localPath, asset.assetId, asset.categoryName)
    assetDao.updateAssetState(
      assetId = asset.assetId,
      downloadStatus = if (asset.remoteUrl.isNullOrBlank()) {
        AssetStatusConstants.DL_REMOTE_REQUIRED
      } else {
        AssetStatusConstants.DL_NOT_DOWNLOADED
      },
      installStatus = AssetStatusConstants.INSTALL_REMOVED,
      downloadedBytes = 0L,
      localPath = null,
      sha256 = asset.sha256,
      downloadedAt = null,
    )
    historyDao.insertDownloadEvent(
      DownloadHistoryEntity(
        assetId = asset.assetId,
        assetName = asset.name,
        event = "DELETED",
        bytesTransferred = 0L,
      ),
    )
    return true
  }

  suspend fun verifyAssetInstallation(assetId: String): Boolean {
    val asset = assetDao.getAsset(assetId) ?: return false
    return if (asset.isBundled) true
    else downloadManager.verifyInstalled(asset.localPath, asset.sha256)
  }

  suspend fun queueAiJob(
    projectId: String,
    toolId: Int,
    toolName: String,
    routingMode: String,
    isOnline: Boolean,
  ): AiJobEntity {
    val status = if (isOnline) "AWAITING_CLOUD_BACKEND" else "QUEUED_OFFLINE"
    val note = if (isOnline) {
      "Firebase AI Logic (Gemini) provisioning runs in Phase 6 — job saved locally."
    } else {
      "Saved offline. Retry once internet connectivity returns."
    }
    val job = AiJobEntity(
      jobId = "job_${System.currentTimeMillis()}",
      projectId = projectId,
      toolId = toolId,
      toolName = toolName,
      processingMode = routingMode,
      status = status,
      note = note,
    )
    historyDao.upsertAiJob(job)
    return job
  }

  suspend fun removeAiJob(jobId: String) {
    historyDao.deleteAiJob(jobId)
  }
}
