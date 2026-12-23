package com.kiras.vacancy.presentation.vacancy_edit

import androidx.lifecycle.SavedStateHandle
import com.kiras.core.domain.stage.InterviewStage
import com.kiras.core.domain.stage.StageProgress
import com.kiras.core.domain.util.DataError
import com.kiras.core.domain.util.Result
import com.kiras.core.presentation.ui.R
import com.kiras.core.presentation.ui.UiText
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
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.LocalDate

class VacancyEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var repository: FakeVacancyRepository
    private lateinit var cvFileStorage: FakeCvFileStorage

    @Before
    fun setUp() {
        repository = FakeVacancyRepository()
        cvFileStorage = FakeCvFileStorage()
    }

    private fun createViewModel(savedStateHandle: SavedStateHandle = SavedStateHandle()): VacancyEditViewModel {
        return VacancyEditViewModel(savedStateHandle, repository, cvFileStorage)
    }

    private fun TestScope.collectEvents(viewModel: VacancyEditViewModel): List<VacancyEditEvent> {
        val events = mutableListOf<VacancyEditEvent>()
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.events.toList(events) }
        return events
    }

    private fun VacancyEditViewModel.fillRequiredFields() {
        onAction(VacancyEditAction.OnCountrySelect("NL"))
        onAction(VacancyEditAction.OnCompanyNameChange("  Globex  "))
        onAction(VacancyEditAction.OnLinkChange("globex.com/jobs/42"))
        onAction(VacancyEditAction.OnCvPicked("content://picked"))
    }

    @Test
    fun `new vacancy cannot be saved until all required fields are filled`() {
        val viewModel = createViewModel()
        assertFalse(viewModel.state.canSave)

        viewModel.onAction(VacancyEditAction.OnCountrySelect("NL"))
        assertFalse(viewModel.state.canSave)
        viewModel.onAction(VacancyEditAction.OnCompanyNameChange("Globex"))
        assertFalse(viewModel.state.canSave)
        viewModel.onAction(VacancyEditAction.OnLinkChange("globex.com/jobs/42"))
        assertFalse(viewModel.state.canSave)
        viewModel.onAction(VacancyEditAction.OnCvPicked("content://picked"))

        assertTrue(viewModel.state.canSave)
    }

    @Test
    fun `invalid link shows an error and blocks saving`() {
        val viewModel = createViewModel()
        viewModel.fillRequiredFields()

        viewModel.onAction(VacancyEditAction.OnLinkChange("not a link"))

        assertTrue(viewModel.state.isLinkErrorVisible)
        assertFalse(viewModel.state.canSave)
    }

    @Test
    fun `recruiter contact allows saving without a link`() {
        val viewModel = createViewModel()
        viewModel.onAction(VacancyEditAction.OnCountrySelect("NL"))
        viewModel.onAction(VacancyEditAction.OnCompanyNameChange("Globex"))
        viewModel.onAction(VacancyEditAction.OnCvPicked("content://picked"))
        assertFalse(viewModel.state.canSave)

        viewModel.onAction(VacancyEditAction.OnRecruiterContactToggle(isChecked = true))
        viewModel.onAction(VacancyEditAction.OnSaveClick)

        val saved = repository.vacancies.value.single()
        assertEquals("", saved.link)
        assertTrue(saved.isRecruiterContact)
    }

    @Test
    fun `recruiter contact still rejects an invalid link`() {
        val viewModel = createViewModel()
        viewModel.fillRequiredFields()
        viewModel.onAction(VacancyEditAction.OnRecruiterContactToggle(isChecked = true))

        viewModel.onAction(VacancyEditAction.OnLinkChange("not a link"))

        assertTrue(viewModel.state.isLinkErrorVisible)
        assertFalse(viewModel.state.canSave)
    }

    @Test
    fun `clearing recruiter contact makes the link required again`() {
        val viewModel = createViewModel()
        viewModel.fillRequiredFields()
        viewModel.onAction(VacancyEditAction.OnLinkChange(""))
        viewModel.onAction(VacancyEditAction.OnRecruiterContactToggle(isChecked = true))
        assertTrue(viewModel.state.canSave)

        viewModel.onAction(VacancyEditAction.OnRecruiterContactToggle(isChecked = false))

        assertFalse(viewModel.state.canSave)
    }

    @Test
    fun `link can be added later to a recruiter contact vacancy`() {
        repository.vacancies.value = listOf(testVacancy(id = "1", link = "", isRecruiterContact = true))
        val viewModel = createViewModel(SavedStateHandle(mapOf("vacancyId" to "1")))
        assertTrue(viewModel.state.isRecruiterContact)

        viewModel.onAction(VacancyEditAction.OnLinkChange("acme.com/jobs/9"))
        viewModel.onAction(VacancyEditAction.OnSaveClick)

        assertEquals("https://acme.com/jobs/9", repository.vacancies.value.single().link)
    }

    @Test
    fun `saving a new vacancy stores trimmed values with a normalized link`() = runTest {
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.fillRequiredFields()
        viewModel.onAction(VacancyEditAction.OnSalaryChange("   "))
        viewModel.onAction(VacancyEditAction.OnAppliedDateSelect(LocalDate.of(2026, 12, 1).toEpochDay()))

        viewModel.onAction(VacancyEditAction.OnSaveClick)

        val saved = repository.vacancies.value.single()
        assertEquals("NL", saved.countryCode)
        assertEquals("Globex", saved.companyName)
        assertEquals("https://globex.com/jobs/42", saved.link)
        assertEquals("picked.pdf", saved.cv.displayName)
        assertEquals(LocalDate.of(2026, 12, 1), saved.appliedDate)
        assertNull(saved.salary)
        assertEquals(StageProgress(), saved.progress)
        assertEquals(listOf(VacancyEditEvent.NavigateBack), events)
    }

    @Test
    fun `progress can be set while creating a vacancy and is saved with it`() {
        val viewModel = createViewModel()
        viewModel.fillRequiredFields()

        viewModel.onAction(VacancyEditAction.OnStageToggle(InterviewStage.FIRST_STAGE, isChecked = true))
        viewModel.onAction(VacancyEditAction.OnRejectedToggle(isRejected = true))
        viewModel.onAction(VacancyEditAction.OnSaveClick)

        val expected = StageProgress(isCvSent = true, isFirstStagePassed = true, isRejected = true)
        assertEquals(expected, viewModel.state.progress)
        assertEquals(expected, repository.vacancies.value.single().progress)
    }

    @Test
    fun `editing loads the stored vacancy`() {
        val stored = testVacancy(id = "1", countryCode = "DE", companyName = "Acme", progress = StageProgress(isCvSent = true))
        repository.vacancies.value = listOf(stored)

        val viewModel = createViewModel(SavedStateHandle(mapOf("vacancyId" to "1")))

        assertFalse(viewModel.state.isNewVacancy)
        assertEquals("DE", viewModel.state.country?.code)
        assertEquals("Acme", viewModel.state.companyName)
        assertEquals("cv.pdf", viewModel.state.cvName)
        assertEquals(StageProgress(isCvSent = true), viewModel.state.progress)
        assertTrue(viewModel.state.canSave)
    }

    @Test
    fun `saving an edited vacancy keeps its id and creation time`() {
        val stored = testVacancy(id = "1", createdAtSeconds = 500)
        repository.vacancies.value = listOf(stored)
        val viewModel = createViewModel(SavedStateHandle(mapOf("vacancyId" to "1")))

        viewModel.onAction(VacancyEditAction.OnStageToggle(InterviewStage.FIRST_STAGE, isChecked = true))
        viewModel.onAction(VacancyEditAction.OnSaveClick)

        val saved = repository.vacancies.value.single()
        assertEquals("1", saved.id)
        assertEquals(stored.createdAt, saved.createdAt)
        assertEquals(StageProgress(isCvSent = true, isFirstStagePassed = true), saved.progress)
    }

    @Test
    fun `editing a missing vacancy navigates back`() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("vacancyId" to "missing"))
        val events = mutableListOf<VacancyEditEvent>()

        val viewModel = createViewModel(savedStateHandle)
        backgroundScope.launch(mainDispatcherRule.testDispatcher) { viewModel.events.toList(events) }

        assertEquals(listOf(VacancyEditEvent.NavigateBack), events)
    }

    @Test
    fun `cv attach failure sends an error and keeps save disabled`() = runTest {
        cvFileStorage.saveResult = Result.Error(DataError.Local.UNSUPPORTED_FILE_TYPE)
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.onAction(VacancyEditAction.OnCountrySelect("NL"))
        viewModel.onAction(VacancyEditAction.OnCompanyNameChange("Globex"))
        viewModel.onAction(VacancyEditAction.OnLinkChange("globex.com"))

        viewModel.onAction(VacancyEditAction.OnCvPicked("content://picked.png"))

        assertNull(viewModel.state.cvName)
        assertFalse(viewModel.state.isAttachingCv)
        assertFalse(viewModel.state.canSave)
        assertEquals(listOf(VacancyEditEvent.ShowError(UiText.StringResource(R.string.error_unsupported_file_type))), events)
    }

    @Test
    fun `failed save keeps the screen open and sends an error`() = runTest {
        repository.upsertError = DataError.Local.DISK_FULL
        val viewModel = createViewModel()
        val events = collectEvents(viewModel)
        viewModel.fillRequiredFields()

        viewModel.onAction(VacancyEditAction.OnSaveClick)

        assertTrue(viewModel.state.canSave)
        assertFalse(viewModel.state.isSaving)
        assertEquals(listOf(VacancyEditEvent.ShowError(UiText.StringResource(R.string.error_disk_full))), events)
    }

    @Test
    fun `form is restored after process death`() {
        val savedStateHandle = SavedStateHandle()
        val viewModel = createViewModel(savedStateHandle)
        viewModel.fillRequiredFields()
        viewModel.onAction(VacancyEditAction.OnNotesChange("Call back on Monday"))
        viewModel.onAction(VacancyEditAction.OnRecruiterContactToggle(isChecked = true))

        val restored = createViewModel(savedStateHandle)

        assertEquals("NL", restored.state.country?.code)
        assertEquals("  Globex  ", restored.state.companyName)
        assertEquals("globex.com/jobs/42", restored.state.link)
        assertEquals("picked.pdf", restored.state.cvName)
        assertEquals("Call back on Monday", restored.state.notes)
        assertTrue(restored.state.isRecruiterContact)
        assertTrue(restored.state.canSave)
    }

    @Test
    fun `deleting removes the vacancy and navigates back`() = runTest {
        repository.vacancies.value = listOf(testVacancy(id = "1"))
        val viewModel = createViewModel(SavedStateHandle(mapOf("vacancyId" to "1")))
        val events = collectEvents(viewModel)

        viewModel.onAction(VacancyEditAction.OnDeleteClick)
        assertTrue(viewModel.state.isDeleteDialogVisible)
        viewModel.onAction(VacancyEditAction.OnDeleteConfirm)

        assertTrue(repository.vacancies.value.isEmpty())
        assertEquals(listOf(VacancyEditEvent.NavigateBack), events)
    }
}
