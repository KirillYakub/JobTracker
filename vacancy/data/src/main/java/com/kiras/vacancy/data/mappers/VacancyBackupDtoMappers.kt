package com.kiras.vacancy.data.mappers

import com.kiras.core.database.entity.VacancyEntity
import com.kiras.vacancy.data.backup.VacancyBackupDto
import com.kiras.vacancy.domain.cv.CvFile

fun VacancyBackupDto.toVacancyEntity(cv: CvFile): VacancyEntity {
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
        appliedDateEpochDay = appliedDateEpochDay,
        salary = salary,
        notes = notes,
        isCvSent = isCvSent,
        isFirstStagePassed = isFirstStagePassed,
        isSecondStagePassed = isSecondStagePassed,
        isFinalStagePassed = isFinalStagePassed,
        hasOffer = hasOffer,
        isRejected = isRejected,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}

fun VacancyEntity.toVacancyBackupDto(cvContentId: String?): VacancyBackupDto {
    return VacancyBackupDto(
        id = id,
        countryCode = countryCode,
        companyName = companyName,
        positionTitle = positionTitle,
        sourceSite = sourceSite,
        link = link,
        isRecruiterContact = isRecruiterContact,
        cvStoredFileName = cvStoredFileName,
        cvDisplayName = cvDisplayName,
        cvMimeType = cvMimeType,
        cvSizeBytes = cvSizeBytes,
        cvContentId = cvContentId,
        appliedDateEpochDay = appliedDateEpochDay,
        salary = salary,
        notes = notes,
        isCvSent = isCvSent,
        isFirstStagePassed = isFirstStagePassed,
        isSecondStagePassed = isSecondStagePassed,
        isFinalStagePassed = isFinalStagePassed,
        hasOffer = hasOffer,
        isRejected = isRejected,
        createdAtMillis = createdAtMillis,
        updatedAtMillis = updatedAtMillis
    )
}
