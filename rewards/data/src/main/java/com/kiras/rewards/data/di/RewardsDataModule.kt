package com.kiras.rewards.data.di

import com.kiras.rewards.data.RewardRepositoryImpl
import com.kiras.rewards.domain.RewardRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val rewardsDataModule = module {
    singleOf(::RewardRepositoryImpl).bind<RewardRepository>()
}
