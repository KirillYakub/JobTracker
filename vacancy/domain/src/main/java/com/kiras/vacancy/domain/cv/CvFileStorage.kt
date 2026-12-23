package com.kiras.vacancy.domain.cv

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.Result

interface CvFileStorage {

    suspend fun saveCv(sourceUri: String): Result<CvFile, DataError.Local>

    suspend fun saveCvBytes(bytes: ByteArray, displayName: String, mimeType: String): Result<CvFile, DataError.Local>

    suspend fun readCvBytes(storedFileName: String): Result<ByteArray, DataError.Local>

    suspend fun deleteCv(storedFileName: String)

    suspend fun deleteFilesExcept(storedFileNames: Set<String>)

    suspend fun getCvUri(cv: CvFile): Result<String, DataError.Local>
}
