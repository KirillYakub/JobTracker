package com.kiras.vacancy.data.mappers

import com.kiras.core.database.entity.VacancyEntity
import com.kiras.core.domain.stage.StageProgress
import com.kiras.vacancy.domain.cv.CvFile
import com.kiras.vacancy.domain.vacancy.Vacancy
import java.time.Instant
import java.time.LocalDate

fun VacancyEntity.toVacancy(): Vacancy {
    return Vacancy(
        id = id,
        countryCode = countryCode,
        companyName = companyName,
        positionTitle = positionTitle,
        sourceSite = sourceSite,
        link = link,
        isRecruiterContact = isRecruiterContact,
        cv = CvFile(
            storedFileName = cvStoredFileName,
            displayName = cvDisplayName,
            mimeType = cvMimeType,
            sizeBytes = cvSizeBytes
        ),
        appliedDate = appliedDateEpochDay?.let(LocalDate::ofEpochDay),
        salary = salary,
        notes = notes,
        progress = StageProgress(
            isCvSent = isCvSent,
            isFirstStagePassed = isFirstStagePassed,
            isSecondStagePassed = isSecondStagePassed,
            isFinalStagePassed = isFinalStagePassed,
            hasOffer = hasOffer,
            isRejected = isRejected
        ),
        createdAt = Instant.ofEpochMilli(createdAtMillis),
        updatedAt = Instant.ofEpochMilli(updatedAtMillis)
    )
}

fun Vacancy.toVacancyEntity(): VacancyEntity {
    return VacancyEntity(
        id = id,
        countryCode = countryCode,
        companyName = companyName,
        positionTitle = positionTitle,
        sourceSite = sourceSite,
        link = link,
        isRecruiterContact = isRecruiterContact,
        cvStoredFileName = cv.storedFileName,
        cvDisplayName = cv.displayName,
        cvMimeType = cv.mimeType,
        cvSizeBytes = cv.sizeBytes,
        appliedDateEpochDay = appliedDate?.toEpochDay(),
        salary = salary,
        notes = notes,
        isCvSent = progress.isCvSent,
        isFirstStagePassed = progress.isFirstStagePassed,
        isSecondStagePassed = progress.isSecondStagePassed,
        isFinalStagePassed = progress.isFinalStagePassed,
        hasOffer = progress.hasOffer,
        isRejected = progress.isRejected,
        createdAtMillis = createdAt.toEpochMilli(),
        updatedAtMillis = updatedAt.toEpochMilli()
    )
}
