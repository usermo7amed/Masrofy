package com.masrofy.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.masrofy.app.ui.theme.AppMotion
import com.masrofy.app.ui.i18n.LocalAppStrings
import com.masrofy.app.ui.screens.AddExpenseScreen
import com.masrofy.app.ui.screens.HistoryScreen
import com.masrofy.app.ui.screens.HomeScreen
import com.masrofy.app.ui.screens.InsightsScreen
import com.masrofy.app.ui.screens.MissingExpenseScreen
import com.masrofy.app.ui.screens.SettingsScreen
import com.masrofy.app.ui.screens.settings.SettingsAccountsScreen
import com.masrofy.app.ui.screens.settings.SettingsBackupScreen
import com.masrofy.app.ui.screens.settings.SettingsBudgetScreen
import com.masrofy.app.ui.screens.settings.SettingsCategoriesScreen
import com.masrofy.app.ui.screens.settings.SettingsPersonsScreen
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.core.model.MasrofyState

/**
 * NavGraph المركزي — يُعرِّف جميع وجهات التنقل في التطبيق.
 *
 * يُستخدم من داخل [MasrofyNavHost] في كلا وضعي العرض:
 * - الوضع الضيق (هاتف): داخل Scaffold مع BottomBar
 * - الوضع الموسَّع (لوحي): داخل Row مع NavigationRail
 *
 * شاشات الإعدادات الفرعية:
 * - `settings/accounts`   → [SettingsAccountsScreen]
 * - `settings/categories` → [SettingsCategoriesScreen]
 * - `settings/persons`    → [SettingsPersonsScreen]
 * - `settings/budget`     → [SettingsBudgetScreen]
 * - `settings/backup`     → [SettingsBackupScreen]
 */
@Composable
internal fun MasrofyNavGraph(
    navController: NavHostController,
    state: MasrofyState,
    viewModel: MasrofyViewModel,
    paddingValues: PaddingValues,
    onOpenDrawer: () -> Unit = {},
) {
    NavHost(
        modifier = Modifier.fillMaxSize(),
        navController = navController,
        startDestination = MasrofyDestination.Home.route,
        enterTransition = {
            fadeIn(animationSpec = tween(AppMotion.DurationMedium, easing = AppMotion.StandardEasing)) +
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(AppMotion.DurationMedium, easing = AppMotion.StandardEasing),
                    initialOffset = { it / 6 },
                )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(AppMotion.DurationShort, easing = AppMotion.StandardEasing)) +
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.Start,
                    animationSpec = tween(AppMotion.DurationShort, easing = AppMotion.StandardEasing),
                    targetOffset = { it / 6 },
                )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(AppMotion.DurationMedium, easing = AppMotion.StandardEasing)) +
                slideIntoContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(AppMotion.DurationMedium, easing = AppMotion.StandardEasing),
                    initialOffset = { it / 6 },
                )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(AppMotion.DurationShort, easing = AppMotion.StandardEasing)) +
                slideOutOfContainer(
                    towards = AnimatedContentTransitionScope.SlideDirection.End,
                    animationSpec = tween(AppMotion.DurationShort, easing = AppMotion.StandardEasing),
                    targetOffset = { it / 6 },
                )
        },
    ) {
        composable(MasrofyDestination.Home.route) {
            HomeScreen(
                state = state,
                paddingValues = paddingValues,
                onAddExpense = { navController.navigate(MasrofyDestination.Add.route) },
                onOpenHistory = { navController.navigate(MasrofyDestination.History.route) },
                onOpenInsights = { navController.navigate(MasrofyDestination.Insights.route) },
                onOpenDrawer = onOpenDrawer,
                onSaveQuickExpense = { expense -> viewModel.addExpense(expense) },
                events = viewModel.events,
            )
        }
        composable(MasrofyDestination.Add.route) {
            AddExpenseScreen(
                state = state,
                viewModel = viewModel,
                onFinished = { navController.popBackStack() },
                showBackButton = true,
                paddingValues = paddingValues,
            )
        }
        composable(MasrofyDestination.History.route) {
            HistoryScreen(
                state = state,
                viewModel = viewModel,
                paddingValues = paddingValues,
                onEditExpense = { expenseId -> navController.navigate("edit/$expenseId") },
            )
        }
        composable("edit/{expenseId}") { backStack ->
            val expenseId = backStack.arguments?.getString("expenseId")
            val expense = state.expenses.firstOrNull { it.id == expenseId }
            if (expense == null) {
                MissingExpenseScreen(
                    title = LocalAppStrings.current.text("missing_expense"),
                    subtitle = LocalAppStrings.current.text("missing_expense_subtitle"),
                    paddingValues = paddingValues,
                )
            } else {
                AddExpenseScreen(
                    state = state,
                    viewModel = viewModel,
                    editingExpense = expense,
                    onFinished = { navController.popBackStack() },
                    showBackButton = true,
                    paddingValues = paddingValues,
                )
            }
        }
        composable(MasrofyDestination.Insights.route) {
            InsightsScreen(
                state = state,
                paddingValues = paddingValues,
            )
        }

        // ── Settings root ─────────────────────────────────────────────────────
        composable(MasrofyDestination.Settings.route) {
            SettingsScreen(
                state = state,
                viewModel = viewModel,
                paddingValues = paddingValues,
                onNavigate = { route -> navController.navigate(route) },
                onBack = null,
            )
        }
        // Legacy route with optional section param — redirect to new root
        composable(
            route = "settings?section={section}",
            arguments = listOf(
                navArgument("section") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                },
            ),
        ) {
            SettingsScreen(
                state = state,
                viewModel = viewModel,
                paddingValues = paddingValues,
                onNavigate = { route -> navController.navigate(route) },
                onBack = { navController.popBackStack() },
            )
        }

        // ── Settings sub-screens ──────────────────────────────────────────────
        composable("settings/accounts") {
            SettingsAccountsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable("settings/categories") {
            SettingsCategoriesScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable("settings/persons") {
            SettingsPersonsScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable("settings/budget") {
            SettingsBudgetScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable("settings/backup") {
            SettingsBackupScreen(
                state = state,
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
