package com.example.foodfactcalories.data.cache

import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SelectedFoodCache @Inject constructor() {

    private var cachedPayload: SelectedFoodPayload? = null
    private var cachedMealType: MealType? = null

    fun save(payload: SelectedFoodPayload) {
        cachedPayload = payload
    }

    fun saveMealType(mealType: MealType){
        cachedMealType = mealType
    }
    fun getMealType(): MealType? = cachedMealType

    fun get(): SelectedFoodPayload? = cachedPayload

    fun clear() {
        cachedPayload = null
    }
}
