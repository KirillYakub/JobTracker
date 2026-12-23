package com.kiras.vacancy.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class BackupDto(
    val version: Int,
    val exportedAtMillis: Long,
    val vacancies: List<VacancyBackupDto> = emptyList(),
    val cvFiles: List<CvContentBackupDto> = emptyList(),
    val rewardRules: List<RewardRuleBackupDto> = emptyList(),
    val rewardClaims: List<RewardClaimBackupDto> = emptyList()
)
