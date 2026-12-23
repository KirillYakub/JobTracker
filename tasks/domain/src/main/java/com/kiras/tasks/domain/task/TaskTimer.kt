package com.kiras.tasks.domain.task

import java.time.Instant

object TaskTimer {

    fun start(task: DailyTask, now: Instant): DailyTask {
        if (task.runningSince != null) return task
        return task.copy(runningSince = now, updatedAt = now)
    }

    fun stop(task: DailyTask, now: Instant): DailyTask {
        if (task.runningSince == null) return task
        return task.copy(
            accumulatedMillis = TaskProgressCalculator.elapsedMillis(task, now),
            runningSince = null,
            updatedAt = now
        )
    }
}
