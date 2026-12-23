package com.kiras.vacancy.presentation.fakes

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.Result
import com.kiras.vacancy.domain.cv.CvFile
import com.kiras.vacancy.domain.cv.CvFileStorage
import com.kiras.vacancy.presentation.testutil.testCvFile

class FakeCvFileStorage : CvFileStorage {

    var saveResult: Result<CvFile, DataError.Local> = Result.Success(testCvFile("picked.pdf"))
    var uriResult: Result<String, DataError.Local> = Result.Success("content://cv/1")
    val savedSourceUris = mutableListOf<String>()

    override suspend fun saveCv(sourceUri: String): Result<CvFile, DataError.Local> {
        savedSourceUris += sourceUri
        return saveResult
    }

    override suspend fun saveCvBytes(bytes: ByteArray, displayName: String, mimeType: String): Result<CvFile, DataError.Local> {
        return saveResult
    }

    override suspend fun readCvBytes(storedFileName: String): Result<ByteArray, DataError.Local> {
        return Result.Error(DataError.Local.FILE_NOT_FOUND)
    }

    override suspend fun deleteCv(storedFileName: String) = Unit

    override suspend fun deleteFilesExcept(storedFileNames: Set<String>) = Unit

    override suspend fun getCvUri(cv: CvFile): Result<String, DataError.Local> = uriResult
}
