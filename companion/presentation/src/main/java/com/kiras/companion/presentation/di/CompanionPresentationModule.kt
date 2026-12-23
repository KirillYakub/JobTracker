package com.kiras.companion.presentation.di

import com.kiras.companion.presentation.avatar.AvatarViewModel
import com.kiras.companion.presentation.onboarding.OnboardingViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val companionPresentationModule = module {
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::AvatarViewModel)
}
