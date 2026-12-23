package com.kiras.tasks.domain.task

import com.kiras.tasks.domain.testutil.dailyTask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class TaskProgressCalculatorTest {

    private val now = Instant.parse("2026-12-23T12:00:00Z")
    private val hourMillis = 3_600_000L

    @Test
    fun `four hours of a three hour task is 133 percent and excellent`() {
        val progress = TaskProgressCalculator.calculate(dailyTask(accumulatedMillis = 4 * hourMillis), now)

        assertEquals(133, progress.percent)
        assertEquals(TaskRating.EXCELLENT, progress.rating)
        assertTrue(progress.isCompleted)
    }

    @Test
    fun `running time is added to the accumulated time`() {
        val task = dailyTask(accumulatedMillis = hourMillis, runningSince = now.minusMillis(hourMillis / 2))

        val progress = TaskProgressCalculator.calculate(task, now)

        assertEquals(hourMillis + hourMillis / 2, progress.elapsedMillis)
        assertEquals(50, progress.percent)
        assertEquals(TaskRating.NORMAL, progress.rating)
        assertTrue(progress.isRunning)
        assertFalse(progress.isCompleted)
    }

    @Test
    fun `ratings switch at 50, 75 and 100 percent`() {
        assertEquals(TaskRating.BAD, TaskProgressCalculator.rating(49))
        assertEquals(TaskRating.NORMAL, TaskProgressCalculator.rating(50))
        assertEquals(TaskRating.GOOD, TaskProgressCalculator.rating(75))
        assertEquals(TaskRating.EXCELLENT, TaskProgressCalculator.rating(100))
    }

    @Test
    fun `untimed task has no rating and completes only when checked`() {
        val open = TaskProgressCalculator.calculate(dailyTask(isTimed = false), now)
        val checked = TaskProgressCalculator.calculate(dailyTask(isTimed = false, isManuallyCompleted = true), now)

        assertNull(open.rating)
        assertFalse(open.isCompleted)
        assertTrue(checked.isCompleted)
    }

    @Test
    fun `normal threshold of a three hour task is ninety minutes`() {
        assertEquals(90 * 60_000L, TaskProgressCalculator.thresholdMillis(dailyTask(), TaskRating.NORMAL))
    }
}
