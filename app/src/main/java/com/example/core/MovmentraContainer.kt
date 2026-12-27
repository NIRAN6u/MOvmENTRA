package com.example.core

import android.content.Context
import com.example.core.network.NetworkMonitor
import com.example.data.download.AssetDownloadManager
import com.example.data.local.HybridStudioRepository
import com.example.data.local.MovmentraDatabase
import com.example.data.storage.StorageAnalyzer

/**
 * Lightweight manual dependency container (no Hilt bloat) scoped to applicationContext.
 */
class MovmentraContainer(context: Context) {
  private val appContext = context.applicationContext

  val networkMonitor: NetworkMonitor = NetworkMonitor(appContext)
  val storageAnalyzer: StorageAnalyzer = StorageAnalyzer(appContext).also { it.ensureDirectories() }
  val mediaAnalyzer: com.example.editor.media.LocalMediaAnalyzer =
    com.example.editor.media.LocalMediaAnalyzer(appContext)
  val database: MovmentraDatabase = MovmentraDatabase.getInstance(appContext)
  val downloadManager: AssetDownloadManager = AssetDownloadManager(storageAnalyzer)
  val repository: HybridStudioRepository = HybridStudioRepository(database, downloadManager)
}
