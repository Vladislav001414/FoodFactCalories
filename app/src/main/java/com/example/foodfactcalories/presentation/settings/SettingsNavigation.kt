package com.example.foodfactcalories.presentation.settings

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

fun NavController.navigateToSettingsGraph(){
    this.navigate("settings")
}

fun NavGraphBuilder.settingsGraph(
    navController: NavController,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit
){
    composable("settings") {
        val viewModel: SettingsScreenVm = hiltViewModel()
        val stateText by viewModel.uiState.collectAsState()
        SettingsScreen(
            darkTheme = darkTheme,
            onThemeChange = onThemeChange,
            onBack = { navController.popBackStack() }
        )
    }
}