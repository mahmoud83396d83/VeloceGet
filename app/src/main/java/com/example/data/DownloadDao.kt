package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DownloadDao {
    @Query("SELECT * FROM downloads ORDER BY timestamp DESC")
    fun getAllDownloads(): Flow<List<DownloadEntity>>

    @Query("SELECT * FROM downloads WHERE id = :id")
    suspend fun getDownloadById(id: Int): DownloadEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDownload(download: DownloadEntity): Long

    @Update
    suspend fun updateDownload(download: DownloadEntity)

    @Query("DELETE FROM downloads WHERE id = :id")
    suspend fun deleteDownloadById(id: Int)

    @Query("UPDATE downloads SET status = :status, downloadedBytes = :downloaded, downloadSpeed = :speed WHERE id = :id")
    suspend fun updateProgress(id: Int, status: String, downloaded: Long, speed: Long)

    @Query("UPDATE downloads SET status = 'FAILED', downloadSpeed = 0 WHERE status = 'DOWNLOADING'")
    suspend fun resetInterruptedDownloads()
}
