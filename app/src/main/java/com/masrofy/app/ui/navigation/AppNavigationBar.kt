package com.masrofy.app.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import com.masrofy.app.ui.i18n.LocalAppStrings

/**
 * شريط التنقل السفلي — يظهر في الأجهزة الضيقة (هواتف).
 * يتتبع الوجهة الحالية ويُسلِّط الضوء على العنصر المحدد.
 */
@Composable
internal fun MasrofyNavigationBar(
    currentDestination: androidx.navigation.NavDestination?,
    navController: NavHostController,
    onReselectItem: ((String) -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    NavigationBar(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 0.dp,
    ) {
        MasrofyDestination.topLevel.forEach { destination ->
            val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
            NavigationBarItem(
                selected = selected,
                onClick = {
                    navigateToDestination(
                        navController = navController,
                        route = destination.route,
                        selected = selected,
                        onReselect = { onReselectItem?.invoke(destination.route) },
                    )
                },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = strings.text(destination.labelKey),
                    )
                },
                label = {
                    Text(
                        text = strings.text(destination.labelKey),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

/**
 * شريط التنقل الجانبي — يظهر في الأجهزة الموسَّعة (أجهزة لوحية).
 * يحتوي على ExtendedFAB لإضافة مصروف وزر لفتح درج التنقل.
 */
@Composable
internal fun MasrofyNavigationRail(
    currentDestination: androidx.navigation.NavDestination?,
    navController: NavHostController,
    onOpenDrawer: () -> Unit,
    onReselectItem: ((String) -> Unit)? = null,
) {
    val strings = LocalAppStrings.current
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surfaceContainer,
        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
        header = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(vertical = 12.dp),
            ) {
                // ExtendedFAB هو الزرار الوحيد بلون Accent بارز في التطبيق — Expressive touch محدودة.
                ExtendedFloatingActionButton(
                    onClick = { navController.navigate(MasrofyDestination.Add.route) },
                    icon = {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = null,
                        )
                    },
                    text = { Text(LocalAppStrings.current.text("add_expense")) },
                    shape = MaterialTheme.shapes.extraLarge,
                )
                IconButton(onClick = onOpenDrawer) {
                    Icon(
                        Icons.Outlined.Menu,
                        contentDescription = strings.text("settings"),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    ) {
        MasrofyDestination.topLevel.forEach { destination ->
            val selected = currentDestination?.hierarchy?.any { it.route == destination.route } == true
            NavigationRailItem(
                selected = selected,
                onClick = {
                    navigateToDestination(
                        navController = navController,
                        route = destination.route,
                        selected = selected,
                        onReselect = { onReselectItem?.invoke(destination.route) },
                    )
                },
                icon = {
                    Icon(
                        imageVector = if (selected) destination.selectedIcon else destination.unselectedIcon,
                        contentDescription = strings.text(destination.labelKey),
                    )
                },
                label = {
                    Text(
                        text = strings.text(destination.labelKey),
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    )
                },
                alwaysShowLabel = true,
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

/** ينتقل إلى وجهة معينة باستخدام Single Top + RestoreState لتجنب تراكم BackStack، مع دعم العودة الصريحة للرئيسية والتمرير للأعلى عند إعادة النقر. */
internal fun navigateToDestination(
    navController: NavHostController,
    route: String,
    selected: Boolean,
    onReselect: (() -> Unit)? = null,
) {
    if (selected) {
        onReselect?.invoke()
        return
    }

    if (route == MasrofyDestination.Home.route) {
        val popped = navController.popBackStack(MasrofyDestination.Home.route, inclusive = false)
        if (!popped) {
            navController.navigate(MasrofyDestination.Home.route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = false
                }
                launchSingleTop = true
            }
        }
    } else {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }
}
