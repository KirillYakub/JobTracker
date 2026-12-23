package com.kiras.rewards.domain

import java.time.Instant

typealias RewardRuleId = String

data class RewardRule(
    val id: RewardRuleId,
    val title: String,
    val everyVacancies: Int,
    val createdAt: Instant
)
