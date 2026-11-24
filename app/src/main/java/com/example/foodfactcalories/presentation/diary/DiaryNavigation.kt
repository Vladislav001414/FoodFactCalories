package com.example.foodfactcalories.presentation.diary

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


fun NavController.navigateToDairyGraph(){
    this.navigate("dairy")
}

fun NavGraphBuilder.dairyGraph(navController: NavController){
    composable("diary") {
        val viewModel: DiaryScreenVM = hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()


        when(val state = uiState){
            is DiaryScannerUiState.IsLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is DiaryScannerUiState.Success -> {
                DiaryScreen(
                    state.foodsList,
                    onAddFood = { mealType ->
                        viewModel.selectCurrentMeal(mealType)
                        navController.navigate("food")
                    }
                )
            }
            is DiaryScannerUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(state.resId))
                }
            }
        }
    }
}