package com.kiras.tasks.presentation.daily_tasks.mappers

import com.kiras.tasks.domain.task.DailyTask
import com.kiras.tasks.domain.task.TaskProgressCalculator
import com.kiras.tasks.domain.task.TaskRating
import com.kiras.tasks.presentation.daily_tasks.model.TaskItemUi
import com.kiras.tasks.presentation.util.toElapsedText
import com.kiras.tasks.presentation.util.toTargetText
import java.time.Instant

fun DailyTask.toTaskItemUi(now: Instant): TaskItemUi {
    val progress = TaskProgressCalculator.calculate(this, now)
    val nextRating = progress.rating?.let { rating -> TaskRating.entries.getOrNull(rating.ordinal + 1) }
    return TaskItemUi(
        id = id,
        title = title,
        note = note,
        completionNote = completionNote,
        isTimed = isTimed,
        isRunning = progress.isRunning,
        isCompleted = progress.isCompleted,
        hasStarted = progress.elapsedMillis > 0 || progress.isRunning,
        elapsedText = progress.elapsedMillis.toElapsedText(),
        targetText = targetMinutes.toTargetText(),
        percent = progress.percent,
        rating = progress.rating,
        nextRating = nextRating,
        nextRatingText = nextRating?.let { TaskProgressCalculator.thresholdMillis(this, it).toElapsedText() }.orEmpty()
    )
}
