package com.kiras.vacancy.data.mappers

import com.kiras.core.database.entity.RewardRuleEntity
import com.kiras.vacancy.data.backup.RewardRuleBackupDto

fun RewardRuleBackupDto.toRewardRuleEntity(): RewardRuleEntity {
    return RewardRuleEntity(
        id = id,
        title = title,
        everyVacancies = everyVacancies,
        createdAtMillis = createdAtMillis
    )
}

fun RewardRuleEntity.toRewardRuleBackupDto(): RewardRuleBackupDto {
    return RewardRuleBackupDto(
        id = id,
        title = title,
        everyVacancies = everyVacancies,
        createdAtMillis = createdAtMillis
    )
}
