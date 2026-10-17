package com.masrofy.core.export

import com.masrofy.core.domain.StateValidator
import com.masrofy.core.id.IdGenerator
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import com.masrofy.core.util.InputNormalization
import kotlinx.collections.immutable.toImmutableList
import org.dhatim.fastexcel.reader.Cell
import org.dhatim.fastexcel.reader.ReadableWorkbook
import org.dhatim.fastexcel.reader.Row
import java.io.InputStream
import java.time.Instant
import java.time.ZoneId
import java.util.UUID

/**
 * خدمة استيراد ملفات Excel (.xlsx) بالتدفق (Streaming) فائقة السرعة ومنخفضة استهلاك الذاكرة.
 */
object FastExcelImporter {

    fun importExpenses(
        inputStream: InputStream,
        current: MasrofyState,
        zoneId: ZoneId = ZoneId.systemDefault(),
        merge: Boolean = true,
    ): MasrofyState {
        val (parsedExpenses, newPersonTags, parsedCategories, _) = parseAndExtract(inputStream, current, zoneId)
        if (parsedExpenses.isEmpty()) throw IllegalArgumentException("ملف Excel لا يحتوي على أي مصروفات صالحة")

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
     * معاينة سريعة لبيانات ملف Excel قبل الاستيراد.
     */
    fun preview(
        inputStream: InputStream,
        current: MasrofyState,
        zoneId: ZoneId = ZoneId.systemDefault(),
    ): ImportPreviewData {
        val (parsedExpenses, newPersonTags, parsedCategories, warnings) = parseAndExtract(inputStream, current, zoneId)
        val currentCats = current.categories.toSet()
        val currentPersons = current.personTags.map { it.name.trim().lowercase() }.toSet()

        return ImportPreviewData(
            format = "EXCEL",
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
        inputStream: InputStream,
        current: MasrofyState,
        zoneId: ZoneId,
    ): ExtractionResult {
        val mutablePersons = current.personTags.toMutableList()
        val createdPersons = mutableListOf<PersonTag>()
        val parsedExpenses = mutableListOf<Expense>()
        val warnings = mutableListOf<String>()

        ReadableWorkbook(inputStream).use { workbook ->
            val sheet = workbook.firstSheet ?: throw IllegalArgumentException("ملف Excel فارغ ولا يحتوي على أوراق عمل")
            val rows = sheet.read()
            if (rows.size < 2) throw IllegalArgumentException("ورقة عمل Excel لا تحتوي على صفوف بيانات كافية")

            val headerRow = rows.first()
            val headers = (0 until headerRow.cellCount).map { i ->
                headerRow.getCell(i)?.text?.trim().orEmpty()
            }

            val amountIndex = findHeader(headers, "amount", "المبلغ", "القيمة", "value")
            val categoryIndex = findHeader(headers, "category", "التصنيف", "القسم")
            val noteIndex = findHeader(headers, "note", "الملاحظة", "الملاحظات", "ملاحظة", "description", "الوصف")
            val personIndex = findHeader(headers, "person", "الشخص", "الشخص / الجهة", "الجهة", "الاسم", "name")
            val tagIndex = findHeader(headers, "tag", "الإشارة", "الإشارة #", "الهاشتاج", "الاشارة", "الاشارة #", "هاشتاج", "#")
            val dateIndex = findHeader(headers, "date", "التاريخ والوقت", "التاريخ", "تاريخ")

            if (amountIndex < 0 || categoryIndex < 0) {
                throw IllegalArgumentException("أعمدة Excel غير مدعومة (يجب توفر عمودي المبلغ والتصنيف على الأقل)")
            }

            rows.drop(1).forEachIndexed { index, row ->
                val rowNum = index + 2
                val firstCellText = row.getCell(0)?.text?.trim().orEmpty()
                // تجاهل صف الإجمالي إذا وجد
                if (firstCellText == "الإجمالي" || firstCellText.equals("Total", ignoreCase = true)) {
                    return@forEachIndexed
                }

                val amountCell = row.getCell(amountIndex)
                val amountVal = when {
                    amountCell == null -> null
                    amountCell.type == org.dhatim.fastexcel.reader.CellType.NUMBER -> amountCell.asNumber()?.toDouble()
                    else -> {
                        val txt = InputNormalization.normalizeNumberInput(amountCell.text.trim())
                        txt.toDoubleOrNull()
                    }
                }

                val categoryCell = row.getCell(categoryIndex)
                val category = categoryCell?.text?.trim().orEmpty()

                if (amountVal == null || !amountVal.isFinite() || amountVal <= 0.0 || category.isBlank()) {
                    if (row.cellCount > 0 && !isRowCompletelyEmpty(row)) {
                        warnings += "تخطي الصف $rowNum: مبلغ غير صالح أو تصنيف فارغ"
                    }
                    return@forEachIndexed
                }

                val note = if (noteIndex >= 0) row.getCell(noteIndex)?.text?.trim()?.takeIf { it.isNotBlank() } else null
                val rawPerson = if (personIndex >= 0) row.getCell(personIndex)?.text?.trim()?.takeIf { it.isNotBlank() } else null
                val rawTag = if (tagIndex >= 0) row.getCell(tagIndex)?.text?.trim()?.removePrefix("#")?.trim()?.takeIf { it.isNotBlank() } else null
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

                val dateCell = if (dateIndex >= 0) row.getCell(dateIndex) else null
                val createdAt = try {
                    when {
                        dateCell == null -> Instant.now()
                        dateCell.type == org.dhatim.fastexcel.reader.CellType.NUMBER && dateCell.asDate() != null -> {
                            val ldt = dateCell.asDate()
                            ldt.atZone(zoneId).toInstant()
                        }
                        dateCell.text.isNotBlank() -> CsvImporter.parseAnyDate(dateCell.text, zoneId)
                        else -> Instant.now()
                    }
                } catch (_: Exception) {
                    warnings += "الصف $rowNum: تعذر قراءة التاريخ بدقة، تم استخدام الوقت الحالي"
                    Instant.now()
                }

                val stableId = generateStableExpenseId(createdAt, amountVal, category, note, index)
                parsedExpenses += Expense(
                    id = stableId,
                    amount = amountVal,
                    category = category,
                    note = note,
                    createdAt = createdAt,
                    balanceApplied = false,
                    personId = personId,
                )
            }
        }

        val categories = parsedExpenses.map { it.category }.distinct()
        return ExtractionResult(parsedExpenses, createdPersons, categories, warnings)
    }

    private fun isRowCompletelyEmpty(row: Row): Boolean {
        for (i in 0 until row.cellCount) {
            val c = row.getCell(i)
            if (c != null && c.text.isNotBlank()) return false
        }
        return true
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
}
