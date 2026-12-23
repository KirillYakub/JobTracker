package com.kiras.core.domain.stage

object StageProgression {

    fun toggle(progress: StageProgress, stage: InterviewStage, isChecked: Boolean): StageProgress {
        if (stage == InterviewStage.NOT_SENT) return progress
        val reached = if (isChecked) stage else InterviewStage.entries[stage.ordinal - 1]
        return progress.copy(
            isCvSent = reached >= InterviewStage.CV_SENT,
            isFirstStagePassed = reached >= InterviewStage.FIRST_STAGE,
            isSecondStagePassed = reached >= InterviewStage.SECOND_STAGE,
            isFinalStagePassed = reached >= InterviewStage.FINAL_STAGE,
            hasOffer = reached >= InterviewStage.OFFER,
            isRejected = progress.isRejected && reached != InterviewStage.OFFER
        )
    }

    fun setRejected(progress: StageProgress, isRejected: Boolean): StageProgress {
        if (isRejected && progress.hasOffer) return progress
        return progress.copy(isRejected = isRejected)
    }
}
