package com.kiras.core.database.entity

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "reward_claims",
    primaryKeys = ["ruleId", "milestone"],
    indices = [Index("ruleId")]
)
data class RewardClaimEntity(
    val ruleId: String,
    val milestone: Int,
    val claimedAtMillis: Long
)
