package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.ScannedFoodDao
import com.example.foodfactcalories.data.mappers.toMainFoodList
import com.example.foodfactcalories.data.mappers.toScannedFoodEntity
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.domain.model.ScannedFood
import com.example.foodfactcalories.domain.repository.ScannedFoodRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class ScannedFoodRepositoryImpl @Inject constructor(
    val scannedFoodDao: ScannedFoodDao
): ScannedFoodRepository {
    override suspend fun addScannedFood(scannedFood: ScannedFood) {
        val item = scannedFoodDao.getScannedFood(scannedFood.barcode)
        if(item == null){
            scannedFoodDao.addScannedFood(scannedFood.toScannedFoodEntity())
        }
    }

    override fun getScannedFoodList(): Flow<List<MainFoodItem>> {

        val foodList = scannedFoodDao.observeScannedFoodList().map{ list ->
            list.toMainFoodList()
        }
        return foodList
    }
}