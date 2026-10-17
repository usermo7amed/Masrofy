package com.masrofy.app.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class MasrofyDestination(
    val route: String,
    val labelKey: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
) {
    data object Home : MasrofyDestination("home", "home", Icons.Filled.Home, Icons.Outlined.Home)
    data object Add : MasrofyDestination("add", "add", Icons.Filled.AddCircle, Icons.Outlined.AddCircle)
    data object History : MasrofyDestination("history", "history", Icons.Filled.History, Icons.Outlined.History)
    data object Insights : MasrofyDestination("insights", "insights", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    data object Settings : MasrofyDestination("settings", "settings", Icons.Filled.Settings, Icons.Outlined.Settings)

    companion object {
        val topLevel = listOf(Home, History, Insights)
    }
}
