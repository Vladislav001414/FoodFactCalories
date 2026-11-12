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
    this.navigate("food-details/{foodId}?category={category}")
}

fun NavGraphBuilder.foodDetailsGraph(navController: NavController){
    composable(
        route = "food-details/{foodId}?category={category}",
        arguments = listOf(
            navArgument("foodId") { type = NavType.IntType },
            navArgument("category") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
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
                viewModel.equalsNutrients(weight)
            }
        )
    }
}