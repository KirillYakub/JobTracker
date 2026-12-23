package com.kiras.jobtracker.benchmark

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.kiras.companion.domain.CompanionRepository
import com.kiras.core.database.dao.VacancyDao
import com.kiras.core.database.entity.VacancyEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class SeedVacanciesReceiver : BroadcastReceiver(), KoinComponent {

    private val vacancyDao: VacancyDao by inject()
    private val companionRepository: CompanionRepository by inject()
    private val applicationScope: CoroutineScope by inject()

    override fun onReceive(context: Context, intent: Intent) {
        val count = intent.getIntExtra(EXTRA_COUNT, DEFAULT_COUNT)
        val pendingResult = goAsync()
        applicationScope.launch(Dispatchers.IO) {
            try {
                vacancyDao.upsertVacancies(List(count, ::createVacancy))
                companionRepository.completeOnboarding()
            } finally {
                pendingResult.finish()
            }
        }
    }

    private fun createVacancy(index: Int): VacancyEntity {
        val createdAtMillis = BASE_TIME_MILLIS - index * MILLIS_PER_HOUR
        return VacancyEntity(
            id = "benchmark-$index",
            countryCode = COUNTRY_CODES[index % COUNTRY_CODES.size],
            companyName = "Company $index",
            positionTitle = "Android Developer $index",
            sourceSite = SOURCE_SITES[index % SOURCE_SITES.size],
            link = "https://example.com/jobs/$index",
            isRecruiterContact = index % 3 == 0,
            cvStoredFileName = "",
            cvDisplayName = "",
            cvMimeType = "",
            cvSizeBytes = 0,
            appliedDateEpochDay = BASE_EPOCH_DAY - index,
            salary = "${60 + index % 40}k EUR",
            notes = null,
            isCvSent = true,
            isFirstStagePassed = index % 2 == 0,
            isSecondStagePassed = index % 4 == 0,
            isFinalStagePassed = index % 8 == 0,
            hasOffer = index % 16 == 0,
            isRejected = index % 5 == 0,
            createdAtMillis = createdAtMillis,
            updatedAtMillis = createdAtMillis
        )
    }

    private companion object {
        const val EXTRA_COUNT = "count"
        const val DEFAULT_COUNT = 200
        const val BASE_TIME_MILLIS = 1_798_000_000_000L
        const val BASE_EPOCH_DAY = 20_800L
        const val MILLIS_PER_HOUR = 3_600_000L
        val COUNTRY_CODES = listOf("DE", "NL", "PL", "ES", "FR", "GB", "US", "SE")
        val SOURCE_SITES = listOf("LinkedIn", "Indeed", "Glassdoor", "Company site")
    }
}
