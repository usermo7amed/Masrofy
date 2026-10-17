package com.masrofy.app.ui.profile

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DirectionsCar
import androidx.compose.material.icons.outlined.Flight
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Savings
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

data class ProfileIconItem(
    val id: String,
    val icon: ImageVector,
    val labelKey: String,
)

object ProfileVisuals {
    val ICONS = listOf(
        ProfileIconItem("person", Icons.Outlined.Person, "profile_icon_person"),
        ProfileIconItem("work", Icons.Outlined.WorkOutline, "profile_icon_work"),
        ProfileIconItem("home", Icons.Outlined.Home, "profile_icon_home"),
        ProfileIconItem("shopping", Icons.Outlined.ShoppingCart, "profile_icon_shopping"),
        ProfileIconItem("flight", Icons.Outlined.Flight, "profile_icon_flight"),
        ProfileIconItem("savings", Icons.Outlined.Savings, "profile_icon_savings"),
        ProfileIconItem("car", Icons.Outlined.DirectionsCar, "profile_icon_car"),
        ProfileIconItem("star", Icons.Outlined.StarOutline, "profile_icon_star"),
    )

    val COLORS = listOf(
        "#4F46E5", // Indigo
        "#059669", // Emerald
        "#0891B2", // Cyan
        "#D97706", // Amber
        "#7C3AED", // Purple
        "#0284C7", // Sky
        "#0D9488", // Teal
        "#475569", // Slate
    )

    const val DEFAULT_COLOR = "#4F46E5"
    const val DEFAULT_ICON = "person"

    fun buildComposite(colorHex: String, iconId: String): String {
        val cleanColor = if (colorHex.startsWith("#")) colorHex else "#$colorHex"
        return "$cleanColor|$iconId"
    }

    fun getColorHex(composite: String?): String {
        if (composite.isNullOrBlank()) return DEFAULT_COLOR
        val part = composite.split("|").firstOrNull()?.trim().orEmpty()
        return if (part.startsWith("#") && (part.length == 7 || part.length == 9)) part else DEFAULT_COLOR
    }

    fun getIconId(composite: String?): String {
        if (composite.isNullOrBlank()) return DEFAULT_ICON
        val parts = composite.split("|")
        return if (parts.size > 1 && parts[1].isNotBlank()) parts[1].trim() else DEFAULT_ICON
    }

    fun parseColor(composite: String?): Color {
        val hex = getColorHex(composite)
        return runCatching {
            Color(android.graphics.Color.parseColor(hex))
        }.getOrElse { Color(0xFF4F46E5) }
    }

    fun parseIcon(composite: String?): ImageVector {
        val id = getIconId(composite)
        return ICONS.firstOrNull { it.id == id }?.icon ?: Icons.Outlined.Person
    }
}
