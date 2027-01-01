package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.ScannedFoodDao
import com.example.foodfactcalories.data.local.datastore.SettingsDataStore
import com.example.foodfactcalories.data.mappers.toEnumOrDefault
import com.example.foodfactcalories.data.mappers.toFoodItem
import com.example.foodfactcalories.data.mappers.toScannedFoodEntity
import com.example.foodfactcalories.data.remote.OpenFoodFactsApi
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.domain.repository.BarcodeRepository
import javax.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

class BarcodeRepositoryImpl @Inject constructor(
    private val barcodeApi: OpenFoodFactsApi,
    private val scannedFoodDao: ScannedFoodDao,
    private val settingsDataStore: SettingsDataStore
): BarcodeRepository {

    override suspend fun getBarcodeFoodInfo(barcode: String): Result<FoodItem> {
        return try {

            val item  = scannedFoodDao.getScannedFood(barcode)

            if (item != null) {
                Result.success(item.toFoodItem())
            }
            else {
                val response = barcodeApi.getProductByBarcode(barcode)
                if (response.status == "success" && response.product != null) {
                    val entity = response.product.toScannedFoodEntity(barcode)
                    scannedFoodDao.addScannedFood(entity)
                    val item = scannedFoodDao.getScannedFood(barcode)
                    Result.success(item!!.toFoodItem())
                } else {
                    Result.failure(NoSuchElementException("Товар не найден в базе"))
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}