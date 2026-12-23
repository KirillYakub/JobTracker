package com.kiras.tasks.domain.summary

import com.kiras.tasks.domain.task.TaskRating
import com.kiras.tasks.domain.testutil.dailyTask
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate

class PeriodSummaryCalculatorTest {

    private val today = LocalDate.of(2026, 12, 23)
    private val now = Instant.parse("2026-12-23T12:00:00Z")
    private val hourMillis = 3_600_000L

    @Test
    fun `week range runs from monday to sunday`() {
        val range = PeriodSummaryCalculator.range(SummaryPeriod.WEEK, today)

        assertEquals(LocalDate.of(2026, 12, 21), range.start)
        assertEquals(LocalDate.of(2026, 12, 27), range.end)
    }

    @Test
    fun `month range covers the whole month`() {
        val range = PeriodSummaryCalculator.range(SummaryPeriod.MONTH, LocalDate.of(2026, 2, 10))

        assertEquals(LocalDate.of(2026, 2, 1), range.start)
        assertEquals(LocalDate.of(2026, 2, 28), range.end)
    }

    @Test
    fun `past unfinished tasks are skipped and finished ones are counted`() {
        val tasks = listOf(
            dailyTask(id = "1", date = LocalDate.of(2026, 12, 21), accumulatedMillis = 3 * hourMillis),
            dailyTask(id = "2", date = LocalDate.of(2026, 12, 22), title = "Gym", isTimed = false),
            dailyTask(id = "3", date = today, isTimed = false, isManuallyCompleted = true),
            dailyTask(id = "4", date = LocalDate.of(2026, 12, 1), title = "Other week")
        )

        val summary = PeriodSummaryCalculator.calculate(SummaryPeriod.WEEK, today, tasks, today, now)

        assertEquals(3, summary.planned)
        assertEquals(2, summary.completed)
        assertEquals(listOf(SkippedTask("Gym", LocalDate.of(2026, 12, 22))), summary.skipped)
        assertEquals(3 * hourMillis, summary.trackedMillis)
        assertEquals(1, summary.ratingCounts[TaskRating.EXCELLENT])
        assertEquals(100, summary.averagePercent)
        assertEquals(7, summary.days.size)
    }

    @Test
    fun `days until today without tasks are counted as unplanned`() {
        val tasks = listOf(dailyTask(date = LocalDate.of(2026, 12, 22)))

        val summary = PeriodSummaryCalculator.calculate(SummaryPeriod.WEEK, today, tasks, today, now)

        assertEquals(2, summary.daysWithoutPlan)
    }
}
