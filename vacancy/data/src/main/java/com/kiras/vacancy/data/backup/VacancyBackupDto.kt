package com.kiras.vacancy.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class VacancyBackupDto(
    val id: String,
    val countryCode: String,
    val companyName: String,
    val positionTitle: String,
    val sourceSite: String,
    val link: String,
    val isRecruiterContact: Boolean = false,
    val cvStoredFileName: String,
    val cvDisplayName: String,
    val cvMimeType: String,
    val cvSizeBytes: Long,
    val cvContentId: String? = null,
    val appliedDateEpochDay: Long? = null,
    val salary: String? = null,
    val notes: String? = null,
    val isCvSent: Boolean = false,
    val isFirstStagePassed: Boolean = false,
    val isSecondStagePassed: Boolean = false,
    val isFinalStagePassed: Boolean = false,
    val hasOffer: Boolean = false,
    val isRejected: Boolean = false,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
