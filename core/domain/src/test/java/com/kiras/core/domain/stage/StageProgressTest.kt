package com.kiras.core.domain.stage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StageProgressTest {

    @Test
    fun `empty progress is at not sent stage`() {
        assertEquals(InterviewStage.NOT_SENT, StageProgress().currentStage)
    }

    @Test
    fun `current stage is the furthest checked stage`() {
        val progress = StageProgress(isCvSent = true, isFirstStagePassed = true, isSecondStagePassed = true)

        assertEquals(InterviewStage.SECOND_STAGE, progress.currentStage)
    }

    @Test
    fun `rejected flag does not change the current stage`() {
        val progress = StageProgress(isCvSent = true, isFirstStagePassed = true, isRejected = true)

        assertEquals(InterviewStage.FIRST_STAGE, progress.currentStage)
    }

    @Test
    fun `a stage is checked when the current stage reached it`() {
        val progress = StageProgress(isCvSent = true, isFirstStagePassed = true)

        assertTrue(progress.isChecked(InterviewStage.CV_SENT))
        assertTrue(progress.isChecked(InterviewStage.FIRST_STAGE))
        assertFalse(progress.isChecked(InterviewStage.SECOND_STAGE))
    }

    @Test
    fun `not sent is never reported as checked`() {
        assertFalse(StageProgress(isCvSent = true).isChecked(InterviewStage.NOT_SENT))
    }
}
