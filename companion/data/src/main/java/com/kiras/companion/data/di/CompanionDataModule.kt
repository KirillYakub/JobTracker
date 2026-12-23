package com.kiras.companion.data.di

import com.kiras.companion.data.CompanionRepositoryImpl
import com.kiras.companion.domain.CompanionRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val companionDataModule = module {
    singleOf(::CompanionRepositoryImpl).bind<CompanionRepository>()
}
