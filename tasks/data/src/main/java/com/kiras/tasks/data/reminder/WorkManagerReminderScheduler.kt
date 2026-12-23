package com.kiras.tasks.data.reminder

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.kiras.tasks.domain.reminder.ReminderScheduler
import com.kiras.tasks.domain.reminder.ReminderTimeCalculator
import com.kiras.tasks.domain.task.DailyTaskRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.time.Clock
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

class WorkManagerReminderScheduler(
    private val context: Context,
    private val repository: DailyTaskRepository,
    private val clock: Clock,
    private val applicationScope: CoroutineScope
) : ReminderScheduler {

    override fun scheduleReminders() {
        applicationScope.launch(Dispatchers.IO) {
            val now = LocalDateTime.now(clock)
            val hasTaskForTomorrow = repository.hasTasks(now.toLocalDate().plusDays(1))
            val workManager = WorkManager.getInstance(context)
            val nextPlan = ReminderTimeCalculator.nextPlanReminder(now, hasTaskForTomorrow)
            workManager.enqueueUniqueWork(
                PLAN_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<PlanReminderWorker>()
                    .setInitialDelay(Duration.between(now, nextPlan).toMillis(), TimeUnit.MILLISECONDS)
                    .build()
            )
            val nextSummary = ReminderTimeCalculator.nextSummaryCheck(now)
            workManager.enqueueUniqueWork(
                SUMMARY_WORK_NAME,
                ExistingWorkPolicy.REPLACE,
                OneTimeWorkRequestBuilder<PeriodSummaryWorker>()
                    .setInitialDelay(Duration.between(now, nextSummary).toMillis(), TimeUnit.MILLISECONDS)
                    .build()
            )
        }
    }

    private companion object {
        const val PLAN_WORK_NAME = "plan_reminder"
        const val SUMMARY_WORK_NAME = "period_summary"
    }
}
