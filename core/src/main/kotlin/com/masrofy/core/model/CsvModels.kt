package com.masrofy.core.model

/** نماذج CSV والقوالب المخصصة. */

enum class WeeklyCsvColumn {
    DATE,
    CATEGORY,
    AMOUNT,
    NOTE,
    PERSON,
    TAG,
}

data class CsvTemplate(
    val id: String,
    val name: String,
    val columns: List<WeeklyCsvColumn>,
)
