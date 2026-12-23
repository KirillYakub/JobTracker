package com.kiras.vacancy.presentation.di

import com.kiras.vacancy.presentation.vacancy_edit.VacancyEditViewModel
import com.kiras.vacancy.presentation.vacancy_list.VacancyListViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val vacancyPresentationModule = module {
    viewModelOf(::VacancyListViewModel)
    viewModelOf(::VacancyEditViewModel)
}
