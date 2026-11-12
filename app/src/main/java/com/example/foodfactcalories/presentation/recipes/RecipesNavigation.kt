package com.example.foodfactcalories.presentation.recipes

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.painterResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.foodfactcalories.R
import com.example.foodfactcalories.presentation.destination.SimpleDestinationScreen

fun NavController.navigateToRecipesGraph(){
    this.navigate("recipes")
}

fun NavGraphBuilder.recipesGraph(navController: NavController){
    composable("recipes") {
        val viewModel: RecipesScreenVM = hiltViewModel()
        val stateText by viewModel.uiState.collectAsState()
        RecipesScreen(
            onBack = { navController.popBackStack() },
            onCreate = { navController.navigate("create-recipe") }
        )
    }

    composable("create-recipe") {

        SimpleDestinationScreen(
            "Create recipe", "Add ingredients, set the recipe weight and save servings.",
            painterResource(R.drawable.round_restaurant_24),
            onBack = { navController.popBackStack() }
        )
    }
}