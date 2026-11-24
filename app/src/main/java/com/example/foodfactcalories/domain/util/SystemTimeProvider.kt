package com.example.foodfactcalories.domain.util

import jakarta.inject.Inject
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun currentDate(): LocalDate = LocalDate.now()

    // Сразу обрезаем наносекунды, чтобы в БД лежали аккуратные "14:30:05"
    override fun currentTime(): LocalTime = LocalTime.now().truncatedTo(ChronoUnit.SECONDS)
}