package com.example.foodfactcalories

import com.example.foodfactcalories.data.remote.SpoonacularApi
import com.example.foodfactcalories.data.remote.dto.FoodCategoryDto
import com.example.foodfactcalories.data.remote.dto.SpoonacularRecipeDto
import com.example.foodfactcalories.data.remote.dto.SpoonacularSearchResponse
import com.example.foodfactcalories.data.repository.FoodRepositoryImpl
import com.example.foodfactcalories.domain.model.FoodCategory
import com.example.foodfactcalories.domain.model.MainFoodItem
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import java.io.IOException
import kotlin.test.assertEquals
import kotlin.test.assertTrue


class GetFoodListTest {

    private val api: SpoonacularApi = mockk()

    private lateinit var repository: FoodRepositoryImpl

    @Before
    fun setUp(){
        repository = FoodRepositoryImpl(api)
    }

    @Test
    fun `getFoodList return mapped FoodList when api call is successful`() = runTest {

        val fakeDto = SpoonacularSearchResponse(
            searchResults = listOf(
                FoodCategoryDto(
                    category = "Recipes",
                    results = listOf(
                SpoonacularRecipeDto(
                    id = 1, "Cake"
                )
                    )
                ),
                FoodCategoryDto(
                    "Products",
                    results = listOf(
                        SpoonacularRecipeDto(
                            id = 2, "Apple"
                        ),
                        SpoonacularRecipeDto(
                            id = 3, "Banana"
                        )
                    )
                )
            )
        )

        coEvery { api.getFoodList(query = "apple", number = 15) } returns fakeDto

        val result = repository.getFoodList()

        assertEquals(listOf(
            MainFoodItem(
                id = 1,
                name = "Cake",
                category = FoodCategory.RECIPE
            ),
            MainFoodItem(
                id = 2,
                name = "Apple",
                category = FoodCategory.PRODUCT
            ),
            MainFoodItem(
                id = 3,
                name = "Banana",
                category = FoodCategory.PRODUCT
            )
        ), result)
    }
    @Test
    fun `getFoodList return empty list when get IOExceptions`() = runTest{
        coEvery { api.getFoodList(any(), any()) } throws IOException("No Internet")

        val result = repository.getFoodList()

        assertTrue(result.isEmpty())
    }
}