package com.kiras.tasks.domain.reminder

import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit

object ReminderTimeCalculator {

    private val PLAN_REMINDER_START: LocalTime = LocalTime.of(18, 0)
    private val PLAN_REMINDER_LAST: LocalTime = LocalTime.of(23, 0)
    private val SUMMARY_TIME: LocalTime = LocalTime.of(20, 0)

    fun nextPlanReminder(now: LocalDateTime, hasTaskForTomorrow: Boolean): LocalDateTime {
        val todayStart = now.toLocalDate().atTime(PLAN_REMINDER_START)
        val todayLast = now.toLocalDate().atTime(PLAN_REMINDER_LAST)
        val tomorrowStart = todayStart.plusDays(1)
        return when {
            now < todayStart -> todayStart
            hasTaskForTomorrow -> tomorrowStart
            now < todayLast -> now.truncatedTo(ChronoUnit.HOURS).plusHours(1)
            else -> tomorrowStart
        }
    }

    fun nextSummaryCheck(now: LocalDateTime): LocalDateTime {
        val today = now.toLocalDate().atTime(SUMMARY_TIME)
        return if (now < today) today else today.plusDays(1)
    }
}
