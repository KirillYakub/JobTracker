package com.kiras.vacancy.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class RewardClaimBackupDto(
    val ruleId: String,
    val milestone: Int,
    val claimedAtMillis: Long
)
