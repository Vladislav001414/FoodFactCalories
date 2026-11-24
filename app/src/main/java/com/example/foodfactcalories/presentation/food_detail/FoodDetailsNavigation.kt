package com.example.foodfactcalories.presentation.food_detail

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument


fun NavController.navigateToFoodDetailsGraph(){
    this.navigate("food-details/{foodId}?imageUrl={imageUrl}")
}

fun NavGraphBuilder.foodDetailsGraph(navController: NavController) {
    composable(
        route = "food-details/{type}", // Заменил лишние '?' на '&' для корректного query-параметра
        arguments = listOf(
            navArgument("type") { type = NavType.StringType },
        )
    ) {
        val viewModel: FoodDetailsScreenVM = hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()

        when (val state = uiState) {
//            is FoodDetailsUiState.Loading -> {
//                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
//                    CircularProgressIndicator()
//                }
//            }
            is FoodDetailsUiState.Success -> {
                FoodDetailsScreen(
                    foodItem = state.currentFood, // Передаем готовый объект (не null!)
                    onBack = { navController.popBackStack() },
                    onAdded = {
                        viewModel.addFoodToDiary()
                        navController.navigate("diary") { popUpTo("diary") { inclusive = false } }
                    },
                    onSliderValueChange = { weight ->
                        viewModel.onSliderValueChange(weight)
                    }
                )
            }
            is FoodDetailsUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = state.message)
                }
            }
        }
    }
}