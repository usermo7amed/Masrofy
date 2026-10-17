package com.masrofy.core.util

object InputNormalization {
    private const val ARABIC_DIGITS = "٠١٢٣٤٥٦٧٨٩"

    fun normalizeNumberInput(value: String): String {
        val converted = buildString(value.length) {
            value.forEach { char ->
                val index = ARABIC_DIGITS.indexOf(char)
                append(if (index >= 0) index else char)
            }
        }

        var result = converted.replace(Regex("[^0-9.,،-]"), "")
        result = result.replace(',', '.').replace('،', '.')
        // Keep only the last decimal separator if multiple exist
        val lastIndex = result.lastIndexOf('.')
        if (lastIndex != -1) {
            result = result.substring(0, lastIndex).replace(".", "") + "." + result.substring(lastIndex + 1)
        }
        return result
    }
}

fun String.toNormalizedDouble(): Double? =
    InputNormalization.normalizeNumberInput(this).toDoubleOrNull()

