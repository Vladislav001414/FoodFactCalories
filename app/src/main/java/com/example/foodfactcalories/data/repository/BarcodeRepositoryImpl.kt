package com.example.foodfactcalories.data.repository

import android.util.Log
import com.example.foodfactcalories.data.cache.SelectedFoodCache
import com.example.foodfactcalories.data.local.dao.ScannedFoodDao
import com.example.foodfactcalories.data.mappers.toDomainBarcodeFoodItem
import com.example.foodfactcalories.data.mappers.toFoodItem
import com.example.foodfactcalories.data.mappers.toScannedFood
import com.example.foodfactcalories.data.remote.OpenFoodFactsApi
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.domain.repository.BarcodeRepository
import jakarta.inject.Inject
import kotlinx.coroutines.CancellationException
import kotlin.collections.set

class BarcodeRepositoryImpl @Inject constructor(
    private val barcodeApi: OpenFoodFactsApi,
    private val scannedFoodDao: ScannedFoodDao
): BarcodeRepository {

    override suspend fun getBarcodeFoodInfo(barcode: String): Result<FoodItem> {

        return try {

            val item  = scannedFoodDao.getScannedFood(barcode)

            if (item != null) {
                Result.success(item.toFoodItem())
            }
            else {
                val response = barcodeApi.getProductByBarcode(barcode)
                Log.d("BarcodeRepositoryImpl", response.toString())
                if (response.status == "success" && response.product != null) {
                    val item = response.product.toDomainBarcodeFoodItem()
                    Result.success(item)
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