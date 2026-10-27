package com.masrofy.app.ui.screens

import android.view.HapticFeedbackConstants
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role

import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Tag
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold

import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults

import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveLazyColumn
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppMotion
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.domain.ExpenseAnalytics
import com.masrofy.app.ui.components.AppDatePickerDialog
import com.masrofy.core.id.IdGenerator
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
fun HomeScreen(
    state: MasrofyState,
    paddingValues: PaddingValues,
    onAddExpense: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenInsights: () -> Unit,
    onOpenDrawer: () -> Unit = {},
    onSaveQuickExpense: (suspend (Expense) -> Result<Unit>)? = null,
    events: kotlinx.coroutines.flow.Flow<com.masrofy.app.ui.state.UiEvent>? = null,
) {
    val strings = LocalAppStrings.current
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zone) }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()
    val scrollState = androidx.compose.foundation.rememberScrollState()

    if (events != null) {
        LaunchedEffect(events) {
            events.collect { event ->
                if (event is com.masrofy.app.ui.state.UiEvent.ScrollToTop) {
                    scrollState.animateScrollTo(0)
                }
            }
        }
    }

    val monthExpenses = remember(state.expenses, today) {
        ExpenseAnalytics.monthlyExpenses(state.expenses, today, zone)
    }
    val monthTotal = remember(monthExpenses) {
        ExpenseAnalytics.totalAmount(monthExpenses)
    }
    val categoryTotals = remember(monthExpenses) {
        ExpenseAnalytics.categoryTotals(monthExpenses)
    }
    val topCategory = remember(categoryTotals) {
        categoryTotals.firstOrNull()
    }
    val monthlyBudget = state.settings.monthlyBudget
    val budgetRatio = if (monthlyBudget > 0.0) (monthTotal / monthlyBudget).toFloat() else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = budgetRatio.coerceIn(0f, 1f),
        animationSpec = tween(
            durationMillis = AppMotion.ProgressAnimationDuration,
            easing = AppMotion.StandardEasing,
        ),
        label = "budgetProgress",
    )

    Scaffold(
        topBar = {
            MasrofyTopBar(
                title = strings.text("home_title"),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onOpenDrawer) {
                        Icon(
                            imageVector = Icons.Outlined.Menu,
                            contentDescription = strings.text("settings"),
                            tint = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            )
        },
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        val allPadding = paddingValues + innerPadding
        Box(
            modifier = Modifier
                .padding(allPadding)
                .fillMaxWidth()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
        ) {
            // ── المحتوى القابل للسكرول ──────────────────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(scrollState)
                    .padding(
                        horizontal = AppScreenHorizontalPadding,
                        vertical = AppScreenVerticalPadding,
                    )
                    // مساحة إضافية أسفل المحتوى لتجنب اختباء الزرار فوقه
                    .padding(bottom = AppSpacing.barHeight + AppSpacing.base),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.base),
            ) {
                // Quick Record — الإدخال السريع للمبلغ مباشرة على الشاشة الرئيسية
                if (onSaveQuickExpense != null) {
                    QuickAddExpenseCard(
                        state = state,
                        onSaveExpense = onSaveQuickExpense,
                    )
                }

                // ── Hero Spending Card (الكارت الرئيسي — المحور البصري للشاشة) ──
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(
                        modifier = Modifier.padding(AppCardPadding),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.base),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
                            ) {
                                Text(
                                    text = strings.text("spent_this_month"),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                )
                                Text(
                                    text = strings.money(monthTotal),
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            Surface(
                                modifier = Modifier.size(AppSpacing.controlHeight),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(AppIconSizes.medium),
                                    )
                                }
                            }
                        }

                        if (monthlyBudget > 0.0) {
                            // لون التقدم: tertiary للاستخدام العادي، error فقط للتجاوز الحرج (> 30% فوق الحد)
                            val isCriticalOverBudget = budgetRatio > 1.3f
                            val isOverBudget = budgetRatio > 1f
                            val progressColor = when {
                                isCriticalOverBudget -> MaterialTheme.colorScheme.error
                                isOverBudget -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.primary
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = strings.text("monthly_budget"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                    )
                                    Text(
                                        text = strings.money(monthlyBudget),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { animatedProgress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(AppSpacing.progressBarHeight)
                                        .clip(CircleShape),
                                    color = progressColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f),
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = if (isOverBudget) strings.text("over_budget")
                                        else strings.text("consumed_percentage", (budgetRatio * 100).toInt()),
                                        style = MaterialTheme.typography.bodySmall,
                                        // لون error فقط للتجاوز الحرج — تجنباً لتبلد المستخدم
                                        color = if (isCriticalOverBudget) MaterialTheme.colorScheme.error
                                               else MaterialTheme.colorScheme.onPrimaryContainer,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    if (!isOverBudget) {
                                        Spacer(Modifier.width(AppSpacing.itemGap))
                                        Text(
                                            text = strings.text("remaining", strings.money(monthlyBudget - monthTotal)),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        // ── الرصيد المتاح مدمج داخل Hero Card بـ Divider خفيف ──
                        if (state.settings.balanceModeEnabled) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                            ) {
                                Surface(
                                    modifier = Modifier.size(AppIconSizes.iconContainer),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.25f),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Outlined.Savings,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(AppIconSizes.medium),
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
                                ) {
                                    Text(
                                        text = strings.text("available_balance"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                                    )
                                    Text(
                                        text = strings.money(state.settings.availableBalance),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                    }
                }

                // ── Top Spending Category — ListItem بسيط للانتقال لشاشة الإحصائيات ──
                ListItem(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium)
                        .clickable(
                            role = Role.Button,
                            onClickLabel = strings.text("insights_title"),
                            onClick = onOpenInsights,
                        ),
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    leadingContent = {
                        Surface(
                            modifier = Modifier.size(AppIconSizes.iconContainer),
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = topCategory?.let { categoryIcon(it.category) } ?: Icons.Outlined.BarChart,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(AppIconSizes.medium),
                                )
                            }
                        }
                    },
                    supportingContent = if (topCategory != null) {
                        {
                            Text(
                                text = strings.money(topCategory.amount),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else null,
                    trailingContent = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(AppIconSizes.small),
                        )
                    },
                ) {
                    Text(
                        text = if (topCategory != null) strings.text("top_spending_label", topCategory.category)
                               else strings.text("insights"),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddExpenseCard(
    state: MasrofyState,
    onSaveExpense: suspend (Expense) -> Result<Unit>,
    modifier: Modifier = Modifier,
    onDismiss: (() -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    val view = LocalView.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zone) }
    
    var amount by rememberSaveable { mutableStateOf("") }
    var selectedCategory by rememberSaveable { mutableStateOf(state.settings.defaultCategory) }
    var selectedDateOption by rememberSaveable { mutableStateOf("today") } // today, yesterday, before_yesterday, custom
    var customDate by rememberSaveable { mutableStateOf("") }
    var showDatePickerDialog by remember { mutableStateOf(false) }
    var selectedPersonId by rememberSaveable { mutableStateOf<String?>(state.personTags.firstOrNull()?.id) }
    var note by rememberSaveable { mutableStateOf("") }
    
    var showAllCategories by rememberSaveable { mutableStateOf(false) }
    var showAdvancedOptions by rememberSaveable { mutableStateOf(false) }

    var isSaving by remember { mutableStateOf(false) }
    var feedbackMessage by remember { mutableStateOf<String?>(null) }
    var isErrorFeedback by remember { mutableStateOf(false) }

    val normalizedAmount = InputNormalization.normalizeNumberInput(amount)
    val numericAmount = normalizedAmount.toDoubleOrNull()
    val isAmountValid = numericAmount != null && numericAmount.isFinite() && numericAmount > 0.0
    val isCategoryValid = selectedCategory.isNotBlank() && selectedCategory in state.categories
    val balanceBlocked = state.settings.balanceModeEnabled && numericAmount != null && numericAmount > state.settings.availableBalance

    val effectiveLocalDate = when (selectedDateOption) {
        "yesterday" -> today.minusDays(1)
        "before_yesterday" -> today.minusDays(2)
        "custom" -> ExpenseDateInput.parse(customDate) ?: today
        else -> today
    }
    val effectiveDateStr = effectiveLocalDate.toString()
    val isDateValid = ExpenseDateInput.isValidPastOrToday(effectiveDateStr)

    val canSave = isAmountValid && isCategoryValid && isDateValid && !balanceBlocked && !isSaving

    if (showDatePickerDialog) {
        AppDatePickerDialog(
            initialDate = effectiveLocalDate,
            maxDate = LocalDate.now(zone),
            onDateSelected = { picked ->
                showDatePickerDialog = false
                customDate = picked.toString()
                selectedDateOption = "custom"
            },
            onDismiss = { showDatePickerDialog = false }
        )
    }

    fun performSave() {
        val value = numericAmount ?: return
        if (!canSave) return

        val instant = ExpenseDateInput.toInstant(effectiveDateStr, zone) ?: Instant.now()
        val expense = Expense(
            id = IdGenerator.generateExpenseId(
                amount = value,
                category = selectedCategory,
                note = note.trim().ifBlank { null },
                timestamp = instant,
            ),
            amount = value,
            category = selectedCategory,
            note = note.trim().ifBlank { null },
            createdAt = instant,
            balanceApplied = false,
            personId = selectedPersonId,
        )

        keyboardController?.hide()
        isSaving = true
        feedbackMessage = null
        isErrorFeedback = false

        scope.launch {
            val result = onSaveExpense(expense)
            isSaving = false
            result.onSuccess {
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                    view.performHapticFeedback(HapticFeedbackConstants.CONFIRM)
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }
                amount = ""
                note = ""
                selectedDateOption = "today"
                customDate = ""
                selectedPersonId = state.personTags.firstOrNull()?.id
                showAdvancedOptions = false
                showAllCategories = false
                feedbackMessage = strings.text("quick_add_success")
                isErrorFeedback = false
                delay(AppMotion.FeedbackAutoDismissMs)
                if (feedbackMessage == strings.text("quick_add_success")) {
                    feedbackMessage = null
                }
                onDismiss?.invoke()
            }.onFailure { err ->
                feedbackMessage = err.message ?: strings.text("save_expense_error")
                isErrorFeedback = true
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(
                    horizontal = AppCardPadding,
                    vertical = AppSpacing.listItemPadding
                ),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
        ) {
            OutlinedTextField(
                value = amount,
                onValueChange = {
                    amount = InputNormalization.normalizeNumberInput(it)
                    feedbackMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = {
                    Text(
                        text = "0.00",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                    )
                },
                leadingIcon = {
                    Text(
                        text = strings.currencySymbol(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(start = AppSpacing.m)
                    )
                },
                trailingIcon = {
                    if (amount.isNotBlank()) {
                        IconButton(
                            onClick = {
                                amount = ""
                                feedbackMessage = null
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = strings.text("clear_fields"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                            )
                        }
                    }
                },
                isError = amount.isNotBlank() && !isAmountValid,
                textStyle = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontSize = 32.sp
                ),
                shape = MaterialTheme.shapes.large,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f),
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { if (canSave) performSave() else keyboardController?.hide() }),
            )

            // Category Chips Strip (Hick's Law + Serial Position Effect)
            // Serial Position: defaultCategory is always at index 0 — the first position the eye scans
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
                        val isSelected = selectedCategory == cat
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                selectedCategory = cat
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
                            colors = appStandardFilterChipColors(),
                            border = appStandardFilterChipBorder(isSelected),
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
                                colors = appStandardFilterChipColors(),
                                border = appStandardFilterChipBorder(false),
                            )
                        }
                    }
                }
            }

            // Context Selectors: Date
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                contentPadding = PaddingValues(horizontal = AppSpacing.itemGap),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                item {
                    val isSelected = selectedDateOption == "today"
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedDateOption = "today"
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        },
                        label = { Text(strings.text("date_today")) },
                        colors = appStandardFilterChipColors(),
                        border = appStandardFilterChipBorder(isSelected),
                    )
                }
                item {
                    val isSelected = selectedDateOption == "yesterday"
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedDateOption = "yesterday"
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        },
                        label = { Text(strings.text("date_yesterday")) },
                        colors = appStandardFilterChipColors(),
                        border = appStandardFilterChipBorder(isSelected),
                    )
                }
                item {
                    val isSelected = selectedDateOption == "before_yesterday"
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            selectedDateOption = "before_yesterday"
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        },
                        label = { Text(strings.text("date_before_yesterday")) },
                        colors = appStandardFilterChipColors(),
                        border = appStandardFilterChipBorder(isSelected),
                    )
                }
                item {
                    val isSelected = selectedDateOption == "custom"
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            showDatePickerDialog = true
                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.CalendarToday, contentDescription = null, modifier = Modifier.size(AppIconSizes.extraSmall))
                        },
                        label = {
                            Text(
                                text = if (selectedDateOption == "custom" && customDate.isNotBlank()) customDate else strings.text("choose_date"),
                                maxLines = 1,
                            )
                        },
                        colors = appStandardFilterChipColors(),
                        border = appStandardFilterChipBorder(isSelected),
                    )
                }
            }
            
            // Progressive Disclosure: Advanced Options (Note & Account)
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
                        // Person / Hashtag Chips Strip
                        if (state.personTags.isNotEmpty()) {
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                                contentPadding = PaddingValues(horizontal = AppSpacing.itemGap),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                item {
                                    val isSelected = selectedPersonId == null
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            selectedPersonId = null
                                            view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                        },
                                        label = { Text(strings.text("no_person")) },
                                        colors = appStandardFilterChipColors(),
                                        border = appStandardFilterChipBorder(isSelected),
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
                                            Icon(
                                                imageVector = Icons.Outlined.Person,
                                                contentDescription = null,
                                                modifier = Modifier.size(AppIconSizes.extraSmall),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = "#${tag.name}",
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            )
                                        },
                                        colors = appStandardFilterChipColors(),
                                        border = appStandardFilterChipBorder(isSelected),
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = note,
                            onValueChange = { note = it.take(200) },
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text(strings.text("add_note_optional")) },
                            singleLine = true,
                            shape = MaterialTheme.shapes.medium,
                        )
                    }
                }
            }

            // Error or Feedback Message (Micro-animation / Peak-End Rule)
            AnimatedVisibility(visible = feedbackMessage != null || balanceBlocked) {
                if (feedbackMessage != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                    ) {
                        Icon(
                            imageVector = if (isErrorFeedback) Icons.Outlined.WarningAmber else Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = if (isErrorFeedback) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(AppIconSizes.extraSmall),
                        )
                        Text(
                            text = feedbackMessage.orEmpty(),
                            color = if (isErrorFeedback) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                } else if (balanceBlocked) {
                    Text(
                        text = strings.text("amount_exceeds_balance"),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            // Action Row: Save
            Button(
                onClick = ::performSave,
                enabled = canSave,
                modifier = Modifier.fillMaxWidth().height(AppSpacing.barHeight),
                shape = MaterialTheme.shapes.large,
            ) {
                if (isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(AppIconSizes.extraSmall),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(Modifier.width(AppSpacing.itemGap))
                    Text(strings.text("saving"), style = MaterialTheme.typography.titleMedium)
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Add,
                        contentDescription = null,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                    Spacer(Modifier.width(AppSpacing.itemGap))
                    Text(
                        text = strings.text("quick_add_expense"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
