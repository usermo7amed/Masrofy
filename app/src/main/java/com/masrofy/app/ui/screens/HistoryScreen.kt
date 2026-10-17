package com.masrofy.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FilterAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.masrofy.app.ui.components.AppDatePickerDialog
import com.masrofy.app.ui.i18n.LocalAppLanguage
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveLazyColumn
import androidx.compose.ui.input.nestedscroll.nestedScroll
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.domain.ExpenseAnalytics
import com.masrofy.core.model.Expense
import com.masrofy.core.model.HistoryDateFilter
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.PersonTag
import com.masrofy.core.util.ExpenseDateInput
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    state: MasrofyState,
    viewModel: MasrofyViewModel,
    paddingValues: PaddingValues,
    onEditExpense: (String) -> Unit,
) {
    val strings = LocalAppStrings.current
    val appLanguage = LocalAppLanguage.current
    val appLocale = remember(appLanguage) {
        Locale.Builder()
            .setLocale(appLanguage.toLocale())
            .setExtension(Locale.UNICODE_LOCALE_EXTENSION, "nu-latn")
            .build()
    }

    var query by rememberSaveable { mutableStateOf("") }
    var dateFilter by rememberSaveable { mutableStateOf(HistoryDateFilter.ALL) }
    var category by rememberSaveable { mutableStateOf("all") }
    var selectedPersonFilter by rememberSaveable { mutableStateOf("all") }
    var customStart by rememberSaveable { mutableStateOf("") }
    var customEnd by rememberSaveable { mutableStateOf("") }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showEndDatePicker by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showFilterSheet by rememberSaveable { mutableStateOf(false) }
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior()

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            message = null
        }
    }

    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zone) }
    val currentYear = remember(today) { today.year }
    var now by remember { mutableStateOf(Instant.now()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            now = Instant.now()
        }
    }

    LaunchedEffect(state.categories) {
        if (category != "all" && category !in state.categories) {
            category = "all"
        }
    }

    LaunchedEffect(state.personTags) {
        if (selectedPersonFilter != "all" && selectedPersonFilter != "none" && state.personTags.none { it.id == selectedPersonFilter }) {
            selectedPersonFilter = "all"
        }
    }

    val customStartDate = ExpenseDateInput.parse(customStart)
    val customEndDate = ExpenseDateInput.parse(customEnd)
    val customDatesValid = dateFilter != HistoryDateFilter.CUSTOM ||
        ((customStart.isBlank() || customStartDate != null) &&
            (customEnd.isBlank() || customEndDate != null) &&
            (customStartDate == null || customEndDate == null || !customEndDate.isBefore(customStartDate)))

    val filtered = remember(
        state.expenses,
        state.personTags,
        query,
        dateFilter,
        category,
        customStart,
        customEnd,
        customDatesValid,
        now,
        zone,
    ) {
        if (!customDatesValid) {
            emptyList()
        } else {
            ExpenseAnalytics.filterExpenses(
                expenses = state.expenses,
                query = query,
                filter = dateFilter,
                now = now,
                zone = zone,
                category = category,
                startDate = customStartDate,
                endDate = customEndDate,
                personMap = state.personTags.associate { it.id to it.name },
            )
        }
    }

    val personFiltered = remember(filtered, selectedPersonFilter) {
        when (selectedPersonFilter) {
            "all" -> filtered
            "none" -> filtered.filter { it.personId == null }
            else -> filtered.filter { it.personId == selectedPersonFilter }
        }
    }

    val filteredTotal = remember(personFiltered) {
        ExpenseAnalytics.totalAmount(personFiltered)
    }

    val groupedExpenses = remember(personFiltered, zone) {
        personFiltered
            .groupBy { it.createdAt.atZone(zone).toLocalDate() }
            .entries
            .sortedByDescending { it.key }
            .associate { it.key to it.value }
    }

    val activeFiltersCount = remember(dateFilter, category, selectedPersonFilter) {
        var count = 0
        if (dateFilter != HistoryDateFilter.ALL) count++
        if (category != "all") count++
        if (selectedPersonFilter != "all" && selectedPersonFilter != "none") count++
        else if (selectedPersonFilter == "none") count++
        count
    }
    val hasActiveFilters = activeFiltersCount > 0 || query.isNotBlank()

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            MasrofyTopBar(
                title = strings.text("history_title"),
                scrollBehavior = scrollBehavior
            )
        },
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        ResponsiveLazyColumn(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            paddingValues = paddingValues + innerPadding,
            maxContentWidth = 1040.dp,
            horizontalPadding = AppSpacing.screenHorizontal,
            verticalPadding = AppSpacing.screenVertical,
            verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
        ) {
            // ── شريط البحث والتصفية بأسلوب تطبيقات جوجل (Google Search Pill) ────
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                    ) {
                        TextField(
                            value = query,
                            onValueChange = { query = it },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = strings.text("search"),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(AppIconSizes.medium),
                                )
                            },
                            trailingIcon = {
                                if (query.isNotBlank()) {
                                    IconButton(
                                        onClick = {
                                            query = ""
                                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Clear,
                                            contentDescription = null,
                                            modifier = Modifier.size(AppIconSizes.small),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            },
                            shape = CircleShape,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                            ),
                            textStyle = MaterialTheme.typography.bodyMedium,
                        )

                        FilterChip(
                            selected = activeFiltersCount > 0,
                            onClick = { showFilterSheet = true },
                            label = {
                                Text(
                                    text = if (activeFiltersCount > 0) "${strings.text("filters")} ($activeFiltersCount)" else strings.text("filters"),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (activeFiltersCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.FilterAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(AppIconSizes.small),
                                )
                            },
                            colors = appStandardFilterChipColors(),
                            border = appStandardFilterChipBorder(activeFiltersCount > 0),
                        )
                    }
                }
            }

            // ── ملخص إجمالي الفلترة (Surface فلات أسلوب تطبيقات جوجل) ────────
            if (filtered.isNotEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = AppSpacing.m, vertical = AppSpacing.s),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = strings.text("history_total_label"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (category != "all") {
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                }
                            }
                            Text(
                                text = strings.money(filteredTotal),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // ── قائمة المصاريف المجمعة حسب التاريخ المنسق ──────────────────
            if (filtered.isEmpty()) {
                item {
                    val emptyType = when {
                        state.expenses.isEmpty() -> EmptyStateType.NO_EXPENSES
                        query.isNotBlank() -> EmptyStateType.NO_SEARCH_RESULTS
                        else -> EmptyStateType.NO_FILTER_RESULTS
                    }
                    MasrofyEmptyState(type = emptyType)
                }
            } else {
                for ((index, entry) in groupedExpenses.entries.withIndex()) {
                    val (date, expensesForDate) = entry
                    val dayTotal = expensesForDate.sumOf { it.amount }
                    val isToday = date == today

                    // صيغة تاريخ مبسطة كعادة تطبيقات جوجل:
                    // اليوم، أمس، أو (الخميس، 15 أكتوبر) بدون تكرار السنة الحالية
                    val dateLabel = when {
                        isToday -> strings.text("today")
                        date == today.minusDays(1) -> strings.text("date_yesterday")
                        date.year == currentYear -> date.format(DateTimeFormatter.ofPattern("EEEE، d MMMM", appLocale))
                        else -> date.format(DateTimeFormatter.ofPattern("EEEE، d MMMM yyyy", appLocale))
                    }

                    // رأس التاريخ بأسلوب تطبيقات جوجل البسيط
                    item(key = "header_$date") {
                        Column {
                            if (index > 0) {
                                Spacer(modifier = Modifier.height(AppSpacing.xs))
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = AppSpacing.xs, vertical = AppSpacing.xs),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = dateLabel,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = strings.money(dayTotal),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }

                    // عناصر المصاريف لليوم المنسق (Google Wallet Style)
                    items(
                        items = expensesForDate,
                        key = { expense -> expense.id },
                    ) { expense ->
                        val personTag = remember(expense.personId, state.personTags) {
                            state.personTags.firstOrNull { it.id == expense.personId }
                        }
                        ExpenseHistoryRowItem(
                            expense = expense,
                            personTag = personTag,
                            zone = zone,
                            onEdit = { onEditExpense(expense.id) },
                            onDelete = {
                                scope.launch {
                                    viewModel.deleteExpense(expense.id)
                                        .onSuccess {
                                            val result = snackbarHostState.showSnackbar(
                                                message = strings.text("expense_deleted"),
                                                actionLabel = strings.text("undo"),
                                                duration = SnackbarDuration.Short,
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                viewModel.addExpense(expense)
                                            }
                                        }
                                        .onFailure { error ->
                                            message = error.message ?: strings.text("delete_expense_error")
                                        }
                                }
                            },
                        )
                    }
                }
            }
        }
    }


    if (showFilterSheet) {
        ModalBottomSheet(
            onDismissRequest = { showFilterSheet = false },
            sheetState = sheetState,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.m),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.l)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.text("filters"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    if (activeFiltersCount > 0) {
                        TextButton(
                            onClick = {
                                dateFilter = HistoryDateFilter.ALL
                                category = "all"
                                selectedPersonFilter = "all"
                                customStart = ""
                                customEnd = ""
                            }
                        ) {
                            Text(text = "مسح الكل")
                        }
                    }
                }
                
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap)) {
                            // شرائح الفلترة الزمنية
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                            ) {
                                listOf(
                                    HistoryDateFilter.ALL to strings.text("all"),
                                    HistoryDateFilter.TODAY to strings.text("today"),
                                    HistoryDateFilter.WEEK to strings.text("weekly"),
                                    HistoryDateFilter.MONTH to strings.text("month"),
                                    HistoryDateFilter.CUSTOM to strings.text("custom"),
                                ).forEach { (filter, label) ->
                                    val isSelected = dateFilter == filter
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = {
                                            dateFilter = filter
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            )
                                        },
                                        leadingIcon = if (filter == HistoryDateFilter.CUSTOM) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Outlined.CalendarToday,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(AppIconSizes.extraSmall),
                                                )
                                            }
                                        } else null,
                                        colors = appStandardFilterChipColors(),
                                        border = appStandardFilterChipBorder(isSelected),
                                    )
                                }
                            }

                            // شرائح تصفية التصنيفات
                            LazyRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                            ) {
                                val isAllSelected = category == "all"
                                item {
                                    FilterChip(
                                        selected = isAllSelected,
                                        onClick = {
                                            category = "all"
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        label = {
                                            Text(
                                                text = strings.text("all_categories"),
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isAllSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Outlined.Category,
                                                contentDescription = null,
                                                modifier = Modifier.size(AppIconSizes.extraSmall),
                                            )
                                        },
                                        colors = appStandardFilterChipColors(),
                                        border = appStandardFilterChipBorder(isAllSelected),
                                    )
                                }
                                items(state.categories) { item ->
                                    val isItemSelected = category == item
                                    FilterChip(
                                        selected = isItemSelected,
                                        onClick = {
                                            category = item
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        },
                                        label = {
                                            Text(
                                                text = item,
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = if (isItemSelected) FontWeight.SemiBold else FontWeight.Normal,
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = categoryIcon(item),
                                                contentDescription = null,
                                                modifier = Modifier.size(AppIconSizes.extraSmall),
                                            )
                                        },
                                        colors = appStandardFilterChipColors(),
                                        border = appStandardFilterChipBorder(isItemSelected),
                                    )
                                }
                            }

                            // شرائح تصفية الأشخاص (إن وجدت)
                            if (state.personTags.isNotEmpty()) {
                                LazyRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                                ) {
                                    val isAllSelected = selectedPersonFilter == "all"
                                    item {
                                        FilterChip(
                                            selected = isAllSelected,
                                            onClick = {
                                                selectedPersonFilter = "all"
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            label = {
                                                Text(
                                                    text = strings.text("all_persons"),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isAllSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                )
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = Icons.Outlined.Person,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(AppIconSizes.extraSmall),
                                                )
                                            },
                                            colors = appStandardFilterChipColors(),
                                            border = appStandardFilterChipBorder(isAllSelected),
                                        )
                                    }

                                    val isNoneSelected = selectedPersonFilter == "none"
                                    item {
                                        FilterChip(
                                            selected = isNoneSelected,
                                            onClick = {
                                                selectedPersonFilter = "none"
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            label = {
                                                Text(
                                                    text = strings.text("no_person"),
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isNoneSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                )
                                            },
                                            colors = appStandardFilterChipColors(),
                                            border = appStandardFilterChipBorder(isNoneSelected),
                                        )
                                    }

                                    items(state.personTags) { tag ->
                                        val isTagSelected = selectedPersonFilter == tag.id
                                        FilterChip(
                                            selected = isTagSelected,
                                            onClick = {
                                                selectedPersonFilter = if (isTagSelected) "all" else tag.id
                                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            label = {
                                                Text(
                                                    text = "#${tag.name}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isTagSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                )
                                            },
                                            colors = appStandardFilterChipColors(),
                                            border = appStandardFilterChipBorder(isTagSelected),
                                        )
                                    }
                                }
                            }

                            // مدخلات النطاق الزمني المخصص
                            if (dateFilter == HistoryDateFilter.CUSTOM) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    OutlinedButton(
                                        onClick = { showStartDatePicker = true },
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.medium,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CalendarToday,
                                            contentDescription = null,
                                            modifier = Modifier.size(AppIconSizes.small),
                                        )
                                        Spacer(Modifier.width(AppSpacing.xs))
                                        Text(
                                            text = if (customStart.isNotBlank()) "${strings.text("from_date")}: $customStart" else strings.text("from_date"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { showEndDatePicker = true },
                                        modifier = Modifier.weight(1f),
                                        shape = MaterialTheme.shapes.medium,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.CalendarToday,
                                            contentDescription = null,
                                            modifier = Modifier.size(AppIconSizes.small),
                                        )
                                        Spacer(Modifier.width(AppSpacing.xs))
                                        Text(
                                            text = if (customEnd.isNotBlank()) "${strings.text("to_date")}: $customEnd" else strings.text("to_date"),
                                            style = MaterialTheme.typography.bodyMedium,
                                            maxLines = 1,
                                        )
                                    }

                                    if (customStart.isNotBlank() || customEnd.isNotBlank()) {
                                        IconButton(
                                            onClick = {
                                                customStart = ""
                                                customEnd = ""
                                            },
                                            modifier = Modifier.size(36.dp),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Clear,
                                                contentDescription = strings.text("clear_fields"),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                }
                                if (customStartDate != null && customEndDate != null && customEndDate.isBefore(customStartDate)) {
                                    Text(
                                        text = strings.text("date_range_order_error"),
                                        color = MaterialTheme.colorScheme.error,
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }
                    
                
                Spacer(modifier = Modifier.height(AppSpacing.xl))
            }
        }
    }
    if (showStartDatePicker) {
        val currentLocalDate = ExpenseDateInput.parse(customStart) ?: today
        AppDatePickerDialog(
            initialDate = currentLocalDate,
            maxDate = null,
            onDateSelected = { picked ->
                showStartDatePicker = false
                customStart = picked.toString()
            },
            onDismiss = { showStartDatePicker = false },
        )
    }

    if (showEndDatePicker) {
        val currentLocalDate = ExpenseDateInput.parse(customEnd) ?: today
        AppDatePickerDialog(
            initialDate = currentLocalDate,
            maxDate = null,
            onDateSelected = { picked ->
                showEndDatePicker = false
                customEnd = picked.toString()
            },
            onDismiss = { showEndDatePicker = false },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ExpenseHistoryRowItem(
    expense: Expense,
    personTag: PersonTag?,
    zone: ZoneId,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val appLanguage = LocalAppLanguage.current
    val timeFormatter = remember(appLanguage) {
        DateTimeFormatter.ofPattern(
            "hh:mm a",
            Locale.Builder()
                .setLocale(appLanguage.toLocale())
                .setExtension(Locale.UNICODE_LOCALE_EXTENSION, "nu-latn")
                .build(),
        )
    }
    val timeText = expense.createdAt.atZone(zone).format(timeFormatter)
    var menuExpanded by remember { mutableStateOf(false) }

    val subtitleText = remember(timeText, personTag, expense.note) {
        buildList {
            add(timeText)
            personTag?.let { add("#${it.name}") }
            expense.note?.takeIf { it.isNotBlank() }?.let { add(it) }
        }.joinToString(separator = " • ")
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .combinedClickable(
                role = Role.Button,
                onClick = { },
                onLongClick = { menuExpanded = true },
            ),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.large,
    ) {
        Box {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                leadingContent = {
                    CategoryBadge(
                        category = expense.category,
                        size = AppIconSizes.iconContainer,
                        iconSize = AppIconSizes.medium,
                    )
                },
                supportingContent = {
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                trailingContent = {
                    Text(
                        text = strings.money(expense.amount),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                },
            ) {
                Text(
                    text = expense.category,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text(strings.text("edit")) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    },
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            text = strings.text("delete"),
                            color = MaterialTheme.colorScheme.error,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                        )
                    },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    },
                )
            }
        }
    }
}
