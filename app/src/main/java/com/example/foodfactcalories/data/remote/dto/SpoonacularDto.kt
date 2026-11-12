package com.example.foodfactcalories.data.remote.dto

import android.media.Image
import com.google.gson.annotations.SerializedName

data class SpoonacularSearchResponse(
    @SerializedName("results") val results: List<SpoonacularRecipeDto> // Вот тут лежат сами продукты!
)

// 3. Описание самого продукта внутри этой категории
data class SpoonacularRecipeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val title: String,
    @SerializedName("image") val image: String// Обратите внимание: этот эндпоинт возвращает "name", а не "title"!
)




