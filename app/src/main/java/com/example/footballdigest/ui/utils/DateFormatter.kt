package com.example.footballdigest.ui.utils

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFormatter = DateTimeFormatter
    .ofPattern("d MMM, HH:mm", Locale("ru"))
    .withZone(ZoneId.systemDefault())

fun formatMatchDate(utcDate: String): String {
    return try {
        val instant = Instant.parse(utcDate)
        dateFormatter.format(instant)
    } catch (e: Exception) {
        utcDate
    }
}