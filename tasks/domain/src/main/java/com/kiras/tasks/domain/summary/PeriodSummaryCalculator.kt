package com.kiras.tasks.domain.summary

import com.kiras.tasks.domain.task.DailyTask
import com.kiras.tasks.domain.task.TaskProgressCalculator
import com.kiras.tasks.domain.task.TaskRating
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

object PeriodSummaryCalculator {

    fun range(period: SummaryPeriod, anchor: LocalDate): DateRange = when (period) {
        SummaryPeriod.WEEK -> {
            val start = anchor.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            DateRange(start = start, end = start.plusDays(6))
        }
        SummaryPeriod.MONTH -> DateRange(
            start = anchor.withDayOfMonth(1),
            end = anchor.with(TemporalAdjusters.lastDayOfMonth())
        )
    }

    fun calculate(
        period: SummaryPeriod,
        anchor: LocalDate,
        tasks: List<DailyTask>,
        today: LocalDate,
        now: Instant
    ): PeriodSummary {
        val range = range(period, anchor)
        val inRange = tasks.filter { it.date >= range.start && it.date <= range.end }
        val progress = inRange.associate { it.id to TaskProgressCalculator.calculate(it, now) }
        val isCompleted = { task: DailyTask -> progress.getValue(task.id).isCompleted }
        val timedUntilToday = inRange.filter { it.isTimed && it.date <= today }
        val ratingCounts = TaskRating.entries.associateWith { rating ->
            timedUntilToday.count { progress.getValue(it.id).rating == rating }
        }
        val days = generateSequence(range.start) { it.plusDays(1) }
            .takeWhile { it <= range.end }
            .map { date ->
                val dayTasks = inRange.filter { it.date == date }
                val completed = dayTasks.count(isCompleted)
                DaySummary(
                    date = date,
                    planned = dayTasks.size,
                    completed = completed,
                    completionRatio = if (dayTasks.isEmpty()) 0f else completed.toFloat() / dayTasks.size,
                    isFuture = date > today
                )
            }
            .toList()
        return PeriodSummary(
            period = period,
            range = range,
            planned = inRange.size,
            completed = inRange.count(isCompleted),
            skipped = inRange
                .filter { it.date < today && !isCompleted(it) }
                .sortedBy { it.date }
                .map { SkippedTask(title = it.title, date = it.date) },
            trackedMillis = inRange.filter { it.isTimed }.sumOf { progress.getValue(it.id).elapsedMillis },
            averagePercent = timedUntilToday
                .takeIf { it.isNotEmpty() }
                ?.map { progress.getValue(it.id).percent }
                ?.average()
                ?.toInt(),
            ratingCounts = ratingCounts,
            days = days,
            daysWithoutPlan = days.count { !it.isFuture && it.planned == 0 }
        )
    }
}
