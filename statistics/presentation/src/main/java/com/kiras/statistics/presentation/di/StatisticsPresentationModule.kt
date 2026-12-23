package com.kiras.statistics.presentation.di

import com.kiras.statistics.presentation.statistics.StatisticsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val statisticsPresentationModule = module {
    viewModelOf(::StatisticsViewModel)
}
