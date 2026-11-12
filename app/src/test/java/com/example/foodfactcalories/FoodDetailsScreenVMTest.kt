package com.example.foodfactcalories

import androidx.lifecycle.ViewModel
import app.cash.turbine.test
import com.example.foodfactcalories.domain.layer.FoodRepository
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.presentation.food_detail.FoodDetailsScreenVM
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import okhttp3.Dispatcher
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

@OptIn(ExperimentalCoroutinesApi::class)
class FoodDetailsScreenVMTest {


    private val testDispatcher = UnconfinedTestDispatcher()
    private val repository: FoodRepository = mockk()
    private lateinit var viewModel: FoodDetailsScreenVM

    @Before
    fun setUp(){
        Dispatchers.setMain(testDispatcher)
        viewModel = FoodDetailsScreenVM(repository)

    }

    @After
    fun tearDown(){
        Dispatchers.resetMain()
    }

    @Test
    fun `when getFoodInfo is called, state updates with FoodItem from repository`() = runTest{
        val expectedFoodItem = mockk<FoodItem>()
        coEvery { repository.getFoodInfo(id = 42, category = "recipes") } returns expectedFoodItem

        viewModel.foodItem.test{
            assertNull(awaitItem())

            viewModel.getFoodInfo(id = 42, categorySegment = "recipes")

            assertEquals(expectedFoodItem, awaitItem())

        }

        coVerify(exactly = 1) { repository.getFoodInfo(42, "recipes") }
    }

}