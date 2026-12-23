package com.kiras.rewards.data

import android.database.sqlite.SQLiteFullException
import com.kiras.core.database.dao.RewardDao
import com.kiras.core.database.dao.VacancyDao
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.EmptyResult
import com.kiras.core.domain.util.Result
import com.kiras.rewards.data.mappers.toRewardClaim
import com.kiras.rewards.data.mappers.toRewardClaimEntity
import com.kiras.rewards.data.mappers.toRewardRule
import com.kiras.rewards.data.mappers.toRewardRuleEntity
import com.kiras.rewards.domain.RewardClaim
import com.kiras.rewards.domain.RewardRepository
import com.kiras.rewards.domain.RewardRule
import com.kiras.rewards.domain.RewardRuleId
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class RewardRepositoryImpl(
    private val rewardDao: RewardDao,
    private val vacancyDao: VacancyDao,
    private val applicationScope: CoroutineScope
) : RewardRepository {

    override fun observeRules(): Flow<List<RewardRule>> {
        return rewardDao.observeRules().map { list -> list.map { it.toRewardRule() } }
    }

    override fun observeClaims(): Flow<List<RewardClaim>> {
        return rewardDao.observeClaims().map { list -> list.map { it.toRewardClaim() } }
    }

    override fun observeVacancyCount(): Flow<Int> = vacancyDao.observeVacancyCount()

    override suspend fun addRule(rule: RewardRule): EmptyResult<DataError.Local> {
        return applicationScope.async<EmptyResult<DataError.Local>>(Dispatchers.IO) {
            try {
                rewardDao.insertRules(listOf(rule.toRewardRuleEntity()))
                Result.Success(Unit)
            } catch (e: SQLiteFullException) {
                Result.Error(DataError.Local.DISK_FULL)
            }
        }.await()
    }

    override suspend fun deleteRule(id: RewardRuleId) {
        applicationScope.launch(Dispatchers.IO) {
            rewardDao.deleteClaimsForRule(id)
            rewardDao.deleteRuleById(id)
        }.join()
    }

    override suspend fun claimReward(claim: RewardClaim): EmptyResult<DataError.Local> {
        return applicationScope.async<EmptyResult<DataError.Local>>(Dispatchers.IO) {
            try {
                rewardDao.insertClaims(listOf(claim.toRewardClaimEntity()))
                Result.Success(Unit)
            } catch (e: SQLiteFullException) {
                Result.Error(DataError.Local.DISK_FULL)
            }
        }.await()
    }
}
