package com.masrofy.core.export

import com.masrofy.core.model.AppSettings
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import java.time.Instant

data class BackupDocument(
    val version: Int,
    val exportedAt: Instant,
    val expenses: List<Expense>,
    val categories: List<String>,
    val settings: AppSettings,
    val personTags: List<PersonTag> = emptyList(),
    val checksum: String? = null,
)

fun MasrofyState.toBackupDocument(
    exportedAt: Instant = Instant.now(),
    checksum: String? = null,
): BackupDocument =
    BackupDocument(version, exportedAt, expenses, categories, settings, personTags, checksum)

enum class BackupValidationCode {
    EMPTY,
    INVALID_JSON,
    UNSUPPORTED_VERSION,
    INVALID_EXPENSE,
    DUPLICATE_EXPENSE_ID,
    INVALID_CATEGORY,
    INVALID_CATEGORY_BUDGET,
    INVALID_SETTINGS,
    CHECKSUM_MISMATCH,
}

data class BackupValidationError(
    val code: BackupValidationCode,
    val message: String,
)

/**
 * ملخص المعاينة التفاعلية الموحدة قبل الاستيراد لجميع الصيغ (JSON, Excel, CSV).
 */
data class ImportPreviewData(
    val format: String,
    val expenseCount: Int,
    val totalAmount: Double,
    val dateRangeStart: Instant?,
    val dateRangeEnd: Instant?,
    val categories: List<String>,
    val newCategories: List<String>,
    val persons: List<String>,
    val newPersons: List<String>,
    val warningRows: List<String> = emptyList(),
)
