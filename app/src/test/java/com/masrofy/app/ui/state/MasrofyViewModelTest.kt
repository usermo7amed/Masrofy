package com.masrofy.app.ui.state

import androidx.lifecycle.SavedStateHandle
import com.masrofy.app.di.ViewModelUseCases
import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.Defaults
import com.masrofy.core.model.Expense
import com.masrofy.core.profile.Profile
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.collections.immutable.persistentListOf
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class MasrofyViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val repository = mockk<MasrofyRepository>(relaxed = true)
    private val defaultProfile = Profile(id = "p1", name = "Default", isActive = true)
    private val initialState = Defaults.initialState()

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        coEvery { repository.observeState() } returns flowOf(initialState)
        coEvery { repository.observeProfiles() } returns flowOf(listOf(defaultProfile))
        coEvery { repository.observeActiveProfile() } returns flowOf(defaultProfile)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initialStateTransitionsFromLoadingToReady() = runTest(testDispatcher) {
        val useCases = ViewModelUseCases(repository)
        val viewModel = MasrofyViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(),
            useCases = useCases,
        )

        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertTrue(state is MasrofyUiState.Ready, "Expected state to be Ready but was $state")
        assertEquals(initialState, state.data)
    }

    @Test
    fun addExpenseUpdatesRepositoryState() = runTest(testDispatcher) {
        val useCases = ViewModelUseCases(repository)
        val viewModel = MasrofyViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(),
            useCases = useCases,
        )
        advanceUntilIdle()

        val newExpense = Expense(
            id = "exp-123",
            amount = 75.0,
            category = "طعام",
            note = "قهوة",
            createdAt = Instant.now(),
            balanceApplied = false,
        )

        viewModel.addExpense(newExpense)
        advanceUntilIdle()

        coVerify(atLeast = 1) { repository.updateState(any()) }
    }

    @Test
    fun deleteExpenseUpdatesRepositoryState() = runTest(testDispatcher) {
        val useCases = ViewModelUseCases(repository)
        val viewModel = MasrofyViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(),
            useCases = useCases,
        )
        advanceUntilIdle()

        viewModel.deleteExpense("exp-delete-1")
        advanceUntilIdle()

        coVerify(atLeast = 1) { repository.updateState(any()) }
    }

    @Test
    fun addPersonTagUpdatesRepositoryStateWithUuid() = runTest(testDispatcher) {
        val useCases = ViewModelUseCases(repository)
        val viewModel = MasrofyViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(),
            useCases = useCases,
        )
        advanceUntilIdle()

        val result = viewModel.addPersonTag(name = "محمد", colorHex = null, note = "صديق")
        advanceUntilIdle()

        assertTrue(result.isSuccess)
        coVerify(atLeast = 1) { repository.updateState(any()) }
    }

    @Test
    fun deletePersonTagClearsLinkedExpensesAndRemovesTag() = runTest(testDispatcher) {
        val tagId = "tag-target-1"
        val stateWithTag = initialState.copy(
            personTags = persistentListOf(
                com.masrofy.core.model.PersonTag(tagId, "أحمد", null, null, 1000L)
            ),
            expenses = persistentListOf(
                Expense("e1", 50.0, "طعام", "عشاء", Instant.now(), false, personId = tagId)
            )
        )
        coEvery { repository.observeState() } returns flowOf(stateWithTag)

        val useCases = ViewModelUseCases(repository)
        val viewModel = MasrofyViewModel(
            repository = repository,
            savedStateHandle = SavedStateHandle(),
            useCases = useCases,
        )
        advanceUntilIdle()

        val result = viewModel.deletePersonTag(tagId)
        advanceUntilIdle()

        assertTrue(result.isSuccess)
        coVerify(atLeast = 1) {
            repository.updateState(match { transform ->
                val resultState = transform(stateWithTag)
                resultState.personTags.none { it.id == tagId } &&
                    resultState.expenses.none { it.personId == tagId }
            })
        }
    }
}
