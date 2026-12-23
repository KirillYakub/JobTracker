package com.kiras.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "daily_tasks",
    indices = [Index("dateEpochDay")]
)
data class DailyTaskEntity(
    @PrimaryKey
    val id: String,
    val dateEpochDay: Long,
    val title: String,
    val note: String,
    val isTimed: Boolean,
    val targetMinutes: Int,
    val accumulatedMillis: Long,
    val runningSinceMillis: Long?,
    val isManuallyCompleted: Boolean,
    val completionNote: String,
    val createdAtMillis: Long,
    val updatedAtMillis: Long
)
