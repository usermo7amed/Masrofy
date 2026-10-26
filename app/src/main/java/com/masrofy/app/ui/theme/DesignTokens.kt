package com.masrofy.app.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Layer 1: Raw Spacing Scale (مقياس المسافات الخام)
 * Progressive 4dp/8dp base unit scale (Principle 1).
 */
object RawSpacing {
    val dp2: Dp = 2.dp
    val dp4: Dp = 4.dp
    val dp8: Dp = 8.dp
    val dp12: Dp = 12.dp
    val dp16: Dp = 16.dp
    val dp20: Dp = 20.dp
    val dp24: Dp = 24.dp
    val dp28: Dp = 28.dp
    val dp32: Dp = 32.dp
    val dp48: Dp = 48.dp
}

/**
 * Layer 2: Semantic Spacing Layer (الطبقة الدلالية للمسافات)
 * Every component must reference these semantic tokens rather than raw dp values (Principle 1).
 */
object AppSpacing {
    // Micro alignments & badges
    val micro: Dp = RawSpacing.dp2
    val badgePadding: Dp = RawSpacing.dp4
    val xxs: Dp = RawSpacing.dp2
    val xs: Dp = RawSpacing.dp4

    // Adjacent elements & group items
    val itemGap: Dp = RawSpacing.dp8
    val s: Dp = RawSpacing.dp8

    // Internal card / row padding & element separation
    val listItemPadding: Dp = RawSpacing.dp12
    val m: Dp = RawSpacing.dp12

    /** المسافة بين الكروت (grid 8dp × 1.5 = 12dp) */
    val cardGap: Dp = RawSpacing.dp12

    // Screen margins & standard container padding
    val screenHorizontal: Dp = RawSpacing.dp16
    val screenVertical: Dp = RawSpacing.dp16
    val cardPadding: Dp = RawSpacing.dp16
    val buttonHorizontal: Dp = RawSpacing.dp16
    val buttonVertical: Dp = RawSpacing.dp12
    val base: Dp = RawSpacing.dp16

    // Section gaps & major separation
    val sectionGap: Dp = RawSpacing.dp24
    val dialogPadding: Dp = RawSpacing.dp24
    val dialogActionGap: Dp = RawSpacing.dp8
    val l: Dp = RawSpacing.dp20
    val xl: Dp = RawSpacing.dp24
    val xxl: Dp = RawSpacing.dp32

    // Accessibility & touch targets
    val minTouchTarget: Dp = RawSpacing.dp48
    val controlHeight: Dp = 52.dp
    val barHeight: Dp = 56.dp

    /** ارتفاع مؤشر التقدم الأفقي */
    val progressBarHeight: Dp = RawSpacing.dp8
}



/**
 * Semantic Shape Tokens — Flat Style (elevation = 0, تمييز بفروق لونية)
 *
 *   extraSmall (4dp)   — شارات وBadges صغيرة
 *   small     (12dp)   — Chips وحقول الإدخال  ← تغيّر: 8 → 12
 *   medium    (20dp)   — Cards             ← تغيّر: 12 → 20
 *   large     (28dp)   — Dialogs           ← تغيّر: 16 → 28
 *   extraLarge(24dp)   — الزرار الرئيسي (FAB) — بدون تغيير
 *
 * ملاحظة: هذا الـ object يُستخدم مع MaterialTheme.shapes (معرّف في Theme.kt).
 */
val MasrofyShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(12.dp),   // Chips & fields — تغيّر: 8 → 12
    medium = RoundedCornerShape(20.dp),  // Cards          — تغيّر: 12 → 20
    large = RoundedCornerShape(28.dp),   // Dialogs        — تغيّر: 16 → 28
    extraLarge = RoundedCornerShape(24.dp),
)

/**
 * Centralized Icon Sizes Scale (أحجام الأيقونات القياسية)
 * Standard 5-tier icon scale (Principle 17).
 */
object AppIconSizes {
    val extraSmall: Dp = 18.dp
    val small: Dp = 20.dp
    val medium: Dp = 24.dp
    val large: Dp = 32.dp
    val extraLarge: Dp = 48.dp

    /** حجم حاوية الأيقونة المصغّرة (ListItem leading surface) */
    val iconContainer: Dp = 40.dp

    /** حجم حاوية الأيقونة الكاملة (CollapsibleSettingsCard leading) */
    val iconContainerMedium: Dp = 42.dp

    /** حجم الصورة الرمزية في الكروت المضغوطة (Profile hero avatar) */
    val avatarCompact: Dp = 52.dp

    /** حجم الصورة الرمزية المتوسطة (Profile avatar) */
    val avatarMedium: Dp = 64.dp

    /** نقطة الحالة النشطة (Active indicator dot) */
    val activeIndicator: Dp = 8.dp

    /** حجم Chip/Picker الصغير لاختيار الأيقونات */
    val pickerItem: Dp = 44.dp

    /** نقطة اللون في Theme Preview داخل الـ Button */
    val colorDot: Dp = 16.dp

    /** نقطة اللون الكاملة في قائمة الثيمات */
    val colorDotLarge: Dp = 24.dp
}

/**
 * Standard Motion Tokens (حركات مربوطة بحالة حقيقية)
 * Semantic durations and easing curves (Principle 4).
 */
object AppMotion {
    /** Quick micro-interactions (press, toggle, chip selection) ~100-150ms */
    const val DurationQuick: Int = 120
    const val DurationShort: Int = 200

    /** In-place element state transitions ~250-300ms */
    const val DurationMedium: Int = 300

    /** Major layout transitions & bottom sheets ~400-500ms */
    const val DurationLong: Int = 450

    /** مدة حركة تقدم الميزانية البصرية */
    const val ProgressAnimationDuration: Int = 600

    /** مهلة الإخفاء التلقائي لرسائل التأكيد (Peak-End / Doherty feedback) */
    const val FeedbackAutoDismissMs: Long = 1500L

    /** Standard expressive easing curves */
    val StandardEasing: Easing = FastOutSlowInEasing
    val EmphasizedEasing: Easing = CubicBezierEasing(0.2f, 0.0f, 0.0f, 1.0f)
    val DecelerateEasing: Easing = LinearOutSlowInEasing
}

/**
 * Settings Screen Categorical Icon Tints (ألوان أيقونات شاشة الإعدادات الممركزة)
 */
object SettingsIconTints {
    val skyBlue: Color = Color(0xFF0284C7)
    val violet: Color = Color(0xFF8B5CF6)
    val emerald: Color = Color(0xFF10B981)
    val amber: Color = Color(0xFFF59E0B)
    val rose: Color = Color(0xFFEC4899)
    val indigo: Color = Color(0xFF6366F1)
    val activeIndicator: Color = Color(0xFF10B981)
}

/**
 * Centralized Alpha / Transparency Tokens (قيم الشفافية الموحدة)
 * Consistent opacity for disabled states, scrims, and subtle elements (Principle 17).
 */
object AppAlpha {
    /** Standard Material disabled / inactive opacity (0.38) */
    const val Disabled: Float = 0.38f

    /** Modal dialog / bottom sheet scrim background opacity (0.35) */
    const val Scrim: Float = 0.35f

    /** Subtle secondary element opacity (0.60) */
    const val Subtle: Float = 0.60f

    /** Background for timers / badges overlaid on text (0.22) */
    const val TimerBackground: Float = 0.22f

    /** Secondary icons within interactive elements (0.70) */
    const val SecondaryIcon: Float = 0.70f

    /** Soft visual divider opacity (0.50) */
    const val Divider: Float = 0.50f
}

/**
 * Semantic Typography Size Tokens (بدون تغيير Type.kt — aliases للقيم الموجودة)
 *
 * استخدامها مع MaterialTheme.typography.* المقابل:
 *   screenTitle   → headlineMedium  (22sp)
 *   cardTitle     → titleLarge-ish  (16sp)
 *   heroNumber    → custom TextStyle (32sp Bold)
 *   bodyText      → bodyMedium-ish  (14sp)
 *   secondaryText → bodySmall       (12sp)
 *
 * لو احتجت القيم بالظبط استخدم AppTypeSizes.* مع TextStyle مخصص.
 */
object AppTypeSizes {
    /** عنوان الشاشة — 22sp */
    val screenTitle: TextUnit = 22.sp

    /** عنوان الكارت — 16sp */
    val cardTitle: TextUnit = 16.sp

    /** رقم hero / الرقم الرئيسي — 32sp Bold */
    val heroNumber: TextUnit = 32.sp

    /** نص أساسي — 14sp */
    val bodyText: TextUnit = 14.sp

    /** نص ثانوي — 12sp */
    val secondaryText: TextUnit = 12.sp
}

/**
 * Touch Target Tokens (أهداف اللمس القياسية)
 * Accessibility minimums per Material 3 & WCAG 2.5.5.
 */
object AppTouchTargets {
    /** الحد الأدنى لهدف اللمس — 48dp */
    val minTouchTarget: Dp = RawSpacing.dp48

    /** ارتفاع الزرار الرئيسي (Save CTA) — 56dp */
    val primaryButton: Dp = 56.dp
}
