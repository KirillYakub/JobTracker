package com.kiras.statistics.presentation.statistics.model

import com.kiras.statistics.domain.ResponseSlice

data class PieSliceUi(
    val slice: ResponseSlice,
    val count: Int,
    val fraction: Float
)
