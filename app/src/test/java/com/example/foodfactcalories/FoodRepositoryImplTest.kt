package com.example.foodfactcalories

import com.example.foodfactcalories.data.remote.SpoonacularApi
import com.example.foodfactcalories.data.remote.dto.FoodInformationResponseDto
import com.example.foodfactcalories.data.remote.dto.FoodNutrientInfo
import com.example.foodfactcalories.data.remote.dto.FoodNutrientsList
import com.example.foodfactcalories.data.repository.FoodRepositoryImpl
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okio.IOException
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class FoodRepositoryImplTest {
    private val api: SpoonacularApi = mockk()
    private lateinit var repository: FoodRepositoryImpl

    @Before
    fun setUp(){
        repository = FoodRepositoryImpl(api)
    }

    @Test
    fun `getFoodInfo returns mapped FoodItem when api call is successful`() = runTest {
        val fakeDto = FoodInformationResponseDto(
            name = "Apple",
            nutrition = FoodNutrientsList(
                nutrients = listOf(
                    FoodNutrientInfo(name = "Calories", amount = 52.0, unit = "kcal")
                )

            )
        )
        coEvery { api.getFoodInfo(categorySegment = "ingredients", id = 1) } returns fakeDto

        val result = repository.getFoodInfo(id=1, category = "ingredients")


        assertNotNull(result)
        assertEquals("Apple", result?.title)
    }

    @Test
    fun `getFoodInfo returns null when api throws an exception`() = runTest {
        coEvery { api.getFoodInfo(any(), any()) } throws IOException("No Internet")
        val result = repository.getFoodInfo(id = 1, category = "Ingredients")

        assertNull(result)
    }
}