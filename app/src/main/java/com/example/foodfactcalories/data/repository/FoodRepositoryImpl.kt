package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.dao.CachedProductDao
import com.example.foodfactcalories.data.local.datastore.SettingsDataStore
import com.example.foodfactcalories.data.local.entities.CachedProductEntity
import com.example.foodfactcalories.data.mappers.toCachedNutrientsEntity
import com.example.foodfactcalories.data.mappers.toCachedProductEntity
import com.example.foodfactcalories.data.mappers.toDomainFoodItem
import com.example.foodfactcalories.data.mappers.toEnumOrDefault
import com.example.foodfactcalories.data.mappers.toMainFoodItemList
import com.example.foodfactcalories.data.remote.SpoonacularApi
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MainFoodItem
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.domain.repository.FoodRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlin.coroutines.cancellation.CancellationException

class FoodRepositoryImpl(
    private val api: SpoonacularApi,
    private val cachedProductDao: CachedProductDao,
    private val settingsDataStore: SettingsDataStore
) : FoodRepository {
    override fun getFoodList(): Flow<List<MainFoodItem>> {

        return cachedProductDao.getCachedProducts()
         .onStart {
             if (cachedProductDao.getProductsCount() == 0) {
                 fetchInitialProducts()
             }
         }
         .map { list ->
             list.toMainFoodItemList()
         }
    }

    private suspend fun fetchInitialProducts() = coroutineScope {
        val letters = listOf("e", "a", "o")

        val allItems = letters
            .map { query ->
                async {
                    runCatching {
                        getProductFromApi(query = query, number = 100)
                    }.getOrDefault(emptyList())
                }
            }
            .awaitAll()
            .flatten()

        if (allItems.isNotEmpty()) {
            cachedProductDao.insertProducts(allItems)
        }
    }

    suspend fun getProductFromApi(query: String, number: Int): List<CachedProductEntity>{
        val response = api.getFoodList(query = query, number = number)
        return response.toCachedProductEntity()

    }


    override suspend fun searchAndCacheFromApi(query: String) {
        val cleanQuery = query.trim()
        if (cleanQuery.isEmpty()) return

        val remoteItems = getProductFromApi(
            query = cleanQuery,
            number = 100,
        )
        if (remoteItems.isNotEmpty()) {
            cachedProductDao.insertProducts(remoteItems)
        }
    }
    override suspend fun getFoodInfo(id: Int): Result<FoodItem> {
        return try {
            val productItem = cachedProductDao.getProductWithNutrients(id)
            val foodItem = productItem?.toDomainFoodItem() ?: run {
                val response = api.getFoodInfo(id = id, amount = 100, unit = "grams")
                cachedProductDao.insertNutrients(response.toCachedNutrientsEntity(id))
                response.toDomainFoodItem()
            }
            Result.success(foodItem)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}