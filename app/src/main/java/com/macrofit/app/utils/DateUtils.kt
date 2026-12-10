package com.macrofit.app.utils

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val timeFormatter = DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault())
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy · h:mm a", Locale.getDefault())

    fun formatScanTimestamp(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        val zoned = Instant.ofEpochMilli(epochMillis).atZone(zoneId)
        val today = LocalDate.now(zoneId)
        return when (zoned.toLocalDate()) {
            today -> "Today · ${zoned.format(timeFormatter)}"
            today.minusDays(1) -> "Yesterday · ${zoned.format(timeFormatter)}"
            else -> zoned.format(dateTimeFormatter)
        }
    }

    fun formatFullDateTime(epochMillis: Long, zoneId: ZoneId = ZoneId.systemDefault()): String {
        return Instant.ofEpochMilli(epochMillis).atZone(zoneId).format(dateTimeFormatter)
    }
}
