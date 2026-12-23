package com.kiras.jobtracker

import android.app.Application
import com.kiras.companion.data.di.companionDataModule
import com.kiras.companion.presentation.di.companionPresentationModule
import com.kiras.core.database.di.coreDatabaseModule
import com.kiras.jobtracker.di.appModule
import com.kiras.rewards.data.di.rewardsDataModule
import com.kiras.rewards.presentation.di.rewardsPresentationModule
import com.kiras.statistics.data.di.statisticsDataModule
import com.kiras.statistics.presentation.di.statisticsPresentationModule
import com.kiras.tasks.data.di.tasksDataModule
import com.kiras.tasks.domain.reminder.ReminderScheduler
import com.kiras.tasks.presentation.di.tasksPresentationModule
import com.kiras.vacancy.data.di.vacancyDataModule
import com.kiras.vacancy.presentation.di.vacancyPresentationModule
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class JobTrackerApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidLogger()
            androidContext(this@JobTrackerApp)
            modules(
                appModule,
                coreDatabaseModule,
                vacancyDataModule,
                vacancyPresentationModule,
                statisticsDataModule,
                statisticsPresentationModule,
                rewardsDataModule,
                rewardsPresentationModule,
                tasksDataModule,
                tasksPresentationModule,
                companionDataModule,
                companionPresentationModule
            )
        }
        get<ReminderScheduler>().scheduleReminders()
    }
}
