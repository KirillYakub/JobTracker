package com.kiras.rewards.domain

import java.time.Instant

data class RewardClaim(
    val ruleId: RewardRuleId,
    val milestone: Int,
    val claimedAt: Instant
)
