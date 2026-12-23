package com.kiras.core.domain.stage

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Test

class StageProgressionTest {

    @Test
    fun `checking a later stage also checks all earlier stages`() {
        val progress = StageProgression.toggle(StageProgress(), InterviewStage.SECOND_STAGE, isChecked = true)

        assertEquals(
            StageProgress(isCvSent = true, isFirstStagePassed = true, isSecondStagePassed = true),
            progress
        )
    }

    @Test
    fun `unchecking a stage also unchecks all later stages`() {
        val offer = StageProgression.toggle(StageProgress(), InterviewStage.OFFER, isChecked = true)

        val progress = StageProgression.toggle(offer, InterviewStage.FIRST_STAGE, isChecked = false)

        assertEquals(StageProgress(isCvSent = true), progress)
    }

    @Test
    fun `unchecking cv sent clears every stage`() {
        val finalStage = StageProgression.toggle(StageProgress(), InterviewStage.FINAL_STAGE, isChecked = true)

        val progress = StageProgression.toggle(finalStage, InterviewStage.CV_SENT, isChecked = false)

        assertEquals(StageProgress(), progress)
    }

    @Test
    fun `toggling not sent changes nothing`() {
        val progress = StageProgress(isCvSent = true)

        assertSame(progress, StageProgression.toggle(progress, InterviewStage.NOT_SENT, isChecked = true))
    }

    @Test
    fun `rejected flag is kept when a stage before offer is checked`() {
        val rejected = StageProgress(isCvSent = true, isRejected = true)

        val progress = StageProgression.toggle(rejected, InterviewStage.FIRST_STAGE, isChecked = true)

        assertTrue(progress.isRejected)
        assertTrue(progress.isFirstStagePassed)
    }

    @Test
    fun `checking offer clears the rejected flag`() {
        val rejected = StageProgress(isCvSent = true, isRejected = true)

        val progress = StageProgression.toggle(rejected, InterviewStage.OFFER, isChecked = true)

        assertTrue(progress.hasOffer)
        assertFalse(progress.isRejected)
    }

    @Test
    fun `vacancy with an offer cannot be rejected`() {
        val offer = StageProgression.toggle(StageProgress(), InterviewStage.OFFER, isChecked = true)

        assertSame(offer, StageProgression.setRejected(offer, isRejected = true))
    }

    @Test
    fun `rejected flag can be set and cleared before an offer`() {
        val sent = StageProgress(isCvSent = true)

        val rejected = StageProgression.setRejected(sent, isRejected = true)
        val restored = StageProgression.setRejected(rejected, isRejected = false)

        assertTrue(rejected.isRejected)
        assertEquals(sent, restored)
    }
}
