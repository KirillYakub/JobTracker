package com.kiras.tasks.data.mappers

import com.kiras.core.database.entity.DailyTaskEntity
import com.kiras.tasks.data.backup.DailyTaskBackupDto

fun DailyTaskEntity.toDailyTaskBackupDto(): DailyTaskBackupDto {
    return DailyTaskBackupDto(
        id = id,
        dateEpochDay = dateEpochDay,
        title = title,
        note = note,
        isTimed = isTimed,
        targetMinutes = targetMinutes,
        accumulatedMillis = accumulatedMillis,
        runningSinceMillis = runningSinceMillis,
        isManuallyCompleted = isManuallyCompleted,
        completionNote = completionNote,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

fun DailyTaskBackupDto.toDailyTaskEntity(): DailyTaskEntity {
    return DailyTaskEntity(
        id = id,
        dateEpochDay = dateEpochDay,
        title = title,
        note = note,
        isTimed = isTimed,
        targetMinutes = targetMinutes,
        accumulatedMillis = accumulatedMillis,
        runningSinceMillis = runningSinceMillis,
        isManuallyCompleted = isManuallyCompleted,
        completionNote = completionNote,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}
