package com.example.foodfactcalories.data.repository

import android.util.Log
import com.example.foodfactcalories.data.mappers.toDomainBarcodeFoodItem
import com.example.foodfactcalories.data.mappers.toDomainFoodItem
import com.example.foodfactcalories.data.remote.OpenFoodFactsApi
import com.example.foodfactcalories.data.remote.SpoonacularApi
import com.example.foodfactcalories.domain.layer.FoodRepository
import com.example.foodfactcalories.domain.model.FoodItem

import com.example.foodfactcalories.domain.model.MainFoodItem
import kotlin.collections.emptyList
import kotlin.collections.set

class FoodRepositoryImpl(
    private val api: SpoonacularApi,
    private val barcodeApi: OpenFoodFactsApi
) : FoodRepository {

    private val cachedBarcodeProducts = mutableMapOf<String, FoodItem>()

    override suspend fun getFoodList(): List<MainFoodItem> {
        return try {
            // Вызываем наш обновленный метод. Передаем дефолтный запрос, например "apple"
            val response = api.getFoodList(query = "e", number = 30)


            // Магия flatMap: берем все категории (Рецепты, Продукты), вытаскиваем из них списки еды
            // и объединяем в один плоский список
            response.results.map { dto ->
                val imageUrl = "https://img.spoonacular.com/ingredients_250x250/${dto.image}"
                MainFoodItem(
                    id = dto.id,
                    name = dto.title,
                    imageUrl
                )
            }
        } catch (e: Exception) {
            e.printStackTrace() // Поможет увидеть ошибку в логах (Logcat), если сеть упадет
            emptyList()
        }
    }

    override suspend fun getFoodInfo(
        id: Int,
    ): FoodItem? {
        return try {
            val response = api.getFoodInfo(id=id, amount = 100, unit = "grams")

            response.toDomainFoodItem()
        }
        catch (e: Exception){
            e.printStackTrace()
            null
        }
    }

    override suspend fun getBarcodeFoodInfo(barcode: String): Result<Unit> {
        return try {
            val response = barcodeApi.getProductByBarcode(barcode)
            if (response.status == "success" && response.product != null) {
                cachedBarcodeProducts[barcode] = response.product.toDomainBarcodeFoodItem()
                Result.success(Unit)
            } else {
                Result.failure(NoSuchElementException("Товар не найден в базе"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getCachedProductByBarcode(barcode: String): FoodItem? {
        return cachedBarcodeProducts[barcode]
    }

}