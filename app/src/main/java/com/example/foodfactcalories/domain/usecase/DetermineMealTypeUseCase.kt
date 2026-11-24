package com.example.foodfactcalories.domain.usecase

import com.example.foodfactcalories.domain.model.MealType
import jakarta.inject.Inject
import java.time.LocalTime


class DetermineMealTypeUseCase@Inject constructor() {

    operator fun invoke(time: LocalTime = LocalTime.now()): MealType {
        val hour = time.hour
        return when (hour) {
            in 5..10 -> MealType.BREAKFAST
            in 11..15 -> MealType.LUNCH
            in 17..21 -> MealType.DINNER
            else -> MealType.SNACK
        }
    }
}