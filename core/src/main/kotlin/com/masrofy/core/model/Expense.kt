package com.masrofy.core.model

/** نماذج المصاريف الأساسية. */

enum class HistoryDateFilter {
    ALL,
    TODAY,
    WEEK,
    MONTH,
    CUSTOM,
}

data class Expense(
    val id: String,
    val amount: Double,
    val category: String,
    val note: String? = null,
    val createdAt: java.time.Instant,
    /** True only when this expense was applied to the active available-balance session. */
    val balanceApplied: Boolean,
    val personId: String? = null,
)
