package com.masrofy.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.foundation.layout.Box
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.screens.AppDestructiveConfirmDialog
import com.masrofy.app.ui.screens.AppTextInputDialog
import com.masrofy.app.ui.screens.CategoryBadge
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.model.MasrofyState
import kotlinx.coroutines.launch
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import com.masrofy.core.util.toNormalizedDouble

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

    var categoryDialog by remember { mutableStateOf(false) }
    var categoryToRename by remember { mutableStateOf<String?>(null) }
    var categoryToDelete by remember { mutableStateOf<String?>(null) }
    var budgetCategory by remember { mutableStateOf<String?>(null) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        contentWindowInsets = WindowInsets.navigationBars,
        topBar = {
            TopAppBar(
                title = { Text(strings.text("categories")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.text("back"))
                    }
                },
                actions = {
                    FilledTonalButton(
                        onClick = { categoryDialog = true },
                        shape = MaterialTheme.shapes.large,
                        modifier = Modifier.padding(end = AppSpacing.s),
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(AppIconSizes.small))
                        Spacer(Modifier.width(AppSpacing.xs))
                        Text(strings.text("add"), fontWeight = FontWeight.SemiBold)
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(padding),
        ) {
            if (state.categories.isEmpty()) {
                Text(
                    text = strings.text("no_categories"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.m),
                )
            } else {
                // Serial Position Effect: defaultCategory is shown at the top of the list
                val defaultCat = state.settings.defaultCategory
                val sortedCategories = remember(state.categories, defaultCat) {
                    val def = listOfNotNull(defaultCat.takeIf { it in state.categories })
                    val rest = state.categories.filter { it != defaultCat }
                    def + rest
                }
                sortedCategories.forEachIndexed { index, category ->
                    if (index > 0) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = AppSpacing.screenHorizontal),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        )
                    }
                    CategoryListRow(
                        category = category,
                        isDefault = category == defaultCat,
                        budget = state.settings.categoryBudgets[category],
                        onEditBudget = { budgetCategory = category },
                        onRename = { categoryToRename = category },
                        onDelete = { categoryToDelete = category },
                    )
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

@Composable
private fun CategoryListRow(
    category: String,
    budget: Double?,
    onEditBudget: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    // Von Restorff Effect: visually distinguish the default category
    isDefault: Boolean = false,
) {
    val strings = LocalAppStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    ListItem(
        modifier = Modifier
            .fillMaxWidth()
            // Fitts's Law: minimum 56dp touch target height
            .heightIn(min = 56.dp)
            .clip(MaterialTheme.shapes.medium)
            .clickable { onEditBudget() },
        colors = ListItemDefaults.colors(
            containerColor = if (isDefault) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.15f) else Color.Transparent
        ),
        leadingContent = {
            CategoryBadge(category = category, size = AppIconSizes.iconContainer, iconSize = AppIconSizes.small)
        },
        supportingContent = if (budget != null && budget > 0.0) {
            {
                Text(
                    text = strings.text("category_budget", strings.money(budget)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else null,
        trailingContent = {
            Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                IconButton(
                    onClick = onEditBudget,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        Icons.Outlined.Edit,
                        contentDescription = strings.text("budget"),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(48.dp),
                    ) {
                        Icon(
                            Icons.Outlined.MoreVert,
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
                                Icon(Icons.Outlined.Savings, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                onEditBudget()
                                menuExpanded = false
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(strings.text("edit")) },
                            leadingIcon = {
                                Icon(Icons.Outlined.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            onClick = {
                                onRename()
                                menuExpanded = false
                            },
                        )
                        DropdownMenuItem(
                            text = { Text(strings.text("delete"), color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = {
                                onDelete()
                                menuExpanded = false
                            },
                        )
                    }
                }
            }
        },
    ) {
        androidx.compose.foundation.layout.Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
        ) {
            Text(
                text = category,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
            )
            // Von Restorff: default category gets a distinctive badge
            if (isDefault) {
                androidx.compose.material3.Surface(
                    shape = MaterialTheme.shapes.extraSmall,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                ) {
                    Text(
                        text = strings.text("default"),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = AppSpacing.xs, vertical = 2.dp),
                    )
                }
            }
        }
    }
}
