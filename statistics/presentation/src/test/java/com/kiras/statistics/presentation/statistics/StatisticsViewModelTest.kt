package com.kiras.statistics.presentation.statistics

import com.kiras.core.domain.stage.StageProgress
import com.kiras.statistics.domain.ResponseSlice
import com.kiras.statistics.presentation.fakes.FakeStatisticsRepository
import com.kiras.statistics.presentation.statistics.model.PieSliceUi
import com.kiras.statistics.presentation.testutil.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class StatisticsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeStatisticsRepository

    @Before
    fun setUp() {
        repository = FakeStatisticsRepository()
        repository.progressByCountry.value = mapOf(
            "DE" to listOf(
                StageProgress(isCvSent = true),
                StageProgress(isCvSent = true, isRejected = true)
            ),
            "NL" to listOf(
                StageProgress(isCvSent = true),
                StageProgress(isCvSent = true, isFirstStagePassed = true, isSecondStagePassed = true, isFinalStagePassed = true, hasOffer = true)
            )
        )
    }

    @Test
    fun `slices show count and share of every non empty stage in stage order`() {
        val viewModel = StatisticsViewModel(repository)

        assertEquals(4, viewModel.state.total)
        assertEquals(
            listOf(
                PieSliceUi(ResponseSlice.CV_SENT, count = 2, fraction = 0.5f),
                PieSliceUi(ResponseSlice.OFFER, count = 1, fraction = 0.25f),
                PieSliceUi(ResponseSlice.REJECTED, count = 1, fraction = 0.25f)
            ),
            viewModel.state.slices
        )
        assertFalse(viewModel.state.isLoading)
    }

    @Test
    fun `country chips list countries sorted by name`() {
        val viewModel = StatisticsViewModel(repository)

        assertEquals(listOf("Germany", "Netherlands"), viewModel.state.countries.map { it.name })
    }

    @Test
    fun `selecting a country limits the chart to its vacancies`() {
        val viewModel = StatisticsViewModel(repository)

        viewModel.onAction(StatisticsAction.OnCountryFilterToggle("DE"))

        assertEquals(setOf("DE"), viewModel.state.selectedCountryCodes)
        assertEquals(2, viewModel.state.total)
        assertEquals(
            listOf(ResponseSlice.CV_SENT, ResponseSlice.REJECTED),
            viewModel.state.slices.map { it.slice }
        )
    }

    @Test
    fun `toggling a selected country again shows all countries`() {
        val viewModel = StatisticsViewModel(repository)
        viewModel.onAction(StatisticsAction.OnCountryFilterToggle("DE"))

        viewModel.onAction(StatisticsAction.OnCountryFilterToggle("DE"))

        assertTrue(viewModel.state.selectedCountryCodes.isEmpty())
        assertEquals(4, viewModel.state.total)
    }

    @Test
    fun `chart updates when vacancies change`() {
        val viewModel = StatisticsViewModel(repository)

        repository.progressByCountry.value = mapOf("PL" to listOf(StageProgress()))

        assertEquals(1, viewModel.state.total)
        assertEquals(listOf(PieSliceUi(ResponseSlice.NOT_SENT, count = 1, fraction = 1f)), viewModel.state.slices)
    }

    @Test
    fun `no vacancies give an empty chart`() {
        repository.progressByCountry.value = emptyMap()

        val viewModel = StatisticsViewModel(repository)

        assertEquals(0, viewModel.state.total)
        assertTrue(viewModel.state.slices.isEmpty())
        assertTrue(viewModel.state.countries.isEmpty())
    }
}
