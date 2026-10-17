package com.masrofy.core.export

import com.masrofy.core.domain.StateValidator
import com.masrofy.core.id.IdGenerator
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import com.masrofy.core.util.InputNormalization
import kotlinx.collections.immutable.toImmutableList
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

object CsvImporter {

    /**
     * استيراد المصروفات من نص CSV مع دعم التحديد التلقائي للفواصل وعمود الأشخاص والدمج الذكي.
     */
    fun importExpenses(
        text: String,
        current: MasrofyState,
        zoneId: ZoneId = ZoneId.systemDefault(),
        merge: Boolean = true,
    ): MasrofyState {
        val (parsedExpenses, newPersonTags, parsedCategories, _) = parseAndExtract(text, current, zoneId)
        if (parsedExpenses.isEmpty()) throw IllegalArgumentException("ملف CSV لا يحتوي على أي مصروفات صالحة")

        val categories = if (merge) (current.categories + parsedCategories).distinct() else parsedCategories
        val personTags = if (merge) {
            val existingNames = current.personTags.map { it.name.trim().lowercase() }.toSet()
            val deduplicatedNew = newPersonTags.filter { it.name.trim().lowercase() !in existingNames }
            current.personTags + deduplicatedNew
        } else {
            newPersonTags
        }

        val expenses = if (merge) {
            val existingSignatures = current.expenses.map {
                "${it.createdAt.toEpochMilli()}_${it.amount}_${it.category.trim()}_${it.note?.trim().orEmpty()}"
            }.toSet()
            val deduplicatedNew = parsedExpenses.filter {
                val sig = "${it.createdAt.toEpochMilli()}_${it.amount}_${it.category.trim()}_${it.note?.trim().orEmpty()}"
                sig !in existingSignatures
            }
            deduplicatedNew + current.expenses
        } else {
            parsedExpenses
        }

        val updatedCategoryBudgets = current.settings.categoryBudgets.filterKeys(categories::contains)
        val updatedDefaultCategory = if (current.settings.defaultCategory in categories) current.settings.defaultCategory else categories.first()
        val updatedSettings = current.settings.copy(
            categoryBudgets = updatedCategoryBudgets,
            defaultCategory = updatedDefaultCategory,
        )

        return StateValidator.validate(
            current.copy(
                categories = categories.toImmutableList(),
                personTags = personTags.toImmutableList(),
                expenses = expenses.toImmutableList(),
                settings = updatedSettings,
            )
        )
    }

    /**
     * إنشاء معاينة تفاعلية لبيانات ملف CSV دون تطبيق أي تغييرات على قاعدة البيانات.
     */
    fun preview(
        text: String,
        current: MasrofyState,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): ImportPreviewData {
        val (parsedExpenses, newPersonTags, parsedCategories, warnings) = parseAndExtract(text, current, zoneId)
        val currentCats = current.categories.toSet()
        val currentPersons = current.personTags.map { it.name.trim().lowercase() }.toSet()

        return ImportPreviewData(
            format = "CSV",
            expenseCount = parsedExpenses.size,
            totalAmount = parsedExpenses.sumOf { it.amount },
            dateRangeStart = parsedExpenses.minOfOrNull { it.createdAt },
            dateRangeEnd = parsedExpenses.maxOfOrNull { it.createdAt },
            categories = parsedCategories,
            newCategories = parsedCategories.filter { it !in currentCats },
            persons = newPersonTags.map { it.name },
            newPersons = newPersonTags.map { it.name }.filter { it.trim().lowercase() !in currentPersons },
            warningRows = warnings,
        )
    }

    private data class ExtractionResult(
        val expenses: List<Expense>,
        val personTags: List<PersonTag>,
        val categories: List<String>,
        val warnings: List<String>,
    )

    private fun parseAndExtract(
        text: String,
        current: MasrofyState,
        zoneId: ZoneId,
    ): ExtractionResult {
        val cleanText = text.removePrefix("\uFEFF")
        val delimiter = sniffDelimiter(cleanText)
        val records = parseCsv(cleanText, delimiter).filter { row -> row.any { it.isNotBlank() } }
        if (records.size < 2) throw IllegalArgumentException("ملف CSV لا يحتوي على صفوف بيانات كافية")

        val headers = records.first().map { it.trim() }
        val amountIndex = findHeader(headers, "amount", "المبلغ", "القيمة", "value")
        val categoryIndex = findHeader(headers, "category", "التصنيف", "القسم")
        val noteIndex = findHeader(headers, "note", "الملاحظة", "ملاحظة", "description", "الوصف")
        val personIndex = findHeader(headers, "person", "الشخص", "الجهة", "personTag", "الاسم", "name")
        val tagIndex = findHeader(headers, "tag", "الإشارة", "الإشارة #", "الهاشتاج", "الاشارة", "الاشارة #", "هاشتاج", "#", "tag#", "#tag")
        val dateIndex = findHeader(headers, "date", "التاريخ", "تاريخ")
        val createdAtIndex = findHeader(headers, "createdat", "created_at", "تاريخ الإنشاء", "تاريخ الانشاء")

        if (amountIndex < 0 || categoryIndex < 0) {
            throw IllegalArgumentException("أعمدة CSV غير مدعومة (يجب توفر عمودي المبلغ والتصنيف على الأقل)")
        }

        val mutablePersons = current.personTags.toMutableList()
        val createdPersons = mutableListOf<PersonTag>()
        val parsedExpenses = mutableListOf<Expense>()
        val warnings = mutableListOf<String>()

        records.drop(1).forEachIndexed { rowIndex, cells ->
            val rowNumber = rowIndex + 2
            val amountText = cells.getOrNull(amountIndex).orEmpty().trim()
            val normalizedAmount = InputNormalization.normalizeNumberInput(amountText)
            val amount = normalizedAmount.toDoubleOrNull()
            val category = cells.getOrNull(categoryIndex)?.trim().orEmpty()

            if (amount == null || !amount.isFinite() || amount <= 0.0 || category.isBlank()) {
                warnings += "تخطي الصف $rowNumber: مبلغ غير صالح أو تصنيف فارغ ($amountText)"
                return@forEachIndexed
            }

            val note = cells.getOrNull(noteIndex)?.trim()?.takeIf { it.isNotBlank() }
            val rawPerson = if (personIndex >= 0) cells.getOrNull(personIndex)?.trim()?.takeIf { it.isNotBlank() } else null
            val rawTag = if (tagIndex >= 0) cells.getOrNull(tagIndex)?.trim()?.removePrefix("#")?.trim()?.takeIf { it.isNotBlank() } else null
            val personName = rawPerson ?: rawTag

            var personId: String? = null
            if (personName != null) {
                val existing = mutablePersons.firstOrNull { it.name.trim().equals(personName, ignoreCase = true) }
                if (existing != null) {
                    personId = existing.id
                } else {
                    val newTag = PersonTag(
                        id = IdGenerator.generatePersonTagId(personName),
                        name = personName,
                    )
                    mutablePersons.add(newTag)
                    createdPersons.add(newTag)
                    personId = newTag.id
                }
            }

            val createdAt = try {
                when {
                    createdAtIndex >= 0 && cells.getOrNull(createdAtIndex)?.isNotBlank() == true ->
                        parseAnyDate(cells[createdAtIndex].trim(), zoneId)
                    dateIndex >= 0 && cells.getOrNull(dateIndex)?.isNotBlank() == true ->
                        parseAnyDate(cells[dateIndex].trim(), zoneId)
                    else -> Instant.now()
                }
            } catch (_: Exception) {
                warnings += "الصف $rowNumber: تنسيق التاريخ غير معروف، تم استخدام الوقت الحالي"
                Instant.now()
            }

            val stableId = generateStableExpenseId(createdAt, amount, category, note, rowIndex)
            parsedExpenses += Expense(
                id = stableId,
                amount = amount,
                category = category,
                note = note,
                createdAt = createdAt,
                balanceApplied = false,
                personId = personId,
            )
        }

        val categories = parsedExpenses.map { it.category }.distinct()
        return ExtractionResult(parsedExpenses, createdPersons, categories, warnings)
    }

    /**
     * كشف ذكي للفواصل الأكثر استخداماً في السطر الأول (, أو ; أو \t).
     */
    fun sniffDelimiter(text: String): Char {
        val firstLine = text.lineSequence().firstOrNull { it.isNotBlank() } ?: return ','
        var commaCount = 0
        var semicolonCount = 0
        var tabCount = 0
        var insideQuote = false

        for (ch in firstLine) {
            when {
                ch == '"' -> insideQuote = !insideQuote
                !insideQuote && ch == ',' -> commaCount++
                !insideQuote && ch == ';' -> semicolonCount++
                !insideQuote && ch == '\t' -> tabCount++
            }
        }

        return when {
            semicolonCount > commaCount && semicolonCount >= tabCount -> ';'
            tabCount > commaCount && tabCount > semicolonCount -> '\t'
            else -> ','
        }
    }

    private val formatters = listOf(
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm"),
        DateTimeFormatter.ISO_LOCAL_DATE_TIME,
        DateTimeFormatter.ofPattern("yyyy-MM-dd"),
        DateTimeFormatter.ofPattern("dd/MM/yyyy"),
        DateTimeFormatter.ofPattern("dd-MM-yyyy"),
        DateTimeFormatter.ofPattern("MM/dd/yyyy"),
    )

    fun parseAnyDate(raw: String, zoneId: ZoneId): Instant {
        val trimmed = raw.trim()
        // 1. ISO Instant مباشرة (مثل 2026-08-15T08:00:00Z)
        runCatching { return Instant.parse(trimmed) }

        // 2. تتبع أنماط التاريخ والوقت
        for (formatter in formatters) {
            runCatching {
                val ldt = LocalDateTime.parse(trimmed, formatter)
                return ldt.atZone(zoneId).toInstant()
            }
            runCatching {
                val ld = LocalDate.parse(trimmed, formatter)
                return ld.atStartOfDay(zoneId).toInstant()
            }
        }

        throw IllegalArgumentException("تنسيق التاريخ غير مدعوم: $raw")
    }

    private fun generateStableExpenseId(createdAt: Instant, amount: Double, category: String, note: String?, index: Int): String {
        return runCatching {
            IdGenerator.generateExpenseId(amount, category, note, createdAt)
        }.getOrElse { UUID.randomUUID().toString() }
    }

    private fun findHeader(headers: List<String>, vararg names: String): Int {
        for (name in names) {
            val idx = headers.indexOfFirst { it.equals(name, ignoreCase = true) }
            if (idx >= 0) return idx
        }
        return -1
    }

    private fun parseCsv(text: String, delimiter: Char = ','): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        val row = mutableListOf<String>()
        val cell = StringBuilder()
        var quoted = false
        var i = 0
        while (i < text.length) {
            val ch = text[i]
            when {
                ch == '"' && quoted && i + 1 < text.length && text[i + 1] == '"' -> {
                    cell.append('"'); i++
                }
                ch == '"' -> quoted = !quoted
                ch == delimiter && !quoted -> { row += cell.toString(); cell.setLength(0) }
                (ch == '\n' || ch == '\r') && !quoted -> {
                    if (ch == '\r' && i + 1 < text.length && text[i + 1] == '\n') i++
                    row += cell.toString(); cell.setLength(0)
                    rows += row.toList(); row.clear()
                }
                else -> cell.append(ch)
            }
            i++
        }
        if (quoted) throw IllegalArgumentException("ملف CSV يحتوي على اقتباس غير مغلق")
        if (cell.isNotEmpty() || row.isNotEmpty()) { row += cell.toString(); rows += row.toList() }
        return rows
    }
}
