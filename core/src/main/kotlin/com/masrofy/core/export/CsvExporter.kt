package com.masrofy.core.export

import com.masrofy.core.model.Expense
import com.masrofy.core.model.WeeklyCsvColumn
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object CsvExporter {
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    fun exportExpenses(
        expenses: List<Expense>,
        columns: List<WeeklyCsvColumn>,
        zoneId: ZoneId,
        includeHeader: Boolean = true,
        arabicHeaders: Boolean = false,
        personMap: Map<String, String> = emptyMap(),
        delimiter: Char = ',',
    ): String {
        require(columns.isNotEmpty()) { "CSV columns cannot be empty" }
        val uniqueColumns = columns.distinct()
        require(uniqueColumns.size == columns.size) { "CSV columns contain duplicates" }

        val d = delimiter.toString()
        val header = uniqueColumns.joinToString(d) { columnName(it, arabicHeaders) }
        val rows = expenses.sortedByDescending { it.createdAt }.map { expense ->
            uniqueColumns.joinToString(d) { column ->
                when (column) {
                    WeeklyCsvColumn.DATE -> csvEscape(expense.createdAt.atZone(zoneId).format(dateFormatter), delimiter)
                    WeeklyCsvColumn.CATEGORY -> csvEscape(expense.category, delimiter)
                    WeeklyCsvColumn.AMOUNT -> formatAmount(expense.amount)
                    WeeklyCsvColumn.NOTE -> csvEscape(expense.note.orEmpty(), delimiter)
                    WeeklyCsvColumn.PERSON -> {
                        val personName = expense.personId?.let { personMap[it] }.orEmpty()
                        csvEscape(personName, delimiter)
                    }
                    WeeklyCsvColumn.TAG -> {
                        val personName = expense.personId?.let { personMap[it] }?.takeIf { it.isNotBlank() }
                        val tagVal = if (personName != null) "#$personName" else ""
                        csvEscape(tagVal, delimiter)
                    }
                }
            }
        }

        return buildString {
            if (includeHeader) {
                append(header)
                append('\n')
            }
            rows.forEachIndexed { index, row ->
                append(row)
                if (index < rows.lastIndex) append('\n')
            }
        }
    }

    private fun columnName(column: WeeklyCsvColumn, arabicHeaders: Boolean): String = when (column) {
        WeeklyCsvColumn.DATE -> if (arabicHeaders) "التاريخ" else "date"
        WeeklyCsvColumn.CATEGORY -> if (arabicHeaders) "التصنيف" else "category"
        WeeklyCsvColumn.AMOUNT -> if (arabicHeaders) "المبلغ" else "amount"
        WeeklyCsvColumn.NOTE -> if (arabicHeaders) "الملاحظة" else "note"
        WeeklyCsvColumn.PERSON -> if (arabicHeaders) "الشخص" else "person"
        WeeklyCsvColumn.TAG -> if (arabicHeaders) "الإشارة" else "tag"
    }

    private fun formatAmount(amount: Double): String =
        String.format(Locale.US, "%.2f", amount).trimEnd('0').trimEnd('.')

    private fun csvEscape(value: String, delimiter: Char = ','): String {
        val escaped = value.replace("\"", "\"\"")
        return if (escaped.any { it == delimiter || it == '"' || it == '\n' || it == '\r' }) {
            "\"$escaped\""
        } else {
            escaped
        }
    }
}
