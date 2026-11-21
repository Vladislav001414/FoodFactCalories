package com.example.foodfactcalories.presentation.food_detail

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument


fun NavController.navigateToFoodDetailsGraph(){
    this.navigate("food-details/{foodId}?imageUrl={imageUrl}")
}

fun NavGraphBuilder.foodDetailsGraph(navController: NavController){
    composable(
        route = "food-details/{foodId}?imageUrl={imageUrl}?type={type}?barcode={barcode}",
        arguments = listOf(
            navArgument("foodId") { type = NavType.IntType },
            navArgument("imageUrl") { type = NavType.StringType },
            navArgument("type") {type = NavType.StringType},
            navArgument("barcode") {type = NavType.StringType}
        )
    ) {
        val viewModel: FoodDetailsScreenVM = hiltViewModel()
        val foodItem by viewModel.foodItem.collectAsState()
        FoodDetailsScreen(
            foodItem,
            onBack = { navController.popBackStack() },
            onAdded = {
                navController.navigate("diary") { popUpTo("diary") { inclusive = false } }
            },
            onSliderValueChange = { weight ->
                viewModel.onSliderValueChange(weight)
            }
        )
    }
}