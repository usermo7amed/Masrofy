package com.masrofy.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masrofy.app.ui.components.AppDatePickerDialog
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.util.ExpenseDateInput
import com.masrofy.core.util.InputNormalization
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddExpenseScreen(
    state: MasrofyState,
    viewModel: MasrofyViewModel,
    editingExpense: Expense? = null,
    onFinished: () -> Unit = {},
    showBackButton: Boolean = false,
    paddingValues: PaddingValues = PaddingValues(),
) {
    val strings = LocalAppStrings.current
    val zone = remember { ZoneId.systemDefault() }
    val editingId = editingExpense?.id
    val initialCategory = editingExpense?.category
        ?: state.settings.defaultCategory.takeIf { it in state.categories }
        ?: state.categories.firstOrNull().orEmpty()

    var amount by rememberSaveable(editingId) { mutableStateOf(editingExpense?.amount?.toString().orEmpty()) }
    var category by rememberSaveable(editingId, initialCategory) { mutableStateOf(initialCategory) }
    var note by rememberSaveable(editingId) { mutableStateOf(editingExpense?.note.orEmpty()) }
    var expenseDate by rememberSaveable(editingId) {
        mutableStateOf(editingExpense?.createdAt?.atZone(zone)?.toLocalDate()?.toString().orEmpty())
    }
    
    // Person selection (defaults to null on new expense, editingExpense.personId on edit)
    val initialPerson = editingExpense?.personId
    var selectedPersonId by rememberSaveable(editingId) { mutableStateOf(initialPerson) }
    
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var showAddPersonDialog by remember { mutableStateOf(false) }
    var newPersonName by remember { mutableStateOf("") }
    var newPersonNote by remember { mutableStateOf("") }
    
    // Progressive Disclosure states
    var showAllCategories by rememberSaveable { mutableStateOf(false) }
    val hasAdvancedData = !editingExpense?.note.isNullOrBlank() || editingExpense?.personId != null
    var showAdvancedOptions by rememberSaveable(editingId) { mutableStateOf(hasAdvancedData) }
    
    var saving by remember { mutableStateOf(false) }
    var showSuccessFeedback by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showExitConfirm by rememberSaveable { mutableStateOf(false) }

    val normalizedAmount = InputNormalization.normalizeNumberInput(amount)
    val numericAmount = normalizedAmount.toDoubleOrNull()
    val amountValid = numericAmount != null && numericAmount.isFinite() && numericAmount > 0.0
    val categoryValid = category.isNotBlank() && category in state.categories
    val dateValid = ExpenseDateInput.isValidPastOrToday(if (expenseDate.isBlank()) LocalDate.now(zone).toString() else expenseDate)
    val previousAppliedAmount = editingExpense?.takeIf { it.balanceApplied }?.amount ?: 0.0
    val maximumAllowed = state.settings.availableBalance + previousAppliedAmount
    val balanceBlocked = state.settings.balanceModeEnabled && numericAmount != null && numericAmount > maximumAllowed
    val canSave = amountValid && categoryValid && dateValid && !balanceBlocked && !saving

    val hasUnsavedData = remember(amount, note, expenseDate, selectedPersonId, editingExpense) {
        if (editingExpense == null) {
            amount.isNotBlank() || note.isNotBlank() || expenseDate.isNotBlank() || selectedPersonId != initialPerson
        } else {
            val amountChanged = amount != editingExpense.amount.toString()
            val noteChanged = note != (editingExpense.note ?: "")
            val dateChanged = expenseDate.isNotBlank() && expenseDate != editingExpense.createdAt.atZone(zone).toLocalDate().toString()
            val personChanged = selectedPersonId != editingExpense.personId
            amountChanged || noteChanged || dateChanged || personChanged
        }
    }

    BackHandler(enabled = hasUnsavedData && !saving) {
        showExitConfirm = true
    }

    val scope = rememberCoroutineScope()
    val keyboard = LocalSoftwareKeyboardController.current
    val view = LocalView.current
    val amountFocus = remember { FocusRequester() }
    
    var hasFocused by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(editingId) {
        if (!hasFocused) {
            try {
                amountFocus.requestFocus()
                keyboard?.show()
                hasFocused = true
            } catch(e: Exception) {}
        }
    }

    if (showDatePickerDialog) {
        val currentLocalDate = ExpenseDateInput.parse(if (expenseDate.isBlank()) LocalDate.now(zone).toString() else expenseDate) ?: LocalDate.now(zone)
        AppDatePickerDialog(
            initialDate = currentLocalDate,
            maxDate = LocalDate.now(zone),
            onDateSelected = { picked ->
                showDatePickerDialog = false
                expenseDate = picked.toString()
            },
            onDismiss = { showDatePickerDialog = false }
        )
    }

    fun saveExpense() {
        val value = numericAmount ?: return
        if (!canSave) return
        val effectiveDateStr = if (expenseDate.isBlank()) LocalDate.now(zone).toString() else expenseDate
        val createdAt = when {
            editingExpense != null && effectiveDateStr == editingExpense.createdAt.atZone(zone).toLocalDate().toString() -> editingExpense.createdAt
            else -> ExpenseDateInput.toInstant(effectiveDateStr, zone)
        }
        if (createdAt == null) {
            errorMessage = strings.text("invalid_date")
            return
        }
        val expense = Expense(
            id = editingExpense?.id ?: com.masrofy.core.id.IdGenerator.generateExpenseId(
                amount = value,
                category = category,
                note = note.trim().ifBlank { null },
                timestamp = createdAt,
            ),
            amount = value,
            category = category,
            note = note.trim().ifBlank { null },
            createdAt = createdAt,
            balanceApplied = editingExpense?.balanceApplied ?: false,
            personId = selectedPersonId,
        )
        keyboard?.hide()
        saving = true
        errorMessage = null
        
        // Peak-End Rule: Micro-animation feedback
        scope.launch {
            val result = if (editingExpense == null) viewModel.addExpense(expense) else viewModel.updateExpense(expense)
            saving = false
            result.onSuccess {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }
                showSuccessFeedback = true
                delay(600)
                onFinished()
            }.onFailure { error ->
                errorMessage = error.message ?: strings.text("save_expense_error")
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (editingExpense == null) strings.text("record_expense") else strings.text("edit_expense"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                navigationIcon = {
                    if (showBackButton) {
                        IconButton(onClick = {
                            if (hasUnsavedData && !saving && !showSuccessFeedback) {
                                showExitConfirm = true
                            } else {
                                onFinished()
                            }
                        }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.text("back"))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shadowElevation = 0.dp,
                modifier = Modifier.imePadding(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.itemGap),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                ) {
                    AnimatedVisibility(visible = errorMessage != null) {
                        errorMessage?.let {
                            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    
                    // Fitts's Law: Enlarge CTA to 56dp and place at bottom
                    AppPrimaryButton(
                        onClick = ::saveExpense,
                        enabled = canSave && !showSuccessFeedback,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                    ) {
                        if (saving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(AppIconSizes.small),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(AppSpacing.itemGap))
                            Text(strings.text("saving"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        } else if (showSuccessFeedback) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(AppIconSizes.small))
                            Spacer(Modifier.width(AppSpacing.itemGap))
                            Text(
                                text = strings.text("quick_add_success"), 
                                style = MaterialTheme.typography.titleMedium, 
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(AppIconSizes.small))
                            Spacer(Modifier.width(AppSpacing.itemGap))
                            Text(
                                text = if (editingExpense == null) strings.text("save_expense") else strings.text("update_expense"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.listItemPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.screenHorizontal),
        ) {
            // Hero Amount Card - Gestalt (Common Region)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Column(
                    modifier = Modifier.padding(AppSpacing.cardPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                ) {
                    Text(
                        text = strings.text("amount"),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                    )
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { amount = InputNormalization.normalizeNumberInput(it) },
                        modifier = Modifier.fillMaxWidth().focusRequester(amountFocus),
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = "0.00",
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold, fontSize = 40.sp),
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.4f),
                            )
                        },
                        suffix = {
                            Text(
                                text = strings.currencySymbol(),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        },
                        isError = amount.isNotBlank() && !amountValid,
                        textStyle = MaterialTheme.typography.displayMedium.copy(
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 40.sp
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { if (canSave) saveExpense() else keyboard?.hide() }),
                    )

                    // Category Selection Strip (Hick's Law + Serial Position Effect)
                    // Serial Position: defaultCategory is always first in the row
                    if (state.categories.isNotEmpty()) {
                        val defaultCat = state.settings.defaultCategory
                        val sortedCategories = remember(state.categories, defaultCat) {
                            val def = listOfNotNull(defaultCat.takeIf { it in state.categories })
                            val rest = state.categories.filter { it != defaultCat }
                            def + rest
                        }
                        val displayedCategories = if (showAllCategories) sortedCategories else sortedCategories.take(5)
                        LazyRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                            contentPadding = PaddingValues(horizontal = AppSpacing.itemGap),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            items(displayedCategories) { cat ->
                                val isSelected = category == cat
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        category = cat
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    },
                                    label = { Text(cat, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = categoryIcon(cat),
                                            contentDescription = null,
                                            modifier = Modifier.size(AppIconSizes.extraSmall),
                                        )
                                    },
                                )
                            }
                            if (!showAllCategories && sortedCategories.size > 5) {
                                item {
                                    FilterChip(
                                        selected = false,
                                        onClick = { showAllCategories = true },
                                        label = { Text(strings.text("more_categories")) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(AppIconSizes.extraSmall),
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    }

                    if (amount.isNotBlank() && !amountValid) {
                        Text(strings.text("amount_positive"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    } else if (balanceBlocked) {
                        Text(strings.text("amount_exceeds_balance"), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    } else if (state.settings.balanceModeEnabled) {
                        Text(
                            strings.text("available_prefix", strings.money(state.settings.availableBalance)),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }

            // Date Context Selectors (Common Region)
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                contentPadding = PaddingValues(horizontal = AppSpacing.itemGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val effectiveDate = if (expenseDate.isBlank()) LocalDate.now(zone).toString() else expenseDate
                
                item {
                    FilterChip(
                        selected = effectiveDate == LocalDate.now(zone).toString(),
                        onClick = {
                            expenseDate = LocalDate.now(zone).toString()
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        },
                        label = { Text(strings.text("date_today")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = effectiveDate == LocalDate.now(zone).minusDays(1).toString(),
                        onClick = {
                            expenseDate = LocalDate.now(zone).minusDays(1).toString()
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        },
                        label = { Text(strings.text("date_yesterday")) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
                item {
                    FilterChip(
                        selected = effectiveDate != LocalDate.now(zone).toString() && effectiveDate != LocalDate.now(zone).minusDays(1).toString(),
                        onClick = {
                            showDatePickerDialog = true
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        },
                        leadingIcon = { Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(AppIconSizes.extraSmall)) },
                        label = { 
                            val customText = if (effectiveDate != LocalDate.now(zone).toString() && effectiveDate != LocalDate.now(zone).minusDays(1).toString()) effectiveDate else strings.text("choose_date")
                            Text(customText) 
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    )
                }
            }

            // Progressive Disclosure: Advanced Details
            if (!showAdvancedOptions) {
                TextButton(
                    onClick = { showAdvancedOptions = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(horizontal = AppSpacing.m, vertical = AppSpacing.xs)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(AppIconSizes.small)
                    )
                    Spacer(Modifier.width(AppSpacing.xs))
                    Text(strings.text("add_note_optional"))
                }
            } else {
                AnimatedVisibility(visible = showAdvancedOptions) {
                    Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding)) {
                        
                        // Person / Hashtag Section
                        if (state.personTags.isNotEmpty()) {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                                contentPadding = PaddingValues(horizontal = AppSpacing.itemGap),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                item {
                                    FilterChip(
                                        selected = selectedPersonId == null,
                                        onClick = {
                                            selectedPersonId = null
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        },
                                        label = { Text(strings.text("no_person")) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    )
                                }
                                items(state.personTags) { tag ->
                                    val isSelected = selectedPersonId == tag.id
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            selectedPersonId = if (isSelected) null else tag.id
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        },
                                        leadingIcon = {
                                            Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(AppIconSizes.extraSmall))
                                        },
                                        label = { Text("#${tag.name}", fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                            selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        )
                                    )
                                }
                                
                                // Add person button in the same scrollable row
                                item {
                                    IconButton(onClick = {
                                        newPersonName = ""
                                        newPersonNote = ""
                                        showAddPersonDialog = true
                                    }) {
                                        Icon(Icons.Outlined.Add, contentDescription = strings.text("add_person"), tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        } else {
                            TextButton(
                                onClick = {
                                    newPersonName = ""
                                    newPersonNote = ""
                                    showAddPersonDialog = true
                                }
                            ) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(AppIconSizes.extraSmall))
                                Spacer(Modifier.width(AppSpacing.xs))
                                Text(strings.text("add_person"), style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(240) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(strings.text("expense_note")) },
                            minLines = 2,
                            maxLines = 4,
                            shape = MaterialTheme.shapes.medium,
                            // Miller's Law: show character counter to set clear expectations
                            supportingText = {
                                Text(
                                    text = "${note.length}/240",
                                    modifier = Modifier.fillMaxWidth(),
                                    textAlign = androidx.compose.ui.text.style.TextAlign.End,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (note.length > 200) MaterialTheme.colorScheme.error
                                            else MaterialTheme.colorScheme.outline,
                                )
                            },
                        )
                    }
                }
            }

            if (state.categories.isEmpty()) {
                Text(strings.text("choose_category"), color = MaterialTheme.colorScheme.error)
            }

            TextButton(
                onClick = { amount = ""; note = ""; expenseDate = LocalDate.now(zone).toString(); selectedPersonId = initialPerson; errorMessage = null },
                enabled = amount.isNotBlank() || note.isNotBlank() || expenseDate.isNotBlank() || selectedPersonId != initialPerson,
                modifier = Modifier.align(Alignment.CenterHorizontally),
                shape = MaterialTheme.shapes.large,
            ) {
                Text(strings.text("clear_fields"))
            }
        }

        if (showExitConfirm) {
            AppSimpleAlertDialog(
                title = strings.text("discard_changes_title"),
                message = strings.text("discard_changes_message"),
                confirmLabel = strings.text("discard"),
                cancelLabel = strings.text("keep_editing"),
                isConfirmDestructive = true,
                onConfirm = {
                    showExitConfirm = false
                    onFinished()
                },
                onDismiss = {
                    showExitConfirm = false
                },
            )
        }

        if (showAddPersonDialog) {
            AlertDialog(
                onDismissRequest = { showAddPersonDialog = false },
                shape = MaterialTheme.shapes.extraLarge,
                title = { Text(strings.text("add_person"), fontWeight = FontWeight.Bold) },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                    ) {
                        OutlinedTextField(
                            value = newPersonName,
                            onValueChange = { newPersonName = it.take(40) },
                            label = { Text(strings.text("person_name")) },
                            placeholder = { Text("مثلاً: أحمد، سارة، العمل") },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = newPersonNote,
                            onValueChange = { newPersonNote = it.take(100) },
                            label = { Text(strings.text("person_note")) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            val trimmed = newPersonName.trim()
                            if (trimmed.isNotBlank()) {
                                scope.launch {
                                    viewModel.addPersonTag(trimmed, note = newPersonNote.trim().ifBlank { null })
                                        .onSuccess { tag ->
                                            selectedPersonId = tag.id
                                            showAddPersonDialog = false
                                        }
                                        .onFailure {
                                            errorMessage = it.message
                                        }
                                }
                            }
                        },
                        enabled = newPersonName.isNotBlank(),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Text(strings.text("add"), fontWeight = FontWeight.SemiBold)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showAddPersonDialog = false },
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Text(strings.text("cancel"), fontWeight = FontWeight.Medium)
                    }
                },
            )
        }
    }
}
