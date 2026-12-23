package com.kiras.tasks.domain.task

import com.kiras.tasks.domain.testutil.dailyTask
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.Instant

class TaskTimerTest {

    private val now = Instant.parse("2026-12-23T12:00:00Z")

    @Test
    fun `stop adds the running time to the accumulated time`() {
        val task = dailyTask(accumulatedMillis = 1_000L, runningSince = now.minusMillis(5_000L))

        val stopped = TaskTimer.stop(task, now)

        assertEquals(6_000L, stopped.accumulatedMillis)
        assertNull(stopped.runningSince)
    }

    @Test
    fun `start keeps the original start time of a running task`() {
        val startedAt = now.minusMillis(5_000L)
        val task = dailyTask(runningSince = startedAt)

        assertEquals(startedAt, TaskTimer.start(task, now).runningSince)
    }

    @Test
    fun `start then stop resumes from the previous time`() {
        val task = dailyTask(accumulatedMillis = 10_000L)

        val started = TaskTimer.start(task, now)
        val stopped = TaskTimer.stop(started, now.plusMillis(2_000L))

        assertEquals(12_000L, stopped.accumulatedMillis)
    }
}
