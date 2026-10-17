package com.masrofy.core.model

/** نماذج التحليلات والإحصاءات الأسبوعية والشهرية. */

data class CategoryAmount(
    val category: String,
    val amount: Double,
)

data class PersonAmount(
    val personId: String,
    val personName: String,
    val amount: Double,
    val count: Int = 1,
)

data class CategoryBudgetProgress(
    val category: String,
    val spent: Double,
    val budget: Double,
    val percentage: Double,
)

data class WeekRange(
    val start: java.time.ZonedDateTime,
    val end: java.time.ZonedDateTime,
)

data class WeeklySummary(
    val start: java.time.ZonedDateTime,
    val end: java.time.ZonedDateTime,
    val expenses: List<Expense>,
    val total: Double,
    val categories: List<CategoryAmount>,
)

data class MonthComparison(
    val current: Double,
    val previous: Double,
    val difference: Double,
    val percentage: Double?,
)

data class MonthlyTrendItem(
    val key: String,
    val label: String,
    val amount: Double,
)

/** توزيع الإنفاق اليومي حسب أيام الأسبوع. */
data class DayOfWeekSpending(
    /** رقم اليوم في الأسبوع (1=Saturday .. 7=Friday وفق ترتيب ابتداء الأسبوع بالسبت). */
    val dayIndex: Int,
    /** اسم اليوم بلغة العرض الحالية. */
    val dayName: String,
    /** إجمالي المبالغ المنفقة في هذا اليوم خلال الفترة المحددة. */
    val amount: Double,
    /** عدد معاملات هذا اليوم. */
    val count: Int,
)

/** المؤشرات المالية الرئيسية (KPIs) المحسوبة على الفترة المحددة. */
data class FinancialKpis(
    /** متوسط الإنفاق اليومي. */
    val dailyAverage: Double,
    /** إجمالي أعلى يوم إنفاقاً. */
    val highestDayAmount: Double,
    /** اسم أعلى يوم إنفاقاً (مثل الثلاثاء). */
    val highestDayName: String,
    /** عدد المعاملات في الفترة. */
    val transactionCount: Int,
    /** أعلى مصروف منفرد في الفترة. */
    val largestSingleExpense: Double,
    /** وصف أعلى مصروف (تصنيف أو ملاحظة). */
    val largestSingleExpenseLabel: String,
)

/** نطاقات الفترة الزمنية المتاحة لشاشة الإحصاءات. */
enum class InsightsPeriod {
    THIS_MONTH,
    THIS_WEEK,
    LAST_30_DAYS,
    ALL_TIME,
}
