package com.example.foodfactcalories.presentation.food

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.foodfactcalories.R
import com.example.foodfactcalories.presentation.destination.SimpleDestinationScreen


fun NavController.navigateToFoodGraph(){
    this.navigate("food")
}

fun NavGraphBuilder.foodGraph(navController: NavController){

    composable("food") {
        val viewModel: FoodScreenVM = hiltViewModel()
        val foodList by viewModel.foodList.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()

        FoodScreen(
            foodList = foodList,
            isLoading = isLoading,
            onOpenFood = {
                id, categorySegment ->
                navController.navigate("food-details/$id?category=$categorySegment")
            },
            onScan = { navController.navigate("scanner") },
            onRecipes = { navController.navigate("recipes") }
        )
    }


    composable("scanner") {
        SimpleDestinationScreen(
            "Barcode scanner",
            "Camera-based barcode scanning will be connected here.",
            painterResource(R.drawable.round_qr_code_scanner_24),
            onBack = { navController.popBackStack() }
        )
    }

}