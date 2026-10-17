package com.masrofy.core

import com.masrofy.core.domain.Defaults
import com.masrofy.core.export.FastExcelExporter
import com.masrofy.core.model.Expense
import com.masrofy.core.model.WeeklyCsvColumn
import java.io.ByteArrayOutputStream
import java.time.Instant
import java.time.ZoneId
import kotlin.test.Test
import kotlin.test.assertTrue

class FastExcelExporterTest {

    @Test
    fun exportExpensesProducesValidXlsxStream() {
        val base = Defaults.initialState()
        val expenses = listOf(
            Expense("e1", 150.0, base.categories.first(), "غداء عمل", Instant.parse("2026-08-15T12:00:00Z"), false),
            Expense("e2", 45.5, base.categories.last(), "مترو", Instant.parse("2026-08-15T16:30:00Z"), false),
        )

        val out = ByteArrayOutputStream()
        FastExcelExporter.exportExpenses(
            expenses = expenses,
            columns = listOf(WeeklyCsvColumn.DATE, WeeklyCsvColumn.CATEGORY, WeeklyCsvColumn.AMOUNT, WeeklyCsvColumn.NOTE),
            outputStream = out,
            zoneId = ZoneId.of("Africa/Cairo"),
            arabicHeaders = true,
        )

        val bytes = out.toByteArray()
        // ملفات XLSX هي أرشيفات ZIP، وتبدأ بتوقيع PK\u0003\u0004 (0x50 0x4B 0x03 0x04)
        assertTrue(bytes.size > 100, "XLSX file must not be empty")
        assertTrue(bytes[0] == 0x50.toByte() && bytes[1] == 0x4B.toByte(), "Output must be valid XLSX ZIP structure")
    }

    @Test
    fun exportExpensesSupportsEnglishHeaders() {
        val expenses = listOf(
            Expense("e1", 200.0, "Food", "Dinner", Instant.now(), false)
        )
        val out = ByteArrayOutputStream()
        FastExcelExporter.exportExpenses(
            expenses = expenses,
            columns = listOf(WeeklyCsvColumn.CATEGORY, WeeklyCsvColumn.AMOUNT),
            outputStream = out,
            zoneId = ZoneId.of("UTC"),
            arabicHeaders = false,
        )
        val bytes = out.toByteArray()
        assertTrue(bytes.isNotEmpty())
    }
}
