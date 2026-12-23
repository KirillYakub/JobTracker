package com.kiras.jobtracker.di

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import java.time.Clock

val appModule = module {
    single<CoroutineScope> { CoroutineScope(SupervisorJob()) }
    single<SharedPreferences> { androidContext().getSharedPreferences("jobtracker_preferences", Context.MODE_PRIVATE) }
    single<Clock> { Clock.systemDefaultZone() }
}
