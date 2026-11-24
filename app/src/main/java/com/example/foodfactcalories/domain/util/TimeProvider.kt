package com.example.foodfactcalories.domain.util

import java.time.LocalDate
import java.time.LocalTime

interface TimeProvider {
    fun currentDate(): LocalDate
    fun currentTime(): LocalTime
}
