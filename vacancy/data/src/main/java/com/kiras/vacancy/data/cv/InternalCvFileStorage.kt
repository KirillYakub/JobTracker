package com.kiras.vacancy.data.cv

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.Result
import com.kiras.vacancy.data.VacancyFileProvider
import com.kiras.vacancy.domain.cv.CvFile
import com.kiras.vacancy.domain.cv.CvFileStorage
import com.kiras.vacancy.domain.cv.CvMimeTypes
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.util.UUID

class InternalCvFileStorage(
    private val context: Context
) : CvFileStorage {

    private val cvDirectory: File
        get() = File(context.filesDir, CV_DIRECTORY)

    override suspend fun saveCv(sourceUri: String): Result<CvFile, DataError.Local> {
        return withContext(Dispatchers.IO) {
            val uri = sourceUri.toUri()
            cvDirectory.mkdirs()
            try {
                val mimeType = context.contentResolver.getType(uri)
                val extension = extensionFor(mimeType)
                if (mimeType == null || extension == null) {
                    return@withContext Result.Error(DataError.Local.UNSUPPORTED_FILE_TYPE)
                }
                val (displayName, declaredSize) = queryNameAndSize(uri)
                if (declaredSize != null && declaredSize > MAX_CV_SIZE_BYTES) {
                    return@withContext Result.Error(DataError.Local.FILE_TOO_LARGE)
                }
                if (declaredSize != null && cvDirectory.usableSpace < declaredSize) {
                    return@withContext Result.Error(DataError.Local.DISK_FULL)
                }
                val storedFileName = "${UUID.randomUUID()}.$extension"
                val file = File(cvDirectory, storedFileName)
                val input = context.contentResolver.openInputStream(uri)
                    ?: return@withContext Result.Error(DataError.Local.FILE_NOT_FOUND)
                val isWithinLimit = input.use { source ->
                    file.outputStream().use { destination -> copyWithLimit(source, destination) }
                }
                if (!isWithinLimit) {
                    file.delete()
                    return@withContext Result.Error(DataError.Local.FILE_TOO_LARGE)
                }
                Result.Success(
                    CvFile(
                        storedFileName = storedFileName,
                        displayName = displayName ?: storedFileName,
                        mimeType = mimeType,
                        sizeBytes = file.length()
                    )
                )
            } catch (e: FileNotFoundException) {
                Result.Error(DataError.Local.FILE_NOT_FOUND)
            } catch (e: SecurityException) {
                Result.Error(DataError.Local.FILE_ACCESS_FAILED)
            } catch (e: IOException) {
                if (cvDirectory.usableSpace == 0L) {
                    Result.Error(DataError.Local.DISK_FULL)
                } else {
                    Result.Error(DataError.Local.FILE_ACCESS_FAILED)
                }
            }
        }
    }

    override suspend fun saveCvBytes(bytes: ByteArray, displayName: String, mimeType: String): Result<CvFile, DataError.Local> {
        return withContext(Dispatchers.IO) {
            val extension = extensionFor(mimeType)
                ?: return@withContext Result.Error(DataError.Local.UNSUPPORTED_FILE_TYPE)
            if (bytes.size > MAX_CV_SIZE_BYTES) {
                return@withContext Result.Error(DataError.Local.FILE_TOO_LARGE)
            }
            cvDirectory.mkdirs()
            if (cvDirectory.usableSpace < bytes.size) {
                return@withContext Result.Error(DataError.Local.DISK_FULL)
            }
            val storedFileName = "${UUID.randomUUID()}.$extension"
            val file = File(cvDirectory, storedFileName)
            try {
                file.writeBytes(bytes)
                Result.Success(
                    CvFile(
                        storedFileName = storedFileName,
                        displayName = displayName,
                        mimeType = mimeType,
                        sizeBytes = bytes.size.toLong()
                    )
                )
            } catch (e: IOException) {
                file.delete()
                if (cvDirectory.usableSpace == 0L) {
                    Result.Error(DataError.Local.DISK_FULL)
                } else {
                    Result.Error(DataError.Local.FILE_ACCESS_FAILED)
                }
            }
        }
    }

    override suspend fun readCvBytes(storedFileName: String): Result<ByteArray, DataError.Local> {
        return withContext(Dispatchers.IO) {
            val file = File(cvDirectory, storedFileName)
            if (!file.isFile) {
                return@withContext Result.Error(DataError.Local.FILE_NOT_FOUND)
            }
            try {
                Result.Success(file.readBytes())
            } catch (e: IOException) {
                Result.Error(DataError.Local.FILE_ACCESS_FAILED)
            }
        }
    }

    override suspend fun deleteCv(storedFileName: String) {
        withContext(Dispatchers.IO) {
            File(cvDirectory, storedFileName).delete()
        }
    }

    override suspend fun deleteFilesExcept(storedFileNames: Set<String>) {
        withContext(Dispatchers.IO) {
            val deleteBefore = System.currentTimeMillis() - UNUSED_FILE_MIN_AGE_MILLIS
            cvDirectory.listFiles()
                ?.filter { it.name !in storedFileNames && it.lastModified() < deleteBefore }
                ?.forEach { it.delete() }
        }
    }

    override suspend fun getCvUri(cv: CvFile): Result<String, DataError.Local> {
        return withContext(Dispatchers.IO) {
            val file = File(cvDirectory, cv.storedFileName)
            if (!file.exists()) {
                return@withContext Result.Error(DataError.Local.FILE_NOT_FOUND)
            }
            val authority = context.packageName + VacancyFileProvider.AUTHORITY_SUFFIX
            Result.Success(FileProvider.getUriForFile(context, authority, file, cv.displayName).toString())
        }
    }

    private fun extensionFor(mimeType: String?): String? {
        return when (mimeType) {
            CvMimeTypes.PDF -> "pdf"
            CvMimeTypes.DOC -> "doc"
            CvMimeTypes.DOCX -> "docx"
            else -> null
        }
    }

    private fun queryNameAndSize(uri: Uri): Pair<String?, Long?> {
        val projection = arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        context.contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val name = if (cursor.isNull(0)) null else cursor.getString(0)
                val size = if (cursor.isNull(1)) null else cursor.getLong(1)
                return name to size
            }
        }
        return null to null
    }

    private fun copyWithLimit(source: InputStream, destination: OutputStream): Boolean {
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var copiedBytes = 0L
        while (true) {
            val read = source.read(buffer)
            if (read == -1) return true
            copiedBytes += read
            if (copiedBytes > MAX_CV_SIZE_BYTES) return false
            destination.write(buffer, 0, read)
        }
    }

    private companion object {
        const val CV_DIRECTORY = "cvs"
        const val MAX_CV_SIZE_BYTES = 20L * 1024 * 1024
        const val UNUSED_FILE_MIN_AGE_MILLIS = 24L * 60 * 60 * 1000
    }
}
