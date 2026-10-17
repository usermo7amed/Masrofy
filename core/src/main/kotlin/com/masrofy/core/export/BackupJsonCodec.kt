package com.masrofy.core.export

import com.masrofy.core.domain.StateValidator
import com.masrofy.core.id.IdGenerator
import com.masrofy.core.model.AppSettings
import com.masrofy.core.model.CsvTemplate
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import com.masrofy.core.model.ThemeKey
import com.masrofy.core.model.WeeklyCsvColumn
import com.masrofy.core.profile.Profile
import com.masrofy.core.profile.ProfileDataBundle
import kotlinx.collections.immutable.toImmutableList
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.time.Instant

/**
 * Stable JSON format intentionally backward-compatible with legacy versions (Rule 13).
 * Supports both raw MasrofyState and full ProfileDataBundle.
 */
object BackupJsonCodec {
    private val json = Json {
        encodeDefaults = true
        explicitNulls = false
        prettyPrint = true
        ignoreUnknownKeys = true
    }

    fun encode(state: MasrofyState, exportedAt: Instant = Instant.now()): String =
        encode(state, profile = null, exportedAt = exportedAt)

    fun encode(
        state: MasrofyState,
        profile: Profile?,
        exportedAt: Instant = Instant.now(),
    ): String {
        StateValidator.validate(state)
        return json.encodeToString(BackupDto.fromDomain(state, profile, exportedAt))
    }

    fun encodeBundle(bundle: ProfileDataBundle, exportedAt: Instant = Instant.now()): String =
        encode(bundle.state, bundle.profile, exportedAt)

    fun decode(raw: String): BackupDecoded {
        if (raw.isBlank()) throw IllegalArgumentException("ملف النسخة الاحتياطية فارغ")
        val dto = runCatching { json.decodeFromString<BackupDto>(raw) }
            .getOrElse { throw IllegalArgumentException("ملف النسخة الاحتياطية غير صالح", it) }
        if (dto.version != 1) throw IllegalArgumentException("إصدار النسخة الاحتياطية غير مدعوم: ${dto.version}")
        val state = runCatching { dto.toDomain() }
            .getOrElse { throw IllegalArgumentException("بيانات النسخة الاحتياطية غير صالحة", it) }
        StateValidator.validate(state)

        val exportedAt = runCatching { Instant.parse(dto.exportedAt) }.getOrElse { Instant.now() }

        // التحقق التشفيري من سلامة البيانات إذا كان الـ Checksum موجوداً
        if (!dto.checksum.isNullOrBlank()) {
            val expectedHash = computeChecksum(state, exportedAt)
            if (dto.checksum != expectedHash) {
                throw IllegalArgumentException("النسخة الاحتياطية تالفة أو تم التعديل عليها يدوياً (فشل تطابق رمز الأمان SHA-256)")
            }
        }

        val profile = dto.toProfile(state)
        return BackupDecoded(state, exportedAt, profile, dto.checksum)
    }

    /**
     * قراءة معاينة تفاعلية سريعة لملف النسخة الاحتياطية قبل تأكيد الاستيراد.
     */
    fun preview(raw: String, currentState: MasrofyState): ImportPreviewData {
        val decoded = decode(raw)
        return previewState(decoded.state, currentState)
    }

    /**
     * قراءة معاينة تفاعلية لأي MasrofyState مباشرة قبل الاستيراد.
     */
    fun previewState(state: MasrofyState, currentState: MasrofyState): ImportPreviewData {
        val currentCats = currentState.categories.toSet()
        val currentPersons = currentState.personTags.map { it.name.trim().lowercase() }.toSet()

        return ImportPreviewData(
            format = "JSON",
            expenseCount = state.expenses.size,
            totalAmount = state.expenses.sumOf { it.amount },
            dateRangeStart = state.expenses.minOfOrNull { it.createdAt },
            dateRangeEnd = state.expenses.maxOfOrNull { it.createdAt },
            categories = state.categories,
            newCategories = state.categories.filter { it !in currentCats },
            persons = state.personTags.map { it.name },
            newPersons = state.personTags.map { it.name }.filter { it.trim().lowercase() !in currentPersons },
        )
    }

    private fun computeChecksum(state: MasrofyState, exportedAt: Instant): String {
        val payload = buildString {
            append(state.version).append(';')
            append(exportedAt.toEpochMilli()).append(';')
            append(state.expenses.size).append(';')
            append(state.expenses.sumOf { it.amount }).append(';')
            state.expenses.sortedBy { it.id }.forEach {
                append(it.id).append(':').append(it.amount).append(':').append(it.category).append(';')
            }
            state.categories.sorted().forEach { append(it).append(';') }
            state.personTags.sortedBy { it.id }.forEach { append(it.id).append(':').append(it.name).append(';') }
        }
        val digest = java.security.MessageDigest.getInstance("SHA-256").digest(payload.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }

    data class BackupDecoded(
        val state: MasrofyState,
        val exportedAt: Instant,
        val profile: Profile,
        val checksum: String? = null,
    )

    @Serializable
    private data class BackupDto(
        val version: Int,
        val exportedAt: String,
        val expenses: List<ExpenseDto>,
        val categories: List<String>,
        val settings: SettingsDto,
        val personTags: List<PersonTagDto> = emptyList(),
        val profileId: String? = null,
        val profileName: String? = null,
        val profileColorHex: String? = null,
        val checksum: String? = null,
    ) {
        fun toDomain(): MasrofyState = MasrofyState(
            version = version,
            expenses = expenses.map(ExpenseDto::toDomain).toImmutableList(),
            categories = categories.toImmutableList(),
            personTags = personTags.map(PersonTagDto::toDomain).toImmutableList(),
            settings = settings.toDomain(),
        )

        fun toProfile(state: MasrofyState): Profile {
            val name = profileName?.takeIf { it.isNotBlank() } ?: "المستورد"
            val id = profileId?.takeIf { it.isNotBlank() } ?: IdGenerator.generateProfileId(name, profileColorHex)
            return Profile(
                id = id,
                name = name,
                isActive = false,
                isImported = true,
                importedFrom = "backup",
                importedAt = runCatching { Instant.parse(exportedAt) }.getOrNull() ?: Instant.now(),
                originalProfileName = profileName,
                colorHex = profileColorHex,
            )
        }

        companion object {
            fun fromDomain(state: MasrofyState, profile: Profile?, exportedAt: Instant): BackupDto {
                val checksum = computeChecksum(state, exportedAt)
                return BackupDto(
                    version = state.version,
                    exportedAt = exportedAt.toString(),
                    expenses = state.expenses.map(ExpenseDto::fromDomain),
                    categories = state.categories,
                    personTags = state.personTags.map(PersonTagDto::fromDomain),
                    settings = SettingsDto.fromDomain(state.settings),
                    profileId = profile?.id,
                    profileName = profile?.name,
                    profileColorHex = profile?.colorHex,
                    checksum = checksum,
                )
            }
        }
    }

    @Serializable
    private data class PersonTagDto(
        val id: String,
        val name: String,
        val colorHex: String? = null,
        val note: String? = null,
        val createdAtEpochMillis: Long = 0L,
    ) {
        fun toDomain() = PersonTag(id, name, colorHex, note, createdAtEpochMillis)
        companion object {
            fun fromDomain(value: PersonTag) = PersonTagDto(
                value.id, value.name, value.colorHex, value.note, value.createdAtEpochMillis,
            )
        }
    }

    @Serializable
    private data class ExpenseDto(
        val id: String,
        val amount: Double,
        val category: String,
        val note: String? = null,
        val createdAt: String,
        val balanceApplied: Boolean,
        val personId: String? = null,
    ) {
        fun toDomain() = Expense(id, amount, category, note, Instant.parse(createdAt), balanceApplied, personId)
        companion object {
            fun fromDomain(value: Expense) = ExpenseDto(
                value.id, value.amount, value.category, value.note, value.createdAt.toString(), value.balanceApplied, value.personId,
            )
        }
    }

    @Serializable
    private data class SettingsDto(
        val monthlyBudget: Double,
        val categoryBudgets: Map<String, Double>,
        val budgetCycleStartedAt: String? = null,
        val weeklyCsvColumns: List<String>,
        val csvTemplates: List<CsvTemplateDto>,
        val availableBalance: Double,
        val balanceModeEnabled: Boolean,
        val activeTheme: String,
        val lastLightTheme: String,
        val onboardingCompleted: Boolean,
        val defaultCategory: String,
    ) {
        fun toDomain() = AppSettings(
            monthlyBudget,
            categoryBudgets,
            budgetCycleStartedAt?.let(Instant::parse),
            weeklyCsvColumns.map { WeeklyCsvColumn.valueOf(it.uppercase()) },
            csvTemplates.map(CsvTemplateDto::toDomain),
            availableBalance,
            balanceModeEnabled,
            ThemeKey.valueOf(activeTheme.uppercase()),
            ThemeKey.valueOf(lastLightTheme.uppercase()),
            onboardingCompleted,
            defaultCategory,
        )

        companion object {
            fun fromDomain(value: AppSettings) = SettingsDto(
                value.monthlyBudget,
                value.categoryBudgets,
                value.budgetCycleStartedAt?.toString(),
                value.weeklyCsvColumns.map { it.name.lowercase() },
                value.csvTemplates.map(CsvTemplateDto::fromDomain),
                value.availableBalance,
                value.balanceModeEnabled,
                value.activeTheme.name.lowercase(),
                value.lastLightTheme.name.lowercase(),
                value.onboardingCompleted,
                value.defaultCategory,
            )
        }
    }

    @Serializable
    private data class CsvTemplateDto(
        val id: String,
        val name: String,
        val columns: List<String>,
    ) {
        fun toDomain() = CsvTemplate(id, name, columns.map { WeeklyCsvColumn.valueOf(it.uppercase()) })
        companion object {
            fun fromDomain(value: CsvTemplate) = CsvTemplateDto(
                value.id, value.name, value.columns.map { it.name.lowercase() },
            )
        }
    }
}
