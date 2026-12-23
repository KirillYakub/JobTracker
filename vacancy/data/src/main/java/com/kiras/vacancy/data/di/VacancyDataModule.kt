package com.kiras.vacancy.data.di

import com.kiras.vacancy.data.VacancyRepositoryImpl
import com.kiras.vacancy.data.backup.BackupRepositoryImpl
import com.kiras.vacancy.data.export.DownloadsFileWriter
import com.kiras.vacancy.data.export.XlsxVacancyWriter
import com.kiras.vacancy.data.cv.InternalCvFileStorage
import com.kiras.vacancy.domain.backup.BackupRepository
import com.kiras.vacancy.domain.cv.CvFileStorage
import com.kiras.vacancy.domain.vacancy.VacancyRepository
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

val vacancyDataModule = module {
    singleOf(::XlsxVacancyWriter)
    singleOf(::DownloadsFileWriter)
    singleOf(::InternalCvFileStorage).bind<CvFileStorage>()
    singleOf(::VacancyRepositoryImpl).bind<VacancyRepository>()
    singleOf(::BackupRepositoryImpl).bind<BackupRepository>()
}
