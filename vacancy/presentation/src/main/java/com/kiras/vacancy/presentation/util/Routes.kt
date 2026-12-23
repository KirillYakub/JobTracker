package com.kiras.vacancy.presentation.util

import kotlinx.serialization.Serializable

@Serializable
data object VacancyGraphRoute

@Serializable
data object VacancyListRoute

@Serializable
data class VacancyEditRoute(val vacancyId: String? = null)
