package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.MealTypeStatistic
import com.example.foodfactcalories.domain.model.NutrientStatistic
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

interface NutrientsStatisticRepository {


    fun getNutrientsStatistic(date: LocalDate): Flow<NutrientStatistic>

    fun getMealTypeStatistic(date: LocalDate): Flow<MealTypeStatistic>
}