package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.FoodDao
import com.example.foodfactcalories.data.local.dao.NutrientStatisticDao
import com.example.foodfactcalories.data.local.datastore.NutrientsDataStore
import com.example.foodfactcalories.data.local.datastore.SettingsDataStore
import com.example.foodfactcalories.data.local.entities.NutrientStatisticEntity
import com.example.foodfactcalories.data.mappers.toEnumOrDefault
import com.example.foodfactcalories.data.mappers.toMealTypeStatistic
import com.example.foodfactcalories.data.mappers.toTargetsDomain
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.MealTypeStatistic
import com.example.foodfactcalories.domain.model.NutrientStatistic
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.domain.repository.NutrientsStatisticRepository
import com.example.foodfactcalories.domain.util.SystemTimeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import java.time.LocalDate
import javax.inject.Inject
import kotlin.math.roundToInt

class NutrientStatisticRepositoryImpl @Inject constructor(
    val nutrientStatisticDao: NutrientStatisticDao,
    val foodDao: FoodDao,
    val timeProvider: SystemTimeProvider,
    val targetsDataStore: NutrientsDataStore,
    val settingsDataStore: SettingsDataStore
): NutrientsStatisticRepository {

    override fun getNutrientsStatistic(date: LocalDate): Flow<NutrientStatistic> {
        val observeNutrientsStatistic = nutrientStatisticDao.observeNutrientStatistic(date)
            .onStart {
                ensureStatisticExists(date)
            }
            .filterNotNull()
         return combine(
             foodDao.observeDiaryFoodToDate(date),
             observeNutrientsStatistic,
             settingsDataStore.unitFlow
        ) { foodList, targetsEntity, unit ->
            NutrientStatistic(
                id = targetsEntity.id,
                date = date,
                currentKcal = foodList.sumOf { it.kcal }.roundToInt(),
                currentProtein = foodList.sumOf { it.protein },
                currentFat = foodList.sumOf { it.fat },
                currentCarbohydrates = foodList.sumOf { it.carbohydrates },
                targetKcal = targetsEntity.targetKcal,
                targetProtein = targetsEntity.targetProtein,
                targetFat = targetsEntity.targetFat,
                targetCarbohydrates = targetsEntity.targetCarbohydrates,
                unit = unit.toEnumOrDefault(UnitSystem.METRIC)
            )
        }
    }

    override fun getMealTypeStatistic(date: LocalDate): Flow<MealTypeStatistic> {
        return foodDao.observeDiaryFoodToDate(date).map{ foodList ->
            MealTypeStatistic(
                breakfastKcal = foodList.toMealTypeStatistic(MealType.BREAKFAST),
                lunchKcal = foodList.toMealTypeStatistic(MealType.LUNCH),
                snacksKcal = foodList.toMealTypeStatistic(MealType.SNACK),
                dinnerKcal = foodList.toMealTypeStatistic(MealType.DINNER)
            )
        }
    }

    private suspend fun ensureStatisticExists(date: LocalDate) {
        val existing = nutrientStatisticDao.getNutrientStatistic(date)
        if (existing == null) {
            val currentTargets = targetsDataStore.targetsFlow.first().toTargetsDomain()

            nutrientStatisticDao.addNutrientStatistic(
                NutrientStatisticEntity(
                    date = date,
                    targetKcal = currentTargets.kcal,
                    targetProtein = currentTargets.protein,
                    targetFat = currentTargets.fat,
                    targetCarbohydrates = currentTargets.carbohydrates
                )
            )
        }
    }


}