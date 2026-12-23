package com.kiras.tasks.data.di

import com.kiras.tasks.data.DailyTaskRepositoryImpl
import com.kiras.tasks.data.backup.TaskBackupRepositoryImpl
import com.kiras.tasks.data.reminder.TaskNotifier
import com.kiras.tasks.data.reminder.WorkManagerReminderScheduler
import com.kiras.tasks.domain.backup.TaskBackupRepository
import com.kiras.tasks.domain.reminder.ReminderScheduler
import com.kiras.tasks.domain.task.DailyTaskRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val tasksDataModule = module {
    singleOf(::DailyTaskRepositoryImpl).bind<DailyTaskRepository>()
    singleOf(::TaskBackupRepositoryImpl).bind<TaskBackupRepository>()
    singleOf(::WorkManagerReminderScheduler).bind<ReminderScheduler>()
    singleOf(::TaskNotifier)
}
