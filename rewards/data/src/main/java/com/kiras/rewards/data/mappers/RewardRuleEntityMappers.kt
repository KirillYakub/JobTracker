package com.kiras.rewards.data.mappers

import com.kiras.core.database.entity.RewardRuleEntity
import com.kiras.rewards.domain.RewardRule
import java.time.Instant

fun RewardRuleEntity.toRewardRule(): RewardRule {
    return RewardRule(
        id = id,
        title = title,
        everyVacancies = everyVacancies,
        createdAt = Instant.ofEpochMilli(createdAtMillis)
    )
}

fun RewardRule.toRewardRuleEntity(): RewardRuleEntity {
    return RewardRuleEntity(
        id = id,
        title = title,
        everyVacancies = everyVacancies,
        createdAtMillis = createdAt.toEpochMilli()
    )
}
