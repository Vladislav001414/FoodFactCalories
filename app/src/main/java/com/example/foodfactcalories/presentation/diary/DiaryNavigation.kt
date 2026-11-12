package com.example.foodfactcalories.presentation.diary

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable


fun NavController.navigateToDairyGraph(){
    this.navigate("dairy")
}

fun NavGraphBuilder.dairyGraph(navController: NavController){
    composable("diary") {
        val viewModel: DiaryScreenVM = hiltViewModel()
        val stateText by viewModel.uiState.collectAsState()
        DiaryScreen(

            onAddFood = {
                navController.navigate("food")
            }
        )
    }
}