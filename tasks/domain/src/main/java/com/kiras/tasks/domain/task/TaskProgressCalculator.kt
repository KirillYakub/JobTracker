package com.kiras.tasks.domain.task

import java.time.Duration
import java.time.Instant

object TaskProgressCalculator {

    private const val MILLIS_PER_MINUTE = 60_000L
    private const val NORMAL_PERCENT = 50
    private const val GOOD_PERCENT = 75
    private const val EXCELLENT_PERCENT = 100

    fun elapsedMillis(task: DailyTask, now: Instant): Long {
        val running = task.runningSince?.let { start -> Duration.between(start, now).toMillis().coerceAtLeast(0L) } ?: 0L
        return task.accumulatedMillis + running
    }

    fun calculate(task: DailyTask, now: Instant): TaskProgress {
        val elapsed = elapsedMillis(task, now)
        val targetMillis = task.targetMinutes * MILLIS_PER_MINUTE
        val percent = if (task.isTimed && targetMillis > 0) (elapsed * 100 / targetMillis).toInt() else 0
        return TaskProgress(
            elapsedMillis = elapsed,
            percent = percent,
            rating = if (task.isTimed) rating(percent) else null,
            isCompleted = task.isManuallyCompleted || (task.isTimed && percent >= EXCELLENT_PERCENT),
            isRunning = task.runningSince != null
        )
    }

    fun rating(percent: Int): TaskRating = when {
        percent >= EXCELLENT_PERCENT -> TaskRating.EXCELLENT
        percent >= GOOD_PERCENT -> TaskRating.GOOD
        percent >= NORMAL_PERCENT -> TaskRating.NORMAL
        else -> TaskRating.BAD
    }

    fun thresholdPercent(rating: TaskRating): Int = when (rating) {
        TaskRating.BAD -> 0
        TaskRating.NORMAL -> NORMAL_PERCENT
        TaskRating.GOOD -> GOOD_PERCENT
        TaskRating.EXCELLENT -> EXCELLENT_PERCENT
    }

    fun thresholdMillis(task: DailyTask, rating: TaskRating): Long {
        return task.targetMinutes * MILLIS_PER_MINUTE * thresholdPercent(rating) / 100
    }
}
