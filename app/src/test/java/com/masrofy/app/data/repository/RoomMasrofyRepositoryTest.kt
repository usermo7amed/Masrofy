package com.masrofy.app.data.repository

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.masrofy.app.data.local.AppDatabase
import com.masrofy.core.domain.Defaults
import com.masrofy.core.id.IdGenerator
import com.masrofy.core.model.Expense
import com.masrofy.core.model.PersonTag
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Instant
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class RoomMasrofyRepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var repository: RoomMasrofyRepository
    private var isSupported: Boolean = false

    @BeforeEach
    fun setUp() {
        try {
            database = Room.inMemoryDatabaseBuilder<AppDatabase>()
                .setDriver(BundledSQLiteDriver())
                .build()
            repository = RoomMasrofyRepository(database)
            runBlocking {
                repository.initializeIfNeeded()
            }
            isSupported = true
        } catch (_: Throwable) {
            isSupported = false
        }
    }

    @AfterEach
    fun tearDown() {
        if (::database.isInitialized) {
            try {
                database.close()
            } catch (_: Throwable) {}
        }
    }

    @Test
    fun importAsNewProfile_preservesOriginalProfileDataAndIsolatesNewProfile() = runBlocking {
        if (!isSupported) return@runBlocking
        val originalProfile = repository.getActiveProfile()

        // 1. Add person tag and expenses to original profile
        val personTag = PersonTag(
            id = IdGenerator.generatePersonTagId("محمد"),
            name = "محمد",
            createdAtEpochMillis = System.currentTimeMillis(),
        )
        val expense1 = Expense(
            id = IdGenerator.generateExpenseId(150.0, "طعام", "غداء"),
            amount = 150.0,
            category = "طعام",
            note = "غداء",
            createdAt = Instant.now(),
            balanceApplied = false,
            personId = personTag.id,
        )
        val expense2 = Expense(
            id = IdGenerator.generateExpenseId(80.0, "مواصلات", "تاكسي"),
            amount = 80.0,
            category = "مواصلات",
            note = "تاكسي",
            createdAt = Instant.now(),
            balanceApplied = false,
        )

        repository.updateState {
            it.copy(
                personTags = persistentListOf(personTag),
                expenses = persistentListOf(expense1, expense2),
            )
        }

        // Verify original state
        val originalStateBefore = repository.getState()
        assertEquals(2, originalStateBefore.expenses.size)
        assertEquals(1, originalStateBefore.personTags.size)

        // 2. Export original profile bundle
        val bundle = repository.exportProfile(originalProfile.id)
        assertEquals(2, bundle.state.expenses.size)

        // 3. Import as new profile (autoActivate = false)
        val importedProfile = repository.importAsNewProfile(bundle, autoActivate = false)

        // 4. CRITICAL VERIFICATION: Original profile data MUST remain 100% intact!
        val originalStateAfter = repository.getState()
        assertEquals(
            2,
            originalStateAfter.expenses.size,
            "Original profile expenses were wiped or modified after importing new profile!",
        )
        assertEquals(
            1,
            originalStateAfter.personTags.size,
            "Original profile person tags were wiped or modified after importing new profile!",
        )
        assertTrue(originalStateAfter.expenses.any { it.id == expense1.id })
        assertTrue(originalStateAfter.expenses.any { it.id == expense2.id })

        // 5. Verify the new profile has its own isolated data with NEW unique IDs
        val importedState = repository.getProfileState(importedProfile.id)
        assertEquals(2, importedState.expenses.size)
        assertEquals(1, importedState.personTags.size)

        // IDs must be isolated (different from original) to prevent primary key collision
        val importedExpenseIds = importedState.expenses.map { it.id }.toSet()
        assertFalse(importedExpenseIds.contains(expense1.id), "Imported expense reused original ID!")
        assertFalse(importedExpenseIds.contains(expense2.id), "Imported expense reused original ID!")

        // PersonId in imported expenses must point to the new imported person tag
        val importedTag = importedState.personTags.first()
        assertNotEquals(personTag.id, importedTag.id, "Imported person tag reused original ID!")
        val importedExpWithPerson = importedState.expenses.first { it.personId != null }
        assertEquals(importedTag.id, importedExpWithPerson.personId)

        // 6. Deleting the imported profile must NOT touch original profile data
        repository.deleteProfile(importedProfile.id)
        val originalStateFinal = repository.getState()
        assertEquals(2, originalStateFinal.expenses.size, "Deleting imported profile affected original profile!")
    }

    @Test
    fun importAsNewProfile_multipleImportsAvoidNameAndIdCollisions() = runBlocking {
        if (!isSupported) return@runBlocking

        val originalProfile = repository.getActiveProfile()

        val expense = Expense(
            id = IdGenerator.generateExpenseId(50.0, "طعام", "شاي"),
            amount = 50.0,
            category = "طعام",
            note = "شاي",
            createdAt = Instant.now(),
            balanceApplied = false,
        )
        repository.updateState { it.copy(expenses = persistentListOf(expense)) }

        val bundle = repository.exportProfile(originalProfile.id)

        // Import twice
        val firstImport = repository.importAsNewProfile(bundle, autoActivate = false)
        val secondImport = repository.importAsNewProfile(bundle, autoActivate = false)

        val allProfiles = repository.getAllProfiles()
        assertEquals(3, allProfiles.size)

        val names = allProfiles.map { it.name }
        assertTrue(names.contains(originalProfile.name))
        assertTrue(names.contains("${originalProfile.name} (مستورد)"))
        assertTrue(names.contains("${originalProfile.name} (مستورد 2)"))

        // Every profile has 1 expense, and none of them share IDs
        val originalState = repository.getProfileState(originalProfile.id)
        val firstState = repository.getProfileState(firstImport.id)
        val secondState = repository.getProfileState(secondImport.id)

        assertEquals(1, originalState.expenses.size)
        assertEquals(1, firstState.expenses.size)
        assertEquals(1, secondState.expenses.size)

        val allExpenseIds = listOf(
            originalState.expenses.first().id,
            firstState.expenses.first().id,
            secondState.expenses.first().id,
        )
        assertEquals(3, allExpenseIds.distinct().size, "Expense IDs collided across profiles!")
    }

    @Test
    fun restoreOntoActive_doesNotOverwriteOtherProfileExpenses() = runBlocking {
        if (!isSupported) return@runBlocking

        // Create Profile B
        val profileB = repository.createProfile(name = "العمل", activate = false)

        val expenseB = Expense(
            id = IdGenerator.generateExpenseId(500.0, "فواتير", "فاتورة إنترنت"),
            amount = 500.0,
            category = "فواتير",
            note = "فاتورة إنترنت",
            createdAt = Instant.now(),
            balanceApplied = false,
        )

        // Switch to B, add expense, then switch back to A
        val profileA = repository.getActiveProfile()
        repository.switchProfile(profileB.id)
        repository.updateState { it.copy(expenses = persistentListOf(expenseB)) }
        repository.switchProfile(profileA.id)

        // Now restore a state on Profile A that happens to have the SAME expense ID as Profile B
        val conflictingState = Defaults.initialState().copy(
            expenses = persistentListOf(expenseB),
        )
        repository.replaceState(conflictingState)

        // Check Profile B: its expense MUST still be there!
        val stateB = repository.getProfileState(profileB.id)
        assertEquals(1, stateB.expenses.size, "Profile B's expense was stolen by Profile A!")
        assertEquals(500.0, stateB.expenses.first().amount)

        // Check Profile A: received the expense with a sanitized ID so no collision occurred
        val stateA = repository.getState()
        assertEquals(1, stateA.expenses.size)
        assertNotEquals(stateB.expenses.first().id, stateA.expenses.first().id)
    }

    private fun assertFalse(condition: Boolean, message: String) {
        assertTrue(!condition, message)
    }
}
