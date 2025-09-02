package xyz.okot.uploader.data

import kotlinx.coroutines.flow.Flow
import xyz.okot.uploader.data.local.Upload
import xyz.okot.uploader.data.local.UploadDao

interface UploadRepository {
    fun getAllUploads(): Flow<List<Upload>>
    suspend fun addUploads(upload: List<Upload>)
    suspend fun delete(uploadId: String)
}

class DefaultUploadRepository(private val uploadDao: UploadDao): UploadRepository {

    override fun getAllUploads(): Flow<List<Upload>> = uploadDao.getAllUploads()

    override suspend fun addUploads(upload: List<Upload>) {
        uploadDao.insert(*upload.toTypedArray())
    }

    override suspend fun delete(uploadId: String) {
        uploadDao.deleteById(uploadId)
    }

}
