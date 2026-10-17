package com.masrofy.core.domain

import com.masrofy.core.model.Expense
import com.masrofy.core.model.MasrofyState
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

/** Local-only, deterministic personalization inspired by adaptive content rails. */
object SmartSpendingInsights {
    enum class Kind { WARNING, DISCOVERY, POSITIVE, ACTION }

    data class Insight(
        val id: String,
        val kind: Kind,
        val category: String?,
        val titleKey: String,
        val value: Double? = null,
        val percent: Double? = null,
    )

    fun build(state: MasrofyState, now: Instant, zone: ZoneId): List<Insight> {
        val currentMonth = YearMonth.from(now.atZone(zone))
        val previousMonth = currentMonth.minusMonths(1)
        val current = state.expenses.filter { YearMonth.from(it.createdAt.atZone(zone)) == currentMonth }
        val previous = state.expenses.filter { YearMonth.from(it.createdAt.atZone(zone)) == previousMonth }
        val currentByCategory = current.groupingBy(Expense::category).fold(0.0) { total, item -> total + item.amount }
        val previousByCategory = previous.groupingBy(Expense::category).fold(0.0) { total, item -> total + item.amount }
        val results = mutableListOf<Insight>()

        state.settings.categoryBudgets.forEach { (category, budget) ->
            if (budget > 0.0) {
                val spent = currentByCategory[category] ?: 0.0
                val ratio = spent / budget
                if (ratio >= 0.8) results += Insight("budget-$category", Kind.WARNING, category, "smart_budget_warning", spent, ratio * 100)
            }
        }

        currentByCategory.forEach { (category, amount) ->
            val old = previousByCategory[category] ?: 0.0
            if (old > 0.0) {
                val change = (amount - old) / old * 100.0
                if (change >= 20.0) results += Insight("rise-$category", Kind.WARNING, category, "smart_category_rise", amount, change)
                if (change <= -15.0) results += Insight("drop-$category", Kind.POSITIVE, category, "smart_category_drop", amount, -change)
            }
        }

        currentByCategory.maxByOrNull { it.value }?.let { (category, amount) ->
            results += Insight("top-$category", Kind.DISCOVERY, category, "smart_top_category", amount)
        }
        if (state.expenses.isEmpty()) results += Insight("start", Kind.ACTION, null, "smart_start_tracking")
        return results.distinctBy(Insight::id).take(4)
    }

    /** A local-only "curiosity card": an optional challenge the user can accept or dismiss. Never shown twice for the same month + category. */
    data class Challenge(
        val id: String,
        val category: String,
        val titleKey: String,
        val currentAmount: Double,
        val targetAmount: Double,
        val percent: Double,
    )

    fun buildChallenges(state: MasrofyState, now: Instant, zone: ZoneId): List<Challenge> {
        val currentMonth = YearMonth.from(now.atZone(zone))
        val current = state.expenses.filter { YearMonth.from(it.createdAt.atZone(zone)) == currentMonth }
        if (current.isEmpty()) return emptyList()
        val currentByCategory = current.groupingBy(Expense::category).fold(0.0) { total, item -> total + item.amount }

        val challenges = mutableListOf<Challenge>()

        // Challenge 1: shave 10% off the largest category this month, if it has no budget already guarding it.
        currentByCategory.maxByOrNull { it.value }
            ?.takeIf { (category, _) -> (state.settings.categoryBudgets[category] ?: 0.0) <= 0.0 }
            ?.let { (category, amount) ->
                challenges += Challenge(
                    id = "challenge-trim-$currentMonth-$category",
                    category = category,
                    titleKey = "challenge_trim_category",
                    currentAmount = amount,
                    targetAmount = amount * 0.9,
                    percent = 10.0,
                )
            }

        // Challenge 2: a category with three or more separate entries this month is a habit worth noticing.
        current.groupingBy(Expense::category).eachCount()
            .filter { (category, count) -> count >= 3 && category != currentByCategory.maxByOrNull { it.value }?.key }
            .maxByOrNull { it.value }
            ?.let { (category, count) ->
                challenges += Challenge(
                    id = "challenge-habit-$currentMonth-$category",
                    category = category,
                    titleKey = "challenge_frequent_category",
                    currentAmount = currentByCategory[category] ?: 0.0,
                    targetAmount = count.toDouble(),
                    percent = 0.0,
                )
            }

        return challenges.take(2)
    }
}
