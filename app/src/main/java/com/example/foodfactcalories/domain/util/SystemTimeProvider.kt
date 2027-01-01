package com.example.foodfactcalories.domain.util

import javax.inject.Inject
import java.time.LocalDate
import java.time.LocalTime
import java.time.temporal.ChronoUnit

class SystemTimeProvider @Inject constructor() : TimeProvider {
    override fun currentDate(): LocalDate = LocalDate.now()

    override fun currentTime(): LocalTime = LocalTime.now().truncatedTo(ChronoUnit.MINUTES)
}