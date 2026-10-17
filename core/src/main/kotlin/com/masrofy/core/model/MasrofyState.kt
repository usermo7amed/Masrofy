package com.masrofy.core.model

import kotlinx.collections.immutable.ImmutableList
import kotlinx.collections.immutable.persistentListOf

/** الحالة الكاملة للتطبيق — الجذر الوحيد للحقيقة (Single Source of Truth). */
data class MasrofyState(
    val version: Int = 1,
    val expenses: ImmutableList<Expense>,
    val categories: ImmutableList<String>,
    val settings: AppSettings,
    val personTags: ImmutableList<PersonTag> = persistentListOf(),
) {
    init {
        require(version == 1) { "Unsupported state version: $version" }
    }
}
