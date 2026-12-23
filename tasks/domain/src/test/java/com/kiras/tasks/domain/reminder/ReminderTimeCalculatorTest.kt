package com.kiras.tasks.domain.reminder

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDateTime

class ReminderTimeCalculatorTest {

    @Test
    fun `before six pm the first reminder is at six pm today`() {
        val next = ReminderTimeCalculator.nextPlanReminder(LocalDateTime.of(2026, 12, 23, 9, 30), hasTaskForTomorrow = false)

        assertEquals(LocalDateTime.of(2026, 12, 23, 18, 0), next)
    }

    @Test
    fun `without a plan for tomorrow the reminder repeats every hour`() {
        val next = ReminderTimeCalculator.nextPlanReminder(LocalDateTime.of(2026, 12, 23, 18, 0, 5), hasTaskForTomorrow = false)

        assertEquals(LocalDateTime.of(2026, 12, 23, 19, 0), next)
    }

    @Test
    fun `the last hourly reminder is at eleven pm`() {
        val next = ReminderTimeCalculator.nextPlanReminder(LocalDateTime.of(2026, 12, 23, 23, 0, 3), hasTaskForTomorrow = false)

        assertEquals(LocalDateTime.of(2026, 12, 24, 18, 0), next)
    }

    @Test
    fun `with a plan for tomorrow the next reminder is tomorrow at six pm`() {
        val next = ReminderTimeCalculator.nextPlanReminder(LocalDateTime.of(2026, 12, 23, 19, 10), hasTaskForTomorrow = true)

        assertEquals(LocalDateTime.of(2026, 12, 24, 18, 0), next)
    }

    @Test
    fun `summary check runs every evening at eight pm`() {
        assertEquals(
            LocalDateTime.of(2026, 12, 24, 20, 0),
            ReminderTimeCalculator.nextSummaryCheck(LocalDateTime.of(2026, 12, 23, 21, 0))
        )
    }
}
