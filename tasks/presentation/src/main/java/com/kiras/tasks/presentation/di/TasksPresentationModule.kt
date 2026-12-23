package com.kiras.tasks.presentation.di

import com.kiras.tasks.presentation.daily_tasks.DailyTasksViewModel
import com.kiras.tasks.presentation.task_summary.TaskSummaryViewModel
import com.kiras.tasks.presentation.task_timer.TaskTimerViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val tasksPresentationModule = module {
    viewModelOf(::DailyTasksViewModel)
    viewModelOf(::TaskTimerViewModel)
    viewModelOf(::TaskSummaryViewModel)
}
