package com.kiras.tasks.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class TaskBackupDto(
    val version: Int,
    val exportedAtMillis: Long,
    val tasks: List<DailyTaskBackupDto>
)
