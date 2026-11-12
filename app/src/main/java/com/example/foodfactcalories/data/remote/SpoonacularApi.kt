package com.example.foodfactcalories.data.remote

import android.util.Log
import com.example.foodfactcalories.data.remote.dto.FoodInformationResponseDto
import com.example.foodfactcalories.data.remote.dto.SpoonacularSearchResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface SpoonacularApi {

    // В точности как на вашем скриншоте: food/search
    @GET("food/search")
    suspend fun getFoodList(
        @Query("query") query: String = "apple", // Добавляем обязательный параметр поиска со скриншота
        @Query("number") number: Int = 15
    ): SpoonacularSearchResponse
    @GET("{category}/{id}")
    suspend fun getFoodInfo(
        @Path(value = "category", encoded = true) categorySegment: String,
        @Path("id") id: Int = 0
    ): FoodInformationResponseDto
}

