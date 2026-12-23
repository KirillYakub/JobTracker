package com.kiras.core.database.di

import androidx.room.Room
import com.kiras.core.database.JobTrackerDatabase
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

val coreDatabaseModule = module {
    single {
        Room.databaseBuilder(
            androidApplication(),
            JobTrackerDatabase::class.java,
            JobTrackerDatabase.DATABASE_NAME
        ).build()
    }
    single { get<JobTrackerDatabase>().vacancyDao }
    single { get<JobTrackerDatabase>().rewardDao }
    single { get<JobTrackerDatabase>().dailyTaskDao }
}
