package com.masrofy.core.model

/** نموذج الشخص/العلامة المرتبطة بالمصاريف. */
data class PersonTag(
    val id: String,
    val name: String,
    val colorHex: String? = null,
    val note: String? = null,
    val createdAtEpochMillis: Long = System.currentTimeMillis(),
)
