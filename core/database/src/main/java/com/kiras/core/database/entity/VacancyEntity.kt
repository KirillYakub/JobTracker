package com.kiras.core.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vacancies",
    indices = [Index("countryCode"), Index("createdAtMillis")]
)
data class VacancyEntity(
    @PrimaryKey
    val id: String,
    val countryCode: String,
    val companyName: String,
    val positionTitle: String,
    val sourceSite: String,
    val link: String,
    @ColumnInfo(defaultValue = "0")
    val isRecruiterContact: Boolean,
    val cvStoredFileName: String,
    val cvDisplayName: String,
    val cvMimeType: String,
    val cvSizeBytes: Long,
    val appliedDateEpochDay: Long?,
    val salary: String?,
    val notes: String?,
    val isCvSent: Boolean,
    val isFirstStagePassed: Boolean,
    val isSecondStagePassed: Boolean,
    val isFinalStagePassed: Boolean,
    val hasOffer: Boolean,
    val isRejected: Boolean,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
