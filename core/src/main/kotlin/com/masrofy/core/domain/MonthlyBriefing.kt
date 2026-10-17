package com.masrofy.core.domain

/**
 * A short, deterministic monthly summary built only from [AnalyticsDashboard.InsightsSnapshot].
 * Inspired by the idea of a daily/monthly briefing, but with no network call, no generative
 * model, and no remote script — every sentence is assembled from numbers already on the device.
 */
object MonthlyBriefing {

    enum class Tone { NEUTRAL, POSITIVE, WARNING }

    data class Briefing(
        val tone: Tone,
        val headlineKey: String,
        val headlineArgs: List<Any>,
        val topCategory: CategoryAmountLike?,
    )

    data class CategoryAmountLike(val category: String, val amount: Double)

    fun build(snapshot: AnalyticsDashboard.InsightsSnapshot): Briefing? {
        val hasData = snapshot.monthComparison.current > 0.0 || snapshot.categoryTotals.isNotEmpty()
        if (!hasData) return null

        val comparison = snapshot.monthComparison
        val changePercent = comparison.percentage
        val topCategory = snapshot.categoryTotals.maxByOrNull { it.amount }
            ?.let { CategoryAmountLike(it.category, it.amount) }

        val (tone, key, args) = when {
            changePercent != null && changePercent >= 200.0 ->
                Triple(Tone.WARNING, "briefing_spending_up_amount", listOf(comparison.difference))
            changePercent != null && changePercent >= 20.0 ->
                Triple(Tone.WARNING, "briefing_spending_up", listOf(kotlin.math.abs(changePercent).toInt()))
            changePercent != null && changePercent <= -15.0 ->
                Triple(Tone.POSITIVE, "briefing_spending_down", listOf(kotlin.math.abs(changePercent).toInt()))
            topCategory != null ->
                Triple(Tone.NEUTRAL, "briefing_top_category", listOf(topCategory.category))
            else ->
                Triple(Tone.NEUTRAL, "briefing_generic", emptyList<Any>())
        }

        return Briefing(tone, key, args, topCategory)
    }
}
