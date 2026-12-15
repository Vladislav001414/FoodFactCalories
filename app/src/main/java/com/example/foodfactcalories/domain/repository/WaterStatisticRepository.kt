package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.WaterStatistic
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface WaterStatisticRepository {
    fun observeStatisticDay(date: LocalDate): Flow<WaterStatistic>
}

