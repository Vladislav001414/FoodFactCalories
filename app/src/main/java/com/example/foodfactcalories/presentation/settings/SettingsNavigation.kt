package com.example.foodfactcalories.presentation.settings

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

fun NavController.navigateToSettingsGraph(){
    this.navigate("settings")
}

fun NavGraphBuilder.settingsGraph(
    navController: NavController,
){
    composable("settings") {
        val viewModel: SettingsScreenVm = hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()
        when(val state = uiState){
            is SettingsScreenUiState.IsLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is SettingsScreenUiState.Success -> {
                SettingsScreen(
                    settings = state.settings ,
                    onSettingsChange = { settingsType ->
                        viewModel.updateSettings(settingsType)
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            is SettingsScreenUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(state.eResId))
                }
            }
        }
    }
}