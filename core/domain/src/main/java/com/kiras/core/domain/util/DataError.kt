package com.kiras.core.domain.util

sealed interface DataError : Error {

    enum class Local : DataError {
        DISK_FULL,
        FILE_NOT_FOUND,
        FILE_TOO_LARGE,
        FILE_ACCESS_FAILED,
        UNSUPPORTED_FILE_TYPE,
        INVALID_BACKUP_FILE
    }
}
