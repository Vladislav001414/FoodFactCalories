package com.example.foodfactcalories.presentation.profile

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

fun NavController.navigateToProfileGraph(){
    this.navigate("profile")
}

fun NavGraphBuilder.profileGraph(navController: NavController){

    composable("profile") {

        val viewModel: ProfileScreenVM = hiltViewModel()
        val stateText by viewModel.uiState.collectAsState()
        ProfileScreen(
            onSettings = { navController.navigate("settings")
            }
        )
    }
}