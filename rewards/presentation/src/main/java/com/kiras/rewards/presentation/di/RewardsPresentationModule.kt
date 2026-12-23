package com.kiras.rewards.presentation.di

import com.kiras.rewards.presentation.rewards.RewardsViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val rewardsPresentationModule = module {
    viewModelOf(::RewardsViewModel)
}
