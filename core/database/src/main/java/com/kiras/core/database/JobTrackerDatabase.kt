package com.kiras.core.database

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import com.kiras.core.database.dao.RewardDao
import com.kiras.core.database.dao.VacancyDao
import com.kiras.core.database.entity.RewardClaimEntity
import com.kiras.core.database.entity.RewardRuleEntity
import com.kiras.core.database.entity.VacancyEntity

@Database(
    entities = [VacancyEntity::class, RewardRuleEntity::class, RewardClaimEntity::class],
    version = 3,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3)
    ]
)
abstract class JobTrackerDatabase : RoomDatabase() {

    abstract val vacancyDao: VacancyDao

    abstract val rewardDao: RewardDao

    companion object {
        const val DATABASE_NAME = "jobtracker.db"
    }
}
