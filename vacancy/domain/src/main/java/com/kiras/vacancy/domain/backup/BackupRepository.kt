package com.kiras.vacancy.domain.backup

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.Result
import com.kiras.vacancy.domain.export.ExportedFile

interface BackupRepository {

    suspend fun exportBackup(): Result<ExportedFile, DataError.Local>

    suspend fun importBackup(sourceUri: String): Result<BackupImportResult, DataError.Local>
}
