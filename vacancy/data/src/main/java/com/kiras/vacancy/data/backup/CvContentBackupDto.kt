package com.kiras.vacancy.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class CvContentBackupDto(
    val id: String,
    val base64: String
)
