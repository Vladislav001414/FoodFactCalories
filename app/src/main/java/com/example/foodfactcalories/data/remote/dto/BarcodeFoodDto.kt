package com.example.foodfactcalories.data.remote.dto

import com.google.gson.annotations.SerializedName

data class BarcodeFoodDto(
    val code: String? = null,
    val status: String? = null,
    val product: BarcodeFoodInfo? = null
)


data class BarcodeFoodInfo(
    @SerializedName("product_name")
    val productName: String? = null,
    val brands: String? = null,
    @SerializedName("image_front_url")
    val imageFrontUrl: String? = null,
    val nutriments: BarcodeFoodNutriments? = null
)


data class BarcodeFoodNutriments(
    @SerializedName("energy-kcal_100g")
    val calories100g: Double? = null,
    @SerializedName("proteins_100g")
    val proteins100g: Double? = null,
    @SerializedName("fat_100g")
    val fat100g: Double? = null,
    @SerializedName("carbohydrates_100g")
    val carbs100g: Double? = null
)
