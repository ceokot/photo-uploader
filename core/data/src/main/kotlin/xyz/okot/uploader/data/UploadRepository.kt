package xyz.okot.uploader.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import xyz.okot.uploader.data.local.Upload
import xyz.okot.uploader.data.local.UploadDao

interface UploadRepository {
    fun getAllUploads(): Flow<List<Upload>>
    suspend fun addUploads(upload: List<Upload>)
    suspend fun delete(uploadId: String)
}

class DefaultUploadRepository(
    private val uploadDao: UploadDao,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
): UploadRepository {

    override fun getAllUploads(): Flow<List<Upload>> = uploadDao.getAllUploads()

    override suspend fun addUploads(upload: List<Upload>) = withContext(ioDispatcher) {
        uploadDao.insert(*upload.toTypedArray())
    }

    override suspend fun delete(uploadId: String) = withContext(ioDispatcher) {
        uploadDao.deleteById(uploadId)
    }

}
