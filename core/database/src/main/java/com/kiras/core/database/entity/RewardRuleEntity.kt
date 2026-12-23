package com.kiras.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reward_rules")
data class RewardRuleEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val everyVacancies: Int,
    val createdAtMillis: Long
)
