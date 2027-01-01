package com.example.foodfactcalories

import com.example.foodfactcalories.data.local.dao.CachedProductDao
import com.example.foodfactcalories.data.local.datastore.SettingsDataStore
import com.example.foodfactcalories.data.remote.SpoonacularApi
import com.example.foodfactcalories.data.remote.dto.FoodInformationResponseDto
import com.example.foodfactcalories.data.remote.dto.FoodNutrientInfo
import com.example.foodfactcalories.data.remote.dto.FoodNutrientsList
import com.example.foodfactcalories.data.remote.dto.WeightInfo
import com.example.foodfactcalories.data.repository.FoodRepositoryImpl
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

class FoodRepositoryImplTest {
    private val api: SpoonacularApi = mockk()
    private val cachedProductDao: CachedProductDao = mockk(relaxed = true)
    private val settingsDataStore: SettingsDataStore = mockk(relaxed = true)
    private lateinit var repository: FoodRepositoryImpl

    @Before
    fun setUp() {
        coEvery { cachedProductDao.getProductWithNutrients(any()) } returns null

        repository = FoodRepositoryImpl(api, cachedProductDao, settingsDataStore)
    }

    @Test
    fun `getFoodInfo returns mapped FoodItem when api call is successful`() = runTest {
        val fakeDto = FoodInformationResponseDto(
            name = "Apple",
            nutrition = FoodNutrientsList(
                nutrients = listOf(
                    FoodNutrientInfo(name = "Calories", amount = 52.0, unit = "kcal")
                ),
                weightPerServing = WeightInfo(100)
            )
        )
        coEvery { api.getFoodInfo(id = 1, amount = 100, unit = "grams") } returns fakeDto

        val result = repository.getFoodInfo(id = 1)

        assertTrue(result.isSuccess)
        val foodItem = result.getOrNull()
        assertEquals("Apple", foodItem?.title)
        assertEquals(52.0, foodItem?.calories)
    }

    @Test
    fun `getFoodInfo returns failure when api throws an exception`() = runTest {
        coEvery { api.getFoodInfo(any(), any(), any()) } throws IOException("No Internet")

        val result = repository.getFoodInfo(id = 1)

        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is IOException)
    }
}
