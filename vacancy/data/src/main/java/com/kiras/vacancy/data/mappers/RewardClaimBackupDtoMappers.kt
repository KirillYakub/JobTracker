package com.kiras.vacancy.data.mappers

import com.kiras.core.database.entity.RewardClaimEntity
import com.kiras.vacancy.data.backup.RewardClaimBackupDto

fun RewardClaimBackupDto.toRewardClaimEntity(): RewardClaimEntity {
    return RewardClaimEntity(
        ruleId = ruleId,
        milestone = milestone,
        claimedAtMillis = claimedAtMillis
    )
}

fun RewardClaimEntity.toRewardClaimBackupDto(): RewardClaimBackupDto {
    return RewardClaimBackupDto(
        ruleId = ruleId,
        milestone = milestone,
        claimedAtMillis = claimedAtMillis
    )
}
