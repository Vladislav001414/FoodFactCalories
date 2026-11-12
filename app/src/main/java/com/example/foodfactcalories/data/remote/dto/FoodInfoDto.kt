package com.example.foodfactcalories.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FoodInformationResponseDto(
    @SerializedName("name") val name: String,
    @SerializedName("nutrition") val nutrition: FoodNutrientsList?
)

data class FoodNutrientsList(
    @SerializedName("nutrients") val nutrients: List<FoodNutrientInfo>,
    @SerializedName("weightPerServing") val weightPerServing: WeightInfo
)

data class FoodNutrientInfo(
    @SerializedName("name") val name: String,
    @SerializedName("amount") val amount: Double?,
    @SerializedName("unit") val unit: String?,
)

data class WeightInfo(
    @SerializedName("weight") val weight: Int?
)