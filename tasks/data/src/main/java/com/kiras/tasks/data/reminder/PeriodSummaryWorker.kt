package com.kiras.tasks.data.reminder

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.kiras.tasks.domain.reminder.ReminderScheduler
import com.kiras.tasks.domain.summary.PeriodSummaryCalculator
import com.kiras.tasks.domain.summary.SummaryPeriod
import com.kiras.tasks.domain.task.DailyTaskRepository
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject
import java.time.Clock
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate

class PeriodSummaryWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params), KoinComponent {

    private val repository: DailyTaskRepository by inject()
    private val notifier: TaskNotifier by inject()
    private val scheduler: ReminderScheduler by inject()
    private val clock: Clock by inject()

    override suspend fun doWork(): Result {
        val today = LocalDate.now(clock)
        if (today.dayOfWeek == DayOfWeek.SUNDAY) notifySummary(SummaryPeriod.WEEK, today)
        if (today == today.withDayOfMonth(today.lengthOfMonth())) notifySummary(SummaryPeriod.MONTH, today)
        scheduler.scheduleReminders()
        return Result.success()
    }

    private suspend fun notifySummary(period: SummaryPeriod, today: LocalDate) {
        val range = PeriodSummaryCalculator.range(period, today)
        val tasks = repository.getTasks(range.start, range.end)
        if (tasks.isEmpty()) return
        val summary = PeriodSummaryCalculator.calculate(period, today, tasks, today, Instant.now(clock))
        notifier.showSummary(period, summary.completed, summary.planned)
    }
}
