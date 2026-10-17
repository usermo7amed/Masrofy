package com.masrofy.app.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.masrofy.app.ui.state.MasrofyViewModel
import com.masrofy.core.model.MasrofyState
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.masrofy.app.ui.state.UiEvent

private const val ExpandedWidthDp = 840

/**
 * نقطة دخول نظام التنقل — تختار هيكل العرض (هاتف / لوحي)
 * وتُفوِّض محتوى كل جزء إلى ملفاتها المتخصصة:
 *
 * - [AppNavigationDrawer]   → درج التنقل الجانبي (البروفايلات + الإعدادات)
 * - [MasrofyNavigationBar]  → شريط التنقل السفلي (هاتف)
 * - [MasrofyNavigationRail] → شريط التنقل الجانبي (لوحي)
 * - [MasrofyNavGraph]       → تعريف جميع الشاشات والمسارات
 */
@Composable
fun MasrofyNavHost(
    state: MasrofyState,
    viewModel: MasrofyViewModel,
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val isTopLevelRoute = MasrofyDestination.topLevel.any { it.route == currentDestination?.route }
    val windowInfo = androidx.compose.ui.platform.LocalWindowInfo.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val screenWidthDp = with(density) { windowInfo.containerSize.width.toDp() }
    val isExpanded = isTopLevelRoute && screenWidthDp.value >= ExpandedWidthDp

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
    val activeProfile by viewModel.activeProfile.collectAsStateWithLifecycle()

    BackHandler(enabled = !isTopLevelRoute) { navController.popBackStack() }
    BackHandler(enabled = drawerState.isOpen) { scope.launch { drawerState.close() } }

    val drawerContent: @Composable () -> Unit = {
        AppNavigationDrawer(
            profiles = profiles,
            activeProfile = activeProfile,
            currentRoute = currentDestination?.route,
            onSwitchProfile = { profileId ->
                scope.launch {
                    viewModel.switchProfile(profileId)
                    drawerState.close()
                }
            },
            onNavigateTo = { route ->
                scope.launch {
                    drawerState.close()
                    navigateToDestination(
                        navController = navController,
                        route = route,
                        selected = currentDestination?.route == route,
                        onReselect = {
                            if (route == MasrofyDestination.Home.route) {
                                viewModel.emitEvent(UiEvent.ScrollToTop)
                            }
                        },
                    )
                }
            },
            onOpenSettings = {
                scope.launch {
                    drawerState.close()
                    navController.navigate(MasrofyDestination.Settings.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
            onCloseDrawer = { scope.launch { drawerState.close() } },
        )
    }

    if (isExpanded) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            MasrofyNavigationRail(
                currentDestination = currentDestination,
                navController = navController,
                onOpenDrawer = { scope.launch { drawerState.open() } },
                onReselectItem = { route ->
                    if (route == MasrofyDestination.Home.route) {
                        viewModel.emitEvent(UiEvent.ScrollToTop)
                    }
                },
            )
            ModalNavigationDrawer(
                drawerState = drawerState,
                gesturesEnabled = false,
                drawerContent = { ModalDrawerSheet { drawerContent() } },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight(),
            ) {
                MasrofyNavGraph(
                    navController = navController,
                    state = state,
                    viewModel = viewModel,
                    paddingValues = PaddingValues(),
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                )
            }
        }
    } else {
        ModalNavigationDrawer(
            drawerState = drawerState,
            gesturesEnabled = false,
            drawerContent = { ModalDrawerSheet { drawerContent() } },
        ) {
            Scaffold(
                contentWindowInsets = WindowInsets(0),
                bottomBar = {
                    if (isTopLevelRoute) {
                        MasrofyNavigationBar(
                            currentDestination = currentDestination,
                            navController = navController,
                            onReselectItem = { route ->
                                if (route == MasrofyDestination.Home.route) {
                                    viewModel.emitEvent(UiEvent.ScrollToTop)
                                }
                            },
                        )
                    }
                },
            ) { paddingValues ->
                MasrofyNavGraph(
                    navController = navController,
                    state = state,
                    viewModel = viewModel,
                    paddingValues = paddingValues,
                    onOpenDrawer = { scope.launch { drawerState.open() } },
                )
            }
        }
    }
}
