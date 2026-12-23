package com.kiras.statistics.data.mappers

import com.kiras.core.database.entity.VacancyEntity
import com.kiras.core.domain.stage.StageProgress

fun VacancyEntity.toStageProgress(): StageProgress {
    return StageProgress(
        isCvSent = isCvSent,
        isFirstStagePassed = isFirstStagePassed,
        isSecondStagePassed = isSecondStagePassed,
        isFinalStagePassed = isFinalStagePassed,
        hasOffer = hasOffer,
        isRejected = isRejected
    )
}
