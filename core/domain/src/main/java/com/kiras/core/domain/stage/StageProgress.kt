package com.kiras.core.domain.stage

data class StageProgress(
    val isCvSent: Boolean = false,
    val isFirstStagePassed: Boolean = false,
    val isSecondStagePassed: Boolean = false,
    val isFinalStagePassed: Boolean = false,
    val hasOffer: Boolean = false,
    val isRejected: Boolean = false
) {

    val currentStage: InterviewStage
        get() = when {
            hasOffer -> InterviewStage.OFFER
            isFinalStagePassed -> InterviewStage.FINAL_STAGE
            isSecondStagePassed -> InterviewStage.SECOND_STAGE
            isFirstStagePassed -> InterviewStage.FIRST_STAGE
            isCvSent -> InterviewStage.CV_SENT
            else -> InterviewStage.NOT_SENT
        }

    fun isChecked(stage: InterviewStage): Boolean = stage != InterviewStage.NOT_SENT && currentStage >= stage
}
