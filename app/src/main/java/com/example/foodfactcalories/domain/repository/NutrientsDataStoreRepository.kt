package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.TargetsNutrients
import kotlinx.coroutines.flow.Flow

interface NutrientsDataStoreRepository {

    suspend fun saveTargetNutrients(targetsNutrients: TargetsNutrients)

    fun getTargetNutrients(): Flow<TargetsNutrients>
}