package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.mappers.toDomainFoodItem
import com.example.foodfactcalories.data.remote.SpoonacularApi
import com.example.foodfactcalories.domain.layer.FoodRepository
import com.example.foodfactcalories.domain.model.FoodCategory
import com.example.foodfactcalories.domain.model.FoodItem

import com.example.foodfactcalories.domain.model.MainFoodItem
import javax.annotation.meta.When
import kotlin.collections.emptyList

class FoodRepositoryImpl(
    private val api: SpoonacularApi
) : FoodRepository {

    override suspend fun getFoodList(): List<MainFoodItem> {
        return try {
            // Вызываем наш обновленный метод. Передаем дефолтный запрос, например "apple"
            val response = api.getFoodList(query = "apple", number = 15)

            // Магия flatMap: берем все категории (Рецепты, Продукты), вытаскиваем из них списки еды
            // и объединяем в один плоский список
            response.searchResults.flatMap { category ->
                category.results.map { dto ->


                    MainFoodItem(
                        id = dto.id,
                        name = dto.title,
                        category = FoodCategory.fromServerString(category.category),

                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace() // Поможет увидеть ошибку в логах (Logcat), если сеть упадет
            emptyList()
        }
    }

    override suspend fun getFoodInfo(
        id: Int,
        category: String
    ): FoodItem? {
        return try {
            val response = api.getFoodInfo(id=id, categorySegment = category)

            response.toDomainFoodItem()
        }
        catch (e: Exception){
            e.printStackTrace()
            null
        }
    }
}