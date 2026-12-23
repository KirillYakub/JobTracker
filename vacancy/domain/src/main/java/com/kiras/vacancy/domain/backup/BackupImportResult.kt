package com.kiras.vacancy.domain.backup

data class BackupImportResult(
    val importedVacancies: Int,
    val upToDateVacancies: Int
)
