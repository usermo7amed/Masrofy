package com.masrofy.core.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

object ExpenseDateInput {
    private val formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd")
        .withResolverStyle(ResolverStyle.STRICT)

    fun isValidPastOrToday(value: String, today: LocalDate = LocalDate.now()): Boolean {
        if (value.isBlank()) return true
        val date = parse(value) ?: return false
        return !date.isAfter(today)
    }

    fun parse(value: String): LocalDate? = runCatching {
        LocalDate.parse(value, formatter)
    }.getOrNull()

    fun toInstant(value: String, zoneId: ZoneId = ZoneId.systemDefault()): java.time.Instant? {
        val date = parse(value) ?: return null
        return LocalDateTime.of(date, java.time.LocalTime.NOON)
            .atZone(zoneId)
            .toInstant()
    }

    fun todayKey(zoneId: ZoneId = ZoneId.systemDefault()): String =
        LocalDate.now(zoneId).format(formatter)
}
