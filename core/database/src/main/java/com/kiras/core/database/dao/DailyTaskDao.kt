package com.kiras.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.kiras.core.database.entity.DailyTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DailyTaskDao {

    @Query("SELECT * FROM daily_tasks WHERE dateEpochDay BETWEEN :fromEpochDay AND :toEpochDay ORDER BY dateEpochDay, createdAtMillis")
    fun observeTasksBetween(fromEpochDay: Long, toEpochDay: Long): Flow<List<DailyTaskEntity>>

    @Query("SELECT * FROM daily_tasks WHERE id = :id")
    fun observeTaskById(id: String): Flow<DailyTaskEntity?>

    @Query("SELECT * FROM daily_tasks WHERE dateEpochDay BETWEEN :fromEpochDay AND :toEpochDay ORDER BY dateEpochDay, createdAtMillis")
    suspend fun getTasksBetween(fromEpochDay: Long, toEpochDay: Long): List<DailyTaskEntity>

    @Query("SELECT * FROM daily_tasks ORDER BY dateEpochDay, createdAtMillis")
    suspend fun getTasks(): List<DailyTaskEntity>

    @Query("SELECT * FROM daily_tasks WHERE id = :id")
    suspend fun getTaskById(id: String): DailyTaskEntity?

    @Query("SELECT * FROM daily_tasks WHERE runningSinceMillis IS NOT NULL")
    suspend fun getRunningTasks(): List<DailyTaskEntity>

    @Query("SELECT COUNT(*) FROM daily_tasks WHERE dateEpochDay = :epochDay")
    suspend fun countTasksForDay(epochDay: Long): Int

    @Upsert
    suspend fun upsertTask(task: DailyTaskEntity)

    @Upsert
    suspend fun upsertTasks(tasks: List<DailyTaskEntity>)

    @Query("DELETE FROM daily_tasks WHERE id = :id")
    suspend fun deleteTaskById(id: String)
}
