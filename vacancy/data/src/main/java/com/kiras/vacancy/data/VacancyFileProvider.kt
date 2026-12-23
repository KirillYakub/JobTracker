package com.kiras.vacancy.data

import androidx.core.content.FileProvider

class VacancyFileProvider : FileProvider() {

    companion object {
        const val AUTHORITY_SUFFIX = ".vacancy_file_provider"
    }
}
