package com.example.foodfactcalories.data.remote.dto

import com.google.gson.annotations.SerializedName

// 1. Самый верхний уровень JSON (виден на вашем скриншоте)
data class SpoonacularSearchResponse(
    @SerializedName("searchResults") val searchResults: List<FoodCategoryDto>
)

// 2. Блок категории (например, "Recipes" или "Products")
data class FoodCategoryDto(
    @SerializedName("name") val category: String, // Название категории
    @SerializedName("results") val results: List<SpoonacularRecipeDto> // Вот тут лежат сами продукты!
)

// 3. Описание самого продукта внутри этой категории
data class SpoonacularRecipeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val title: String, // Обратите внимание: этот эндпоинт возвращает "name", а не "title"!
)




