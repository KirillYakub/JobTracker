package com.kiras.rewards.data.mappers

import com.kiras.core.database.entity.RewardClaimEntity
import com.kiras.rewards.domain.RewardClaim
import java.time.Instant

fun RewardClaimEntity.toRewardClaim(): RewardClaim {
    return RewardClaim(
        ruleId = ruleId,
        milestone = milestone,
        claimedAt = Instant.ofEpochMilli(claimedAtMillis)
    )
}

fun RewardClaim.toRewardClaimEntity(): RewardClaimEntity {
    return RewardClaimEntity(
        ruleId = ruleId,
        milestone = milestone,
        claimedAtMillis = claimedAt.toEpochMilli()
    )
}
