package xyz.okot.uploader.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface UploadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(vararg uploads: Upload)

    @Query("DELETE FROM uploads WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("SELECT * FROM uploads ORDER BY createdAt DESC")
    fun getAllUploads(): Flow<List<Upload>>

    @Query("SELECT * FROM uploads WHERE status <> 'SUCCESS'")
    suspend fun getQueuedUploads(): List<Upload>

    @Query("UPDATE uploads SET status = :status, progress = :progress, downloadUrl = :downloadUrl, errorMessage = :errorMessage, uploadedAt = :uploadedAt WHERE id = :id")
    suspend fun updateUploadStatus(
        id: String,
        status: UploadStatus,
        progress: Int,
        downloadUrl: String? = null,
        errorMessage: String? = null,
        uploadedAt: Long? = null
    )

    // Overload for when downloadUrl and errorMessage are not being set initially, or to clear them.
    // This helps avoid issues with existing calls in UploadWorker that don't pass all nulls.
    @Query("UPDATE uploads SET status = :status, progress = :progress WHERE id = :id")
    suspend fun updateUploadStatus(id: String, status: UploadStatus, progress: Int)
}
