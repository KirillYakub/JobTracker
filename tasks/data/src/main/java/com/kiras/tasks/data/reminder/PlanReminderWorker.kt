package com.kiras.tasks.data.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kiras.tasks.domain.reminder.ReminderScheduler
import com.kiras.tasks.domain.task.DailyTaskRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.Clock
import java.time.LocalDate

class PlanReminderWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val repository: DailyTaskRepository by inject()
    private val notifier: TaskNotifier by inject()
    private val scheduler: ReminderScheduler by inject()
    private val clock: Clock by inject()

    override suspend fun doWork(): Result {
        val tomorrow = LocalDate.now(clock).plusDays(1)
        if (!repository.hasTasks(tomorrow)) {
            notifier.showPlanReminder()
        }
        scheduler.scheduleReminders()
        return Result.success()
    }
}
