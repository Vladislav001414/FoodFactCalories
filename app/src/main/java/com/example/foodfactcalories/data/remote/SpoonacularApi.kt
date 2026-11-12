package com.example.foodfactcalories.data.remote

import android.util.Log
import com.example.foodfactcalories.data.remote.dto.FoodInformationResponseDto
import com.example.foodfactcalories.data.remote.dto.SpoonacularSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.time.temporal.TemporalAmount

interface SpoonacularApi {

    // В точности как на вашем скриншоте: food/search
    @GET("food/ingredients/search")
    suspend fun getFoodList(
        @Query("query") query: String = "e", // Добавляем обязательный параметр поиска со скриншота
        @Query("number") number: Int = 30
    ): SpoonacularSearchResponse
    @GET("food/ingredients/{id}/information")
    suspend fun getFoodInfo(
        @Path("id") id: Int = 0,
        @Query("amount") amount: Int = 100,
        @Query("unit") unit: String = "grams",
    ): FoodInformationResponseDto
}

