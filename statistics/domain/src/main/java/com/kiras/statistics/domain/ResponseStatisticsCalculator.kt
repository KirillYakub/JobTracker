package com.kiras.statistics.domain

import com.kiras.core.domain.stage.InterviewStage
import com.kiras.core.domain.stage.StageProgress

object ResponseStatisticsCalculator {

    fun calculate(progressList: List<StageProgress>): ResponseStatistics {
        return ResponseStatistics(
            counts = progressList.groupingBy { it.toResponseSlice() }.eachCount()
        )
    }

    private fun StageProgress.toResponseSlice(): ResponseSlice {
        if (isRejected) return ResponseSlice.REJECTED
        return when (currentStage) {
            InterviewStage.NOT_SENT -> ResponseSlice.NOT_SENT
            InterviewStage.CV_SENT -> ResponseSlice.CV_SENT
            InterviewStage.FIRST_STAGE -> ResponseSlice.FIRST_STAGE
            InterviewStage.SECOND_STAGE -> ResponseSlice.SECOND_STAGE
            InterviewStage.FINAL_STAGE -> ResponseSlice.FINAL_STAGE
            InterviewStage.OFFER -> ResponseSlice.OFFER
        }
    }
}
