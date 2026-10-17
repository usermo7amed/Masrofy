package com.masrofy.app.ui.state

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.masrofy.app.di.ViewModelUseCases
import com.masrofy.core.data.MasrofyRepository
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import com.masrofy.core.model.ThemeKey
import com.masrofy.core.profile.Profile
import com.masrofy.core.profile.ProfileDataBundle
import kotlinx.collections.immutable.toImmutableList
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Instant

/**
 * ViewModel الرئيسي لمصروفي.
 *
 * البنية المعمارية:
 * ┌──────────────────────────────────────────────────────────────┐
 * │  Constructor Injection — نظيف وقابل للاختبار                 │
 * │  • repository: MasrofyRepository (Singleton عبر AppComponent) │
 * │  • useCases: ViewModelUseCases (ViewModelScoped)              │
 * └──────────────────────────────────────────────────────────────┘
 *
 * StateFlow:
 * • uiState — الحالة الرئيسية للتطبيق (Loading / Ready / Error)
 * • profiles — قائمة البروفايلات (WhileSubscribed لتوفير الموارد)
 * • activeProfile — البروفايل النشط
 * • events — قناة أحادية الاتجاه للأحداث الجانبية
 *
 * writeMutex: يضمن سلامة العمليات الكتابية المتزامنة (thread-safe writes).
 */
class MasrofyViewModel(
    private val repository: MasrofyRepository,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle(),
    private val useCases: ViewModelUseCases,
) : ViewModel() {

    private val writeMutex = Mutex()
    private var initializationJob: Job? = null

    // ─── StateFlow ───────────────────────────────────────────────────────────

    private val _uiState = MutableStateFlow<MasrofyUiState>(MasrofyUiState.Loading)

    /** الحالة الرئيسية — يراقبها Compose لإعادة الرسم عند التغيير فقط. */
    val uiState: StateFlow<MasrofyUiState> = _uiState.asStateFlow()

    /** قائمة البروفايلات — WhileSubscribed(5s) لإيقاف جمع البيانات عند فقدان المشاهدين. */
    val profiles: StateFlow<List<Profile>> = repository.observeProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    /** البروفايل النشط — يُحدَّث فوراً عند التبديل. */
    val activeProfile: StateFlow<Profile?> = repository.observeActiveProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // ─── UiEvents ────────────────────────────────────────────────────────────

    private val _events = Channel<UiEvent>(Channel.BUFFERED)

    /** قناة أحادية الاتجاه للأحداث الجانبية (navigation، snackbar...). */
    val events = _events.receiveAsFlow()

    fun emitEvent(event: UiEvent) {
        viewModelScope.launch { _events.send(event) }
    }

    init {
        observeDatabase()
    }

    private fun observeDatabase() {
        initializationJob?.cancel()
        initializationJob = viewModelScope.launch {
            runCatching { repository.initializeIfNeeded() }
                .onFailure { error ->
                    _uiState.value = MasrofyUiState.Error("تعذر تهيئة بيانات مصروفي", error)
                    return@launch
                }

            repository.observeState()
                .catch { error ->
                    _uiState.value = MasrofyUiState.Error("تعذر تحميل بيانات مصروفي", error)
                }
                .collectLatest { state ->
                    _uiState.value = MasrofyUiState.Ready(state)
                }
        }
    }

    // ─── Multi-Profile Management ────────────────────────────────────────────

    suspend fun switchProfile(profileId: String): Result<Unit> = writeMutex.withLock {
        runCatching { repository.switchProfile(profileId) }
    }

    suspend fun createProfile(name: String, colorHex: String? = null, activate: Boolean = true): Result<Profile> = writeMutex.withLock {
        runCatching { repository.createProfile(name, colorHex, activate) }
    }

    suspend fun updateProfile(profileId: String, name: String, colorHex: String? = null): Result<Profile> = writeMutex.withLock {
        runCatching { repository.updateProfile(profileId, name, colorHex) }
    }

    suspend fun deleteProfile(profileId: String): Result<Unit> = writeMutex.withLock {
        runCatching { repository.deleteProfile(profileId) }
    }

    suspend fun importAsNewProfile(bundle: ProfileDataBundle, autoActivate: Boolean = false): Result<Profile> = writeMutex.withLock {
        runCatching { repository.importAsNewProfile(bundle, autoActivate) }
    }

    // ─── Expense & State Operations ──────────────────────────────────────────

    suspend fun addExpense(expense: Expense): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.addExpense(expense) }
    }

    suspend fun updateExpense(expense: Expense): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.updateExpense(expense) }
    }

    suspend fun deleteExpense(expenseId: String): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.deleteExpense(expenseId) }
    }

    suspend fun removeCategory(category: String): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.removeCategory(category) }
    }

    suspend fun addCategory(category: String): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.addCategory(category) }
    }
    
    suspend fun updateCategory(oldCategory: String, newCategory: String): Result<Unit> = writeMutex.withLock {
        runCatching {
            val trimmedOld = oldCategory.trim()
            val trimmedNew = newCategory.trim()
            require(trimmedNew.isNotBlank()) { "اسم التصنيف لا يمكن أن يكون فارغاً" }
            repository.updateState { state ->
                if (state.categories.any { it.equals(trimmedNew, ignoreCase = true) } && !trimmedOld.equals(trimmedNew, ignoreCase = true)) {
                    throw IllegalArgumentException("يوجد تصنيف بنفس الاسم بالفعل")
                }
                
                val updatedCategories = state.categories.map {
                    if (it == trimmedOld) trimmedNew else it
                }.distinct()
                
                val updatedExpenses = state.expenses.map {
                    if (it.category == trimmedOld) it.copy(category = trimmedNew) else it
                }
                
                val updatedBudgets = state.settings.categoryBudgets.toMutableMap()
                val budget = updatedBudgets.remove(trimmedOld)
                if (budget != null) {
                    updatedBudgets[trimmedNew] = budget
                }
                
                val newDefaultCategory = if (state.settings.defaultCategory == trimmedOld) trimmedNew else state.settings.defaultCategory
                
                state.copy(
                    categories = updatedCategories.toImmutableList(),
                    expenses = updatedExpenses.toImmutableList(),
                    settings = state.settings.copy(
                        categoryBudgets = updatedBudgets,
                        defaultCategory = newDefaultCategory
                    )
                )
            }
        }
    }

    suspend fun setMonthlyBudget(amount: Double): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.setMonthlyBudget(amount) }
    }

    suspend fun setCategoryBudget(category: String, amount: Double): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.setCategoryBudget(category, amount) }
    }

    suspend fun startBudgetCycle(startedAt: Instant = Instant.now()): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.startBudgetCycle(startedAt) }
    }

    suspend fun setTheme(theme: ThemeKey): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.setTheme(theme) }
    }

    suspend fun setBalanceMode(enabled: Boolean): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.setBalanceMode(enabled) }
    }

    suspend fun setAvailableBalance(amount: Double): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.setAvailableBalance(amount) }
    }

    suspend fun completeOnboarding(): Result<Unit> = writeMutex.withLock {
        runCatching { useCases.setOnboardingCompleted(true) }
    }

    // ─── Person / Hashtag Operations ─────────────────────────────────────────

    suspend fun addPersonTag(name: String, colorHex: String? = null, note: String? = null): Result<PersonTag> = writeMutex.withLock {
        runCatching {
            val trimmed = name.trim()
            require(trimmed.isNotBlank()) { "اسم الشخص لا يمكن أن يكون فارغاً" }
            val newTag = PersonTag(
                id = java.util.UUID.randomUUID().toString(),
                name = trimmed,
                colorHex = colorHex,
                note = note?.trim()?.takeIf { it.isNotBlank() },
                createdAtEpochMillis = System.currentTimeMillis(),
            )
            repository.updateState { state ->
                if (state.personTags.any { it.name.equals(trimmed, ignoreCase = true) }) {
                    throw IllegalArgumentException("يوجد شخص بنفس الاسم بالفعل")
                }
                state.copy(personTags = (state.personTags + newTag).toImmutableList())
            }
            newTag
        }
    }

    suspend fun updatePersonTag(tag: PersonTag): Result<Unit> = writeMutex.withLock {
        runCatching {
            val trimmed = tag.name.trim()
            require(trimmed.isNotBlank()) { "اسم الشخص لا يمكن أن يكون فارغاً" }
            repository.updateState { state ->
                val updated = state.personTags.map {
                    if (it.id == tag.id) tag.copy(name = trimmed, note = tag.note?.trim()?.takeIf { n -> n.isNotBlank() })
                    else it
                }
                state.copy(personTags = updated.toImmutableList())
            }
        }
    }

    suspend fun deletePersonTag(tagId: String): Result<Unit> = writeMutex.withLock {
        runCatching {
            repository.updateState { state ->
                val updatedExpenses = state.expenses.map {
                    if (it.personId == tagId) it.copy(personId = null) else it
                }
                val updatedTags = state.personTags.filterNot { it.id == tagId }
                state.copy(
                    expenses = updatedExpenses.toImmutableList(),
                    personTags = updatedTags.toImmutableList(),
                )
            }
        }
    }

    suspend fun replaceState(state: MasrofyState): Result<Unit> = writeMutex.withLock {
        runCatching { repository.replaceState(state) }
    }

    fun retry() {
        if (_uiState.value is MasrofyUiState.Error) {
            _uiState.value = MasrofyUiState.Loading
        }
        observeDatabase()
    }

    fun hasReadyState(): Boolean = _uiState.value is MasrofyUiState.Ready
}
