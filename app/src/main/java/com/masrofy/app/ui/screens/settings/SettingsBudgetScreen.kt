package com.masrofy.app.ui.screens.settings

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.masrofy.app.ui.screens.AppScreenHorizontalPadding
import com.masrofy.app.ui.screens.AppScreenVerticalPadding
import com.masrofy.app.ui.screens.AppSimpleAlertDialog
import com.masrofy.app.ui.screens.AppTextInputDialog
import com.masrofy.app.ui.screens.MasrofyCollapsingTopBar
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
    val haptic = LocalHapticFeedback.current
    val zone = remember { ZoneId.systemDefault() }
    val today = remember { LocalDate.now(zone) }
    val monthTotal = remember(state.expenses, today) {
        ExpenseAnalytics.totalAmount(ExpenseAnalytics.monthlyExpenses(state.expenses, today, zone))
    }

    var balanceDialog by remember { mutableStateOf(false) }
    var monthlyBudgetDialog by remember { mutableStateOf(false) }
    var confirmStartCycleDialog by remember { mutableStateOf(false) }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())
    val layoutDirection = LocalLayoutDirection.current
    val monthlyBudget = state.settings.monthlyBudget
    val budgetRatio = if (monthlyBudget > 0.0) (monthTotal / monthlyBudget).toFloat() else 0f

    val navBarsBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

    Scaffold(
        topBar = {
            MasrofyCollapsingTopBar(
                title = strings.text("money_budget"),
                scrollBehavior = scrollBehavior,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = strings.text("back"),
                        )
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets.navigationBars,
    ) { innerPadding ->
        val smartBottomInset = maxOf(
            innerPadding.calculateBottomPadding(),
            navBarsBottom,
        )

        val effectivePadding = PaddingValues(
            start = innerPadding.calculateStartPadding(layoutDirection),
            top = innerPadding.calculateTopPadding(),
            end = innerPadding.calculateEndPadding(layoutDirection),
            bottom = smartBottomInset,
        )

        ResponsiveLazyColumn(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            paddingValues = effectivePadding,
            maxContentWidth = 900.dp,
            horizontalPadding = AppScreenHorizontalPadding,
            verticalPadding = AppScreenVerticalPadding,
        ) {
            // ────────────────────────────────────────────────────────────────
            // Hero Card: الميزانية الشهرية وحالة الاستهلاك
            // ────────────────────────────────────────────────────────────────
            item {
                BudgetHeroCard(
                    monthlyBudget = monthlyBudget,
                    monthTotal = monthTotal,
                    budgetRatio = budgetRatio,
                    cycleStartedAt = state.settings.budgetCycleStartedAt?.atZone(zone)?.toLocalDate(),
                    onEditBudget = { monthlyBudgetDialog = true },
                    onStartCycle = { confirmStartCycleDialog = true },
                )
            }

            item { Spacer(Modifier.height(AppSpacing.s)) }

            // ────────────────────────────────────────────────────────────────
            // Card: المبلغ والرصيد المتاح (Available Balance)
            // ────────────────────────────────────────────────────────────────
            item {
                AvailableBalanceCard(
                    balance = state.settings.availableBalance,
                    isEnabled = state.settings.balanceModeEnabled,
                    onToggleEnabled = { enabled ->
                        scope.launch { viewModel.setBalanceMode(enabled) }
                    },
                    onEditBalance = { balanceDialog = true },
                )
            }

            item { Spacer(Modifier.height(AppSpacing.s)) }

            // ────────────────────────────────────────────────────────────────
            // Tip Card: معلومة وإرشاد ذكي
            // ────────────────────────────────────────────────────────────────
            item {
                BudgetExplanationCard()
            }

            item { Spacer(Modifier.height(AppSpacing.base)) }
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
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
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
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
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
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            },
            onDismiss = { confirmStartCycleDialog = false },
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BudgetHeroCard(
    monthlyBudget: Double,
    monthTotal: Double,
    budgetRatio: Float,
    cycleStartedAt: LocalDate?,
    onEditBudget: () -> Unit,
    onStartCycle: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val isBudgetSet = monthlyBudget > 0.0
    val isOverBudget = isBudgetSet && budgetRatio > 1f
    val isWarning = isBudgetSet && budgetRatio in 0.8f..1f

    val accentColor = when {
        !isBudgetSet -> MaterialTheme.colorScheme.primary
        isOverBudget -> Color(0xFFEF4444) // Red
        isWarning -> Color(0xFFF59E0B) // Amber
        else -> Color(0xFF10B981) // Emerald Green
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
        border = BorderStroke(
            1.5.dp,
            accentColor.copy(alpha = if (isOverBudget) 0.5f else 0.25f),
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.base),
        ) {
            // Header Row: Icon + Title + Status Badge
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            ) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = MaterialTheme.shapes.large,
                    color = accentColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Savings,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(AppIconSizes.medium),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.text("monthly_budget"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (isBudgetSet) {
                            strings.money(monthlyBudget)
                        } else {
                            strings.text("no_monthly_budget")
                        },
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isBudgetSet) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (isBudgetSet) {
                    val statusText = when {
                        isOverBudget -> strings.text("over_budget")
                        isWarning -> strings.text("consumed_percentage", (budgetRatio * 100).toInt())
                        else -> strings.text("consumed_percentage", (budgetRatio * 100).toInt())
                    }
                    Surface(
                        shape = CircleShape,
                        color = accentColor.copy(alpha = 0.15f),
                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f)),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = AppSpacing.s, vertical = AppSpacing.xs),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Icon(
                                imageVector = if (isOverBudget) Icons.Outlined.WarningAmber else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = accentColor,
                                modifier = Modifier.size(AppIconSizes.extraSmall),
                            )
                            Text(
                                text = statusText,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = accentColor,
                            )
                        }
                    }
                }
            }

            // Consumption Details & Progress Bar (Only when budget is set)
            if (isBudgetSet) {
                Surface(
                    shape = MaterialTheme.shapes.large,
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(AppSpacing.cardPadding),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.text("monthly_spending"),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = strings.money(monthTotal),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }

                        LinearProgressIndicator(
                            progress = { budgetRatio.coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = accentColor,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            val remaining = monthlyBudget - monthTotal
                            Text(
                                text = if (remaining >= 0.0) {
                                    strings.text("remaining", strings.money(remaining))
                                } else {
                                    strings.text("over_budget") + ": " + strings.money(-remaining)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (remaining >= 0.0) MaterialTheme.colorScheme.primary else Color(0xFFEF4444),
                            )

                            if (cycleStartedAt != null) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(AppIconSizes.extraSmall),
                                    )
                                    Text(
                                        text = cycleStartedAt.toString(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Action Buttons Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.s),
            ) {
                FilledTonalButton(
                    onClick = onEditBudget,
                    modifier = Modifier.weight(1f),
                    shape = MaterialTheme.shapes.large,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                    Spacer(Modifier.width(AppSpacing.xs))
                    Text(
                        text = if (isBudgetSet) strings.text("edit") else strings.text("monthly_budget"),
                        fontWeight = FontWeight.SemiBold,
                    )
                }

                if (isBudgetSet) {
                    OutlinedButton(
                        onClick = onStartCycle,
                        modifier = Modifier.weight(1f),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.RestartAlt,
                            contentDescription = null,
                            modifier = Modifier.size(AppIconSizes.small),
                        )
                        Spacer(Modifier.width(AppSpacing.xs))
                        Text(
                            text = strings.text("start_cycle"),
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AvailableBalanceCard(
    balance: Double,
    isEnabled: Boolean,
    onToggleEnabled: (Boolean) -> Unit,
    onEditBalance: () -> Unit,
) {
    val strings = LocalAppStrings.current
    val walletColor = Color(0xFF0284C7) // Sky Blue

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppSpacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
            ) {
                Surface(
                    modifier = Modifier.size(52.dp),
                    shape = MaterialTheme.shapes.large,
                    color = walletColor.copy(alpha = 0.15f),
                    border = BorderStroke(1.dp, walletColor.copy(alpha = 0.3f)),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.AccountBalanceWallet,
                            contentDescription = null,
                            tint = walletColor,
                            modifier = Modifier.size(AppIconSizes.medium),
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.text("available_balance"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.money(balance),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isEnabled) walletColor else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                    )
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = onToggleEnabled,
                )
            }

            AnimatedVisibility(
                visible = isEnabled,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.s),
                ) {
                    Text(
                        text = strings.text("money_budget_subtitle"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onEditBalance,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(AppIconSizes.small),
                        )
                        Spacer(Modifier.width(AppSpacing.xs))
                        Text(
                            text = strings.text("set_balance"),
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BudgetExplanationCard() {
    val strings = LocalAppStrings.current
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(AppSpacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.m),
        ) {
            Surface(
                modifier = Modifier.size(40.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
            }
            Text(
                text = strings.text("settings_subtitle"),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
