package com.kiras.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kiras.core.database.entity.RewardClaimEntity
import com.kiras.core.database.entity.RewardRuleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RewardDao {

    @Query("SELECT * FROM reward_rules ORDER BY createdAtMillis")
    fun observeRules(): Flow<List<RewardRuleEntity>>

    @Query("SELECT * FROM reward_claims")
    fun observeClaims(): Flow<List<RewardClaimEntity>>

    @Query("SELECT * FROM reward_rules")
    suspend fun getRules(): List<RewardRuleEntity>

    @Query("SELECT * FROM reward_claims")
    suspend fun getClaims(): List<RewardClaimEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertRules(rules: List<RewardRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClaims(claims: List<RewardClaimEntity>)

    @Query("DELETE FROM reward_claims WHERE ruleId = :ruleId")
    suspend fun deleteClaimsForRule(ruleId: String)

    @Query("DELETE FROM reward_rules WHERE id = :id")
    suspend fun deleteRuleById(id: String)
}
