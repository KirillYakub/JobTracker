package com.kiras.vacancy.presentation.fakes

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.Result
import com.kiras.vacancy.domain.backup.BackupImportResult
import com.kiras.vacancy.domain.backup.BackupRepository
import com.kiras.vacancy.domain.export.ExportedFile

class FakeBackupRepository : BackupRepository {

    var exportResult: Result<ExportedFile, DataError.Local> = Result.Success(
        ExportedFile(uri = "content://downloads/2", fileName = "JobTracker_backup.json", mimeType = "application/json")
    )
    var importResult: Result<BackupImportResult, DataError.Local> = Result.Success(
        BackupImportResult(importedVacancies = 3, upToDateVacancies = 1)
    )
    val importedUris = mutableListOf<String>()

    override suspend fun exportBackup(): Result<ExportedFile, DataError.Local> = exportResult

    override suspend fun importBackup(sourceUri: String): Result<BackupImportResult, DataError.Local> {
        importedUris += sourceUri
        return importResult
    }
}
