package com.example.data.download

import com.example.data.storage.StorageAnalyzer
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.OkHttpClient
import okhttp3.Request

sealed interface DownloadOutcome {
  data class Installed(
    val localPath: String,
    val bytesWritten: Long,
    val sha256: String,
  ) : DownloadOutcome

  data class Paused(val bytesSoFar: Long) : DownloadOutcome
  data object Cancelled : DownloadOutcome
  data class Failed(val reason: String) : DownloadOutcome
}

/**
 * Real OkHttp HTTP Range-resumable asset downloader writing strictly to app-private storage
 * with SHA-256 verification and atomic rename upon completion.
 * Zero simulated progress, zero fake success, zero executable code loading.
 */
class AssetDownloadManager(
  private val storageAnalyzer: StorageAnalyzer,
  private val httpClient: OkHttpClient = OkHttpClient.Builder().build(),
) {
  private val activeCalls = ConcurrentHashMap<String, Call>()
  private val pausedIds = ConcurrentHashMap.newKeySet<String>()
  private val cancelledIds = ConcurrentHashMap.newKeySet<String>()

  suspend fun download(
    assetId: String,
    categoryName: String,
    remoteUrl: String?,
    expectedSizeBytes: Long,
    expectedSha256: String?,
    onProgress: (downloadedBytes: Long, totalBytes: Long) -> Unit,
  ): DownloadOutcome = withContext(Dispatchers.IO) {
    if (remoteUrl.isNullOrBlank()) {
      return@withContext DownloadOutcome.Failed("No remote asset host URL configured for this pack.")
    }
    if (!remoteUrl.startsWith("https://")) {
      return@withContext DownloadOutcome.Failed("Only HTTPS asset URLs are permitted.")
    }
    if (expectedSizeBytes > 0L && !storageAnalyzer.hasEnoughSpace(expectedSizeBytes)) {
      return@withContext DownloadOutcome.Failed("Insufficient device storage for this download.")
    }

    pausedIds.remove(assetId)
    cancelledIds.remove(assetId)

    val targetDir = storageAnalyzer.directoryForAssetCategory(categoryName)
    val finalFile = File(targetDir, "${assetId}.pack")
    val partFile = File(targetDir, "${assetId}.pack.part")

    val existingBytes = if (partFile.exists()) partFile.length() else 0L
    val requestBuilder = Request.Builder().url(remoteUrl)
    if (existingBytes > 0L) {
      requestBuilder.addHeader("Range", "bytes=$existingBytes-")
    }

    val call = httpClient.newCall(requestBuilder.build())
    activeCalls[assetId] = call

    try {
      call.execute().use { response ->
        if (!response.isSuccessful && response.code != 206) {
          return@withContext DownloadOutcome.Failed("Server returned HTTP ${response.code}.")
        }
        val body = response.body ?: return@withContext DownloadOutcome.Failed("Empty server response.")

        val append = response.code == 206 && existingBytes > 0L
        val contentLength = body.contentLength()
        val totalBytes = when {
          contentLength > 0L && append -> existingBytes + contentLength
          contentLength > 0L -> contentLength
          expectedSizeBytes > 0L -> expectedSizeBytes
          else -> -1L
        }

        var written = if (append) existingBytes else 0L
        body.byteStream().use { input ->
          FileOutputStream(partFile, append).use { output ->
            val buffer = ByteArray(16 * 1024)
            while (true) {
              if (cancelledIds.contains(assetId)) {
                output.flush()
                partFile.delete()
                return@withContext DownloadOutcome.Cancelled
              }
              if (pausedIds.contains(assetId)) {
                output.flush()
                return@withContext DownloadOutcome.Paused(written)
              }
              val read = input.read(buffer)
              if (read == -1) break
              output.write(buffer, 0, read)
              written += read
              onProgress(written, totalBytes)
            }
            output.flush()
          }
        }

        val computedHash = sha256Of(partFile)
        if (!expectedSha256.isNullOrBlank() && !computedHash.equals(expectedSha256, ignoreCase = true)) {
          partFile.delete()
          return@withContext DownloadOutcome.Failed("Installation verification failed (SHA-256 mismatch).")
        }

        if (finalFile.exists()) finalFile.delete()
        if (!partFile.renameTo(finalFile)) {
          return@withContext DownloadOutcome.Failed("Could not finalize asset file in storage.")
        }

        DownloadOutcome.Installed(
          localPath = finalFile.absolutePath,
          bytesWritten = written,
          sha256 = computedHash,
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: IOException) {
      when {
        cancelledIds.contains(assetId) -> {
          partFile.delete()
          DownloadOutcome.Cancelled
        }
        pausedIds.contains(assetId) -> DownloadOutcome.Paused(if (partFile.exists()) partFile.length() else existingBytes)
        else -> DownloadOutcome.Failed(e.localizedMessage ?: "Network interrupted during download.")
      }
    } finally {
      activeCalls.remove(assetId)
      pausedIds.remove(assetId)
      cancelledIds.remove(assetId)
    }
  }

  fun pause(assetId: String) {
    pausedIds.add(assetId)
    activeCalls[assetId]?.cancel()
  }

  fun cancel(assetId: String) {
    cancelledIds.add(assetId)
    activeCalls[assetId]?.cancel()
  }

  fun deleteAssetFile(localPath: String?, assetId: String, categoryName: String) {
    if (!localPath.isNullOrBlank()) {
      val f = File(localPath)
      if (f.exists()) f.delete()
    }
    val dir = storageAnalyzer.directoryForAssetCategory(categoryName)
    File(dir, "${assetId}.pack").takeIf { it.exists() }?.delete()
    File(dir, "${assetId}.pack.part").takeIf { it.exists() }?.delete()
  }

  fun verifyInstalled(localPath: String?, expectedSha256: String?): Boolean {
    if (localPath.isNullOrBlank()) return false
    val file = File(localPath)
    if (!file.exists() || !file.isFile || file.length() <= 0L) return false
    if (expectedSha256.isNullOrBlank()) return true
    return sha256Of(file).equals(expectedSha256, ignoreCase = true)
  }

  private fun sha256Of(file: File): String {
    val digest = MessageDigest.getInstance("SHA-256")
    file.inputStream().use { input ->
      val buf = ByteArray(16 * 1024)
      while (true) {
        val read = input.read(buf)
        if (read == -1) break
        digest.update(buf, 0, read)
      }
    }
    return digest.digest().joinToString("") { "%02x".format(it) }
  }
}
