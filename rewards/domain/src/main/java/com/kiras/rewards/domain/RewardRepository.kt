package com.kiras.rewards.domain

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import kotlinx.coroutines.flow.Flow

interface RewardRepository {

    fun observeRules(): Flow<List<RewardRule>>

    fun observeClaims(): Flow<List<RewardClaim>>

    fun observeVacancyCount(): Flow<Int>

    suspend fun addRule(rule: RewardRule): EmptyResult<DataError.Local>

    suspend fun deleteRule(id: RewardRuleId)

    suspend fun claimReward(claim: RewardClaim): EmptyResult<DataError.Local>
}
