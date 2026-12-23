package com.kiras.vacancy.presentation.vacancy_list.model

import com.kiras.core.domain.stage.StageProgress

data class VacancyRowUi(
    val id: String,
    val countryFlag: String,
    val countryName: String,
    val companyName: String,
    val positionTitle: String,
    val sourceSite: String,
    val link: String,
    val isRecruiterContact: Boolean,
    val appliedDate: String,
    val salary: String,
    val progress: StageProgress
)
