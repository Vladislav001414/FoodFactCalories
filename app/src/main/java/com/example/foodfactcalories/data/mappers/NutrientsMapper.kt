package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.datastore.NutrientTargetsPrefs
import com.example.foodfactcalories.domain.model.TargetsNutrients
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

fun TargetsNutrients.toNutrientPrefs(): NutrientTargetsPrefs {
    val nutrientTargetsPrefs = NutrientTargetsPrefs(
        kcal = this.kcal,
        protein = this.protein,
        fat = this.fat,
        carbohydrates = this.carbohydrates
    )

    return nutrientTargetsPrefs
}

fun Flow<NutrientTargetsPrefs>.toTargetsDomain(): Flow<TargetsNutrients>{

    val targetsNutrients = this.map { item ->
        TargetsNutrients(
            kcal = item.kcal ?: 2000,
            protein = item.protein ?: 150.0,
            fat = item.fat ?: 65.0,
            carbohydrates = item.carbohydrates ?: 250.0
        )
    }
    return targetsNutrients
}
fun NutrientTargetsPrefs.toTargetsDomain(): TargetsNutrients{
    val targetsNutrients = TargetsNutrients(
        kcal = this.kcal ?: 2000,
        protein = this.protein ?: 150.0,
        fat = this.fat ?: 65.0,
        carbohydrates = this.carbohydrates ?: 250.0
    )
    return targetsNutrients
}