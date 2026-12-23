package com.kiras.statistics.domain

import com.kiras.core.domain.stage.StageProgress
import org.junit.Assert.assertEquals
import org.junit.Test

class ResponseStatisticsCalculatorTest {

    @Test
    fun `no vacancies give empty statistics`() {
        val statistics = ResponseStatisticsCalculator.calculate(emptyList())

        assertEquals(emptyMap<ResponseSlice, Int>(), statistics.counts)
        assertEquals(0, statistics.total)
    }

    @Test
    fun `each vacancy is counted in its furthest stage`() {
        val statistics = ResponseStatisticsCalculator.calculate(
            listOf(
                StageProgress(),
                StageProgress(isCvSent = true),
                StageProgress(isCvSent = true),
                StageProgress(isCvSent = true, isFirstStagePassed = true, isSecondStagePassed = true, isFinalStagePassed = true, hasOffer = true)
            )
        )

        assertEquals(
            mapOf(
                ResponseSlice.NOT_SENT to 1,
                ResponseSlice.CV_SENT to 2,
                ResponseSlice.OFFER to 1
            ),
            statistics.counts
        )
        assertEquals(4, statistics.total)
    }

    @Test
    fun `rejected vacancies are counted only in the rejected slice`() {
        val statistics = ResponseStatisticsCalculator.calculate(
            listOf(
                StageProgress(isCvSent = true, isFirstStagePassed = true, isRejected = true),
                StageProgress(isCvSent = true, isFirstStagePassed = true)
            )
        )

        assertEquals(
            mapOf(
                ResponseSlice.REJECTED to 1,
                ResponseSlice.FIRST_STAGE to 1
            ),
            statistics.counts
        )
    }
}
