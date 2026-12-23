package com.kiras.vacancy.presentation.util

import androidx.annotation.StringRes
import com.kiras.core.domain.stage.InterviewStage
import com.kiras.vacancy.presentation.R

@StringRes
fun InterviewStage.labelRes(): Int {
    return when (this) {
        InterviewStage.NOT_SENT -> R.string.stage_not_sent
        InterviewStage.CV_SENT -> R.string.stage_cv_sent
        InterviewStage.FIRST_STAGE -> R.string.stage_first
        InterviewStage.SECOND_STAGE -> R.string.stage_second
        InterviewStage.FINAL_STAGE -> R.string.stage_final
        InterviewStage.OFFER -> R.string.stage_offer
    }
}
