package com.masrofy.app.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveLazyColumn
import com.masrofy.app.ui.screens.AppDestructiveConfirmDialog
import com.masrofy.app.ui.screens.AppEmptyState
import com.masrofy.app.ui.screens.AppScreenHorizontalPadding
import com.masrofy.app.ui.screens.AppScreenVerticalPadding
import com.masrofy.app.ui.screens.AppTextInputDialog
import com.masrofy.app.ui.screens.CategoryBadge
import com.masrofy.app.ui.screens.MasrofyCollapsingTopBar
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.util.toNormalizedDouble
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsCategoriesScreen(
    state: MasrofyState,
    viewModel: MasrofyViewModel,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val layoutDirection = LocalLayoutDirection.current

    var categoryDialog by remember { mutableStateOf(false) }
    var categoryToRename by remember { mutableStateOf<String?>(null) }
    var categoryToDelete by remember { mutableStateOf<String?>(null) }
    var budgetCategory by remember { mutableStateOf<String?>(null) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    val defaultCat = state.settings.defaultCategory
    val sortedCategories = remember(state.categories, defaultCat) {
        val def = listOfNotNull(defaultCat.takeIf { it in state.categories })
        val rest = state.categories.filter { it != defaultCat }
        def + rest
    }
    val budgetedCount = remember(state.settings.categoryBudgets) {
        state.settings.categoryBudgets.count { it.value > 0.0 }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            MasrofyCollapsingTopBar(
                title = strings.text("categories"),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.text("back"),
                        )
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = { categoryDialog = true },
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.padding(end = AppSpacing.s),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(AppIconSizes.small),
                        )
                        Spacer(Modifier.width(AppSpacing.xs))
                        Text(strings.text("add"), fontWeight = FontWeight.SemiBold)
                    }
                },
            )
        },
        floatingActionButton = {
            if (state.categories.isNotEmpty()) {
                ExtendedFloatingActionButton(
                    onClick = { categoryDialog = true },
                    icon = { Icon(Icons.Outlined.Add, contentDescription = null) },
                    text = { Text(strings.text("add_category"), fontWeight = FontWeight.Bold) },
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        },
    ) { innerPadding ->
        val smartBottomInset = maxOf(
            innerPadding.calculateBottomPadding(),
            navBarsBottom,
        )

        val effectivePadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = innerPadding.calculateEndPadding(layoutDirection),
            bottom = smartBottomInset + 72.dp, // extra clearance for FAB
        )

        ResponsiveLazyColumn(
            paddingValues = effectivePadding,
            maxContentWidth = 900.dp,
            horizontalPadding = AppScreenHorizontalPadding,
            verticalPadding = AppScreenVerticalPadding,
        ) {
            if (state.categories.isEmpty()) {
                item {
                    AppEmptyState(
                        icon = Icons.Outlined.Category,
                        title = strings.text("no_categories"),
                        message = strings.text("settings_subtitle"),
                        actionLabel = strings.text("add_category"),
                        onAction = { categoryDialog = true },
                    )
                }
            } else {
                // ── Summary Header Card ──
                item {
                    CategoriesSummaryCard(
                        totalCount = state.categories.size,
                        budgetedCount = budgetedCount,
                        defaultCategory = defaultCat,
                    )
                }

                item { Spacer(Modifier.height(AppSpacing.s)) }

                // ── Categories List ──
                items(
                    count = sortedCategories.size,
                    key = { index -> sortedCategories[index] },
                ) { index ->
                    val category = sortedCategories[index]
                    val isDefault = category == defaultCat
                    val budget = state.settings.categoryBudgets[category]

                    CategoryCardItem(
                        category = category,
                        isDefault = isDefault,
                        budget = budget,
                        onEditBudget = { budgetCategory = category },
                        onRename = { categoryToRename = category },
                        onDelete = { categoryToDelete = category },
                    )
                    Spacer(Modifier.height(AppSpacing.s))
                }
            }
        }
    }

    // Dialog: Add Category
    if (categoryDialog) {
        AppTextInputDialog(
            title = strings.text("add_category"),
            confirmLabel = strings.text("add"),
            cancelLabel = strings.text("cancel"),
            initialValue = "",
            label = strings.text("category_name"),
            validate = { if (it.isBlank()) strings.text("field_required") else null },
            onConfirm = { categoryName ->
                categoryDialog = false
                scope.launch { viewModel.addCategory(categoryName) }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDismiss = { categoryDialog = false },
        )
    }

    // Dialog: Rename Category
    categoryToRename?.let { category ->
        AppTextInputDialog(
            title = strings.text("edit"),
            confirmLabel = strings.text("saved"),
            cancelLabel = strings.text("cancel"),
            initialValue = category,
            label = strings.text("category_name"),
            validate = { if (it.isBlank()) strings.text("field_required") else null },
            onConfirm = { newName ->
                categoryToRename = null
                scope.launch { viewModel.updateCategory(category, newName) }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDismiss = { categoryToRename = null },
        )
    }

    // Dialog: Category Budget
    budgetCategory?.let { category ->
        val currentBudget = state.settings.categoryBudgets[category] ?: 0.0
        AppTextInputDialog(
            title = strings.text("budget_amount", category),
            confirmLabel = strings.text("saved"),
            cancelLabel = strings.text("cancel"),
            initialValue = if (currentBudget > 0.0) currentBudget.toString() else "",
            label = strings.text("zero_remove_budget"),
            prefix = { Text(strings.currencySymbol(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            validate = {
                val num = it.toNormalizedDouble()
                if (it.isNotBlank() && (num == null || num < 0.0)) strings.text("invalid_amount") else null
            },
            onConfirm = { raw ->
                budgetCategory = null
                val amount = raw.toNormalizedDouble() ?: 0.0
                scope.launch { viewModel.setCategoryBudget(category, amount) }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDismiss = { budgetCategory = null },
        )
    }

    // Dialog: Delete Category
    categoryToDelete?.let { category ->
        val affectedCount = remember(category, state.expenses) {
            state.expenses.count { it.category == category }
        }
        AppDestructiveConfirmDialog(
            title = strings.text("delete_category_title"),
            message = strings.text("delete_category_message", category),
            confirmLabel = strings.text("delete"),
            cancelLabel = strings.text("cancel"),
            impactMessage = if (affectedCount > 0) strings.text("delete_category_impact", affectedCount) else null,
            cancellable = affectedCount == 0,
            onConfirm = {
                categoryToDelete = null
                scope.launch { viewModel.removeCategory(category) }
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDismiss = { categoryToDelete = null },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun CategoriesSummaryCard(
    totalCount: Int,
    budgetedCount: Int,
    defaultCategory: String?,
) {
    val strings = LocalAppStrings.current
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            ) {
                Surface(
                    modifier = Modifier.size(48.dp),
                    shape = MaterialTheme.shapes.large,
                    color = Color(0xFFF59E0B).copy(alpha = 0.15f), // Warm Amber
                    border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.3f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Category,
                            contentDescription = null,
                            tint = Color(0xFFF59E0B),
                            modifier = Modifier.size(AppIconSizes.medium),
                        )
                    }
                }
                Column {
                    Text(
                        text = strings.text("categories"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "$totalCount ${strings.text("by_category")}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (budgetedCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = AppSpacing.s, vertical = AppSpacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Savings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(AppIconSizes.extraSmall),
                        )
                        Text(
                            text = "$budgetedCount ${strings.text("budget")}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryCardItem(
    category: String,
    isDefault: Boolean,
    budget: Double?,
    onEditBudget: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    val strings = LocalAppStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable { onEditBudget() },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (isDefault) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f)
            } else {
                MaterialTheme.colorScheme.surfaceContainer
            },
        ),
        border = BorderStroke(
            if (isDefault) 1.5.dp else 1.dp,
            if (isDefault) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = AppSpacing.cardPadding, vertical = AppSpacing.s),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            CategoryBadge(
                category = category,
                size = 46.dp,
                iconSize = AppIconSizes.small,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (isDefault) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Star,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(10.dp),
                                )
                                Text(
                                    text = strings.text("default"),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                        }
                    }
                }

                if (budget != null && budget > 0.0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Savings,
                            contentDescription = null,
                            tint = Color(0xFF10B981), // Emerald Green
                            modifier = Modifier.size(AppIconSizes.extraSmall),
                        )
                        Text(
                            text = strings.text("category_budget", strings.money(budget)),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF10B981),
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }

            // Trailing Actions
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                IconButton(
                    onClick = onEditBudget,
                    modifier = Modifier.size(40.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Savings,
                        contentDescription = strings.text("budget"),
                        tint = if (budget != null && budget > 0.0) Color(0xFF10B981) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(40.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = strings.text("more_options"),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(AppIconSizes.small),
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                    ) {
                        DropdownMenuItem(
                            text = { Text(strings.text("budget")) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Savings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onEditBudget()
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(strings.text("edit")) },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onRename()
                            },
                        )
                        DropdownMenuItem(
                            text = {
                                Text(
                                    strings.text("delete"),
                                    color = MaterialTheme.colorScheme.error,
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Outlined.DeleteOutline,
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
    }
}
