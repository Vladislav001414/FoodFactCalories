package com.example.foodfactcalories.presentation.diary

import androidx.compose.runtime.Immutable
import java.time.DayOfWeek
import java.time.LocalDate

private val DayOfWeek.shortLetter: String
    get() = when (this) {
        DayOfWeek.MONDAY -> "M"
        DayOfWeek.TUESDAY -> "T"
        DayOfWeek.WEDNESDAY -> "W"
        DayOfWeek.THURSDAY -> "T"
        DayOfWeek.FRIDAY -> "F"
        DayOfWeek.SATURDAY -> "S"
        DayOfWeek.SUNDAY -> "S"
    }

@Immutable
data class DiaryDayUi(
    val date: LocalDate,
    val label: String,
)

fun recentDays(count: Int = 7): List<DiaryDayUi> {
    val today = LocalDate.now()
    return (count - 1 downTo 0).map { offset ->
        val date = today.minusDays(offset.toLong())
        DiaryDayUi(
            date = date,
            label = "${date.dayOfWeek.shortLetter}\n${date.dayOfMonth}",
        )
    }
}
