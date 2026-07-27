package com.example.data

import android.content.Context
import android.os.Environment
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap

class DownloadRepository(private val context: Context, private val downloadDao: DownloadDao) {

    val allDownloads: Flow<List<DownloadEntity>> = downloadDao.getAllDownloads()

    // Keep track of active download jobs so we can cancel/pause them
    private val activeJobs = ConcurrentHashMap<Int, Job>()

    suspend fun insert(download: DownloadEntity): Long = withContext(Dispatchers.IO) {
        downloadDao.insertDownload(download)
    }

    suspend fun update(download: DownloadEntity) = withContext(Dispatchers.IO) {
        downloadDao.updateDownload(download)
    }

    suspend fun delete(id: Int) = withContext(Dispatchers.IO) {
        val download = downloadDao.getDownloadById(id)
        if (download != null) {
            val file = File(download.filePath)
            if (file.exists()) {
                file.delete()
            }
        }
        downloadDao.deleteDownloadById(id)
    }

    suspend fun resetInterruptedDownloads() = withContext(Dispatchers.IO) {
        downloadDao.resetInterruptedDownloads()
    }

    fun cancelDownload(id: Int) {
        activeJobs[id]?.cancel()
        activeJobs.remove(id)
    }

    fun isDownloading(id: Int): Boolean {
        return activeJobs.containsKey(id) && activeJobs[id]?.isActive == true
    }

    // Helper to request URL metadata (size, content type)
    suspend fun fetchUrlMetadata(url: String): UrlMetadata? = withContext(Dispatchers.IO) {
        try {
            val client = OkHttpClient.Builder()
                .followRedirects(true)
                .followSslRedirects(true)
                .build()
            
            val request = Request.Builder()
                .url(url)
                .head() // HEAD request to save bandwidth
                .build()
            
            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val contentLength = response.header("Content-Length")?.toLongOrNull() ?: -1L
                    val contentType = response.header("Content-Type")
                    val rawName = url.substringAfterLast("/").substringBefore("?")
                    val fileName = if (rawName.isNotBlank() && rawName.contains(".")) rawName else "video_${System.currentTimeMillis()}.mp4"
                    return@withContext UrlMetadata(
                        fileName = fileName,
                        contentLength = contentLength,
                        contentType = contentType
                    )
                }
            }
            
            // Fallback to GET if HEAD fails or is not allowed by some hosting sites
            val getRequest = Request.Builder().url(url).build()
            client.newCall(getRequest).execute().use { response ->
                val contentLength = response.body?.contentLength() ?: -1L
                val contentType = response.body?.contentType()?.toString()
                val rawName = url.substringAfterLast("/").substringBefore("?")
                val fileName = if (rawName.isNotBlank() && rawName.contains(".")) rawName else "video_${System.currentTimeMillis()}.mp4"
                return@withContext UrlMetadata(
                    fileName = fileName,
                    contentLength = contentLength,
                    contentType = contentType
                )
            }
        } catch (e: Exception) {
            Log.e("DownloadRepository", "Error fetching URL metadata: ${e.message}", e)
            null
        }
    }

    fun startDownload(id: Int, coroutineScope: kotlinx.coroutines.CoroutineScope) {
        // Cancel existing job if any
        cancelDownload(id)

        val job = coroutineScope.launch(Dispatchers.IO) {
            val download = downloadDao.getDownloadById(id) ?: return@launch
            try {
                downloadDao.updateProgress(id, "DOWNLOADING", 0, 0)
                
                val client = OkHttpClient.Builder()
                    .followRedirects(true)
                    .followSslRedirects(true)
                    .build()
                
                val request = Request.Builder()
                    .url(download.url)
                    .build()
                
                client.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw Exception("Server returned code ${response.code}")
                    }
                    
                    val body = response.body ?: throw Exception("Response body is empty")
                    val totalBytes = if (download.totalBytes > 0) download.totalBytes else body.contentLength()
                    
                    val file = File(download.filePath)
                    // Create parent directory if needed
                    file.parentFile?.mkdirs()
                    
                    val inputStream: InputStream = body.byteStream()
                    val outputStream = FileOutputStream(file)
                    
                    val buffer = ByteArray(16 * 1024) // 16 KB buffer
                    var bytesRead: Int
                    var downloadedBytes = 0L
                    
                    var lastUpdateTimestamp = System.currentTimeMillis()
                    var bytesSinceLastUpdate = 0L
                    var downloadSpeed = 0L

                    outputStream.use { out ->
                        inputStream.use { input ->
                            while (input.read(buffer).also { bytesRead = it } != -1) {
                                // Check if coroutine was cancelled or paused
                                if (!isActive) {
                                    out.close()
                                    input.close()
                                    downloadDao.updateProgress(id, "PAUSED", downloadedBytes, 0)
                                    return@launch
                                }
                                
                                out.write(buffer, 0, bytesRead)
                                downloadedBytes += bytesRead
                                bytesSinceLastUpdate += bytesRead
                                
                                val currentTime = System.currentTimeMillis()
                                val timeDiff = currentTime - lastUpdateTimestamp
                                if (timeDiff >= 800) { // Update speed and percentage every 800ms
                                    downloadSpeed = (bytesSinceLastUpdate * 1000) / timeDiff
                                    downloadDao.updateProgress(id, "DOWNLOADING", downloadedBytes, downloadSpeed)
                                    
                                    lastUpdateTimestamp = currentTime
                                    bytesSinceLastUpdate = 0
                                }
                            }
                        }
                    }
                    
                    // Completed successfully
                    val updatedDownload = download.copy(
                        status = "COMPLETED",
                        downloadedBytes = totalBytes,
                        totalBytes = totalBytes,
                        downloadSpeed = 0
                    )
                    downloadDao.updateDownload(updatedDownload)
                }
            } catch (e: Exception) {
                Log.e("DownloadRepository", "Error downloading file: ${e.message}", e)
                val currentDownload = downloadDao.getDownloadById(id)
                if (currentDownload != null) {
                    val updated = currentDownload.copy(
                        status = "FAILED",
                        downloadSpeed = 0
                    )
                    downloadDao.updateDownload(updated)
                }
            } finally {
                activeJobs.remove(id)
            }
        }
        activeJobs[id] = job
    }
}

data class UrlMetadata(
    val fileName: String,
    val contentLength: Long,
    val contentType: String?
)
