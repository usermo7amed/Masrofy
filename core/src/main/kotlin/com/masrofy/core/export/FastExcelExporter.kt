package com.masrofy.core.export

import com.masrofy.core.model.Expense
import com.masrofy.core.model.WeeklyCsvColumn
import org.dhatim.fastexcel.Workbook
import java.io.OutputStream
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/**
 * خدمة تصدير ملفات Excel بصيغة (.xlsx) متطورة وفائقة الأداء باستخدام مكتبة FastExcel.
 *
 * تتضمن أوراق عمل متعددة:
 * 1. سجل المصروفات التفصيلي (مع أعمدة الشخص والوسم #TAG)
 * 2. ملخص التصنيفات وإحصائيات الإنفاق ونسب الاستهلاك
 * 3. ملخص الأشخاص والوسوم (#TAG) لتسهيل الفرز والعمليات المحاسبية
 */
object FastExcelExporter {
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")

    fun exportExpenses(
        expenses: List<Expense>,
        columns: List<WeeklyCsvColumn>,
        outputStream: OutputStream,
        zoneId: ZoneId,
        arabicHeaders: Boolean = true,
        personMap: Map<String, String> = emptyMap(),
        sheetTitle: String = if (arabicHeaders) "سجل المصروفات" else "Expenses",
    ) {
        require(columns.isNotEmpty()) { "Columns cannot be empty" }
        val uniqueColumns = columns.distinct()

        val workbook = Workbook(outputStream, "Masrofy", "1.0")

        // ══════════════════════════════════════════════════════════════════════
        // ورقة العمل 1: سجل المصروفات التفصيلي
        // ══════════════════════════════════════════════════════════════════════
        val expensesSheet = workbook.newWorksheet(sheetTitle)

        // 1. كتابة الترويسات (Headers) وتعيين عرض الأعمدة
        uniqueColumns.forEachIndexed { colIndex, col ->
            expensesSheet.value(0, colIndex, columnName(col, arabicHeaders))
            expensesSheet.style(0, colIndex).bold().set()
            val colWidth = when (col) {
                WeeklyCsvColumn.DATE -> 22.0
                WeeklyCsvColumn.CATEGORY -> 18.0
                WeeklyCsvColumn.AMOUNT -> 16.0
                WeeklyCsvColumn.NOTE -> 28.0
                WeeklyCsvColumn.PERSON -> 18.0
                WeeklyCsvColumn.TAG -> 16.0
            }
            expensesSheet.width(colIndex, colWidth)
        }

        // 2. كتابة الصفوف (Rows)
        val sortedExpenses = expenses.sortedByDescending { it.createdAt }
        sortedExpenses.forEachIndexed { rowIndex, expense ->
            val excelRow = rowIndex + 1
            uniqueColumns.forEachIndexed { colIndex, column ->
                when (column) {
                    WeeklyCsvColumn.DATE -> {
                        val formattedDate = expense.createdAt.atZone(zoneId).format(dateFormatter)
                        expensesSheet.value(excelRow, colIndex, formattedDate)
                    }
                    WeeklyCsvColumn.CATEGORY -> {
                        expensesSheet.value(excelRow, colIndex, expense.category)
                    }
                    WeeklyCsvColumn.AMOUNT -> {
                        expensesSheet.value(excelRow, colIndex, expense.amount)
                        expensesSheet.style(excelRow, colIndex).format("#,##0.00").set()
                    }
                    WeeklyCsvColumn.NOTE -> {
                        expensesSheet.value(excelRow, colIndex, expense.note.orEmpty())
                    }
                    WeeklyCsvColumn.PERSON -> {
                        val personName = expense.personId?.let { personMap[it] }.orEmpty()
                        expensesSheet.value(excelRow, colIndex, personName)
                    }
                    WeeklyCsvColumn.TAG -> {
                        val personName = expense.personId?.let { personMap[it] }?.takeIf { it.isNotBlank() }
                        val tagValue = if (personName != null) "#$personName" else ""
                        expensesSheet.value(excelRow, colIndex, tagValue)
                    }
                }
            }
        }

        // 3. صف المجموع الإجمالي (Total Row)
        val totalRowIndex = sortedExpenses.size + 1
        expensesSheet.value(totalRowIndex, 0, if (arabicHeaders) "الإجمالي" else "Total")
        expensesSheet.style(totalRowIndex, 0).bold().set()

        val amountColIndex = uniqueColumns.indexOf(WeeklyCsvColumn.AMOUNT)
        val totalAmount = sortedExpenses.sumOf { it.amount }
        if (amountColIndex >= 0) {
            expensesSheet.value(totalRowIndex, amountColIndex, totalAmount)
            expensesSheet.style(totalRowIndex, amountColIndex).bold().format("#,##0.00").set()
        }

        // ══════════════════════════════════════════════════════════════════════
        // ورقة العمل 2: ملخص التصنيفات (Category Summary)
        // ══════════════════════════════════════════════════════════════════════
        if (sortedExpenses.isNotEmpty()) {
            val catSheetTitle = if (arabicHeaders) "ملخص التصنيفات" else "Category Summary"
            val categorySheet = workbook.newWorksheet(catSheetTitle)

            categorySheet.value(0, 0, if (arabicHeaders) "التصنيف" else "Category")
            categorySheet.value(0, 1, if (arabicHeaders) "إجمالي المبلغ" else "Total Amount")
            categorySheet.value(0, 2, if (arabicHeaders) "عدد المعاملات" else "Transactions")
            categorySheet.value(0, 3, if (arabicHeaders) "النسبة" else "Percentage")

            categorySheet.style(0, 0).bold().set()
            categorySheet.style(0, 1).bold().set()
            categorySheet.style(0, 2).bold().set()
            categorySheet.style(0, 3).bold().set()

            categorySheet.width(0, 20.0)
            categorySheet.width(1, 18.0)
            categorySheet.width(2, 16.0)
            categorySheet.width(3, 15.0)

            val categoryGroups = sortedExpenses.groupBy { it.category }
                .map { (cat, list) -> Triple(cat, list.sumOf { it.amount }, list.size) }
                .sortedByDescending { it.second }

            categoryGroups.forEachIndexed { index, (cat, sum, count) ->
                val r = index + 1
                categorySheet.value(r, 0, cat)
                categorySheet.value(r, 1, sum)
                categorySheet.style(r, 1).format("#,##0.00").set()
                categorySheet.value(r, 2, count)
                val pct = if (totalAmount > 0.0) (sum / totalAmount) else 0.0
                categorySheet.value(r, 3, pct)
                categorySheet.style(r, 3).format("0.0%").set()
            }

            val catTotalRow = categoryGroups.size + 1
            categorySheet.value(catTotalRow, 0, if (arabicHeaders) "الإجمالي" else "Total")
            categorySheet.style(catTotalRow, 0).bold().set()
            categorySheet.value(catTotalRow, 1, totalAmount)
            categorySheet.style(catTotalRow, 1).bold().format("#,##0.00").set()
            categorySheet.value(catTotalRow, 2, sortedExpenses.size)
            categorySheet.style(catTotalRow, 2).bold().set()
            categorySheet.value(catTotalRow, 3, if (totalAmount > 0.0) 1.0 else 0.0)
            categorySheet.style(catTotalRow, 3).bold().format("0.0%").set()
        }

        // ══════════════════════════════════════════════════════════════════════
        // ورقة العمل 3: ملخص الأشخاص والوسوم (Person & Tag Summary)
        // ══════════════════════════════════════════════════════════════════════
        val hasAnyPerson = sortedExpenses.any { it.personId != null } || personMap.isNotEmpty()
        if (sortedExpenses.isNotEmpty() && hasAnyPerson) {
            val personSheetTitle = if (arabicHeaders) "ملخص الأشخاص والوسوم" else "Persons & Tags Summary"
            val personSheet = workbook.newWorksheet(personSheetTitle)

            personSheet.value(0, 0, if (arabicHeaders) "الشخص / الجهة" else "Person")
            personSheet.value(0, 1, if (arabicHeaders) "الوسم / الإشارة" else "Tag #")
            personSheet.value(0, 2, if (arabicHeaders) "إجمالي المبلغ" else "Total Amount")
            personSheet.value(0, 3, if (arabicHeaders) "عدد المعاملات" else "Transactions")
            personSheet.value(0, 4, if (arabicHeaders) "النسبة" else "Percentage")

            personSheet.style(0, 0).bold().set()
            personSheet.style(0, 1).bold().set()
            personSheet.style(0, 2).bold().set()
            personSheet.style(0, 3).bold().set()
            personSheet.style(0, 4).bold().set()

            personSheet.width(0, 20.0)
            personSheet.width(1, 16.0)
            personSheet.width(2, 18.0)
            personSheet.width(3, 16.0)
            personSheet.width(4, 15.0)

            val personGroups = sortedExpenses.groupBy { it.personId }
            val personRows = personGroups.map { (personId, list) ->
                val name = personId?.let { personMap[it] }
                val displayName = name ?: if (arabicHeaders) "مصروفات عامة (بدون شخص)" else "General (Unassigned)"
                val tag = if (name != null) "#$name" else "-"
                val sum = list.sumOf { it.amount }
                val count = list.size
                Tuple5(displayName, tag, sum, count, if (totalAmount > 0.0) sum / totalAmount else 0.0)
            }.sortedByDescending { it.sum }

            personRows.forEachIndexed { index, item ->
                val r = index + 1
                personSheet.value(r, 0, item.name)
                personSheet.value(r, 1, item.tag)
                personSheet.value(r, 2, item.sum)
                personSheet.style(r, 2).format("#,##0.00").set()
                personSheet.value(r, 3, item.count)
                personSheet.value(r, 4, item.pct)
                personSheet.style(r, 4).format("0.0%").set()
            }

            val pTotalRow = personRows.size + 1
            personSheet.value(pTotalRow, 0, if (arabicHeaders) "الإجمالي" else "Total")
            personSheet.style(pTotalRow, 0).bold().set()
            personSheet.value(pTotalRow, 1, "-")
            personSheet.value(pTotalRow, 2, totalAmount)
            personSheet.style(pTotalRow, 2).bold().format("#,##0.00").set()
            personSheet.value(pTotalRow, 3, sortedExpenses.size)
            personSheet.style(pTotalRow, 3).bold().set()
            personSheet.value(pTotalRow, 4, if (totalAmount > 0.0) 1.0 else 0.0)
            personSheet.style(pTotalRow, 4).bold().format("0.0%").set()
        }

        workbook.finish()
    }

    private data class Tuple5(val name: String, val tag: String, val sum: Double, val count: Int, val pct: Double)

    private fun columnName(column: WeeklyCsvColumn, arabicHeaders: Boolean): String = when (column) {
        WeeklyCsvColumn.DATE -> if (arabicHeaders) "التاريخ والوقت" else "Date & Time"
        WeeklyCsvColumn.CATEGORY -> if (arabicHeaders) "التصنيف" else "Category"
        WeeklyCsvColumn.AMOUNT -> if (arabicHeaders) "المبلغ" else "Amount"
        WeeklyCsvColumn.NOTE -> if (arabicHeaders) "الملاحظات" else "Note"
        WeeklyCsvColumn.PERSON -> if (arabicHeaders) "الشخص / الجهة" else "Person"
        WeeklyCsvColumn.TAG -> if (arabicHeaders) "الإشارة #" else "Tag #"
    }
}
