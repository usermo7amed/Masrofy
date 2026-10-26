package com.masrofy.app.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.lazy.LazyListScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.TrendingDown
import androidx.compose.material.icons.automirrored.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.Star
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material.icons.automirrored.outlined.ShowChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.masrofy.app.ui.components.AppBarChart
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.layout.ResponsiveContent
import com.masrofy.app.ui.layout.ResponsiveLazyColumn
import com.masrofy.app.ui.theme.AppIconSizes
import com.masrofy.app.ui.theme.AppSpacing
import com.masrofy.core.domain.AnalyticsDashboard
import com.masrofy.core.domain.MonthlyBriefing
import com.masrofy.core.model.CategoryAmount
import com.masrofy.core.model.CategoryBudgetProgress
import com.masrofy.core.model.DayOfWeekSpending
import com.masrofy.core.model.FinancialKpis
import com.masrofy.core.model.InsightsPeriod
import com.masrofy.core.model.MasrofyState
import com.masrofy.core.model.MonthlyTrendItem
import com.masrofy.core.model.PersonAmount
import java.time.Instant
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InsightsScreen(
    state: MasrofyState,
    paddingValues: PaddingValues,
) {
    val strings = LocalAppStrings.current
    var selectedPeriod by rememberSaveable { mutableStateOf(InsightsPeriod.THIS_MONTH) }

    val snapshot = remember(state, selectedPeriod) {
        AnalyticsDashboard.buildInsights(
            state = state,
            now = Instant.now(),
            zone = ZoneId.systemDefault(),
            period = selectedPeriod,
        )
    }

    val briefing = remember(snapshot) { MonthlyBriefing.build(snapshot) }
    val hasAnalyticsData = snapshot.monthComparison.current > 0.0 ||
        snapshot.monthComparison.previous > 0.0 ||
        snapshot.trend.any { it.amount > 0.0 } ||
        snapshot.categoryTotals.isNotEmpty()

    // Tabs زمنية: ترتيب واضح، فعل واحد، بدون FilterChips متناثرة
    val periods = listOf(
        InsightsPeriod.THIS_MONTH to strings.text("period_this_month"),
        InsightsPeriod.THIS_WEEK to strings.text("period_this_week"),
        InsightsPeriod.LAST_30_DAYS to strings.text("period_last_30"),
        InsightsPeriod.ALL_TIME to strings.text("period_all_time"),
    )
    val selectedTabIndex = periods.indexOfFirst { it.first == selectedPeriod }.coerceAtLeast(0)
    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    val scrollBehavior = androidx.compose.material3.TopAppBarDefaults.enterAlwaysScrollBehavior()

    Scaffold(
        topBar = {
            Column {
                MasrofyTopBar(
                    title = strings.text("insights"),
                    scrollBehavior = scrollBehavior
                )
                // Tabs زمنية ثابتة تحت TopAppBar — تبقى Sticky أثناء السكرول
                PrimaryScrollableTabRow(
                    selectedTabIndex = selectedTabIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.primary,
                    edgePadding = AppScreenHorizontalPadding,
                ) {
                    periods.forEachIndexed { index, (period, label) ->
                        Tab(
                            selected = selectedTabIndex == index,
                            onClick = { selectedPeriod = period },
                            text = {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal,
                                )
                            },
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            }
        },
        contentWindowInsets = WindowInsets(0),
    ) { innerPadding ->
        if (!hasAnalyticsData) {
            ResponsiveContent(
                paddingValues = paddingValues + innerPadding,
                maxContentWidth = 720.dp,
                verticalPadding = AppSpacing.sectionGap,
                verticalArrangement = Arrangement.spacedBy(AppSpacing.screenHorizontal),
            ) {
                MasrofyEmptyState(type = EmptyStateType.NO_ANALYTICS_DATA)
            }
        } else {
            ResponsiveLazyColumn(
                modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
                paddingValues = paddingValues + innerPadding,
                maxContentWidth = 1100.dp,
                horizontalPadding = AppScreenHorizontalPadding,
                verticalPadding = AppScreenVerticalPadding,
                verticalArrangement = Arrangement.spacedBy(AppSectionSpacing),
            ) {
                // ── ملخص الشهر الذكي ──────────────────────────────────────────
                if (briefing != null) {
                    item {
                        AppSectionTitle(
                            icon = Icons.Outlined.AutoAwesome,
                            title = strings.text("monthly_briefing"),
                        )
                    }
                    item { MonthlyBriefingCard(briefing) }
                }

                // ── ملخص الإنفاق الموحد المتجاوب مع الفترة المحددة ──
                insightSection(
                    icon = Icons.Outlined.Analytics,
                    title = when (selectedPeriod) {
                        InsightsPeriod.THIS_MONTH -> strings.text("monthly_spending")
                        InsightsPeriod.THIS_WEEK -> strings.text("weekly_spending")
                        InsightsPeriod.LAST_30_DAYS -> strings.text("last_30_days_spending")
                        InsightsPeriod.ALL_TIME -> strings.text("all_time_spending")
                    },
                ) {
                    SpendingSummaryCard(snapshot = snapshot, selectedPeriod = selectedPeriod)
                }

                // ── المؤشرات المالية KPIs ────────────────────────────────────
                insightSection(
                    icon = Icons.Outlined.Insights,
                    title = strings.text("kpis_title"),
                ) {
                    FinancialKpisCard(snapshot.financialKpis)
                }

                // ── مخطط اتجاه الإنفاق (آخر 6 أشهر) ───────────────────────────
                val activeTrendMonths = snapshot.trend.filter { it.amount > 0.0 }
                if (activeTrendMonths.isNotEmpty()) {
                    insightSection(
                        icon = Icons.AutoMirrored.Outlined.ShowChart,
                        title = strings.text("trend_chart_title"),
                    ) {
                        SpendingTrendCard(trend = snapshot.trend)
                    }
                }

                // ── توزيع الأيام ─────────────────────────────────────────────
                if (snapshot.dayOfWeekSpending.any { it.amount > 0.0 }) {
                    insightSection(
                        icon = Icons.Outlined.BarChart,
                        title = strings.text("day_distribution_title"),
                    ) {
                        DayOfWeekDistributionCard(snapshot.dayOfWeekSpending)
                    }
                }

                // ── التصنيفات — Donut Chart + قائمة ─────────────────────────
                val categories = snapshot.periodCategoryTotals.ifEmpty { snapshot.categoryTotals }
                if (categories.isNotEmpty()) {
                    insightSection(
                        icon = Icons.Outlined.PieChartOutline,
                        title = strings.text("where_spend"),
                    ) {
                        CategoriesWithDonutCard(
                            categories = categories,
                            totalMonth = snapshot.periodTotal.takeIf { it > 0 }
                                ?: snapshot.monthComparison.current,
                        )
                    }
                }

                // ── الميزانية الشهرية ──────────────────────────────────────────
                if (snapshot.monthlyBudget > 0.0) {
                    insightSection(
                        icon = Icons.Outlined.Savings,
                        title = strings.text("monthly_budget"),
                    ) {
                        BudgetCard(snapshot.monthlyBudgetSpent, snapshot.monthlyBudget)
                    }
                }

                // ── الأشخاص ──────────────────────────────────────────────────
                val periodPersons = snapshot.periodPersonTotals.ifEmpty { snapshot.personTotals }
                if (periodPersons.isNotEmpty()) {
                    insightSection(
                        icon = Icons.Outlined.Person,
                        title = strings.text("person_spending_title"),
                    ) {
                        PersonTotalsCard(
                            persons = periodPersons,
                            totalMonth = snapshot.periodTotal.takeIf { it > 0 } ?: snapshot.monthComparison.current,
                        )
                    }
                }

                // ── ميزانية التصنيفات ─────────────────────────────────────────
                if (snapshot.categoryBudgets.any { it.budget > 0.0 }) {
                    insightSection(
                        icon = Icons.Outlined.BarChart,
                        title = strings.text("category_budgets"),
                    ) {
                        CategoryBudgetsCard(snapshot.categoryBudgets.filter { it.budget > 0.0 })
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// دالة مساعدة لتقليل تكرار AppSectionTitle + item
// ─────────────────────────────────────────────────────────────────────────────

private fun LazyListScope.insightSection(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: @Composable () -> Unit,
) {
    item { AppSectionTitle(icon = icon, title = title) }
    item { content() }
}

// ─────────────────────────────────────────────────────────────────────────────
// ألوان Donut متكيفة مع MaterialTheme
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun rememberDonutColors(): List<Color> {
    val scheme = MaterialTheme.colorScheme
    return remember(scheme.primary) {
        listOf(
            scheme.primary,
            scheme.tertiary,
            scheme.secondary,
            scheme.error,
            Color(0xFF4DB6AC),
            Color(0xFFFF8A65),
            Color(0xFFAED581),
            Color(0xFF7986CB),
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// SpendingSummaryCard — دمج OverviewCard + TrendCard في كارت واحد
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun SpendingSummaryCard(
    snapshot: AnalyticsDashboard.InsightsSnapshot,
    selectedPeriod: InsightsPeriod,
) {
    val strings = LocalAppStrings.current
    val isMonthly = selectedPeriod == InsightsPeriod.THIS_MONTH
    val currentAmount = if (isMonthly) snapshot.monthComparison.current else snapshot.periodTotal
    val hasPreviousMonthData = isMonthly && snapshot.monthComparison.previous > 0.0
    val difference = snapshot.monthComparison.difference
    val isIncrease = difference > 0.0

    val periodLabel = when (selectedPeriod) {
        InsightsPeriod.THIS_MONTH -> strings.text("period_this_month")
        InsightsPeriod.THIS_WEEK -> strings.text("period_this_week")
        InsightsPeriod.LAST_30_DAYS -> strings.text("period_last_30")
        InsightsPeriod.ALL_TIME -> strings.text("period_all_time")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(AppCardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            // ── قسم 1: إنفاق الفترة الحالية ──
            Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.micro)) {
                Text(
                    text = strings.money(currentAmount),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                    text = periodLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                )
            }

            // ── قسم 2: المقارنة بالشهر السابق (للشهر) أو ملخص العمليات (للفترات الأخرى) ──
            if (isMonthly && hasPreviousMonthData) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
                    ) {
                        Text(
                            text = strings.text("previous_month"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        )
                        Text(
                            text = strings.money(snapshot.monthComparison.previous),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    VerticalDivider(
                        modifier = Modifier.height(36.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
                    ) {
                        Text(
                            text = strings.text("change"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        )
                        Text(
                            text = if (isIncrease) "+${strings.money(difference)}" else strings.money(difference),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            } else if (!isMonthly && snapshot.financialKpis.transactionCount > 0) {
                HorizontalDivider(
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
                    ) {
                        Text(
                            text = strings.text("kpi_tx_count"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        )
                        Text(
                            text = strings.text("kpi_tx_count_unit", snapshot.financialKpis.transactionCount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    VerticalDivider(
                        modifier = Modifier.height(36.dp),
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = AppSpacing.screenHorizontal),
                        verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
                    ) {
                        Text(
                            text = strings.text("kpi_daily_avg"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                        )
                        Text(
                            text = strings.money(snapshot.financialKpis.dailyAverage),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// CategoriesWithDonutCard — Donut Chart + قائمة تصنيفات
// ─────────────────────────────────────────────────────────────────────────────

private data class DonutSliceItem(
    val name: String,
    val amount: Double,
    val sweepAngle: Float,
    val color: Color,
    val isOther: Boolean = false,
)

@Composable
private fun CategoriesWithDonutCard(
    categories: List<CategoryAmount>,
    totalMonth: Double,
) {
    val strings = LocalAppStrings.current
    val donutColors = rememberDonutColors()
    var showAll by rememberSaveable { mutableStateOf(false) }
    var selectedCategoryName by rememberSaveable { mutableStateOf<String?>(null) }
    val totalAmount = categories.sumOf { it.amount }.takeIf { it > 0.0 } ?: totalMonth
    val displayCategories = if (showAll) categories else categories.take(5)

    // تجميع الشرائح لضمان إغلاق الدائرة 360 درجة بدقة عند وجود أكثر من 8 تصنيفات
    val otherLabel = strings.text("other_categories")
    val donutSlices = remember(categories, totalAmount, otherLabel, donutColors) {
        if (categories.isEmpty() || totalAmount <= 0.0) {
            emptyList()
        } else if (categories.size <= 8) {
            categories.mapIndexed { index, cat ->
                val sweep = ((cat.amount / totalAmount) * 360.0).toFloat()
                DonutSliceItem(
                    name = cat.category,
                    amount = cat.amount,
                    sweepAngle = sweep,
                    color = donutColors[index % donutColors.size],
                    isOther = false,
                )
            }
        } else {
            val top7 = categories.take(7)
            val rest = categories.drop(7)
            val restAmount = rest.sumOf { it.amount }
            val topSlices = top7.mapIndexed { index, cat ->
                val sweep = ((cat.amount / totalAmount) * 360.0).toFloat()
                DonutSliceItem(
                    name = cat.category,
                    amount = cat.amount,
                    sweepAngle = sweep,
                    color = donutColors[index % donutColors.size],
                    isOther = false,
                )
            }
            val otherSweep = ((restAmount / totalAmount) * 360.0).toFloat()
            val otherSlice = DonutSliceItem(
                name = otherLabel,
                amount = restAmount,
                sweepAngle = otherSweep,
                color = donutColors[7 % donutColors.size],
                isOther = true,
            )
            topSlices + otherSlice
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            Modifier.padding(AppCardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            // ── Donut Chart ──
            if (donutSlices.isNotEmpty() && totalAmount > 0.0) {
                // إصلاح: استخدام تحريك progress كلي بدلاً من N من animateFloatAsState
                // لتفادي مخالفة قواعد Compose Hooks داخل forEach
                var animTriggered by remember { mutableStateOf(false) }
                LaunchedEffect(donutSlices) { animTriggered = true }
                val animProgress by animateFloatAsState(
                    targetValue = if (animTriggered) 1f else 0f,
                    animationSpec = tween(900, easing = FastOutSlowInEasing),
                    label = "donut_total",
                )

                val selectedCategory = categories.firstOrNull { it.category == selectedCategoryName }
                val selectedSlice = donutSlices.firstOrNull { it.name == selectedCategoryName }
                val centerAmount = selectedCategory?.amount ?: selectedSlice?.amount ?: totalAmount
                val centerPct = if (totalAmount > 0.0 && (selectedCategory != null || selectedSlice != null)) {
                    kotlin.math.round((centerAmount / totalAmount) * 100).toInt()
                } else null

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(modifier = Modifier.size(130.dp)) {
                        val defaultStroke = 28.dp.toPx()
                        val selectedStroke = 34.dp.toPx()
                        val maxStroke = selectedStroke
                        val radius = (size.minDimension - maxStroke) / 2
                        val topLeft = Offset(
                            (size.width - radius * 2) / 2,
                            (size.height - radius * 2) / 2,
                        )
                        val rectSize = Size(radius * 2, radius * 2)
                        var startAngle = -90f

                        donutSlices.forEach { slice ->
                            val sweepAngle = slice.sweepAngle * animProgress
                            val isThisSelected = selectedCategoryName == slice.name
                            val isAnySelected = selectedCategoryName != null
                            val stroke = if (isThisSelected) selectedStroke else defaultStroke
                            val sliceColor = if (!isAnySelected || isThisSelected) {
                                slice.color
                            } else {
                                slice.color.copy(alpha = 0.35f)
                            }

                            drawArc(
                                color = sliceColor,
                                startAngle = startAngle + 1f,
                                sweepAngle = (sweepAngle - 2f).coerceAtLeast(0f),
                                useCenter = false,
                                topLeft = topLeft,
                                size = rectSize,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(
                                    width = stroke,
                                    cap = StrokeCap.Butt,
                                ),
                            )
                            startAngle += sweepAngle
                        }
                    }

                    // المركز التفاعلي: يعرض إما الإجمالي العام أو التصنيف المختار
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { selectedCategoryName = null }
                            .padding(AppSpacing.xs),
                    ) {
                        Text(
                            text = strings.money(centerAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (selectedCategoryName != null && centerPct != null) {
                                "$selectedCategoryName ($centerPct%)"
                            } else {
                                strings.text("where_spend")
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selectedCategoryName != null) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = if (selectedCategoryName != null) FontWeight.Bold else FontWeight.Normal,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            }

            // ── قائمة التصنيفات التفاعلية ──
            displayCategories.forEachIndexed { i, item ->
                val percentage = if (totalAmount > 0.0)
                    kotlin.math.round((item.amount / totalAmount) * 100).toInt() else 0
                val fraction = if (totalAmount > 0.0)
                    (item.amount / totalAmount).toFloat().coerceIn(0f, 1f) else 0f
                val dotColor = donutColors[i % donutColors.size]
                val isSelected = selectedCategoryName == item.category

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                            else Color.Transparent
                        )
                        .clickable {
                            selectedCategoryName = if (selectedCategoryName == item.category) null else item.category
                        }
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            // دائرة لون صغيرة تتطابق مع شريحة Donut
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(dotColor),
                            )
                            CategoryBadge(
                                category = item.category,
                                size = AppIconSizes.large,
                                iconSize = AppIconSizes.small,
                            )
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Text(
                                text = "($percentage%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Text(
                            text = strings.money(item.amount),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = AppSpacing.s),
                        )
                    }
                    AnimatedProgressBar(
                        progress = fraction,
                        color = dotColor,
                    )
                }
                if (item != displayCategories.last()) {
                    Spacer(Modifier.height(AppSpacing.xs))
                }
            }

            if (categories.size > 5) {
                TextButton(
                    onClick = { showAll = !showAll },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(vertical = AppSpacing.xs, horizontal = AppSpacing.m),
                ) {
                    Text(
                        text = if (showAll) strings.text("show_less")
                               else strings.text("show_all", (categories.size - 5).toString()),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}


// ─────────────────────────────────────────────────────────────────────────────
// Financial KPIs Card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun FinancialKpisCard(kpis: FinancialKpis) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(Modifier.padding(AppCardPadding), verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding)) {
            // صف أول: متوسط يومي | أعلى يوم
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding)) {
                KpiMetricItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.AutoMirrored.Outlined.ShowChart,
                    iconTint = MaterialTheme.colorScheme.primary,
                    label = strings.text("kpi_daily_avg"),
                    value = strings.money(kpis.dailyAverage),
                    subtitle = null,
                )
                VerticalDivider(
                    modifier = Modifier.height(48.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                KpiMetricItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Whatshot,
                    iconTint = MaterialTheme.colorScheme.error,
                    label = strings.text("kpi_highest_day"),
                    value = strings.money(kpis.highestDayAmount),
                    subtitle = if (kpis.highestDayName != "—") strings.text("kpi_highest_day_detail", kpis.highestDayName) else null,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

            // صف ثاني: عدد حركات | أكبر مصروف
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding)) {
                KpiMetricItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Receipt,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    label = strings.text("kpi_tx_count"),
                    value = strings.text("kpi_tx_count_unit", kpis.transactionCount),
                    subtitle = null,
                )
                VerticalDivider(
                    modifier = Modifier.height(48.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
                KpiMetricItem(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Outlined.Star,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    label = strings.text("kpi_largest_expense"),
                    value = strings.money(kpis.largestSingleExpense),
                    subtitle = if (kpis.largestSingleExpenseLabel != "—") kpis.largestSingleExpenseLabel else null,
                )
            }
        }
    }
}

@Composable
private fun KpiMetricItem(
    modifier: Modifier = Modifier,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    subtitle: String?,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = iconTint.copy(alpha = 0.12f),
            modifier = Modifier.size(AppIconSizes.large),
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(AppIconSizes.small),
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.micro)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Day of Week Distribution Card
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun DayOfWeekDistributionCard(days: List<DayOfWeekSpending>) {
    val strings = LocalAppStrings.current
    val maxAmount = days.maxOfOrNull { it.amount } ?: 1.0
    val primary = MaterialTheme.colorScheme.primary
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    var selectedDayIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    val selectedDay = days.firstOrNull { it.dayIndex == selectedDayIndex }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(AppCardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            // شريط تفاعلي يوضح اليوم المحدد بمبلغه وعدد حركاته
            if (selectedDay != null && selectedDay.amount > 0.0) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = AppSpacing.m, vertical = AppSpacing.s),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = selectedDay.dayName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        Text(
                            text = "${strings.money(selectedDay.amount)} • ${strings.text("kpi_tx_count_unit", selectedDay.count)}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            // الأعمدة التفاعلية
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
            ) {
                days.forEach { day ->
                    val isSelected = selectedDayIndex == day.dayIndex
                    DayBar(
                        modifier = Modifier.weight(1f),
                        day = day,
                        maxAmount = maxAmount,
                        barColor = if (isSelected) MaterialTheme.colorScheme.tertiary else primary,
                        barBgColor = primaryContainer,
                        isSelected = isSelected,
                        onClick = {
                            selectedDayIndex = if (selectedDayIndex == day.dayIndex) null else day.dayIndex
                        },
                        moneyFormatter = { strings.money(it) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DayBar(
    modifier: Modifier = Modifier,
    day: DayOfWeekSpending,
    maxAmount: Double,
    barColor: Color,
    barBgColor: Color,
    isSelected: Boolean,
    onClick: () -> Unit,
    moneyFormatter: (Double) -> String,
) {
    val fraction = if (maxAmount > 0.0) (day.amount / maxAmount).toFloat().coerceIn(0f, 1f) else 0f
    var animTriggered by remember { mutableStateOf(false) }
    LaunchedEffect(fraction) { animTriggered = true }
    val animatedFraction by animateFloatAsState(
        targetValue = if (animTriggered) fraction else 0f,
        animationSpec = tween(800, easing = FastOutSlowInEasing),
        label = "daybar",
    )
    val isTopDay = fraction >= 0.999f

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(AppSpacing.xs),
    ) {
        // إصلاح layout jump: Text دائماً موجود، alpha = 0 عند الإخفاء
        val showLabel = (isSelected || isTopDay) && day.amount > 0.0
        Text(
            text = if (showLabel) moneyFormatter(day.amount) else "",
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 8.sp),
            color = if (isSelected) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.alpha(if (showLabel) 1f else 0f),
        )

        // Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) barBgColor.copy(alpha = 0.8f) else barBgColor),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height((120 * animatedFraction).dp)
                    .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                    .background(
                        if (isSelected)
                            Brush.verticalGradient(listOf(barColor.copy(alpha = 0.85f), barColor))
                        else if (isTopDay)
                            Brush.verticalGradient(listOf(barColor.copy(alpha = 0.7f), barColor))
                        else
                            Brush.verticalGradient(listOf(barColor.copy(alpha = 0.4f), barColor.copy(alpha = 0.7f)))
                    ),
            )
        }

        // Day name
        Text(
            text = day.dayName,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = if (isSelected || isTopDay) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) MaterialTheme.colorScheme.tertiary
                    else if (isTopDay) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// MonthlyBriefingCard & SpendingTrendCard
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun MonthlyBriefingCard(briefing: MonthlyBriefing.Briefing) {
    val strings = LocalAppStrings.current
    val (cardColor, contentColor, icon) = when (briefing.tone) {
        MonthlyBriefing.Tone.POSITIVE -> Triple(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.AutoMirrored.Outlined.TrendingDown,
        )
        MonthlyBriefing.Tone.WARNING -> Triple(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.AutoMirrored.Outlined.TrendingUp,
        )
        MonthlyBriefing.Tone.NEUTRAL -> Triple(
            MaterialTheme.colorScheme.surfaceContainerHigh,
            MaterialTheme.colorScheme.onSurface,
            Icons.Outlined.AutoAwesome,
        )
    }

    val headline = when {
        briefing.headlineKey == "briefing_spending_up_amount" -> {
            val amount = briefing.headlineArgs.firstOrNull() as? Double ?: 0.0
            strings.text(briefing.headlineKey, "+${strings.money(amount)}")
        }
        briefing.headlineArgs.isNotEmpty() -> strings.text(briefing.headlineKey, *briefing.headlineArgs.toTypedArray())
        else -> strings.text(briefing.headlineKey)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = cardColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(AppCardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            Surface(
                modifier = Modifier.size(AppIconSizes.iconContainer),
                shape = CircleShape,
                color = contentColor.copy(alpha = 0.12f),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(AppIconSizes.small),
                    )
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(AppSpacing.micro),
            ) {
                Text(
                    text = strings.text("monthly_briefing"),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor.copy(alpha = 0.75f),
                )
                Text(
                    text = headline,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = contentColor,
                )
            }
        }
    }
}

@Composable
private fun SpendingTrendCard(trend: List<MonthlyTrendItem>) {
    val strings = LocalAppStrings.current
    val activeMonths = trend.filter { it.amount > 0.0 }
    val total6Months = trend.sumOf { it.amount }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(
            modifier = Modifier.padding(AppCardPadding),
            verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding),
        ) {
            // عنوان فرعي داخلي: الإجمالي فقط (بدون تكرار عنوان القسم)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.text("last_6_months"),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = strings.money(total6Months),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                )
            }
            if (activeMonths.size >= 2) {
                val trimmedTrend = trend.dropWhile { it.amount <= 0.0 }
                AppBarChart(
                    trend = trimmedTrend,
                    height = 150.dp,
                )
            } else {
                Text(
                    text = strings.text("trend_need_more_data"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = AppSpacing.s),
                )
            }
        }
    }
}

@Composable
private fun BudgetCard(spent: Double, budget: Double) {
    val strings = LocalAppStrings.current
    if (budget <= 0.0) return
    val progress = (spent / budget).toFloat().coerceAtLeast(0f)
    val isOverBudget = progress > 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(AppCardPadding), verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding)) {
            // ملخص المبالغ
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.text("spent_of_budget", strings.money(spent), strings.money(budget)),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = if (isOverBudget) strings.text("over_budget")
                    else strings.text("remaining", strings.money((budget - spent).coerceAtLeast(0.0))),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = if (isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                )
            }
            AnimatedProgressBar(
                progress = progress.coerceIn(0f, 1f),
                color = if (isOverBudget) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                height = 8.dp,
            )
        }
    }
}

@Composable
private fun CategoryBudgetsCard(items: List<CategoryBudgetProgress>) {
    val strings = LocalAppStrings.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(AppCardPadding), verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding)) {
            // العنوان الرئيسي يأتي من AppSectionTitle خارج الكارت
            items.filter { it.budget > 0.0 }.forEach { item ->
                val ratio = (item.spent / item.budget).toFloat().coerceAtLeast(0f)
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.itemGap)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            CategoryBadge(
                                category = item.category,
                                size = AppIconSizes.large,
                                iconSize = AppIconSizes.small,
                            )
                            Text(
                                text = item.category,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "${strings.money(item.spent)} / ${strings.money(item.budget)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (ratio > 1f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(start = AppSpacing.s),
                            maxLines = 1,
                        )
                    }
                    AnimatedProgressBar(
                        progress = ratio.coerceIn(0f, 1f),
                        color = if (ratio > 1f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
                    )
                }
            }
        }
    }
}

@Composable
private fun AnimatedProgressBar(
    progress: Float,
    color: Color,
    height: androidx.compose.ui.unit.Dp = 6.dp,
) {
    // إصلاح: تحريك مباشر بدون flag وسيط
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "progress",
    )

    LinearProgressIndicator(
        progress = { animatedProgress },
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        color = color,
        trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    )
}

@Composable
private fun PersonTotalsCard(persons: List<PersonAmount>, totalMonth: Double) {
    val strings = LocalAppStrings.current
    var showAll by rememberSaveable { mutableStateOf(false) }
    val totalAmount = persons.sumOf { it.amount }.takeIf { it > 0.0 } ?: totalMonth
    val displayPersons = if (showAll) persons else persons.take(4)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    ) {
        Column(Modifier.padding(AppCardPadding), verticalArrangement = Arrangement.spacedBy(AppSpacing.listItemPadding)) {
            // إجمالي الأشخاص كمعلومة مرجعية سريعة
            if (persons.size > 1) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.text("kpi_tx_count_unit", persons.sumOf { it.count }),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = strings.money(totalAmount),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            }

            displayPersons.forEach { item ->
                val percentage = if (totalAmount > 0.0) kotlin.math.round((item.amount / totalAmount) * 100).toInt() else 0
                val fraction = if (totalAmount > 0.0) (item.amount / totalAmount).toFloat().coerceIn(0f, 1f) else 0f
                Column(verticalArrangement = Arrangement.spacedBy(AppSpacing.xs)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(AppSpacing.itemGap),
                            modifier = Modifier.weight(1f, fill = false),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(AppIconSizes.large),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(AppIconSizes.small),
                                    )
                                }
                            }
                            Text(
                                text = "\u2066#${item.personName}\u2069",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false),
                            )
                            Text(
                                text = "($percentage%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = strings.money(item.amount),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(start = AppSpacing.s),
                            )
                            Text(
                                text = strings.text("person_expenses_count", item.count),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    AnimatedProgressBar(
                        progress = fraction,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
            if (persons.size > 4) {
                TextButton(
                    onClick = { showAll = !showAll },
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                    contentPadding = PaddingValues(vertical = AppSpacing.xs, horizontal = AppSpacing.m),
                ) {
                    Text(
                        text = if (showAll) strings.text("show_less") else strings.text("show_all", (persons.size - 4).toString()),
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }
        }
    }
}
