package com.kiras.tasks.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class DailyTaskBackupDto(
    val id: String,
    val dateEpochDay: Long,
    val title: String,
    val note: String = "",
    val isTimed: Boolean,
    val targetMinutes: Int,
    val accumulatedMillis: Long,
    val runningSinceMillis: Long? = null,
    val isManuallyCompleted: Boolean,
    val completionNote: String = "",
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
