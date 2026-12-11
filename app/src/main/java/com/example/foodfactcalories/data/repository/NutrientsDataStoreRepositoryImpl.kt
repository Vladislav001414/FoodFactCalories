package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.NutrientStatisticDao
import com.example.foodfactcalories.data.local.datastore.NutrientsDataStore
import com.example.foodfactcalories.data.mappers.toNutrientPrefs
import com.example.foodfactcalories.data.mappers.toTargetsDomain
import com.example.foodfactcalories.domain.model.TargetsNutrients
import com.example.foodfactcalories.domain.repository.NutrientsDataStoreRepository
import com.example.foodfactcalories.domain.util.SystemTimeProvider
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class NutrientsDataStoreRepositoryImpl @Inject constructor(
    val nutrientsDataStore: NutrientsDataStore,
    val nutrientStatisticDao: NutrientStatisticDao,
    val timeProvider: SystemTimeProvider
): NutrientsDataStoreRepository {
    override suspend fun saveTargetNutrients(targetsNutrients: TargetsNutrients) {

        val date  = timeProvider.currentDate()
        nutrientsDataStore.saveTargets(targetsNutrients.toNutrientPrefs())
        nutrientStatisticDao.updateTargetNutrients(
            date = date,
            targetKcal = targetsNutrients.kcal,
            targetProtein = targetsNutrients.protein,
            targetFat = targetsNutrients.fat,
            targetCarbohydrates = targetsNutrients.carbohydrates
        )
    }

    override fun getTargetNutrients(): Flow<TargetsNutrients> {
        val result = nutrientsDataStore.targetsFlow.toTargetsDomain()

        return result
    }
}