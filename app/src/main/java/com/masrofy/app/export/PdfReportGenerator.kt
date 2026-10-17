package com.masrofy.app.export

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import java.io.OutputStream
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt
import com.masrofy.app.ui.i18n.AppLanguage
import com.masrofy.core.model.Expense

/**
 * مولد تقارير PDF المالية بتصميم تنفيذي احترافي، يدعم الاتجاهين العربي (RTL) والإنجليزي (LTR)،
 * مع بطاقات المؤشرات الرئيسية (KPIs)، توزيع التصنيفات، وترقيم صفحات دقيق ومظهر مطبوع راقٍ.
 */
class PdfReportGenerator(
    private val zoneId: ZoneId = ZoneId.systemDefault(),
) {
    private val arabicLocale = Locale.forLanguageTag("ar-EG")
    private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm", Locale.ENGLISH)
    private val shortDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.ENGLISH)

    fun writeExpenses(
        output: OutputStream,
        expenses: List<Expense>,
        language: AppLanguage = AppLanguage.ARABIC,
        profileName: String? = null,
        personMap: Map<String, String> = emptyMap(),
    ) {
        val document = PdfDocument()
        val sorted = expenses.sortedByDescending { it.createdAt }
        val rtl = language == AppLanguage.ARABIC
        val strings = ReportStrings.forLanguage(language)
        val col = getColumnBounds(rtl)

        val totalPages = calculateTotalPages(sorted)
        var pageNumber = 1
        var page = startPage(document, pageNumber)

        var y: Float
        if (sorted.isEmpty()) {
            y = drawPage1Header(page.canvas, strings, sorted, profileName, rtl)
            drawEmptyState(page.canvas, strings, y, rtl)
            drawFooter(page.canvas, pageNumber, totalPages, strings, rtl)
            document.finishPage(page)
        } else {
            val total = sorted.sumOf { it.amount }
            y = drawPage1Header(page.canvas, strings, sorted, profileName, rtl)
            y = drawKpiCards(page.canvas, strings, sorted.size, total, y, rtl)
            y = drawCategoryInsights(page.canvas, strings, sorted, total, y, rtl)
            y = drawTableHeader(page.canvas, strings, col, y, rtl)

            for ((index, expense) in sorted.withIndex()) {
                val rowHeight = estimateRowHeight(expense)
                if (y + rowHeight > PAGE_HEIGHT - FOOTER_HEIGHT) {
                    drawFooter(page.canvas, pageNumber, totalPages, strings, rtl)
                    document.finishPage(page)

                    pageNumber++
                    page = startPage(document, pageNumber)
                    y = drawRunningHeader(page.canvas, strings, pageNumber, rtl)
                    y = drawTableHeader(page.canvas, strings, col, y, rtl)
                }
                y = drawRow(page.canvas, expense, col, y, rowHeight, index % 2 == 1, rtl, personMap)
            }

            drawFooter(page.canvas, pageNumber, totalPages, strings, rtl)
            document.finishPage(page)
        }

        document.writeTo(output)
        document.close()
    }

    private fun startPage(document: PdfDocument, pageNumber: Int): PdfDocument.Page =
        document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH.toInt(), PAGE_HEIGHT.toInt(), pageNumber).create())

    private fun calculateTotalPages(expenses: List<Expense>): Int {
        if (expenses.isEmpty()) return 1
        var pages = 1
        var currentY = PAGE1_TABLE_ROWS_START_Y
        val maxY = PAGE_HEIGHT - FOOTER_HEIGHT

        for (expense in expenses) {
            val rowHeight = estimateRowHeight(expense)
            if (currentY + rowHeight > maxY) {
                pages++
                currentY = SUBSEQUENT_PAGE_ROWS_START_Y + rowHeight
            } else {
                currentY += rowHeight
            }
        }
        return pages
    }

    // --------------------------------------------------------------------------
    // رأس الصفحة الأولى (Executive Brand Banner)
    // --------------------------------------------------------------------------
    private fun drawPage1Header(
        canvas: Canvas,
        strings: ReportStrings,
        expenses: List<Expense>,
        profileName: String?,
        rtl: Boolean,
    ): Float {
        val bannerHeight = 64f
        val bannerRect = RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + bannerHeight)

        // خلفية البانر الداكنة ذات المظهر الفاخر
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_BANNER_BG }
        canvas.drawRoundRect(bannerRect, 8f, 8f, bannerPaint)

        // شريط الألوان العلوي المميز
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PRIMARY_ACCENT }
        canvas.drawRoundRect(RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 4f), 2f, 2f, accentPaint)

        val brandPaint = textPaint(17f, bold = true, rtl = rtl).apply { color = COLOR_TEXT_WHITE }
        val subtitlePaint = textPaint(9.5f, bold = false, rtl = rtl).apply { color = COLOR_BANNER_SUBTITLE }
        val metaPaint = textPaint(8f, bold = false, rtl = rtl).apply { color = COLOR_BANNER_META }
        val metaBoldPaint = textPaint(8.5f, bold = true, rtl = rtl).apply { color = COLOR_TEXT_WHITE }

        val contentWidth = (PAGE_WIDTH - 2 * MARGIN - 28f) / 2f

        if (rtl) {
            // الجانب الأيمن: اسم التطبيق وعنوان التقرير
            val brandX = PAGE_WIDTH - MARGIN - 14f - contentWidth
            drawTextCenteredY(canvas, strings.brandName, brandPaint, brandX, MARGIN + 12f, 20f, contentWidth, Layout.Alignment.ALIGN_NORMAL)
            drawTextCenteredY(canvas, strings.reportTitle, subtitlePaint, brandX, MARGIN + 34f, 16f, contentWidth, Layout.Alignment.ALIGN_NORMAL)

            // الجانب الأيسر: بيانات التقرير والملف والتاريخ
            val metaX = MARGIN + 14f
            val dateStr = "${strings.generatedAt}: ${Instant.now().atZone(zoneId).format(dateFormatter)}"
            val profileStr = profileName?.let { "${strings.profilePrefix}: $it" }
            val periodStr = if (expenses.isNotEmpty()) {
                val from = expenses.minOf { it.createdAt }.atZone(zoneId).format(shortDateFormatter)
                val to = expenses.maxOf { it.createdAt }.atZone(zoneId).format(shortDateFormatter)
                "${strings.periodPrefix}: $from - $to"
            } else null

            drawTextCenteredY(canvas, profileStr ?: dateStr, metaBoldPaint, metaX, MARGIN + 12f, 16f, contentWidth, Layout.Alignment.ALIGN_OPPOSITE)
            drawTextCenteredY(canvas, if (profileStr != null) dateStr else (periodStr ?: ""), metaPaint, metaX, MARGIN + 28f, 14f, contentWidth, Layout.Alignment.ALIGN_OPPOSITE)
            if (profileStr != null && periodStr != null) {
                drawTextCenteredY(canvas, periodStr, metaPaint, metaX, MARGIN + 44f, 14f, contentWidth, Layout.Alignment.ALIGN_OPPOSITE)
            }
        } else {
            // Left: Brand and Title
            val brandX = MARGIN + 14f
            drawTextCenteredY(canvas, strings.brandName, brandPaint, brandX, MARGIN + 12f, 20f, contentWidth, Layout.Alignment.ALIGN_NORMAL)
            drawTextCenteredY(canvas, strings.reportTitle, subtitlePaint, brandX, MARGIN + 34f, 16f, contentWidth, Layout.Alignment.ALIGN_NORMAL)

            // Right: Metadata
            val metaX = PAGE_WIDTH - MARGIN - 14f - contentWidth
            val dateStr = "${strings.generatedAt}: ${Instant.now().atZone(zoneId).format(dateFormatter)}"
            val profileStr = profileName?.let { "${strings.profilePrefix}: $it" }
            val periodStr = if (expenses.isNotEmpty()) {
                val from = expenses.minOf { it.createdAt }.atZone(zoneId).format(shortDateFormatter)
                val to = expenses.maxOf { it.createdAt }.atZone(zoneId).format(shortDateFormatter)
                "${strings.periodPrefix}: $from - $to"
            } else null

            drawTextCenteredY(canvas, profileStr ?: dateStr, metaBoldPaint, metaX, MARGIN + 12f, 16f, contentWidth, Layout.Alignment.ALIGN_OPPOSITE)
            drawTextCenteredY(canvas, if (profileStr != null) dateStr else (periodStr ?: ""), metaPaint, metaX, MARGIN + 28f, 14f, contentWidth, Layout.Alignment.ALIGN_OPPOSITE)
            if (profileStr != null && periodStr != null) {
                drawTextCenteredY(canvas, periodStr, metaPaint, metaX, MARGIN + 44f, 14f, contentWidth, Layout.Alignment.ALIGN_OPPOSITE)
            }
        }

        return MARGIN + bannerHeight + 10f
    }

    // --------------------------------------------------------------------------
    // بطاقات المؤشرات المالية الرئيسية (KPI Summary Cards)
    // --------------------------------------------------------------------------
    private fun drawKpiCards(
        canvas: Canvas,
        strings: ReportStrings,
        count: Int,
        total: Double,
        startY: Float,
        rtl: Boolean,
    ): Float {
        val cardHeight = 52f
        val gap = 8f
        val totalAvailableWidth = PAGE_WIDTH - 2 * MARGIN
        val cardWidth = (totalAvailableWidth - 2 * gap) / 3f

        val cardBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CARD_BG }
        val cardBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_CARD_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        val labelPaint = textPaint(8.5f, bold = false, rtl = rtl).apply { color = COLOR_TEXT_MUTED }
        val valuePrimaryPaint = textPaint(13f, bold = true, rtl = rtl).apply { color = COLOR_PRIMARY_ACCENT }
        val valueDarkPaint = textPaint(13f, bold = true, rtl = rtl).apply { color = COLOR_TEXT_DARK }

        val avg = if (count > 0) total / count else 0.0

        val cardsData = listOf(
            Triple(strings.totalSpending, formatAmount(total, rtl), valuePrimaryPaint),
            Triple(strings.transactionsCount, strings.countFormat(count), valueDarkPaint),
            Triple(strings.averageExpense, formatAmount(avg, rtl), valueDarkPaint),
        )

        // في العربية نبدأ من اليمين، وفي الإنجليزية من اليسار
        val orderedCards = if (rtl) cardsData else cardsData

        for (i in orderedCards.indices) {
            val item = orderedCards[i]
            val cardX = if (rtl) {
                PAGE_WIDTH - MARGIN - (i + 1) * cardWidth - i * gap
            } else {
                MARGIN + i * (cardWidth + gap)
            }

            val rect = RectF(cardX, startY, cardX + cardWidth, startY + cardHeight)
            canvas.drawRoundRect(rect, 6f, 6f, cardBgPaint)
            canvas.drawRoundRect(rect, 6f, 6f, cardBorderPaint)

            val textPad = 8f
            val textWidth = cardWidth - 2 * textPad
            drawTextCenteredY(canvas, item.first, labelPaint, cardX + textPad, startY + 8f, 14f, textWidth, Layout.Alignment.ALIGN_NORMAL)
            drawTextCenteredY(canvas, item.second, item.third, cardX + textPad, startY + 26f, 18f, textWidth, Layout.Alignment.ALIGN_NORMAL)
        }

        return startY + cardHeight + 8f
    }

    // --------------------------------------------------------------------------
    // شريط إحصائيات وتوزيع التصنيفات (Category Spending Insights)
    // --------------------------------------------------------------------------
    private fun drawCategoryInsights(
        canvas: Canvas,
        strings: ReportStrings,
        expenses: List<Expense>,
        total: Double,
        startY: Float,
        rtl: Boolean,
    ): Float {
        if (expenses.isEmpty() || total <= 0) return startY

        val barHeight = 26f
        val barRect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + barHeight)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PILL_BG }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_PILL_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        canvas.drawRoundRect(barRect, 5f, 5f, bgPaint)
        canvas.drawRoundRect(barRect, 5f, 5f, borderPaint)

        val topCategories = expenses.groupBy { it.category }
            .mapValues { it.value.sumOf { exp -> exp.amount } }
            .toList()
            .sortedByDescending { it.second }
            .take(3)

        val insightSegments = topCategories.map { (cat, amt) ->
            val pct = ((amt / total) * 100).roundToInt()
            "$cat: ${formatAmount(amt, rtl)} ($pct%)"
        }.joinToString(if (rtl) "   •   " else "   •   ")

        val fullText = "${strings.topCategoriesLabel}: $insightSegments"
        val insightPaint = textPaint(8f, bold = false, rtl = rtl).apply { color = COLOR_PILL_TEXT }
        val pad = 10f
        drawTextCenteredY(canvas, fullText, insightPaint, MARGIN + pad, startY, barHeight, PAGE_WIDTH - 2 * MARGIN - 2 * pad, Layout.Alignment.ALIGN_NORMAL)

        return startY + barHeight + 10f
    }

    // --------------------------------------------------------------------------
    // رأس جدول البيانات (Table Header)
    // --------------------------------------------------------------------------
    private fun drawTableHeader(canvas: Canvas, strings: ReportStrings, col: ColumnBounds, startY: Float, rtl: Boolean): Float {
        val headerHeight = 26f
        val headerRect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + headerHeight)
        val headerBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PRIMARY_ACCENT }
        canvas.drawRoundRect(headerRect, 5f, 5f, headerBg)

        val headerPaint = textPaint(9f, bold = true, rtl = rtl).apply { color = COLOR_TEXT_WHITE }
        val pad = 6f

        drawTextCenteredY(canvas, strings.date, headerPaint, col.dateX + pad, startY, headerHeight, col.dateWidth - 2 * pad, Layout.Alignment.ALIGN_NORMAL)
        drawTextCenteredY(canvas, strings.category, headerPaint, col.categoryX + pad, startY, headerHeight, col.categoryWidth - 2 * pad, Layout.Alignment.ALIGN_CENTER)
        drawTextCenteredY(canvas, strings.note, headerPaint, col.noteX + pad, startY, headerHeight, col.noteWidth - 2 * pad, Layout.Alignment.ALIGN_NORMAL)
        drawTextCenteredY(canvas, strings.amount, headerPaint, col.amountX + pad, startY, headerHeight, col.amountWidth - 2 * pad, Layout.Alignment.ALIGN_CENTER)

        return startY + headerHeight
    }

    // --------------------------------------------------------------------------
    // صف البيانات الفردي (Table Row)
    // --------------------------------------------------------------------------
    private fun drawRow(
        canvas: Canvas,
        expense: Expense,
        col: ColumnBounds,
        startY: Float,
        rowHeight: Float,
        alternate: Boolean,
        rtl: Boolean,
        personMap: Map<String, String> = emptyMap(),
    ): Float {
        val rowRect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + rowHeight)
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (alternate) COLOR_ROW_ALT else COLOR_TEXT_WHITE
        }
        canvas.drawRect(rowRect, bgPaint)

        val pad = 6f
        val dateText = expense.createdAt.atZone(zoneId).format(dateFormatter)
        val datePaint = textPaint(8.5f, bold = false, rtl = rtl).apply { color = COLOR_TEXT_DARK }
        drawTextCenteredY(canvas, dateText, datePaint, col.dateX + pad, startY, rowHeight, col.dateWidth - 2 * pad, Layout.Alignment.ALIGN_NORMAL)

        // شارة التصنيف ذات الخلفية الناعمة
        val pillPadX = 3f
        val pillPadY = 4f
        val pillRect = RectF(
            col.categoryX + pillPadX,
            startY + pillPadY,
            col.categoryX + col.categoryWidth - pillPadX,
            startY + rowHeight - pillPadY,
        )
        val catBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_PILL_BG }
        val catBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_PILL_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.6f
        }
        canvas.drawRoundRect(pillRect, 4f, 4f, catBg)
        canvas.drawRoundRect(pillRect, 4f, 4f, catBorder)

        val catPaint = textPaint(8.5f, bold = true, rtl = rtl).apply { color = COLOR_PILL_TEXT }
        drawTextCenteredY(canvas, expense.category, catPaint, col.categoryX + pillPadX + 2f, startY, rowHeight, col.categoryWidth - 2 * (pillPadX + 2f), Layout.Alignment.ALIGN_CENTER)

        // الملاحظة / الوصف والشخص المعني
        val personName = expense.personId?.let { personMap[it] }
        val noteRaw = expense.note?.takeIf { it.isNotBlank() }
        val noteText = when {
            personName != null && noteRaw != null -> "@$personName • $noteRaw"
            personName != null -> "@$personName"
            noteRaw != null -> noteRaw
            else -> "-"
        }.take(MAX_NOTE_LENGTH)

        val notePaint = textPaint(8.5f, bold = false, rtl = rtl).apply { color = COLOR_TEXT_MUTED }
        drawTextCenteredY(canvas, noteText, notePaint, col.noteX + pad, startY, rowHeight, col.noteWidth - 2 * pad, Layout.Alignment.ALIGN_NORMAL)

        // المبلغ المالي بخط واضح ومميز
        val amtText = formatAmount(expense.amount, rtl)
        val amtPaint = textPaint(9f, bold = true, rtl = rtl).apply { color = COLOR_TEXT_DARK }
        drawTextCenteredY(canvas, amtText, amtPaint, col.amountX + pad, startY, rowHeight, col.amountWidth - 2 * pad, Layout.Alignment.ALIGN_CENTER)

        // فاصل أفقي دقيق بين الصفوف
        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_ROW_DIVIDER }
        canvas.drawRect(MARGIN, startY + rowHeight - 0.7f, PAGE_WIDTH - MARGIN, startY + rowHeight, dividerPaint)

        return startY + rowHeight
    }

    // --------------------------------------------------------------------------
    // رأس الصفحات اللاحقة (Compact Running Header on Page 2+)
    // --------------------------------------------------------------------------
    private fun drawRunningHeader(canvas: Canvas, strings: ReportStrings, pageNumber: Int, rtl: Boolean): Float {
        val headerHeight = 22f
        val paint = textPaint(9f, bold = true, rtl = rtl).apply { color = COLOR_PRIMARY_ACCENT }
        val datePaint = textPaint(8f, bold = false, rtl = rtl).apply { color = COLOR_TEXT_MUTED }
        val dateText = Instant.now().atZone(zoneId).format(dateFormatter)

        val totalWidth = PAGE_WIDTH - 2 * MARGIN
        val halfWidth = totalWidth / 2f

        if (rtl) {
            drawTextCenteredY(canvas, strings.continuedTitle, paint, PAGE_WIDTH - MARGIN - halfWidth, MARGIN, headerHeight, halfWidth, Layout.Alignment.ALIGN_NORMAL)
            drawTextCenteredY(canvas, dateText, datePaint, MARGIN, MARGIN, headerHeight, halfWidth, Layout.Alignment.ALIGN_OPPOSITE)
        } else {
            drawTextCenteredY(canvas, strings.continuedTitle, paint, MARGIN, MARGIN, headerHeight, halfWidth, Layout.Alignment.ALIGN_NORMAL)
            drawTextCenteredY(canvas, dateText, datePaint, PAGE_WIDTH - MARGIN - halfWidth, MARGIN, headerHeight, halfWidth, Layout.Alignment.ALIGN_OPPOSITE)
        }

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CARD_BORDER }
        canvas.drawRect(MARGIN, MARGIN + headerHeight + 2f, PAGE_WIDTH - MARGIN, MARGIN + headerHeight + 3f, dividerPaint)

        return MARGIN + headerHeight + 8f
    }

    // --------------------------------------------------------------------------
    // تذييل الصفحة وأرقام الصفحات (Footer & Page Numbers)
    // --------------------------------------------------------------------------
    private fun drawFooter(canvas: Canvas, pageNumber: Int, totalPages: Int, strings: ReportStrings, rtl: Boolean) {
        val footerY = PAGE_HEIGHT - 32f
        val divider = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CARD_BORDER }
        canvas.drawRect(MARGIN, footerY, PAGE_WIDTH - MARGIN, footerY + 1f, divider)

        val tagPaint = textPaint(7.8f, bold = false, rtl = rtl).apply { color = COLOR_TEXT_LIGHT }
        val pagePaint = textPaint(8.2f, bold = true, rtl = rtl).apply { color = COLOR_TEXT_MUTED }
        val width = (PAGE_WIDTH - 2 * MARGIN) / 2f

        val pageStr = strings.pageFormat(pageNumber, totalPages)

        if (rtl) {
            drawTextCenteredY(canvas, strings.footerAppTag, tagPaint, PAGE_WIDTH - MARGIN - width, footerY + 4f, 20f, width, Layout.Alignment.ALIGN_NORMAL)
            drawTextCenteredY(canvas, pageStr, pagePaint, MARGIN, footerY + 4f, 20f, width, Layout.Alignment.ALIGN_OPPOSITE)
        } else {
            drawTextCenteredY(canvas, strings.footerAppTag, tagPaint, MARGIN, footerY + 4f, 20f, width, Layout.Alignment.ALIGN_NORMAL)
            drawTextCenteredY(canvas, pageStr, pagePaint, PAGE_WIDTH - MARGIN - width, footerY + 4f, 20f, width, Layout.Alignment.ALIGN_OPPOSITE)
        }
    }

    private fun drawEmptyState(canvas: Canvas, strings: ReportStrings, startY: Float, rtl: Boolean): Float {
        val emptyCardHeight = 60f
        val rect = RectF(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + emptyCardHeight)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = COLOR_CARD_BG }
        val border = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = COLOR_CARD_BORDER
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }
        canvas.drawRoundRect(rect, 6f, 6f, paint)
        canvas.drawRoundRect(rect, 6f, 6f, border)

        val textPaint = textPaint(11f, bold = false, rtl = rtl).apply { color = COLOR_TEXT_MUTED }
        drawTextCenteredY(canvas, strings.empty, textPaint, MARGIN + 16f, startY, emptyCardHeight, PAGE_WIDTH - 2 * MARGIN - 32f, Layout.Alignment.ALIGN_CENTER)
        return startY + emptyCardHeight + 20f
    }

    // --------------------------------------------------------------------------
    // هندسة الأعمدة والطباعة والخطوط
    // --------------------------------------------------------------------------
    private fun getColumnBounds(rtl: Boolean): ColumnBounds {
        val dateWidth = 105f
        val categoryWidth = 100f
        val noteWidth = 228f
        val amountWidth = 90f

        return if (!rtl) {
            // LTR: Date -> Category -> Note -> Amount
            val dateX = MARGIN
            val catX = dateX + dateWidth
            val noteX = catX + categoryWidth
            val amtX = noteX + noteWidth
            ColumnBounds(dateX, dateWidth, catX, categoryWidth, noteX, noteWidth, amtX, amountWidth)
        } else {
            // RTL: Amount <- Note <- Category <- Date (Date is rightmost)
            val dateX = PAGE_WIDTH - MARGIN - dateWidth
            val catX = dateX - categoryWidth
            val noteX = catX - noteWidth
            val amtX = MARGIN
            ColumnBounds(dateX, dateWidth, catX, categoryWidth, noteX, noteWidth, amtX, amountWidth)
        }
    }

    private fun estimateRowHeight(expense: Expense): Float {
        val length = expense.note?.length ?: 0
        return when {
            length > 75 -> 38f
            length > 38 -> 30f
            else -> 24f
        }
    }

    private fun drawTextCenteredY(
        canvas: Canvas,
        text: String,
        paint: TextPaint,
        x: Float,
        startY: Float,
        boxHeight: Float,
        width: Float,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL,
    ) {
        if (text.isEmpty() || width <= 0f) return
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.toInt().coerceAtLeast(1))
            .setAlignment(alignment)
            .setIncludePad(false)
            .setLineSpacing(0f, 1.0f)
            .build()
        val top = startY + (boxHeight - layout.height) / 2f
        canvas.save()
        canvas.translate(x, top)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun textPaint(size: Float, bold: Boolean, rtl: Boolean): TextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = size
        typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
        textLocale = if (rtl) arabicLocale else Locale.ENGLISH
    }

    private fun formatAmount(amount: Double, rtl: Boolean): String {
        val formatted = NumberFormat.getNumberInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }.format(amount)
        return if (rtl) "$formatted ج.م" else "$formatted EGP"
    }

    private data class ColumnBounds(
        val dateX: Float,
        val dateWidth: Float,
        val categoryX: Float,
        val categoryWidth: Float,
        val noteX: Float,
        val noteWidth: Float,
        val amountX: Float,
        val amountWidth: Float,
    )

    private data class ReportStrings(
        val brandName: String,
        val reportTitle: String,
        val totalSpending: String,
        val transactionsCount: String,
        val averageExpense: String,
        val topCategoriesLabel: String,
        val date: String,
        val category: String,
        val note: String,
        val amount: String,
        val empty: String,
        val generatedAt: String,
        val profilePrefix: String,
        val periodPrefix: String,
        val continuedTitle: String,
        val footerAppTag: String,
        val pageFormat: (Int, Int) -> String,
        val countFormat: (Int) -> String,
    ) {
        companion object {
            fun forLanguage(language: AppLanguage): ReportStrings = if (language == AppLanguage.ARABIC) {
                ReportStrings(
                    brandName = "مصروفي",
                    reportTitle = "تقرير المصروفات المالي",
                    totalSpending = "إجمالي الإنفاق",
                    transactionsCount = "عدد المصروفات",
                    averageExpense = "متوسط العملية",
                    topCategoriesLabel = "أبرز التصنيفات إنفاقاً",
                    date = "التاريخ والوقت",
                    category = "التصنيف",
                    note = "البيان / الملاحظة",
                    amount = "المبلغ",
                    empty = "لا توجد مصروفات مسجلة في هذا التقرير.",
                    generatedAt = "تاريخ التصدير",
                    profilePrefix = "الملف الشخصي",
                    periodPrefix = "الفترة",
                    continuedTitle = "مصروفي - تقرير المصروفات (تابع)",
                    footerAppTag = "تم الإصدار آلياً بواسطة تطبيق مصروفي",
                    pageFormat = { cur, tot -> "صفحة $cur من $tot" },
                    countFormat = { "$it مصروف" },
                )
            } else {
                ReportStrings(
                    brandName = "Masrofy",
                    reportTitle = "Financial Expense Report",
                    totalSpending = "Total Spending",
                    transactionsCount = "Transactions",
                    averageExpense = "Average Expense",
                    topCategoriesLabel = "Top Categories",
                    date = "Date & Time",
                    category = "Category",
                    note = "Description / Note",
                    amount = "Amount",
                    empty = "No expenses recorded in this report.",
                    generatedAt = "Exported on",
                    profilePrefix = "Profile",
                    periodPrefix = "Period",
                    continuedTitle = "Masrofy - Expense Report (Cont.)",
                    footerAppTag = "Generated automatically by Masrofy App",
                    pageFormat = { cur, tot -> "Page $cur of $tot" },
                    countFormat = { "$it expense(s)" },
                )
            }
        }
    }

    private companion object {
        const val PAGE_WIDTH = 595f
        const val PAGE_HEIGHT = 842f
        const val MARGIN = 36f
        const val FOOTER_HEIGHT = 42f

        const val MAX_NOTE_LENGTH = 110

        // نقاط بداية صفوف الجدول
        const val PAGE1_TABLE_ROWS_START_Y = 226f
        const val SUBSEQUENT_PAGE_ROWS_START_Y = 94f

        // الألوان الاحترافية للهوية البصرية
        const val COLOR_BANNER_BG = 0xFF1E1B4B.toInt()         // Deep Navy / Indigo
        const val COLOR_BANNER_SUBTITLE = 0xFFC7D2FE.toInt()   // Soft Indigo
        const val COLOR_BANNER_META = 0xFFA5B4FC.toInt()       // Light Indigo
        const val COLOR_PRIMARY_ACCENT = 0xFF4F46E5.toInt()    // Indigo 600
        const val COLOR_CARD_BG = 0xFFF8FAFC.toInt()           // Slate 50
        const val COLOR_CARD_BORDER = 0xFFE2E8F0.toInt()       // Slate 200
        const val COLOR_PILL_BG = 0xFFEEF2FF.toInt()           // Indigo 50
        const val COLOR_PILL_BORDER = 0xFFC7D2FE.toInt()       // Indigo 200
        const val COLOR_PILL_TEXT = 0xFF4338CA.toInt()         // Indigo 700
        const val COLOR_TEXT_DARK = 0xFF0F172A.toInt()         // Slate 900
        const val COLOR_TEXT_MUTED = 0xFF64748B.toInt()        // Slate 500
        const val COLOR_TEXT_LIGHT = 0xFF94A3B8.toInt()        // Slate 400
        const val COLOR_TEXT_WHITE = 0xFFFFFFFF.toInt()        // White
        const val COLOR_ROW_ALT = 0xFFF8FAFC.toInt()           // Slate 50
        const val COLOR_ROW_DIVIDER = 0xFFF1F5F9.toInt()       // Slate 100
    }
}
