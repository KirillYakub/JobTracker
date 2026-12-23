package com.kiras.vacancy.domain.vacancy

import com.kiras.core.domain.stage.StageProgress
import com.kiras.vacancy.domain.cv.CvFile
import java.time.Instant
import java.time.LocalDate

typealias VacancyId = String

data class Vacancy(
    val id: VacancyId,
    val countryCode: String,
    val companyName: String,
    val positionTitle: String,
    val sourceSite: String,
    val link: String,
    val isRecruiterContact: Boolean,
    val cv: CvFile,
    val appliedDate: LocalDate?,
    val salary: String?,
    val notes: String?,
    val progress: StageProgress,
    val createdAt: Instant,
    val updatedAt: Instant
)
