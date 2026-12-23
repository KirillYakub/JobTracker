package com.kiras.rewards.presentation.fakes

import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.rewards.domain.RewardClaim
import com.kiras.rewards.domain.RewardRepository
import com.kiras.rewards.domain.RewardRule
import com.kiras.rewards.domain.RewardRuleId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class FakeRewardRepository : RewardRepository {

    val rules = MutableStateFlow<List<RewardRule>>(emptyList())
    val claims = MutableStateFlow<List<RewardClaim>>(emptyList())
    val vacancyCount = MutableStateFlow(0)
    var addRuleError: DataError.Local? = null

    override fun observeRules(): Flow<List<RewardRule>> = rules

    override fun observeClaims(): Flow<List<RewardClaim>> = claims

    override fun observeVacancyCount(): Flow<Int> = vacancyCount

    override suspend fun addRule(rule: RewardRule): EmptyResult<DataError.Local> {
        val error = addRuleError
        if (error != null) return Result.Error(error)
        rules.update { it + rule }
        return Result.Success(Unit)
    }

    override suspend fun deleteRule(id: RewardRuleId) {
        rules.update { list -> list.filterNot { it.id == id } }
        claims.update { list -> list.filterNot { it.ruleId == id } }
    }

    override suspend fun claimReward(claim: RewardClaim): EmptyResult<DataError.Local> {
        claims.update { list ->
            if (list.any { it.ruleId == claim.ruleId && it.milestone == claim.milestone }) list else list + claim
        }
        return Result.Success(Unit)
    }
}
