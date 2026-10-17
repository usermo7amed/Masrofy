package com.masrofy.core

import com.masrofy.core.backup.BackupEntry
import com.masrofy.core.backup.BackupManifest
import com.masrofy.core.domain.Defaults
import com.masrofy.core.export.BackupJsonCodec
import com.masrofy.core.id.IdGenerator
import com.masrofy.core.model.Expense
import com.masrofy.core.profile.BackupOperationType
import com.masrofy.core.profile.MergeDecision
import com.masrofy.core.profile.Profile
import com.masrofy.core.profile.ProfileComparator
import com.masrofy.core.profile.ProfileMatchConfidence
import com.masrofy.core.profile.ProfileMerger
import com.masrofy.core.model.PersonTag
import kotlinx.collections.immutable.persistentListOf
import java.time.Instant
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class ProfileAndStableIdTests {

    @Test
    fun idGenerator_createsValidCompositeIds() {
        val profileId = IdGenerator.generateProfileId("Personal", "#6D47A6")
        assertTrue(IdGenerator.isValidId(profileId, IdGenerator.PREFIX_PROFILE))
        assertTrue(profileId.startsWith("PRF-v1-"))

        val expenseId = IdGenerator.generateExpenseId(150.0, "طعام", "غداء عمل")
        assertTrue(IdGenerator.isValidId(expenseId, IdGenerator.PREFIX_EXPENSE))
        assertTrue(expenseId.startsWith("EXP-v1-"))

        val categoryId = IdGenerator.generateCategoryId("فواتير")
        assertTrue(IdGenerator.isValidId(categoryId, IdGenerator.PREFIX_CATEGORY))
        assertTrue(categoryId.startsWith("CAT-v1-"))
    }

    @Test
    fun idGenerator_detectsInvalidIds() {
        assertFalse(IdGenerator.isValidId(""))
        assertFalse(IdGenerator.isValidId("invalid-id"))
        assertFalse(IdGenerator.isValidId("EXP-v2-123-abc-def"))
        assertFalse(IdGenerator.isValidId("PRF-v1-invalid", IdGenerator.PREFIX_PROFILE))
    }

    @Test
    fun profileComparator_priorityMatching() {
        val p1 = Profile(id = "PRF-v1-100-abc-def", name = "Work", isActive = true, colorHex = "#00658A")
        val p2 = Profile(id = "PRF-v1-100-abc-def", name = "Different Name", isActive = false, colorHex = null)
        assertEquals(ProfileMatchConfidence.SAME_STABLE_ID, ProfileComparator.compare(p1, p2))

        val p3 = Profile(id = "PRF-v1-200-111-222", name = "Work", isActive = false, colorHex = "#00658A")
        assertEquals(ProfileMatchConfidence.SAME_NAME_AND_COLOR, ProfileComparator.compare(p1, p3))

        val p4 = Profile(id = "PRF-v1-300-333-444", name = "Work", isActive = false, colorHex = "#123456")
        assertEquals(ProfileMatchConfidence.SAME_NAME, ProfileComparator.compare(p1, p4))
    }

    @Test
    fun profileMerger_remapsCategoriesAndPreservesIntegrity() {
        val targetState = Defaults.initialState()
        val sourceExpense = Expense(
            id = IdGenerator.generateExpenseId(200.0, "بقالة", "سوبرماركت"),
            amount = 200.0,
            category = "بقالة",
            note = "سوبرماركت",
            createdAt = Instant.now(),
            balanceApplied = false,
        )
        val sourceState = targetState.copy(
            categories = persistentListOf("بقالة", "سياحة"),
            expenses = persistentListOf(sourceExpense),
        )

        // Merge with smart merge default
        val merged = ProfileMerger.merge(targetState, sourceState)
        assertTrue(merged.categories.contains("سياحة"))
        assertTrue(merged.expenses.any { it.amount == 200.0 && it.category == "بقالة" })
    }

    @Test
    fun profileMerger_handlesGranularMergeDecisions() {
        val targetState = Defaults.initialState()
        val sourceExpense = Expense(
            id = IdGenerator.generateExpenseId(100.0, "تصنيف_خاص", "ملاحظة"),
            amount = 100.0,
            category = "تصنيف_خاص",
            note = "ملاحظة",
            createdAt = Instant.now(),
            balanceApplied = false,
        )
        val sourceState = targetState.copy(
            categories = persistentListOf("تصنيف_خاص"),
            expenses = persistentListOf(sourceExpense),
        )

        // Test Skip decision -> falls back to "غير مصنف"
        val skipped = ProfileMerger.merge(
            target = targetState,
            source = sourceState,
            categoryDecisions = mapOf("تصنيف_خاص" to MergeDecision.Skip),
        )
        assertTrue(skipped.expenses.any { it.amount == 100.0 && it.category == ProfileMerger.FALLBACK_CATEGORY })
    }

    @Test
    fun backupManifest_autoPruningWorks() {
        var manifest = BackupManifest()
        for (i in 1..7) {
            val entry = BackupEntry(
                id = "bak-$i",
                fileName = "backup-$i.json",
                createdAt = "2026-09-02T10:0$i:00Z",
                operationType = BackupOperationType.AUTO_BEFORE_MERGE.name,
                description = "Auto backup $i",
                profileId = "PRF-1",
                profileName = "Main",
                expenseCount = 10,
                categoryCount = 5,
            )
            val (updated, pruned) = manifest.addAndPrune(entry, maxAutoBackups = 5)
            manifest = updated
            if (i > 5) {
                assertEquals(1, pruned.size)
            }
        }
        assertEquals(5, manifest.entries.size)
    }

    @Test
    fun backupJsonCodec_backwardCompatibility() {
        val state = Defaults.initialState()
        val json = BackupJsonCodec.encode(state)
        val decoded = BackupJsonCodec.decode(json)

        assertEquals(state.categories, decoded.state.categories)
        assertNotNull(decoded.profile)
    }

    @Test
    fun profileMerger_mergesPersonTagsAndRemapsExpenses() {
        val tagAhmedTarget = PersonTag(id = "PTG-1", name = "أحمد", colorHex = "#111111")
        val tagKhaledSource = PersonTag(id = "PTG-2", name = "خالد", colorHex = "#222222")
        val tagAhmedSource = PersonTag(id = "PTG-3", name = "أحمد", colorHex = "#333333")

        val targetState = Defaults.initialState().copy(
            personTags = persistentListOf(tagAhmedTarget),
        )

        val expenseAhmedSource = Expense(
            id = IdGenerator.generateExpenseId(50.0, "طعام", "غداء مع أحمد"),
            amount = 50.0,
            category = "طعام",
            note = "غداء مع أحمد",
            personId = "PTG-3",
            createdAt = Instant.now(),
            balanceApplied = false,
        )
        val expenseKhaledSource = Expense(
            id = IdGenerator.generateExpenseId(75.0, "طعام", "عشاء مع خالد"),
            amount = 75.0,
            category = "طعام",
            note = "عشاء مع خالد",
            personId = "PTG-2",
            createdAt = Instant.now(),
            balanceApplied = false,
        )

        val sourceState = Defaults.initialState().copy(
            personTags = persistentListOf(tagAhmedSource, tagKhaledSource),
            expenses = persistentListOf(expenseAhmedSource, expenseKhaledSource),
        )

        val merged = ProfileMerger.merge(targetState, sourceState)

        // Verify personTags: Ahmed kept target ID, Khaled was added
        assertEquals(2, merged.personTags.size)
        val ahmedTag = merged.personTags.find { it.name == "أحمد" }
        assertNotNull(ahmedTag)
        assertEquals("PTG-1", ahmedTag.id)

        val khaledTag = merged.personTags.find { it.name == "خالد" }
        assertNotNull(khaledTag)
        assertEquals("PTG-2", khaledTag.id)

        // Verify expenses remapping
        val remappedAhmedExpense = merged.expenses.find { it.amount == 50.0 }
        assertNotNull(remappedAhmedExpense)
        assertEquals("PTG-1", remappedAhmedExpense.personId)

        val remappedKhaledExpense = merged.expenses.find { it.amount == 75.0 }
        assertNotNull(remappedKhaledExpense)
        assertEquals("PTG-2", remappedKhaledExpense.personId)
    }

    @Test
    fun profileBundle_encodeAndDecodePreservesData() {
        val profile = Profile(id = "PRF-1", name = "حسابي الشخصي", isActive = true, colorHex = "#6D47A6")
        val personTag = PersonTag(id = "PTG-1", name = "محمد", colorHex = "#333333")
        val expense = Expense(
            id = "EXP-1",
            amount = 120.0,
            category = "تسوق",
            note = "ملابس",
            personId = "PTG-1",
            createdAt = Instant.now(),
            balanceApplied = true,
        )
        val state = Defaults.initialState().copy(
            personTags = persistentListOf(personTag),
            expenses = persistentListOf(expense),
        )

        val bundle = com.masrofy.core.profile.ProfileDataBundle(
            profile = profile,
            state = state,
        )

        val json = BackupJsonCodec.encodeBundle(bundle)
        assertTrue(json.contains("حسابي الشخصي"))
        assertTrue(json.contains("120.0"))

        val decoded = BackupJsonCodec.decode(json)
        assertEquals("حسابي الشخصي", decoded.profile.name)
        assertEquals(1, decoded.state.expenses.size)
        assertEquals(120.0, decoded.state.expenses.first().amount)
        assertEquals(1, decoded.state.personTags.size)
        assertEquals("محمد", decoded.state.personTags.first().name)

        val preview = BackupJsonCodec.previewState(decoded.state, Defaults.initialState())
        assertEquals(1, preview.expenseCount)
        assertEquals(1, preview.persons.size)
    }
}

