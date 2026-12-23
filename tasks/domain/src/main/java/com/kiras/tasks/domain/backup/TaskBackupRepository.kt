package com.kiras.tasks.domain.backup

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result

interface TaskBackupRepository {

    suspend fun exportTasks(targetUri: String): EmptyResult<DataError.Local>

    suspend fun importTasks(sourceUri: String): Result<Int, DataError.Local>
}
