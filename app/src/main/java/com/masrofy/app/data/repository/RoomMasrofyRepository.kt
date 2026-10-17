package com.masrofy.app.data.repository

import androidx.room3.withWriteTransaction
import com.masrofy.app.data.local.AppDatabase
import com.masrofy.app.data.local.AppSettingsEntity
import com.masrofy.app.data.local.CategoryBudgetEntity
import com.masrofy.app.data.local.CategoryEntity
import com.masrofy.app.data.local.CsvTemplateEntity
import com.masrofy.app.data.local.ExpenseEntity
import com.masrofy.app.data.local.PersonTagEntity
import com.masrofy.app.data.local.ProfileEntity
import com.masrofy.app.data.local.WeeklyCsvColumnEntity
import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.domain.Defaults
import com.masrofy.core.id.IdGenerator
import com.masrofy.core.model.AppSettings
import com.masrofy.core.model.CsvTemplate
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import com.masrofy.core.model.ThemeKey
import com.masrofy.core.model.WeeklyCsvColumn
import com.masrofy.core.profile.MergeDecision
import com.masrofy.core.profile.Profile
import com.masrofy.core.profile.ProfileDataBundle
import com.masrofy.core.profile.ProfileMerger
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import java.time.Instant

/**
 * Multi-Profile Room-backed repository implementing rules 1-8.
 */
class RoomMasrofyRepository(
    private val database: AppDatabase,
) : MasrofyRepository {

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    override fun observeState(): Flow<MasrofyState> {
        return database.profileDao().observeActive().flatMapLatest { activeProfile ->
            val profileId = activeProfile?.id ?: ProfileEntity.DEFAULT_PROFILE_ID
            val base = combine(
                database.categoryDao().observeByProfile(profileId),
                database.expenseDao().observeByProfile(profileId),
                database.categoryBudgetDao().observeByProfile(profileId),
                database.appSettingsDao().observeByProfile(profileId),
                database.csvTemplateDao().observeByProfile(profileId),
            ) { categories, expenses, budgets, settings, templates ->
                BaseSnapshot(categories, expenses, budgets, settings, templates)
            }

            combine(
                base,
                database.weeklyCsvColumnDao().observeByProfile(profileId),
                database.personTagDao().observeByProfile(profileId),
            ) { snapshot, weeklyColumns, personTags ->
                val settings = snapshot.settings ?: return@combine null
                toDomainState(
                    snapshot.categories,
                    snapshot.expenses,
                    snapshot.budgets,
                    settings,
                    snapshot.templates,
                    weeklyColumns,
                    personTags,
                )
            }.filterNotNull()
        }
    }

    override suspend fun getState(): MasrofyState = readActiveState()

    override suspend fun initializeIfNeeded() {
        val active = database.profileDao().getActive()
        if (active != null) return

        database.withWriteTransaction {
            val defaultProfile = ProfileEntity(
                id = ProfileEntity.DEFAULT_PROFILE_ID,
                name = ProfileEntity.DEFAULT_PROFILE_NAME,
                isActive = true,
                isImported = false,
            )
            database.profileDao().upsert(defaultProfile)
            writeFullProfileStateInTransaction(defaultProfile.id, Defaults.initialState())
        }
    }

    override suspend fun replaceState(state: MasrofyState) {
        database.withWriteTransaction {
            val activeId = getActiveProfileId()
            writeFullProfileStateInTransaction(activeId, state)
        }
    }

    override suspend fun updateState(transform: (MasrofyState) -> MasrofyState) {
        database.withWriteTransaction {
            val activeId = getActiveProfileId()
            val current = readProfileState(activeId)
            persistProfileDeltaInTransaction(activeId, current, transform(current))
        }
    }

    // -------------------------------------------------------------------------
    // Multi-Profile API (Rules 1 - 8)
    // -------------------------------------------------------------------------

    override fun observeProfiles(): Flow<List<Profile>> =
        database.profileDao().observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeActiveProfile(): Flow<Profile?> =
        database.profileDao().observeActive().map { it?.toDomain() }

    override suspend fun getActiveProfile(): Profile {
        initializeIfNeeded()
        return (database.profileDao().getActive() ?: error("لا يوجد بروفايل نشط")).toDomain()
    }

    override suspend fun getAllProfiles(): List<Profile> {
        initializeIfNeeded()
        return database.profileDao().getAll().map { it.toDomain() }
    }

    override suspend fun switchProfile(profileId: String) {
        database.withWriteTransaction {
            // Rule 1: Atomic active profile assignment via SQL
            database.profileDao().activateProfile(profileId)
        }
    }

    override suspend fun createProfile(name: String, colorHex: String?, activate: Boolean): Profile {
        val profileId = IdGenerator.generateProfileId(name, colorHex)
        val profile = ProfileEntity(
            id = profileId,
            name = name.trim(),
            isActive = activate,
            colorHex = colorHex,
        )

        database.withWriteTransaction {
            if (activate) {
                database.profileDao().activateProfile(profileId)
            }
            database.profileDao().upsert(profile)
            writeFullProfileStateInTransaction(profileId, Defaults.initialState())
        }

        return profile.toDomain()
    }

    override suspend fun updateProfile(profileId: String, name: String, colorHex: String?): Profile {
        return database.withWriteTransaction {
            val existing = database.profileDao().getById(profileId)
                ?: error("الملف الشخصي غير موجود")
            val trimmedName = name.trim()
            require(trimmedName.isNotBlank()) { "اسم الملف الشخصي لا يمكن أن يكون فارغاً" }
            val updated = existing.copy(
                name = trimmedName,
                colorHex = colorHex,
            )
            database.profileDao().upsert(updated)
            updated.toDomain()
        }
    }

    override suspend fun deleteProfile(profileId: String) {
        database.withWriteTransaction {
            val all = database.profileDao().getAll()
            if (all.size <= 1) error("لا يمكن حذف البروفايل الوحيد المتبقي")

            val target = all.firstOrNull { it.id == profileId } ?: return@withWriteTransaction
            val wasActive = target.isActive

            // Cascade delete profile data
            database.expenseDao().deleteByProfile(profileId)
            database.personTagDao().deleteByProfile(profileId)
            database.categoryBudgetDao().deleteByProfile(profileId)
            database.csvTemplateDao().deleteByProfile(profileId)
            database.weeklyCsvColumnDao().deleteByProfile(profileId)
            database.categoryDao().deleteByProfile(profileId)
            database.appSettingsDao().deleteByProfile(profileId)
            database.profileDao().deleteById(profileId)

            if (wasActive) {
                val nextActive = all.first { it.id != profileId }
                database.profileDao().activateProfile(nextActive.id)
            }
        }
    }

    override suspend fun importAsNewProfile(bundle: ProfileDataBundle, autoActivate: Boolean): Profile {
        initializeIfNeeded()
        val incomingProfile = bundle.profile
        val existingProfiles = database.profileDao().getAll()
        val existingIds = existingProfiles.map { it.id }.toSet()
        val existingNames = existingProfiles.map { it.name.trim().lowercase() }.toSet()

        // 1. Generate guaranteed unique profile ID
        var profileId = if (incomingProfile.id !in existingIds && IdGenerator.isValidId(incomingProfile.id, IdGenerator.PREFIX_PROFILE)) {
            incomingProfile.id
        } else {
            IdGenerator.generateProfileId(incomingProfile.name, incomingProfile.colorHex)
        }
        var offset = 1L
        while (profileId in existingIds) {
            profileId = IdGenerator.generateProfileId(
                name = incomingProfile.name,
                colorHex = incomingProfile.colorHex,
                timestamp = java.time.Instant.now().plusSeconds(offset++),
            )
        }

        // 2. Resolve unique name so it doesn't conflict with existing profiles
        val resolvedName = resolveUniqueProfileName(incomingProfile.name, existingNames)

        // 3. Isolate the bundle state so all child entities have fresh, unique IDs scoped to this profile
        val isolatedState = isolateStateForProfile(bundle.state)

        val entity = ProfileEntity(
            id = profileId,
            name = resolvedName,
            isActive = autoActivate,
            isImported = true,
            importedFrom = incomingProfile.importedFrom ?: "backup",
            importedAtEpochMillis = incomingProfile.importedAt?.toEpochMilli() ?: System.currentTimeMillis(),
            originalProfileName = incomingProfile.originalProfileName ?: incomingProfile.name,
            colorHex = incomingProfile.colorHex,
        )

        database.withWriteTransaction {
            database.profileDao().upsert(entity)
            writeFullProfileStateInTransaction(profileId, isolatedState)
            if (autoActivate) {
                database.profileDao().activateProfile(profileId)
            }
        }

        return entity.toDomain()
    }

    override suspend fun mergeIntoActiveProfile(
        bundle: ProfileDataBundle,
        categoryDecisions: Map<String, MergeDecision>,
    ) {
        database.withWriteTransaction {
            val activeId = getActiveProfileId()
            val current = readProfileState(activeId)
            val merged = ProfileMerger.merge(current, bundle.state, categoryDecisions)
            writeFullProfileStateInTransaction(activeId, merged)
        }
    }

    override suspend fun getProfileState(profileId: String): MasrofyState {
        initializeIfNeeded()
        return readProfileState(profileId)
    }

    override suspend fun exportProfile(profileId: String): ProfileDataBundle {
        initializeIfNeeded()
        val profile = database.profileDao().getById(profileId)?.toDomain()
            ?: error("البروفايل غير موجود: $profileId")
        val state = readProfileState(profileId)
        return ProfileDataBundle(profile, state)
    }

    // -------------------------------------------------------------------------
    // Internal Helper Functions
    // -------------------------------------------------------------------------

    private suspend fun getActiveProfileId(): String {
        initializeIfNeeded()
        return database.profileDao().getActive()?.id ?: ProfileEntity.DEFAULT_PROFILE_ID
    }

    private suspend fun readActiveState(): MasrofyState = readProfileState(getActiveProfileId())

    private suspend fun readProfileState(profileId: String): MasrofyState {
        val categories = database.categoryDao().getByProfile(profileId)
        val expenses = database.expenseDao().getByProfile(profileId)
        val budgets = database.categoryBudgetDao().getByProfile(profileId)
        val settings = database.appSettingsDao().getByProfile(profileId)
            ?: database.appSettingsDao().get()
            ?: error("بيانات البروفايل غير مهيأة")
        val templates = database.csvTemplateDao().getByProfile(profileId)
        val weeklyColumns = database.weeklyCsvColumnDao().getByProfile(profileId)
        val personTags = database.personTagDao().getByProfile(profileId)
        return toDomainState(categories, expenses, budgets, settings, templates, weeklyColumns, personTags)
    }

    private suspend fun writeFullProfileStateInTransaction(profileId: String, state: MasrofyState) {
        val normalized = com.masrofy.core.domain.StateValidator.validate(state)
        val safeState = sanitizeIdsAgainstOtherProfiles(profileId, normalized)
        database.expenseDao().deleteByProfile(profileId)
        database.personTagDao().deleteByProfile(profileId)
        database.categoryBudgetDao().deleteByProfile(profileId)
        database.csvTemplateDao().deleteByProfile(profileId)
        database.weeklyCsvColumnDao().deleteByProfile(profileId)
        database.categoryDao().deleteByProfile(profileId)
        persistProfileDeltaInTransaction(profileId, Defaults.initialState(), safeState)
    }

    private suspend fun persistProfileDeltaInTransaction(
        profileId: String,
        current: MasrofyState,
        next: MasrofyState,
    ) {
        val normalized = com.masrofy.core.domain.StateValidator.validate(next)
        val currentCategories = current.categories.mapIndexed { index, name -> categoryEntity(profileId, name, index) }
            .associateBy { it.id }
        val nextCategories = normalized.categories.mapIndexed { index, name -> categoryEntity(profileId, name, index) }
            .associateBy { it.id }
        val nextCategoriesByName = nextCategories.values.associateBy { it.name }
        val currentCategoryIds = currentCategories.keys
        val nextCategoryIds = nextCategories.keys

        val categoryIdsToDelete = currentCategoryIds - nextCategoryIds
        if (categoryIdsToDelete.isNotEmpty()) {
            database.categoryDao().deleteByIds(categoryIdsToDelete.toList())
        }
        database.categoryDao().upsertAll(nextCategories.values.toList())

        val currentExpenses = current.expenses.associateBy { it.id }
        val nextExpenses = normalized.expenses.associateBy { it.id }
        val expenseIdsToDelete = currentExpenses.keys - nextExpenses.keys
        if (expenseIdsToDelete.isNotEmpty()) {
            database.expenseDao().deleteByIds(expenseIdsToDelete.toList())
        }
        database.expenseDao().upsertAll(nextExpenses.values.map { it.toEntity(profileId, nextCategoriesByName) })

        val currentBudgets = current.settings.categoryBudgets.keys
            .mapNotNull { nextCategoriesByName[it]?.id }
            .toSet()
        val nextBudgets = normalized.settings.categoryBudgets.keys
            .mapNotNull { nextCategoriesByName[it]?.id }
            .toSet()
        val budgetIdsToDelete = currentBudgets - nextBudgets
        if (budgetIdsToDelete.isNotEmpty()) {
            database.categoryBudgetDao().deleteByIds(budgetIdsToDelete.toList())
        }
        database.categoryBudgetDao().upsertAll(
            normalized.settings.categoryBudgets.map { (category, amount) ->
                CategoryBudgetEntity(nextCategoriesByName.getValue(category).id, profileId, amount)
            },
        )

        val currentTemplates = current.settings.csvTemplates.associateBy { it.id }
        val nextTemplates = normalized.settings.csvTemplates.associateBy { it.id }
        val templateIdsToDelete = currentTemplates.keys - nextTemplates.keys
        if (templateIdsToDelete.isNotEmpty()) {
            database.csvTemplateDao().deleteByIds(templateIdsToDelete.toList())
        }
        database.csvTemplateDao().upsertAll(nextTemplates.values.map { template ->
            CsvTemplateEntity(template.id, profileId, template.name, template.columns.joinToString(",") { it.name.lowercase() })
        })

        val currentPositions = current.settings.weeklyCsvColumns.indices.toSet()
        val nextPositions = normalized.settings.weeklyCsvColumns.indices.toSet()
        val positionsToDelete = currentPositions - nextPositions
        if (positionsToDelete.isNotEmpty()) {
            database.weeklyCsvColumnDao().deleteByPositions(profileId, positionsToDelete.toList())
        }
        database.weeklyCsvColumnDao().upsertAll(
            normalized.settings.weeklyCsvColumns.mapIndexed { index, column ->
                WeeklyCsvColumnEntity(profileId, index, column.name.lowercase())
            },
        )

        val defaultCatId = nextCategoriesByName[normalized.settings.defaultCategory]?.id
            ?: nextCategories.values.firstOrNull()?.id
            ?: "cat-default"
        database.appSettingsDao().upsert(
            normalized.settings.toEntity(profileId, defaultCatId),
        )

        val currentPersonTags = current.personTags.associateBy { it.id }
        val nextPersonTags = normalized.personTags.associateBy { it.id }
        val personTagIdsToDelete = currentPersonTags.keys - nextPersonTags.keys
        if (personTagIdsToDelete.isNotEmpty()) {
            database.personTagDao().deleteByIds(personTagIdsToDelete.toList())
        }
        database.personTagDao().upsertAll(
            nextPersonTags.values.map {
                PersonTagEntity(
                    id = it.id,
                    profileId = profileId,
                    name = it.name,
                    colorHex = it.colorHex,
                    note = it.note,
                    createdAtEpochMillis = it.createdAtEpochMillis,
                )
            }
        )
    }

    private fun categoryEntity(profileId: String, name: String, index: Int): CategoryEntity = CategoryEntity(
        id = categoryId(profileId, name),
        profileId = profileId,
        name = name,
        sortOrder = index,
    )

    private data class BaseSnapshot(
        val categories: List<CategoryEntity>,
        val expenses: List<ExpenseEntity>,
        val budgets: List<CategoryBudgetEntity>,
        val settings: AppSettingsEntity?,
        val templates: List<CsvTemplateEntity>,
    )

    private fun toDomainState(
        categories: List<CategoryEntity>,
        expenses: List<ExpenseEntity>,
        budgets: List<CategoryBudgetEntity>,
        settings: AppSettingsEntity,
        templates: List<CsvTemplateEntity>,
        weeklyColumns: List<WeeklyCsvColumnEntity>,
        personTags: List<PersonTagEntity>,
    ): MasrofyState {
        val categoryById = categories.associateBy { it.id }
        val budgetByCategory = budgets.mapNotNull { budget ->
            categoryById[budget.categoryId]?.name?.let { it to budget.amount }
        }.toMap()
        val safeActiveTheme = themeFromStorage(settings.activeTheme)
        val safeLastLightTheme = themeFromStorage(settings.lastLightTheme).let {
            if (it == ThemeKey.DARK || it == ThemeKey.OLED_BLACK) ThemeKey.BLUE else it
        }
        val defaultCategory = categoryById[settings.defaultCategoryId]?.name
            ?: categories.firstOrNull()?.name
            ?: Defaults.initialState().settings.defaultCategory

        return MasrofyState(
            version = Defaults.STATE_VERSION,
            expenses = expenses.map { entity ->
                Expense(
                    id = entity.id,
                    amount = entity.amount,
                    category = categoryById[entity.categoryId]?.name ?: ProfileMerger.FALLBACK_CATEGORY,
                    note = entity.note,
                    createdAt = Instant.ofEpochMilli(entity.createdAtEpochMillis),
                    balanceApplied = entity.balanceApplied,
                    personId = entity.personId,
                )
            }.toImmutableList(),
            categories = categories.sortedWith(compareBy<CategoryEntity> { it.sortOrder }.thenBy { it.name }).map { it.name }.toImmutableList(),
            personTags = personTags.sortedBy { it.createdAtEpochMillis }.map {
                PersonTag(
                    id = it.id,
                    name = it.name,
                    colorHex = it.colorHex,
                    note = it.note,
                    createdAtEpochMillis = it.createdAtEpochMillis,
                )
            }.toImmutableList(),
            settings = AppSettings(
                monthlyBudget = settings.monthlyBudget,
                categoryBudgets = budgetByCategory,
                budgetCycleStartedAt = settings.budgetCycleStartedAtEpochMillis?.let(Instant::ofEpochMilli),
                weeklyCsvColumns = weeklyColumns.sortedBy { it.position }.mapNotNull { weeklyColumnFromStorage(it.columnName) },
                csvTemplates = templates.mapNotNull(::templateFromStorage),
                availableBalance = settings.availableBalance,
                balanceModeEnabled = settings.balanceModeEnabled,
                activeTheme = safeActiveTheme,
                lastLightTheme = safeLastLightTheme,
                onboardingCompleted = settings.onboardingCompleted,
                defaultCategory = defaultCategory,
            ),
        )
    }

    private fun Expense.toEntity(profileId: String, categoryEntities: Map<String, CategoryEntity>): ExpenseEntity = ExpenseEntity(
        id = id,
        profileId = profileId,
        amount = amount,
        categoryId = categoryEntities[category]?.id ?: categoryId(profileId, category),
        note = note,
        createdAtEpochMillis = createdAt.toEpochMilli(),
        balanceApplied = balanceApplied,
        personId = personId,
    )

    private fun AppSettings.toEntity(profileId: String, defaultCategoryId: String): AppSettingsEntity = AppSettingsEntity(
        profileId = profileId,
        monthlyBudget = monthlyBudget,
        budgetCycleStartedAtEpochMillis = budgetCycleStartedAt?.toEpochMilli(),
        availableBalance = availableBalance,
        balanceModeEnabled = balanceModeEnabled,
        activeTheme = activeTheme.name.lowercase(),
        lastLightTheme = lastLightTheme.name.lowercase(),
        onboardingCompleted = onboardingCompleted,
        defaultCategoryId = defaultCategoryId,
    )

    private fun ProfileEntity.toDomain(): Profile = Profile(
        id = id,
        name = name,
        isActive = isActive,
        isImported = isImported,
        importedFrom = importedFrom,
        importedAt = importedAtEpochMillis?.let(Instant::ofEpochMilli),
        originalProfileName = originalProfileName,
        colorHex = colorHex,
    )

    private fun themeFromStorage(value: String): ThemeKey = when (value.trim().lowercase()) {
        "blue", "lavender" -> ThemeKey.BLUE
        "ocean" -> ThemeKey.OCEAN
        "mint" -> ThemeKey.MINT
        "sunset" -> ThemeKey.SUNSET
        "dark" -> ThemeKey.DARK
        "oled_black" -> ThemeKey.OLED_BLACK
        else -> ThemeKey.BLUE
    }

    private fun weeklyColumnFromStorage(value: String): WeeklyCsvColumn? = runCatching {
        WeeklyCsvColumn.valueOf(value.trim().uppercase())
    }.getOrNull()

    private fun templateFromStorage(entity: CsvTemplateEntity): CsvTemplate? {
        val columns = entity.columnsJson.split(',')
            .mapNotNull(::weeklyColumnFromStorage)
            .distinct()
        if (entity.id.isBlank() || entity.name.isBlank() || columns.isEmpty()) return null
        return CsvTemplate(entity.id, entity.name, columns)
    }

    private fun categoryId(profileId: String, name: String): String =
        "cat-" + sha256("${profileId}_${name.trim()}").take(24)

    private fun sha256(value: String): String =
        java.security.MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private fun resolveUniqueProfileName(baseName: String, existingNames: Set<String>): String {
        val clean = baseName.trim().ifBlank { "مستورد" }
        if (clean.lowercase() !in existingNames) return clean
        val candidate = "$clean (مستورد)"
        if (candidate.lowercase() !in existingNames) return candidate
        var count = 2
        while ("$clean (مستورد $count)".lowercase() in existingNames) {
            count++
        }
        return "$clean (مستورد $count)"
    }

    /**
     * Re-keys all child entities (expenses, personTags, csvTemplates) with fresh, guaranteed
     * unique composite IDs so the imported profile is completely isolated from all other profiles.
     */
    private fun isolateStateForProfile(state: MasrofyState): MasrofyState {
        val seenTagIds = mutableSetOf<String>()
        val personTagRemap = mutableMapOf<String, String>()
        val newPersonTags = state.personTags.map { tag ->
            var newId = IdGenerator.generatePersonTagId(tag.name, Instant.ofEpochMilli(tag.createdAtEpochMillis))
            while (newId in seenTagIds) {
                newId = IdGenerator.generatePersonTagId(tag.name, Instant.now())
            }
            seenTagIds.add(newId)
            personTagRemap[tag.id] = newId
            tag.copy(id = newId)
        }

        val seenExpenseIds = mutableSetOf<String>()
        val newExpenses = state.expenses.map { expense ->
            var newId = IdGenerator.generateExpenseId(
                amount = expense.amount,
                category = expense.category,
                note = expense.note,
                timestamp = expense.createdAt,
            )
            while (newId in seenExpenseIds) {
                newId = IdGenerator.generateExpenseId(
                    amount = expense.amount,
                    category = expense.category,
                    note = expense.note,
                    timestamp = Instant.now(),
                )
            }
            seenExpenseIds.add(newId)
            val newPersonId = expense.personId?.let { personTagRemap[it] ?: it }
            expense.copy(id = newId, personId = newPersonId)
        }

        val seenTemplateIds = mutableSetOf<String>()
        val newTemplates = state.settings.csvTemplates.map { template ->
            var newId = IdGenerator.generateTemplateId(template.name, template.columns.map { it.name })
            while (newId in seenTemplateIds) {
                newId = IdGenerator.generateTemplateId(template.name, template.columns.map { it.name }, Instant.now())
            }
            seenTemplateIds.add(newId)
            template.copy(id = newId)
        }

        return state.copy(
            expenses = newExpenses.toImmutableList(),
            personTags = newPersonTags.toImmutableList(),
            settings = state.settings.copy(
                csvTemplates = newTemplates,
            ),
        )
    }

    /**
     * Ensures no entity in [state] collides with entities belonging to any other profile in the database.
     * Guarantees zero data loss or row theft across profiles.
     */
    private suspend fun sanitizeIdsAgainstOtherProfiles(profileId: String, state: MasrofyState): MasrofyState {
        val otherExpenses = database.expenseDao().getAll().filter { it.profileId != profileId }.map { it.id }.toSet()
        val otherPersonTags = database.personTagDao().getAll().filter { it.profileId != profileId }.map { it.id }.toSet()
        val otherTemplates = database.csvTemplateDao().getAll().filter { it.profileId != profileId }.map { it.id }.toSet()

        if (otherExpenses.isEmpty() && otherPersonTags.isEmpty() && otherTemplates.isEmpty()) {
            return state
        }

        val personTagRemap = mutableMapOf<String, String>()
        val safePersonTags = state.personTags.map { tag ->
            if (tag.id in otherPersonTags) {
                var newId = IdGenerator.generatePersonTagId(tag.name, Instant.ofEpochMilli(tag.createdAtEpochMillis))
                while (newId in otherPersonTags) {
                    newId = IdGenerator.generatePersonTagId(tag.name, Instant.now())
                }
                personTagRemap[tag.id] = newId
                tag.copy(id = newId)
            } else {
                tag
            }
        }

        val safeExpenses = state.expenses.map { expense ->
            val needsNewId = expense.id in otherExpenses
            val needsPersonRemap = expense.personId != null && expense.personId in personTagRemap
            if (needsNewId || needsPersonRemap) {
                var newId = expense.id
                if (needsNewId) {
                    newId = IdGenerator.generateExpenseId(expense.amount, expense.category, expense.note, expense.createdAt)
                    while (newId in otherExpenses) {
                        newId = IdGenerator.generateExpenseId(expense.amount, expense.category, expense.note, Instant.now())
                    }
                }
                val newPersonId = expense.personId?.let { personTagRemap[it] ?: it }
                expense.copy(id = newId, personId = newPersonId)
            } else {
                expense
            }
        }

        val safeTemplates = state.settings.csvTemplates.map { template ->
            if (template.id in otherTemplates) {
                var newId = IdGenerator.generateTemplateId(template.name, template.columns.map { it.name })
                while (newId in otherTemplates) {
                    newId = IdGenerator.generateTemplateId(template.name, template.columns.map { it.name }, Instant.now())
                }
                template.copy(id = newId)
            } else {
                template
            }
        }

        return state.copy(
            expenses = safeExpenses.toImmutableList(),
            personTags = safePersonTags.toImmutableList(),
            settings = state.settings.copy(csvTemplates = safeTemplates),
        )
    }
}
