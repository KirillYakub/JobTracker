package com.kiras.vacancy.presentation.testutil

import com.kiras.core.domain.stage.StageProgress
import com.kiras.vacancy.domain.cv.CvFile
import com.kiras.vacancy.domain.cv.CvMimeTypes
import com.kiras.vacancy.domain.vacancy.Vacancy
import java.time.Instant

fun testCvFile(displayName: String = "cv.pdf"): CvFile {
    return CvFile(
        storedFileName = "stored-$displayName",
        displayName = displayName,
        mimeType = CvMimeTypes.PDF,
        sizeBytes = 2048
    )
}

fun testVacancy(
    id: String,
    countryCode: String = "DE",
    companyName: String = "Company $id",
    progress: StageProgress = StageProgress(),
    link: String = "https://example.com/jobs/$id",
    isRecruiterContact: Boolean = false,
    createdAtSeconds: Long = 1_000
): Vacancy {
    return Vacancy(
        id = id,
        countryCode = countryCode,
        companyName = companyName,
        positionTitle = "Android Developer",
        sourceSite = "LinkedIn",
        link = link,
        isRecruiterContact = isRecruiterContact,
        cv = testCvFile(),
        appliedDate = null,
        salary = null,
        notes = null,
        progress = progress,
        createdAt = Instant.ofEpochSecond(createdAtSeconds),
        updatedAt = Instant.ofEpochSecond(createdAtSeconds)
    )
}
