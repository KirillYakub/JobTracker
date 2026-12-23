package com.kiras.vacancy.presentation.vacancy_list.mappers

import com.kiras.core.presentation.ui.countryFlag
import com.kiras.core.presentation.ui.countryName
import com.kiras.vacancy.domain.vacancy.Vacancy
import com.kiras.vacancy.presentation.util.toDisplayDate
import com.kiras.vacancy.presentation.vacancy_list.model.VacancyRowUi

fun Vacancy.toVacancyRowUi(): VacancyRowUi {
    return VacancyRowUi(
        id = id,
        countryFlag = countryFlag(countryCode),
        countryName = countryName(countryCode),
        companyName = companyName,
        positionTitle = positionTitle,
        sourceSite = sourceSite,
        link = link,
        isRecruiterContact = isRecruiterContact,
        appliedDate = appliedDate?.toDisplayDate().orEmpty(),
        salary = salary.orEmpty(),
        progress = progress
    )
}
