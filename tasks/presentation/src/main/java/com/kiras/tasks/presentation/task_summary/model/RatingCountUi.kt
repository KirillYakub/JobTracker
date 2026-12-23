package com.kiras.tasks.presentation.task_summary.model

import com.kiras.tasks.domain.task.TaskRating

data class RatingCountUi(
    val rating: TaskRating,
    val count: Int
)
