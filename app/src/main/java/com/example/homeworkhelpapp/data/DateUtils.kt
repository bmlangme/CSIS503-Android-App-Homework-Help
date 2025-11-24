package com.example.homeworkhelpapp

import java.time.LocalDate

// Parse "M/D/Y" into LocalDate, or null if invalid.
fun parseDateInput(input: String): LocalDate? {
    val parts = input.trim().split("/")
    if (parts.size != 3) return null

    return try {
        val month = parts[0].toInt()
        val day = parts[1].toInt()
        val year = parts[2].toInt()
        LocalDate.of(year, month, day)
    } catch (e: Exception) {
        null
    }
}

// Turn LocalDate into "M/D/Y" string format.
fun formatDateDisplay(date: LocalDate): String =
    "${date.monthValue}/${date.dayOfMonth}/${date.year}"
