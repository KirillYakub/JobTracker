package com.kiras.tasks.presentation.fakes

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.tasks.domain.backup.TaskBackupRepository

class FakeTaskBackupRepository : TaskBackupRepository {

    val exportedUris = mutableListOf<String>()

    override suspend fun exportTasks(targetUri: String): EmptyResult<DataError.Local> {
        exportedUris += targetUri
        return Result.Success(Unit)
    }

    override suspend fun importTasks(sourceUri: String): Result<Int, DataError.Local> = Result.Success(0)
}
