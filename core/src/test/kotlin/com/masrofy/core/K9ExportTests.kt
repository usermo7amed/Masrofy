package com.masrofy.core

import com.masrofy.core.domain.Defaults
import com.masrofy.core.export.BackupJsonCodec
import com.masrofy.core.export.CsvExporter
import com.masrofy.core.export.CsvImporter
import com.masrofy.core.model.Expense
import com.masrofy.core.model.PersonTag
import com.masrofy.core.model.WeeklyCsvColumn
import kotlinx.collections.immutable.persistentListOf
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class K9ExportTests {
    @Test
    fun backupRoundTripPreservesState() {
        val base = Defaults.initialState()
        val state = base.copy(
            expenses = persistentListOf(Expense("e1", 125.5, base.categories.first(), "وجبة، غداء", Instant.parse("2026-08-15T08:00:00Z"), false)),
        )
        val json = BackupJsonCodec.encode(state, Instant.parse("2026-08-15T09:00:00Z"))
        assertEquals(state, BackupJsonCodec.decode(json).state)
    }

    @Test
    fun invalidBackupIsRejected() {
        assertFailsWith<IllegalArgumentException> { BackupJsonCodec.decode("{not-json}") }
    }

    @Test
    fun csvEscapesCommasQuotesAndNewlines() {
        val expense = Expense("e2", 100.25, "طعام, خارج", "قال \"غداء\"\nثم دفع", Instant.parse("2026-08-15T08:00:00Z"), false)
        val csv = CsvExporter.exportExpenses(listOf(expense), listOf(WeeklyCsvColumn.DATE, WeeklyCsvColumn.CATEGORY, WeeklyCsvColumn.AMOUNT, WeeklyCsvColumn.NOTE), ZoneId.of("Africa/Cairo"))
        assertTrue(csv.contains("\"طعام, خارج\""))
        assertTrue(csv.contains("\"قال \"\"غداء\"\"\nثم دفع\""))
        assertTrue(csv.startsWith("date,category,amount,note"))
    }

    @Test
    fun csvImportAddsExpensesWithoutChangingExistingBalanceState() {
        val base = Defaults.initialState()
        val csv = "amount,category,note,createdAt\n125,مواصلات,تاكسي,2026-08-14T12:00:00Z"
        val next = CsvImporter.importExpenses(csv, base)
        assertEquals(1, next.expenses.size)
        assertEquals(125.0, next.expenses.first().amount)
        assertTrue(next.categories.contains("مواصلات"))
        assertEquals(base.settings.availableBalance, next.settings.availableBalance)
    }

    @Test
    fun exportedCsvRoundTripsLocalDateTimeWithoutLosingDate() {
        val base = Defaults.initialState()
        val expense = Expense("e3", 55.0, base.categories.first(), "سطر\nثاني", Instant.parse("2026-08-14T21:30:00Z"), false)
        val csv = CsvExporter.exportExpenses(
            listOf(expense),
            listOf(WeeklyCsvColumn.DATE, WeeklyCsvColumn.CATEGORY, WeeklyCsvColumn.AMOUNT, WeeklyCsvColumn.NOTE),
            ZoneId.of("Africa/Cairo"),
        )
        val imported = CsvImporter.importExpenses(csv, base, ZoneId.of("Africa/Cairo"))
        assertEquals(1, imported.expenses.size)
        assertEquals(expense.amount, imported.expenses.first().amount)
        assertEquals(expense.category, imported.expenses.first().category)
        assertEquals(expense.note, imported.expenses.first().note)
        assertEquals(expense.createdAt, imported.expenses.first().createdAt)
    }

    @Test
    fun csvImportRejectsMalformedRow() {
        val base = Defaults.initialState()
        assertFailsWith<IllegalArgumentException> {
            CsvImporter.importExpenses("amount,category\n-2,طعام", base)
        }
    }

    @Test
    fun csvImportDeduplicatesIdenticalRowsOnMerge() {
        val base = Defaults.initialState()
        val csv = "amount,category,note,createdAt\n125,مواصلات,تاكسي,2026-08-14T12:00:00Z"
        val firstImport = CsvImporter.importExpenses(csv, base, merge = true)
        assertEquals(1, firstImport.expenses.size)

        // Importing the same CSV again should NOT duplicate the expense
        val secondImport = CsvImporter.importExpenses(csv, firstImport, merge = true)
        assertEquals(1, secondImport.expenses.size)
        assertEquals(125.0, secondImport.expenses.first().amount)
    }

    @Test
    fun csvImportReplaceStrategySanitizesCategoryBudgets() {
        val base = Defaults.initialState().copy(
            settings = Defaults.initialState().settings.copy(
                categoryBudgets = mapOf("طعام" to 500.0, "سفر" to 1000.0),
            ),
        )
        val csv = "amount,category,note,createdAt\n200,فواتير,كهرباء,2026-08-14T12:00:00Z"
        val imported = CsvImporter.importExpenses(csv, base, merge = false)
        assertEquals(1, imported.expenses.size)
        assertEquals(listOf("فواتير"), imported.categories)
        assertEquals(emptyMap(), imported.settings.categoryBudgets)
        assertEquals("فواتير", imported.settings.defaultCategory)
    }

    @Test
    fun csvImportSupportsBothExcelFormattedAndIsoDates() {
        val base = Defaults.initialState()
        val csvExcel = "date,category,amount,note\n\"2026-08-15 14:30:00\",طعام,75.5,غداء"
        val importedExcel = CsvImporter.importExpenses(csvExcel, base, ZoneId.of("Africa/Cairo"))
        assertEquals(1, importedExcel.expenses.size)
        assertEquals(75.5, importedExcel.expenses.first().amount)

        val csvIso = "date,category,amount,note\n\"2026-08-15T14:30:00\",طعام,75.5,غداء"
        val importedIso = CsvImporter.importExpenses(csvIso, base, ZoneId.of("Africa/Cairo"))
        assertEquals(1, importedIso.expenses.size)
        assertEquals(75.5, importedIso.expenses.first().amount)
    }

    @Test
    fun backupRoundTripPreservesPersonTagsAndLinkedExpenses() {
        val base = Defaults.initialState()
        val tag = com.masrofy.core.model.PersonTag(
            id = "tag-uuid-123",
            name = "أحمد",
            colorHex = "#2196F3",
            note = "زميل العمل",
            createdAtEpochMillis = 1725648000000L,
        )
        val expense = Expense("e1", 150.0, base.categories.first(), "عشاء", Instant.parse("2026-08-15T08:00:00Z"), false, personId = tag.id)
        val state = base.copy(
            personTags = persistentListOf(tag),
            expenses = persistentListOf(expense),
        )
        val json = BackupJsonCodec.encode(state, Instant.parse("2026-08-15T09:00:00Z"))
        val decoded = BackupJsonCodec.decode(json).state
        assertEquals(1, decoded.personTags.size)
        assertEquals(tag, decoded.personTags.first())
        assertEquals(tag.id, decoded.expenses.first().personId)
    }

    @Test
    fun backupChecksumValidatesAndDetectsTampering() {
        val base = Defaults.initialState()
        val state = base.copy(
            expenses = persistentListOf(Expense("e1", 100.0, base.categories.first(), "اختبار", Instant.parse("2026-08-15T08:00:00Z"), false)),
        )
        val json = BackupJsonCodec.encode(state, Instant.parse("2026-08-15T09:00:00Z"))
        val decoded = BackupJsonCodec.decode(json)
        assertTrue(decoded.checksum != null && decoded.checksum.length == 64)

        // التلاعب بمبلغ المصروف دون تحديث الـ checksum يجب أن يُرمى بخطأ فوراً
        val tamperedJson = json.replace("100.0", "9999.0")
        assertFailsWith<IllegalArgumentException> {
            BackupJsonCodec.decode(tamperedJson)
        }
    }

    @Test
    fun csvImportAutoDetectsSemicolonDelimiterAndParsesPerson() {
        val base = Defaults.initialState()
        val csvSemicolon = "amount;category;note;person;createdAt\n250;طعام;عشاء;علي;2026-08-15T20:00:00Z"
        val imported = CsvImporter.importExpenses(csvSemicolon, base)
        assertEquals(1, imported.expenses.size)
        assertEquals(250.0, imported.expenses.first().amount)
        assertEquals("طعام", imported.expenses.first().category)
        assertEquals(1, imported.personTags.size)
        assertEquals("علي", imported.personTags.first().name)
        assertEquals(imported.personTags.first().id, imported.expenses.first().personId)
    }

    @Test
    fun fastExcelExportAndImportRoundTripPreservesExpensesAndPerson() {
        val base = Defaults.initialState()
        val tag = com.masrofy.core.model.PersonTag(
            id = "tag-fast-1",
            name = "سارة",
            colorHex = null,
            note = null,
            createdAtEpochMillis = 1725648000000L,
        )
        val expense = Expense("e-fast", 320.75, "تسوق", "ملابس", Instant.parse("2026-08-15T10:00:00Z"), false, personId = tag.id)
        val state = base.copy(
            categories = persistentListOf("تسوق"),
            personTags = persistentListOf(tag),
            expenses = persistentListOf(expense),
        )

        val baos = java.io.ByteArrayOutputStream()
        com.masrofy.core.export.FastExcelExporter.exportExpenses(
            expenses = state.expenses,
            columns = listOf(WeeklyCsvColumn.DATE, WeeklyCsvColumn.CATEGORY, WeeklyCsvColumn.AMOUNT, WeeklyCsvColumn.NOTE, WeeklyCsvColumn.PERSON),
            outputStream = baos,
            zoneId = ZoneId.of("UTC"),
            arabicHeaders = true,
            personMap = mapOf(tag.id to tag.name),
        )

        val excelBytes = baos.toByteArray()
        assertTrue(excelBytes.isNotEmpty())

        val bais = java.io.ByteArrayInputStream(excelBytes)
        val preview = com.masrofy.core.export.FastExcelImporter.preview(bais, Defaults.initialState(), ZoneId.of("UTC"))
        assertEquals(1, preview.expenseCount)
        assertEquals(320.75, preview.totalAmount)
        assertEquals(listOf("تسوق"), preview.categories)
        assertEquals(listOf("سارة"), preview.persons)

        val baisImport = java.io.ByteArrayInputStream(excelBytes)
        val reimported = com.masrofy.core.export.FastExcelImporter.importExpenses(baisImport, Defaults.initialState(), ZoneId.of("UTC"))
        assertEquals(1, reimported.expenses.size)
        assertEquals(320.75, reimported.expenses.first().amount)
        assertEquals("تسوق", reimported.expenses.first().category)
        assertEquals("ملابس", reimported.expenses.first().note)
        assertEquals(1, reimported.personTags.size)
        assertEquals("سارة", reimported.personTags.first().name)
    }

    @Test
    fun testFastExcelExportAndImportWithTagColumn() {
        val base = Defaults.initialState()
        val tag = PersonTag(
            id = "tag-ali",
            name = "علي",
            createdAtEpochMillis = 1725648000000L,
        )
        val expense = Expense("e-tag", 150.0, "طعام", "غداء", Instant.parse("2026-08-15T12:00:00Z"), false, personId = tag.id)
        val state = base.copy(
            categories = persistentListOf("طعام"),
            personTags = persistentListOf(tag),
            expenses = persistentListOf(expense),
        )

        val baos = java.io.ByteArrayOutputStream()
        com.masrofy.core.export.FastExcelExporter.exportExpenses(
            expenses = state.expenses,
            columns = listOf(WeeklyCsvColumn.DATE, WeeklyCsvColumn.CATEGORY, WeeklyCsvColumn.AMOUNT, WeeklyCsvColumn.NOTE, WeeklyCsvColumn.TAG),
            outputStream = baos,
            zoneId = ZoneId.of("UTC"),
            arabicHeaders = true,
            personMap = mapOf(tag.id to tag.name),
        )

        val excelBytes = baos.toByteArray()
        assertTrue(excelBytes.isNotEmpty())

        val baisImport = java.io.ByteArrayInputStream(excelBytes)
        val reimported = com.masrofy.core.export.FastExcelImporter.importExpenses(baisImport, Defaults.initialState(), ZoneId.of("UTC"))
        assertEquals(1, reimported.expenses.size)
        assertEquals(150.0, reimported.expenses.first().amount)
        assertEquals("طعام", reimported.expenses.first().category)
        assertEquals(1, reimported.personTags.size)
        assertEquals("علي", reimported.personTags.first().name)
        assertEquals(reimported.personTags.first().id, reimported.expenses.first().personId)
    }
}

