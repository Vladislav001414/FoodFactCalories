package com.example.foodfactcalories.domain.model

import java.time.LocalDate
import java.time.LocalTime

data class WaterItem(
    val id: Int,
    val date: LocalDate,
    val time: LocalTime,
    val volume: Double
)
