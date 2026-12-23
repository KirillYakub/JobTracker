package com.kiras.companion.data

import android.content.SharedPreferences
import androidx.core.content.edit
import com.kiras.companion.domain.CompanionProfile
import com.kiras.companion.domain.CompanionRepository
import com.kiras.companion.domain.MoodInputs
import com.kiras.core.database.dao.DailyTaskDao
import com.kiras.core.database.dao.VacancyDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime
import java.time.temporal.ChronoUnit

@OptIn(ExperimentalCoroutinesApi::class)
class CompanionRepositoryImpl(
    private val sharedPreferences: SharedPreferences,
    private val dailyTaskDao: DailyTaskDao,
    private val vacancyDao: VacancyDao,
    private val clock: Clock
) : CompanionRepository {

    private val profile = MutableStateFlow(readProfile())

    override fun observeProfile(): Flow<CompanionProfile> = profile.asStateFlow()

    override fun observeMoodInputs(): Flow<MoodInputs> {
        return currentHour()
            .flatMapLatest { now ->
                val today = now.toLocalDate().toEpochDay()
                combine(
                    dailyTaskDao.observeTasksBetween(today, today + 1),
                    vacancyDao.observeVacancies()
                ) { tasks, vacancies ->
                    val todayTasks = tasks.filter { it.dateEpochDay == today }
                    val nowMillis = clock.millis()
                    MoodInputs(
                        hasRunningTimer = tasks.any { it.runningSinceMillis != null },
                        tasksToday = todayTasks.size,
                        doneToday = todayTasks.count { task ->
                            val elapsed = task.accumulatedMillis + (task.runningSinceMillis?.let { nowMillis - it } ?: 0L)
                            task.isManuallyCompleted || (task.isTimed && task.targetMinutes > 0 && elapsed >= task.targetMinutes * MILLIS_PER_MINUTE)
                        },
                        hasTaskForTomorrow = tasks.any { it.dateEpochDay == today + 1 },
                        hour = now.hour,
                        hasRecentRejection = vacancies.any { it.isRejected && nowMillis - it.updatedAtMillis < REJECTION_WINDOW_MILLIS }
                    )
                }
            }
            .distinctUntilChanged()
            .flowOn(Dispatchers.IO)
    }

    override suspend fun saveUserName(name: String) {
        withContext(Dispatchers.IO) {
            sharedPreferences.edit { putString(KEY_USER_NAME, name) }
        }
        profile.value = profile.value.copy(userName = name)
    }

    override suspend fun completeOnboarding() {
        withContext(Dispatchers.IO) {
            sharedPreferences.edit { putBoolean(KEY_ONBOARDING_DONE, true) }
        }
        profile.value = profile.value.copy(isOnboardingDone = true)
    }

    private fun readProfile(): CompanionProfile {
        return CompanionProfile(
            userName = sharedPreferences.getString(KEY_USER_NAME, null).orEmpty(),
            isOnboardingDone = sharedPreferences.getBoolean(KEY_ONBOARDING_DONE, false)
        )
    }

    private fun currentHour(): Flow<LocalDateTime> = flow {
        while (true) {
            val now = LocalDateTime.now(clock)
            emit(now.truncatedTo(ChronoUnit.HOURS))
            val nextHour = now.truncatedTo(ChronoUnit.HOURS).plusHours(1)
            delay(Duration.between(now, nextHour).toMillis().coerceAtLeast(MIN_DELAY_MILLIS))
        }
    }.distinctUntilChanged()

    private companion object {
        const val KEY_USER_NAME = "companion_user_name"
        const val KEY_ONBOARDING_DONE = "companion_onboarding_done"
        const val MILLIS_PER_MINUTE = 60_000L
        const val REJECTION_WINDOW_MILLIS = 24 * 60 * 60 * 1_000L
        const val MIN_DELAY_MILLIS = 1_000L
    }
}
