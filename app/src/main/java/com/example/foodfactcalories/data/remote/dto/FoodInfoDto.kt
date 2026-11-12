package com.example.foodfactcalories.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FoodInformationResponseDto(
    @SerializedName("title") val name: String,
    @SerializedName("nutrition") val nutrition: FoodNutrientsList?
)

data class FoodNutrientsList(
    @SerializedName("nutrients") val nutrients: List<FoodNutrientInfo>,
    @SerializedName("caloricBreakdown") val percentNutrients: PercentNutrientsInfo
)

data class FoodNutrientInfo(
    @SerializedName("name") val name: String,
    @SerializedName("amount") val amount: Double?,
    @SerializedName("unit") val unit: String?,
)

data class PercentNutrientsInfo(
    @SerializedName("percentProtein") val percentProtein: Double?,
    @SerializedName("percentFat") val percentFat: Double?,
    @SerializedName("percentCarbs") val percentCarbs: Double?
)