package com.kiras.vacancy.domain.cv

data class CvFile(
    val storedFileName: String,
    val displayName: String,
    val mimeType: String,
    val sizeBytes: Long
)
