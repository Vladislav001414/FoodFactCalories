package com.example.foodfactcalories.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import com.example.foodfactcalories.data.local.entities.NutrientStatisticEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate


@Dao
interface NutrientStatisticDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addNutrientStatistic(nutrientStatistic: NutrientStatisticEntity)

    @Query("UPDATE nutrientStatistic SET targetKcal = :targetKcal, targetProtein = :targetProtein, targetFat = :targetFat, targetCarbohydrates = :targetCarbohydrates WHERE date = :date")
    suspend fun updateTargetNutrients(date: LocalDate, targetKcal: Int, targetProtein: Double, targetFat: Double, targetCarbohydrates: Double)


    @Query("SELECT * FROM nutrientStatistic WHERE date = :date LIMIT 1")
    suspend fun getNutrientStatistic(date: LocalDate) : NutrientStatisticEntity?

    @Query("SELECT * FROM nutrientStatistic WHERE date = :date LIMIT 1")
    fun observeNutrientStatistic(date: LocalDate) : Flow<NutrientStatisticEntity?>

}