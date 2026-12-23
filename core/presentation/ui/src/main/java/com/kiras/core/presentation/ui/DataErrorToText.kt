package com.kiras.core.presentation.ui

import com.kiras.core.domain.util.DataError

fun DataError.asUiText(): UiText {
    return when (this) {
        is DataError.Local -> when (this) {
            DataError.Local.DISK_FULL -> UiText.StringResource(R.string.error_disk_full)
            DataError.Local.FILE_NOT_FOUND -> UiText.StringResource(R.string.error_file_not_found)
            DataError.Local.FILE_TOO_LARGE -> UiText.StringResource(R.string.error_file_too_large)
            DataError.Local.FILE_ACCESS_FAILED -> UiText.StringResource(R.string.error_file_access_failed)
            DataError.Local.UNSUPPORTED_FILE_TYPE -> UiText.StringResource(R.string.error_unsupported_file_type)
            DataError.Local.INVALID_BACKUP_FILE -> UiText.StringResource(R.string.error_invalid_backup_file)
        }
    }
}
