package com.example.foodfactcalories.data.remote.dto

import com.google.gson.annotations.SerializedName

data class SpoonacularSearchResponse(
    @SerializedName("results") val results: List<SpoonacularRecipeDto>
)

data class SpoonacularRecipeDto(
    @SerializedName("id") val id: Int,
    @SerializedName("name") val title: String,
    @SerializedName("image") val image: String
)




