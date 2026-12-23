package com.kiras.statistics.presentation.util

import androidx.annotation.StringRes
import com.kiras.statistics.domain.ResponseSlice
import com.kiras.statistics.presentation.R

@StringRes
fun ResponseSlice.labelRes(): Int {
    return when (this) {
        ResponseSlice.NOT_SENT -> R.string.slice_not_sent
        ResponseSlice.CV_SENT -> R.string.slice_cv_sent
        ResponseSlice.FIRST_STAGE -> R.string.slice_first_stage
        ResponseSlice.SECOND_STAGE -> R.string.slice_second_stage
        ResponseSlice.FINAL_STAGE -> R.string.slice_final_stage
        ResponseSlice.OFFER -> R.string.slice_offer
        ResponseSlice.REJECTED -> R.string.slice_rejected
    }
}
