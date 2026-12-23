package com.kiras.vacancy.data.backup

import kotlinx.serialization.Serializable

@Serializable
data class RewardRuleBackupDto(
    val id: String,
    val title: String,
    val everyVacancies: Int,
    val createdAtMillis: Long
)
