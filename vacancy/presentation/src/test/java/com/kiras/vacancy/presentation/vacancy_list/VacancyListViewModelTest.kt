package com.kiras.vacancy.presentation.vacancy_list

import com.kiras.core.domain.stage.InterviewStage
import com.kiras.core.domain.stage.StageProgress
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.Result
import com.kiras.core.presentation.ui.R
import com.kiras.core.presentation.ui.UiText
import com.kiras.vacancy.presentation.fakes.FakeBackupRepository
import com.kiras.vacancy.presentation.fakes.FakeCvFileStorage
import com.kiras.vacancy.presentation.fakes.FakeVacancyRepository
import com.kiras.vacancy.presentation.testutil.MainDispatcherRule
import com.kiras.vacancy.presentation.testutil.testVacancy
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class VacancyListViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeVacancyRepository
    private lateinit var cvFileStorage: FakeCvFileStorage
    private lateinit var backupRepository: FakeBackupRepository

    @Before
    fun setUp() {
        repository = FakeVacancyRepository()
        cvFileStorage = FakeCvFileStorage()
        backupRepository = FakeBackupRepository()
    }

    private fun createViewModel() = VacancyListViewModel(repository, backupRepository, cvFileStorage)

    private fun TestScope.collectEvents(viewModel: VacancyListViewModel): List<VacancyListEvent> {
        val events = mutableListOf<VacancyListEvent>()
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.events.toList(events) }
        return events
    }

    @Test
    fun `vacancies are shown newest first`() {
        repository.vacancies.value = listOf(
            testVacancy(id = "old", createdAtSeconds = 1),
            testVacancy(id = "new", createdAtSeconds = 2)
        )

        val viewModel = createViewModel()

        assertEquals(listOf("new", "old"), viewModel.state.vacancies.map { it.id })
        assertFalse(viewModel.state.isLoading)
    }

    @Test
    fun `country chips list every country with vacancies sorted by name`() {
        repository.vacancies.value = listOf(
            testVacancy(id = "1", countryCode = "PL"),
            testVacancy(id = "2", countryCode = "DE"),
            testVacancy(id = "3", countryCode = "NL"),
            testVacancy(id = "4", countryCode = "DE")
        )

        val viewModel = createViewModel()

        assertEquals(listOf("Germany", "Netherlands", "Poland"), viewModel.state.countries.map { it.name })
    }

    @Test
    fun `selecting a country shows only its vacancies`() {
        repository.vacancies.value = listOf(
            testVacancy(id = "de", countryCode = "DE"),
            testVacancy(id = "nl", countryCode = "NL")
        )
        val viewModel = createViewModel()

        viewModel.onAction(VacancyListAction.OnCountryFilterToggle("NL"))

        assertEquals(setOf("NL"), viewModel.state.selectedCountryCodes)
        assertEquals(listOf("nl"), viewModel.state.vacancies.map { it.id })
    }

    @Test
    fun `selecting all countries clears the filter`() {
        repository.vacancies.value = listOf(
            testVacancy(id = "de", countryCode = "DE"),
            testVacancy(id = "nl", countryCode = "NL")
        )
        val viewModel = createViewModel()
        viewModel.onAction(VacancyListAction.OnCountryFilterToggle("NL"))

        viewModel.onAction(VacancyListAction.OnAllCountriesClick)

        assertTrue(viewModel.state.selectedCountryCodes.isEmpty())
        assertEquals(2, viewModel.state.vacancies.size)
    }

    @Test
    fun `toggling a later stage saves all earlier stages as checked`() {
        repository.vacancies.value = listOf(testVacancy(id = "1"))
        val viewModel = createViewModel()

        viewModel.onAction(VacancyListAction.OnStageToggle("1", InterviewStage.SECOND_STAGE, isChecked = true))

        assertEquals(
            StageProgress(isCvSent = true, isFirstStagePassed = true, isSecondStagePassed = true),
            repository.vacancies.value.single().progress
        )
        assertEquals(InterviewStage.SECOND_STAGE, viewModel.state.vacancies.single().progress.currentStage)
    }

    @Test
    fun `rejecting a vacancy with an offer is ignored`() {
        val offer = StageProgress(isCvSent = true, isFirstStagePassed = true, isSecondStagePassed = true, isFinalStagePassed = true, hasOffer = true)
        repository.vacancies.value = listOf(testVacancy(id = "1", progress = offer))
        val viewModel = createViewModel()

        viewModel.onAction(VacancyListAction.OnRejectedToggle("1", isRejected = true))

        assertFalse(repository.vacancies.value.single().progress.isRejected)
    }

    @Test
    fun `failed save sends an error`() = runTest {
        repository.vacancies.value = listOf(testVacancy(id = "1"))
        repository.upsertError = DataError.Local.DISK_FULL
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnStageToggle("1", InterviewStage.CV_SENT, isChecked = true))

        assertEquals(listOf(VacancyListEvent.ShowError(UiText.StringResource(R.string.error_disk_full))), events)
    }

    @Test
    fun `deleting a vacancy removes it and offers undo`() = runTest {
        repository.vacancies.value = listOf(testVacancy(id = "1", companyName = "Acme"))
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnDeleteClick("1"))

        assertTrue(viewModel.state.vacancies.isEmpty())
        assertEquals(listOf(VacancyListEvent.ShowUndoDelete("Acme")), events)
    }

    @Test
    fun `undo restores the deleted vacancy`() {
        val vacancy = testVacancy(id = "1", progress = StageProgress(isCvSent = true))
        repository.vacancies.value = listOf(vacancy)
        val viewModel = createViewModel()
        viewModel.onAction(VacancyListAction.OnDeleteClick("1"))

        viewModel.onAction(VacancyListAction.OnUndoDeleteClick)

        assertEquals(listOf(vacancy), repository.vacancies.value)
        assertEquals(listOf("1"), viewModel.state.vacancies.map { it.id })
    }

    @Test
    fun `country filter is dropped when its last vacancy is deleted`() {
        repository.vacancies.value = listOf(
            testVacancy(id = "de", countryCode = "DE"),
            testVacancy(id = "nl", countryCode = "NL")
        )
        val viewModel = createViewModel()
        viewModel.onAction(VacancyListAction.OnCountryFilterToggle("NL"))

        viewModel.onAction(VacancyListAction.OnDeleteClick("nl"))

        assertTrue(viewModel.state.selectedCountryCodes.isEmpty())
        assertEquals(listOf("de"), viewModel.state.vacancies.map { it.id })
    }

    @Test
    fun `opening a cv sends its uri and mime type`() = runTest {
        repository.vacancies.value = listOf(testVacancy(id = "1"))
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnCvClick("1"))

        assertEquals(listOf(VacancyListEvent.OpenCv("content://cv/1", "application/pdf")), events)
    }

    @Test
    fun `missing cv file sends an error`() = runTest {
        repository.vacancies.value = listOf(testVacancy(id = "1"))
        cvFileStorage.uriResult = Result.Error(DataError.Local.FILE_NOT_FOUND)
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnCvClick("1"))

        assertEquals(listOf(VacancyListEvent.ShowError(UiText.StringResource(R.string.error_file_not_found))), events)
    }

    @Test
    fun `clicking a link opens the vacancy link`() = runTest {
        repository.vacancies.value = listOf(testVacancy(id = "1"))
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnLinkClick("1"))

        assertEquals(listOf(VacancyListEvent.OpenLink("https://example.com/jobs/1")), events)
    }

    @Test
    fun `clicking a missing link does nothing`() = runTest {
        repository.vacancies.value = listOf(testVacancy(id = "1", link = "", isRecruiterContact = true))
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnLinkClick("1"))

        assertTrue(events.isEmpty())
        assertTrue(viewModel.state.vacancies.single().isRecruiterContact)
    }

    @Test
    fun `successful export sends the saved file`() = runTest {
        repository.vacancies.value = listOf(testVacancy(id = "1"))
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnExportClick)

        assertEquals(
            listOf(VacancyListEvent.ShowExportSaved("content://downloads/1", "JobTracker.xlsx", "application/xlsx")),
            events
        )
        assertFalse(viewModel.state.isExporting)
    }

    @Test
    fun `failed export sends an error`() = runTest {
        repository.exportResult = Result.Error(DataError.Local.FILE_ACCESS_FAILED)
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnExportClick)

        assertEquals(listOf(VacancyListEvent.ShowError(UiText.StringResource(R.string.error_file_access_failed))), events)
        assertFalse(viewModel.state.isExporting)
    }

    @Test
    fun `exporting a backup closes the menu and sends the saved file`() = runTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(VacancyListAction.OnMenuClick)

        viewModel.onAction(VacancyListAction.OnExportBackupClick)

        assertEquals(
            listOf(VacancyListEvent.ShowExportSaved("content://downloads/2", "JobTracker_backup.json", "application/json")),
            events
        )
        assertFalse(viewModel.state.isMenuExpanded)
        assertFalse(viewModel.state.isBackupInProgress)
    }

    @Test
    fun `importing a backup reports imported and up to date vacancies`() = runTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnBackupFilePick("content://backup.json"))

        assertEquals(listOf("content://backup.json"), backupRepository.importedUris)
        assertEquals(listOf(VacancyListEvent.ShowImportFinished(importedVacancies = 3, upToDateVacancies = 1)), events)
        assertFalse(viewModel.state.isBackupInProgress)
    }

    @Test
    fun `importing an invalid backup sends an error`() = runTest {
        backupRepository.importResult = Result.Error(DataError.Local.INVALID_BACKUP_FILE)
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyListAction.OnBackupFilePick("content://notes.txt"))

        assertEquals(listOf(VacancyListEvent.ShowError(UiText.StringResource(R.string.error_invalid_backup_file))), events)
    }

    @Test
    fun `unused cv files are cleaned up when the screen starts`() {
        createViewModel()

        assertEquals(1, repository.deleteUnusedCvFilesCalls)
    }
}
