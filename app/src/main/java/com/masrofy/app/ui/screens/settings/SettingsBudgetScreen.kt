package com.masrofy.app.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.text.KeyboardOptions
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.screens.AppSimpleAlertDialog
import com.masrofy.app.ui.screens.AppTextInputDialog
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.domain.ExpenseAnalytics
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.util.toNormalizedDouble
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBudgetScreen(
    state: MasrofyState,
    viewModel: MasrofyViewModel,
    onBack: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val scope = rememberCoroutineScope()
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zone) }
    val monthTotal = remember(state.expenses, today) {
        ExpenseAnalytics.totalAmount(ExpenseAnalytics.monthlyExpenses(state.expenses, today, zone))
    }

    var balanceDialog by remember { mutableStateOf(false) }
    var monthlyBudgetDialog by remember { mutableStateOf(false) }
    var confirmStartCycleDialog by remember { mutableStateOf(false) }
    var budgetMenuExpanded by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    val monthlyBudget = state.settings.monthlyBudget
    val budgetRatio = if (monthlyBudget > 0.0) (monthTotal / monthlyBudget).toFloat() else 0f

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(strings.text("money_budget")) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = strings.text("back"))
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
                .padding(padding)
                .padding(horizontal = AppSpacing.screenHorizontal, vertical = AppSpacing.screenVertical),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.m),
        ) {
            // ── Balance Card ──────────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    Modifier.padding(AppSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(AppIconSizes.iconContainer),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.AccountBalanceWallet,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(AppIconSizes.small),
                                )
                            }
                        }
                        Column(Modifier.padding(horizontal = AppSpacing.m).weight(1f)) {
                            Text(
                                text = strings.text("available_balance"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = strings.money(state.settings.availableBalance),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Switch(
                            checked = state.settings.balanceModeEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch { viewModel.setBalanceMode(enabled) }
                            },
                        )
                    }

                    if (state.settings.balanceModeEnabled) {
                        OutlinedButton(
                            onClick = { balanceDialog = true },
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(AppIconSizes.small))
                            Spacer(Modifier.width(AppSpacing.s))
                            Text(strings.text("set_balance"), fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            // ── Budget Card ───────────────────────────────────────────────────
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
            ) {
                Column(
                    Modifier.padding(AppSpacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(AppIconSizes.iconContainer),
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Outlined.Savings,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(AppIconSizes.small),
                                )
                            }
                        }
                        Column(Modifier.padding(horizontal = AppSpacing.m).weight(1f)) {
                            Text(
                                text = strings.text("monthly_budget"),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (monthlyBudget > 0.0) strings.money(monthlyBudget) else strings.text("no_monthly_budget"),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Box {
                            IconButton(onClick = { budgetMenuExpanded = true }) {
                                Icon(
                                    Icons.Outlined.MoreVert,
                                    contentDescription = strings.text("more_options"),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            androidx.compose.material3.DropdownMenu(
                                expanded = budgetMenuExpanded,
                                onDismissRequest = { budgetMenuExpanded = false }
                            ) {
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(strings.text("budget")) },
                                    leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                                    onClick = {
                                        budgetMenuExpanded = false
                                        monthlyBudgetDialog = true
                                    }
                                )
                                androidx.compose.material3.DropdownMenuItem(
                                    text = { Text(strings.text("start_cycle")) },
                                    leadingIcon = { Icon(Icons.Outlined.RestartAlt, contentDescription = null) },
                                    onClick = {
                                        budgetMenuExpanded = false
                                        confirmStartCycleDialog = true
                                    }
                                )
                            }
                        }
                    }

                    if (monthlyBudget > 0.0) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                        ) {
                            Column(
                                modifier = Modifier.padding(AppSpacing.m),
                                verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = strings.text("spent_of_budget", strings.money(monthTotal), strings.money(monthlyBudget)),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false),
                                    )
                                    Spacer(Modifier.width(AppSpacing.s))
                                    Text(
                                        text = if (budgetRatio > 1f) strings.text("over_budget") else strings.text("consumed_percentage", (budgetRatio * 100).toInt()),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (budgetRatio > 1f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                        maxLines = 1,
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { budgetRatio.coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(AppSpacing.xs),
                                    color = if (budgetRatio > 1f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                )
                                if (budgetRatio <= 1f) {
                                    Text(
                                        text = strings.text("remaining", strings.money(monthlyBudget - monthTotal)),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        }
                    }

                    state.settings.budgetCycleStartedAt?.let {
                        Text(
                            text = strings.text("cycle_started", it.atZone(ZoneId.systemDefault()).toLocalDate()),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }

    // Dialog: Set Balance
    if (balanceDialog) {
        AppTextInputDialog(
            title = strings.text("set_balance"),
            confirmLabel = strings.text("saved"),
            cancelLabel = strings.text("cancel"),
            initialValue = if (state.settings.availableBalance > 0.0) state.settings.availableBalance.toString() else "",
            label = strings.text("available_balance"),
            prefix = { Text(strings.currencySymbol(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            validate = {
                val num = it.toNormalizedDouble()
                if (num == null || num < 0.0) strings.text("invalid_amount") else null
            },
            onConfirm = { raw ->
                balanceDialog = false
                val amount = raw.toNormalizedDouble() ?: 0.0
                scope.launch { viewModel.setAvailableBalance(amount) }
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            },
            onDismiss = { balanceDialog = false },
        )
    }

    // Dialog: Set Monthly Budget
    if (monthlyBudgetDialog) {
        AppTextInputDialog(
            title = strings.text("monthly_budget"),
            confirmLabel = strings.text("saved"),
            cancelLabel = strings.text("cancel"),
            initialValue = if (state.settings.monthlyBudget > 0.0) state.settings.monthlyBudget.toString() else "",
            label = strings.text("budget"),
            prefix = { Text(strings.currencySymbol(), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            validate = {
                val num = it.toNormalizedDouble()
                if (num == null || num < 0.0) strings.text("invalid_amount") else null
            },
            onConfirm = { raw ->
                monthlyBudgetDialog = false
                val amount = raw.toNormalizedDouble() ?: 0.0
                scope.launch { viewModel.setMonthlyBudget(amount) }
                haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.LongPress)
            },
            onDismiss = { monthlyBudgetDialog = false },
        )
    }

    // Dialog: Start Budget Cycle
    if (confirmStartCycleDialog) {
        AppSimpleAlertDialog(
            icon = Icons.Outlined.RestartAlt,
            title = strings.text("start_cycle_dialog_title"),
            message = strings.text("start_cycle_dialog_message"),
            confirmLabel = strings.text("confirm_start_cycle"),
            cancelLabel = strings.text("cancel"),
            onConfirm = {
                confirmStartCycleDialog = false
                scope.launch { viewModel.startBudgetCycle() }
            },
            onDismiss = { confirmStartCycleDialog = false },
        )
    }
}
