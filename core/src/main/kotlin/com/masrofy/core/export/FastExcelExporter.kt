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
 * 1. لوحة البيانات (Dashboard) – ملخص إحصائي شامل وسريع القراءة
 * 2. سجل المصروفات التفصيلي (مع تلوين صفوف متبادل وتجميد الترويسة)
 * 3. ملخص التصنيفات مع الإحصائيات والنسب والمتوسطات
 * 4. التحليل الزمني الشهري للإنفاق
 * 5. ملخص الأشخاص والوسوم (#TAG) – يظهر فقط إن وُجدت بيانات
 *
 * مزايا التنسيق:
 * - ترويسات بلون خلفية احترافي وخط أبيض عريض
 * - صفوف متبادلة الألوان (Zebra Striping) لتسهيل القراءة
 * - صف الإجمالي بتمييز خاص (لون داكن وخط عريض)
 * - تجميد الصف الأول (Freeze Pane) في جميع الأوراق
 * - حدود رفيعة لجميع الخلايا للوضوح البصري
 * - تنسيق أرقام محاسبي (#,##0.00)
 */
object FastExcelExporter {
    private val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
    private val monthFormatter = DateTimeFormatter.ofPattern("yyyy-MM")
    private val monthDisplayFormatter = DateTimeFormatter.ofPattern("MMM yyyy")

    // ── لوحة الألوان الاحترافية ──────────────────────────────────────────────
    /** لون الترويسة الرئيسية – نيلي أزرق داكن */
    private const val COLOR_HEADER_BG = "1E3A5F"
    /** لون خط الترويسة – أبيض نقي */
    private const val COLOR_HEADER_FONT = "FFFFFF"
    /** لون صف الإجمالي – نيلي متوسط */
    private const val COLOR_TOTAL_BG = "2E5E9B"
    /** لون خط الإجمالي – أبيض */
    private const val COLOR_TOTAL_FONT = "FFFFFF"
    /** لون الصف الفردي – أبيض */
    private const val COLOR_ROW_ODD = "FFFFFF"
    /** لون الصف الزوجي – رمادي فاتح جداً */
    private const val COLOR_ROW_EVEN = "EFF3FA"
    /** لون خط البيانات العادية – رمادي داكن */
    private const val COLOR_DATA_FONT = "1A1A2E"
    /** لون ترويسة لوحة البيانات – أخضر غامق */
    private const val COLOR_DASH_HEADER_BG = "145A32"
    /** لون خلايا القيمة في لوحة البيانات – أصفر فاتح */
    private const val COLOR_DASH_VALUE_BG = "FEF9E7"
    private const val COLOR_DASH_VALUE_FONT = "1A1A2E"
    /** لون ترويسة ورقة التصنيفات – بنفسجي غامق */
    private const val COLOR_CAT_HEADER_BG = "4A235A"
    /** لون ترويسة ورقة التحليل الزمني – بني داكن */
    private const val COLOR_TIME_HEADER_BG = "6E2C00"
    /** لون ترويسة ورقة الأشخاص – تيل داكن */
    private const val COLOR_PERSON_HEADER_BG = "0E6655"
    /** لون حدود الخلايا – رمادي فاتح */
    private const val COLOR_BORDER = "B0BEC5"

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
        val sortedExpenses = expenses.sortedByDescending { it.createdAt }
        val totalAmount = sortedExpenses.sumOf { it.amount }

        // ══════════════════════════════════════════════════════════════════════
        // ورقة العمل 1: سجل المصروفات التفصيلي (الورقة الأساسية للتوافق والاستيراد)
        // ══════════════════════════════════════════════════════════════════════
        val expensesSheet = workbook.newWorksheet(sheetTitle)

        // — تحديد عرض الأعمدة وكتابة الترويسات —
        uniqueColumns.forEachIndexed { colIndex, col ->
            val colWidth = when (col) {
                WeeklyCsvColumn.DATE -> 22.0
                WeeklyCsvColumn.CATEGORY -> 20.0
                WeeklyCsvColumn.AMOUNT -> 18.0
                WeeklyCsvColumn.NOTE -> 30.0
                WeeklyCsvColumn.PERSON -> 20.0
                WeeklyCsvColumn.TAG -> 16.0
            }
            expensesSheet.width(colIndex, colWidth)
            expensesSheet.value(0, colIndex, columnName(col, arabicHeaders))
        }
        // تنسيق صف الترويسة دفعةً واحدة
        expensesSheet.range(0, 0, 0, uniqueColumns.size - 1).style()
            .bold()
            .fillColor(COLOR_HEADER_BG)
            .fontColor(COLOR_HEADER_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        expensesSheet.freezePane(0, 1)

        // — صفوف البيانات مع ألوان متبادلة —
        sortedExpenses.forEachIndexed { rowIndex, expense ->
            val excelRow = rowIndex + 1
            val isEven = rowIndex % 2 == 1
            val rowBg = if (isEven) COLOR_ROW_EVEN else COLOR_ROW_ODD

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
                        expensesSheet.style(excelRow, colIndex)
                            .fillColor(rowBg).fontColor(COLOR_DATA_FONT)
                            .format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER)
                            .set()
                        return@forEachIndexed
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
                expensesSheet.style(excelRow, colIndex)
                    .fillColor(rowBg).fontColor(COLOR_DATA_FONT)
                    .borderStyle("thin").borderColor(COLOR_BORDER)
                    .set()
            }
        }

        // — صف المجموع الإجمالي —
        val totalRowIndex = sortedExpenses.size + 1
        expensesSheet.value(totalRowIndex, 0, if (arabicHeaders) "\u25B6 الإجمالي" else "\u25B6 Total")
        val amountColIndex = uniqueColumns.indexOf(WeeklyCsvColumn.AMOUNT)
        if (amountColIndex >= 0) {
            expensesSheet.value(totalRowIndex, amountColIndex, totalAmount)
        }
        expensesSheet.range(totalRowIndex, 0, totalRowIndex, uniqueColumns.size - 1).style()
            .bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        if (amountColIndex >= 0) {
            expensesSheet.style(totalRowIndex, amountColIndex)
                .bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT)
                .format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER)
                .set()
        }

        // ══════════════════════════════════════════════════════════════════════
        // ورقة العمل 2: لوحة المؤشرات الإحصائية العامة (Dashboard)
        // ══════════════════════════════════════════════════════════════════════
        if (sortedExpenses.isNotEmpty()) {
            writeDashboardSheet(workbook, sortedExpenses, totalAmount, arabicHeaders, zoneId)
        }

        // ══════════════════════════════════════════════════════════════════════
        // ورقة العمل 3: ملخص التصنيفات
        // ══════════════════════════════════════════════════════════════════════
        if (sortedExpenses.isNotEmpty()) {
            writeCategorySheet(workbook, sortedExpenses, totalAmount, arabicHeaders)
        }

        // ══════════════════════════════════════════════════════════════════════
        // ورقة العمل 4: التحليل الزمني الشهري
        // ══════════════════════════════════════════════════════════════════════
        if (sortedExpenses.isNotEmpty()) {
            writeMonthlySheet(workbook, sortedExpenses, totalAmount, arabicHeaders, zoneId)
        }

        // ══════════════════════════════════════════════════════════════════════
        // ورقة العمل 5: ملخص الأشخاص والوسوم
        // ══════════════════════════════════════════════════════════════════════
        val hasAnyPerson = sortedExpenses.any { it.personId != null } || personMap.isNotEmpty()
        if (sortedExpenses.isNotEmpty() && hasAnyPerson) {
            writePersonSheet(workbook, sortedExpenses, totalAmount, arabicHeaders, personMap)
        }

        workbook.finish()
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ورقة لوحة البيانات (Dashboard)
    // ══════════════════════════════════════════════════════════════════════════
    private fun writeDashboardSheet(
        workbook: Workbook,
        expenses: List<Expense>,
        totalAmount: Double,
        arabicHeaders: Boolean,
        zoneId: ZoneId,
    ) {
        val title = if (arabicHeaders) "\u0644\u0648\u062d\u0629 \u0627\u0644\u0628\u064a\u0627\u0646\u0627\u062a" else "Dashboard"
        val ws = workbook.newWorksheet(title)
        ws.width(0, 30.0)
        ws.width(1, 22.0)

        val catCount = expenses.map { it.category }.distinct().size
        val txCount = expenses.size
        val avgAmount = if (txCount > 0) totalAmount / txCount else 0.0
        val maxExpense = expenses.maxByOrNull { it.amount }
        val minExpense = expenses.minByOrNull { it.amount }
        val datesSorted = expenses.sortedBy { it.createdAt }
        val dateStart = datesSorted.firstOrNull()?.createdAt?.atZone(zoneId)?.format(dateFormatter).orEmpty()
        val dateEnd = datesSorted.lastOrNull()?.createdAt?.atZone(zoneId)?.format(dateFormatter).orEmpty()
        val personCount = expenses.mapNotNull { it.personId }.distinct().size

        data class KpiRow(val label: String, val value: Any, val isAmount: Boolean = false)

        val rows: List<KpiRow> = if (arabicHeaders) listOf(
            KpiRow("\uD83D\uDCCA \u0625\u062c\u0645\u0627\u0644\u064a \u0627\u0644\u0645\u0635\u0631\u0648\u0641\u0627\u062a", totalAmount, isAmount = true),
            KpiRow("\uD83D\uDD22 \u0639\u062f\u062f \u0627\u0644\u0639\u0645\u0644\u064a\u0627\u062a", txCount),
            KpiRow("\uD83D\uDCC1 \u0639\u062f\u062f \u0627\u0644\u062a\u0635\u0646\u064a\u0641\u0627\u062a", catCount),
            KpiRow("\uD83D\uDC65 \u0639\u062f\u062f \u0627\u0644\u0623\u0634\u062e\u0627\u0635 / \u0627\u0644\u062c\u0647\u0627\u062a", personCount),
            KpiRow("\uD83D\uDCC8 \u0645\u062a\u0648\u0633\u0637 \u0642\u064a\u0645\u0629 \u0627\u0644\u0639\u0645\u0644\u064a\u0629", avgAmount, isAmount = true),
            KpiRow("\uD83D\uDD3A \u0623\u0639\u0644\u0649 \u0645\u0635\u0631\u0648\u0641", maxExpense?.amount ?: 0.0, isAmount = true),
            KpiRow("\uD83D\uDD3B \u0623\u0642\u0644 \u0645\u0635\u0631\u0648\u0641", minExpense?.amount ?: 0.0, isAmount = true),
            KpiRow("\uD83C\uDFF7 \u062a\u0635\u0646\u064a\u0641 \u0623\u0639\u0644\u0649 \u0645\u0635\u0631\u0648\u0641", maxExpense?.category.orEmpty()),
            KpiRow("\uD83D\uDCC5 \u0623\u0642\u062f\u0645 \u0639\u0645\u0644\u064a\u0629", dateStart),
            KpiRow("\uD83D\uDCC5 \u0623\u062d\u062f\u062b \u0639\u0645\u0644\u064a\u0629", dateEnd),
        ) else listOf(
            KpiRow("\uD83D\uDCCA Total Spending", totalAmount, isAmount = true),
            KpiRow("\uD83D\uDD22 Transaction Count", txCount),
            KpiRow("\uD83D\uDCC1 Category Count", catCount),
            KpiRow("\uD83D\uDC65 Person / Entity Count", personCount),
            KpiRow("\uD83D\uDCC8 Average Transaction", avgAmount, isAmount = true),
            KpiRow("\uD83D\uDD3A Highest Expense", maxExpense?.amount ?: 0.0, isAmount = true),
            KpiRow("\uD83D\uDD3B Lowest Expense", minExpense?.amount ?: 0.0, isAmount = true),
            KpiRow("\uD83C\uDFF7 Top Expense Category", maxExpense?.category.orEmpty()),
            KpiRow("\uD83D\uDCC5 Earliest Transaction", dateStart),
            KpiRow("\uD83D\uDCC5 Latest Transaction", dateEnd),
        )

        val headerLabel = if (arabicHeaders) "\u0645\u0624\u0634\u0631 \u0627\u0644\u0623\u062f\u0627\u0621 (KPI)" else "Key Performance Indicator"
        val headerValue = if (arabicHeaders) "\u0627\u0644\u0642\u064a\u0645\u0629" else "Value"
        ws.value(0, 0, headerLabel)
        ws.value(0, 1, headerValue)
        ws.range(0, 0, 0, 1).style()
            .bold().fillColor(COLOR_DASH_HEADER_BG).fontColor(COLOR_HEADER_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        ws.freezePane(0, 1)

        rows.forEachIndexed { idx, kpi ->
            val r = idx + 1
            val rowBg = if (idx % 2 == 1) COLOR_ROW_EVEN else COLOR_ROW_ODD

            ws.value(r, 0, kpi.label)
            ws.style(r, 0)
                .bold().fillColor(rowBg).fontColor(COLOR_DATA_FONT)
                .borderStyle("thin").borderColor(COLOR_BORDER)
                .set()

            if (kpi.value is Double) {
                ws.value(r, 1, kpi.value)
                if (kpi.isAmount) {
                    ws.style(r, 1)
                        .fillColor(COLOR_DASH_VALUE_BG).fontColor(COLOR_DASH_VALUE_FONT)
                        .format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER)
                        .set()
                } else {
                    ws.style(r, 1)
                        .fillColor(COLOR_DASH_VALUE_BG).fontColor(COLOR_DASH_VALUE_FONT)
                        .borderStyle("thin").borderColor(COLOR_BORDER)
                        .set()
                }
            } else if (kpi.value is Int) {
                ws.value(r, 1, kpi.value)
                ws.style(r, 1)
                    .fillColor(COLOR_DASH_VALUE_BG).fontColor(COLOR_DASH_VALUE_FONT)
                    .borderStyle("thin").borderColor(COLOR_BORDER)
                    .set()
            } else {
                ws.value(r, 1, kpi.value.toString())
                ws.style(r, 1)
                    .fillColor(COLOR_DASH_VALUE_BG).fontColor(COLOR_DASH_VALUE_FONT)
                    .borderStyle("thin").borderColor(COLOR_BORDER)
                    .set()
            }
        }
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ورقة ملخص التصنيفات
    // ══════════════════════════════════════════════════════════════════════════
    private fun writeCategorySheet(
        workbook: Workbook,
        expenses: List<Expense>,
        totalAmount: Double,
        arabicHeaders: Boolean,
    ) {
        val sheetTitle = if (arabicHeaders) "\u0645\u0644\u062e\u0635 \u0627\u0644\u062a\u0635\u0646\u064a\u0641\u0627\u062a" else "Category Summary"
        val ws = workbook.newWorksheet(sheetTitle)

        val headers = if (arabicHeaders)
            listOf("\u0627\u0644\u062a\u0635\u0646\u064a\u0641", "\u0625\u062c\u0645\u0627\u0644\u064a \u0627\u0644\u0645\u0628\u0644\u063a", "\u0639\u062f\u062f \u0627\u0644\u0645\u0639\u0627\u0645\u0644\u0627\u062a", "\u0627\u0644\u0645\u062a\u0648\u0633\u0637", "\u0627\u0644\u062d\u0635\u0629 %", "\u0623\u0639\u0644\u0649 \u0645\u0635\u0631\u0648\u0641")
        else
            listOf("Category", "Total Amount", "Transactions", "Average", "Share %", "Max Expense")

        val colWidths = listOf(22.0, 18.0, 18.0, 16.0, 14.0, 16.0)
        headers.forEachIndexed { i, h ->
            ws.value(0, i, h)
            ws.width(i, colWidths[i])
        }
        ws.range(0, 0, 0, headers.size - 1).style()
            .bold().fillColor(COLOR_CAT_HEADER_BG).fontColor(COLOR_HEADER_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        ws.freezePane(0, 1)

        data class CatStat(val cat: String, val sum: Double, val count: Int, val avg: Double, val max: Double)

        val categoryGroups = expenses.groupBy { it.category }
            .map { (cat, list) ->
                val sum = list.sumOf { it.amount }
                CatStat(cat, sum, list.size, sum / list.size, list.maxOf { it.amount })
            }
            .sortedByDescending { it.sum }

        categoryGroups.forEachIndexed { index, stat ->
            val r = index + 1
            val rowBg = if (index % 2 == 1) COLOR_ROW_EVEN else COLOR_ROW_ODD
            val pct = if (totalAmount > 0.0) (stat.sum / totalAmount) else 0.0

            ws.value(r, 0, stat.cat)
            ws.value(r, 1, stat.sum)
            ws.value(r, 2, stat.count)
            ws.value(r, 3, stat.avg)
            ws.value(r, 4, pct)
            ws.value(r, 5, stat.max)

            ws.style(r, 0).fillColor(rowBg).fontColor(COLOR_DATA_FONT).borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 1).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 2).fillColor(rowBg).fontColor(COLOR_DATA_FONT).borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 3).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 4).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("0.0%").borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 5).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
        }

        val catTotalRow = categoryGroups.size + 1
        val overallAvg = if (expenses.isNotEmpty()) totalAmount / expenses.size else 0.0
        ws.value(catTotalRow, 0, if (arabicHeaders) "\u25B6 \u0627\u0644\u0625\u062c\u0645\u0627\u0644\u064a" else "\u25B6 Total")
        ws.value(catTotalRow, 1, totalAmount)
        ws.value(catTotalRow, 2, expenses.size)
        ws.value(catTotalRow, 3, overallAvg)
        ws.value(catTotalRow, 4, if (totalAmount > 0.0) 1.0 else 0.0)
        ws.value(catTotalRow, 5, expenses.maxOfOrNull { it.amount } ?: 0.0)

        ws.range(catTotalRow, 0, catTotalRow, headers.size - 1).style()
            .bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        ws.style(catTotalRow, 1).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
        ws.style(catTotalRow, 3).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
        ws.style(catTotalRow, 4).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("0.0%").borderStyle("thin").borderColor(COLOR_BORDER).set()
        ws.style(catTotalRow, 5).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ورقة التحليل الزمني الشهري
    // ══════════════════════════════════════════════════════════════════════════
    private fun writeMonthlySheet(
        workbook: Workbook,
        expenses: List<Expense>,
        totalAmount: Double,
        arabicHeaders: Boolean,
        zoneId: ZoneId,
    ) {
        val sheetTitle = if (arabicHeaders) "\u0627\u0644\u062a\u062d\u0644\u064a\u0644 \u0627\u0644\u0634\u0647\u0631\u064a" else "Monthly Analysis"
        val ws = workbook.newWorksheet(sheetTitle)

        val headers = if (arabicHeaders)
            listOf("\u0627\u0644\u0634\u0647\u0631", "\u0625\u062c\u0645\u0627\u0644\u064a \u0627\u0644\u0625\u0646\u0641\u0627\u0642", "\u0639\u062f\u062f \u0627\u0644\u0639\u0645\u0644\u064a\u0627\u062a", "\u0627\u0644\u0645\u062a\u0648\u0633\u0637 \u0627\u0644\u064a\u0648\u0645\u064a", "\u0627\u0644\u062d\u0635\u0629 %", "\u0623\u0639\u0644\u0649 \u064a\u0648\u0645 \u0625\u0646\u0641\u0627\u0642\u0627\u064b")
        else
            listOf("Month", "Total Spending", "Transactions", "Daily Average", "Share %", "Peak Day")

        val colWidths = listOf(18.0, 18.0, 18.0, 18.0, 14.0, 18.0)
        headers.forEachIndexed { i, h ->
            ws.value(0, i, h)
            ws.width(i, colWidths[i])
        }
        ws.range(0, 0, 0, headers.size - 1).style()
            .bold().fillColor(COLOR_TIME_HEADER_BG).fontColor(COLOR_HEADER_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        ws.freezePane(0, 1)

        data class MonthStat(
            val monthKey: String,
            val monthDisplay: String,
            val sum: Double,
            val count: Int,
            val daysInMonth: Int,
            val peakDay: String,
        )

        val monthlyGroups = expenses.groupBy { expense ->
            expense.createdAt.atZone(zoneId).format(monthFormatter)
        }.map { (monthKey, list) ->
            val zdt = list.first().createdAt.atZone(zoneId)
            val monthDisplay = zdt.format(monthDisplayFormatter)
            val daysInMonth = zdt.toLocalDate().lengthOfMonth()
            val sum = list.sumOf { it.amount }
            val count = list.size
            val peakDay = list.groupBy { it.createdAt.atZone(zoneId).toLocalDate() }
                .maxByOrNull { (_, dayList) -> dayList.sumOf { it.amount } }
                ?.key?.toString() ?: ""
            MonthStat(monthKey, monthDisplay, sum, count, daysInMonth, peakDay)
        }.sortedBy { it.monthKey }

        monthlyGroups.forEachIndexed { index, stat ->
            val r = index + 1
            val rowBg = if (index % 2 == 1) COLOR_ROW_EVEN else COLOR_ROW_ODD
            val dailyAvg = if (stat.daysInMonth > 0) stat.sum / stat.daysInMonth else 0.0
            val pct = if (totalAmount > 0.0) stat.sum / totalAmount else 0.0

            ws.value(r, 0, stat.monthDisplay)
            ws.value(r, 1, stat.sum)
            ws.value(r, 2, stat.count)
            ws.value(r, 3, dailyAvg)
            ws.value(r, 4, pct)
            ws.value(r, 5, stat.peakDay)

            ws.style(r, 0).fillColor(rowBg).fontColor(COLOR_DATA_FONT).borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 1).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 2).fillColor(rowBg).fontColor(COLOR_DATA_FONT).borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 3).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 4).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("0.0%").borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 5).fillColor(rowBg).fontColor(COLOR_DATA_FONT).borderStyle("thin").borderColor(COLOR_BORDER).set()
        }

        val mTotalRow = monthlyGroups.size + 1
        ws.value(mTotalRow, 0, if (arabicHeaders) "\u25B6 \u0627\u0644\u0625\u062c\u0645\u0627\u0644\u064a" else "\u25B6 Total")
        ws.value(mTotalRow, 1, totalAmount)
        ws.value(mTotalRow, 2, expenses.size)
        ws.value(mTotalRow, 3, "-")
        ws.value(mTotalRow, 4, if (totalAmount > 0.0) 1.0 else 0.0)
        ws.value(mTotalRow, 5, "-")

        ws.range(mTotalRow, 0, mTotalRow, headers.size - 1).style()
            .bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        ws.style(mTotalRow, 1).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
        ws.style(mTotalRow, 4).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("0.0%").borderStyle("thin").borderColor(COLOR_BORDER).set()
    }

    // ══════════════════════════════════════════════════════════════════════════
    // ورقة ملخص الأشخاص والوسوم
    // ══════════════════════════════════════════════════════════════════════════
    private fun writePersonSheet(
        workbook: Workbook,
        expenses: List<Expense>,
        totalAmount: Double,
        arabicHeaders: Boolean,
        personMap: Map<String, String>,
    ) {
        val sheetTitle = if (arabicHeaders) "\u0645\u0644\u062e\u0635 \u0627\u0644\u0623\u0634\u062e\u0627\u0635 \u0648\u0627\u0644\u0648\u0633\u0648\u0645" else "Persons & Tags"
        val ws = workbook.newWorksheet(sheetTitle)

        val headers = if (arabicHeaders)
            listOf("\u0627\u0644\u0634\u062e\u0635 / \u0627\u0644\u062c\u0647\u0629", "\u0627\u0644\u0648\u0633\u0645 #", "\u0625\u062c\u0645\u0627\u0644\u064a \u0627\u0644\u0645\u0628\u0644\u063a", "\u0639\u062f\u062f \u0627\u0644\u0639\u0645\u0644\u064a\u0627\u062a", "\u0627\u0644\u0645\u062a\u0648\u0633\u0637", "\u0627\u0644\u062d\u0635\u0629 %")
        else
            listOf("Person / Entity", "Tag #", "Total Amount", "Transactions", "Average", "Share %")

        val colWidths = listOf(22.0, 16.0, 18.0, 18.0, 16.0, 14.0)
        headers.forEachIndexed { i, h ->
            ws.value(0, i, h)
            ws.width(i, colWidths[i])
        }
        ws.range(0, 0, 0, headers.size - 1).style()
            .bold().fillColor(COLOR_PERSON_HEADER_BG).fontColor(COLOR_HEADER_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        ws.freezePane(0, 1)

        data class PersonStat(val name: String, val tag: String, val sum: Double, val count: Int, val pct: Double)

        val personRows = expenses.groupBy { it.personId }
            .map { (personId, list) ->
                val name = personId?.let { personMap[it] }
                val displayName = name ?: if (arabicHeaders) "\u0645\u0635\u0631\u0648\u0641\u0627\u062a \u0639\u0627\u0645\u0629 (\u0628\u062f\u0648\u0646 \u062c\u0647\u0629)" else "General (Unassigned)"
                val tag = if (name != null) "#$name" else "-"
                val sum = list.sumOf { it.amount }
                PersonStat(displayName, tag, sum, list.size, if (totalAmount > 0.0) sum / totalAmount else 0.0)
            }
            .sortedByDescending { it.sum }

        personRows.forEachIndexed { index, stat ->
            val r = index + 1
            val rowBg = if (index % 2 == 1) COLOR_ROW_EVEN else COLOR_ROW_ODD
            val avg = if (stat.count > 0) stat.sum / stat.count else 0.0

            ws.value(r, 0, stat.name)
            ws.value(r, 1, stat.tag)
            ws.value(r, 2, stat.sum)
            ws.value(r, 3, stat.count)
            ws.value(r, 4, avg)
            ws.value(r, 5, stat.pct)

            ws.style(r, 0).fillColor(rowBg).fontColor(COLOR_DATA_FONT).borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 1).fillColor(rowBg).fontColor(COLOR_DATA_FONT).borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 2).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 3).fillColor(rowBg).fontColor(COLOR_DATA_FONT).borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 4).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
            ws.style(r, 5).fillColor(rowBg).fontColor(COLOR_DATA_FONT).format("0.0%").borderStyle("thin").borderColor(COLOR_BORDER).set()
        }

        val pTotalRow = personRows.size + 1
        val overallAvg = if (expenses.isNotEmpty()) totalAmount / expenses.size else 0.0
        ws.value(pTotalRow, 0, if (arabicHeaders) "\u25B6 \u0627\u0644\u0625\u062c\u0645\u0627\u0644\u064a" else "\u25B6 Total")
        ws.value(pTotalRow, 1, "-")
        ws.value(pTotalRow, 2, totalAmount)
        ws.value(pTotalRow, 3, expenses.size)
        ws.value(pTotalRow, 4, overallAvg)
        ws.value(pTotalRow, 5, if (totalAmount > 0.0) 1.0 else 0.0)

        ws.range(pTotalRow, 0, pTotalRow, headers.size - 1).style()
            .bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT)
            .borderStyle("thin").borderColor(COLOR_BORDER)
            .set()
        ws.style(pTotalRow, 2).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
        ws.style(pTotalRow, 4).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("#,##0.00").borderStyle("thin").borderColor(COLOR_BORDER).set()
        ws.style(pTotalRow, 5).bold().fillColor(COLOR_TOTAL_BG).fontColor(COLOR_TOTAL_FONT).format("0.0%").borderStyle("thin").borderColor(COLOR_BORDER).set()
    }

    private fun columnName(column: WeeklyCsvColumn, arabicHeaders: Boolean): String = when (column) {
        WeeklyCsvColumn.DATE -> if (arabicHeaders) "\u0627\u0644\u062a\u0627\u0631\u064a\u062e \u0648\u0627\u0644\u0648\u0642\u062a" else "Date & Time"
        WeeklyCsvColumn.CATEGORY -> if (arabicHeaders) "\u0627\u0644\u062a\u0635\u0646\u064a\u0641" else "Category"
        WeeklyCsvColumn.AMOUNT -> if (arabicHeaders) "\u0627\u0644\u0645\u0628\u0644\u063a" else "Amount"
        WeeklyCsvColumn.NOTE -> if (arabicHeaders) "\u0627\u0644\u0645\u0644\u0627\u062d\u0638\u0627\u062a" else "Note"
        WeeklyCsvColumn.PERSON -> if (arabicHeaders) "\u0627\u0644\u0634\u062e\u0635 / \u0627\u0644\u062c\u0647\u0629" else "Person"
        WeeklyCsvColumn.TAG -> if (arabicHeaders) "\u0627\u0644\u0625\u0634\u0627\u0631\u0629 #" else "Tag #"
    }
}
