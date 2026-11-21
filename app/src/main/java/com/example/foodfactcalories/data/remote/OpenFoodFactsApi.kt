package com.example.foodfactcalories.data.remote

import com.example.foodfactcalories.data.remote.dto.BarcodeFoodDto
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenFoodFactsApi {
    @Headers("User-Agent: FoodFactCalories - Android - Version 1.0 - your_email@example.com")
    @GET("api/v3/product/{barcode}")
    suspend fun getProductByBarcode(
        @Path("barcode") barcode: String,
        @Query("fields") fields: String = "product_name,brands,image_front_url,nutriments"
    ): BarcodeFoodDto

}