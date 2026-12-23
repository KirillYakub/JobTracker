package com.kiras.statistics.domain

data class ResponseStatistics(
    val counts: Map<ResponseSlice, Int> = emptyMap()
) {

    val total: Int
        get() = counts.values.sum()
}
