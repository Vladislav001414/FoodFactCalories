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
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.presentation.food.navigateToFoodGraph
import com.example.foodfactcalories.presentation.food_detail.navigateToFoodDetail


@kotlinx.serialization.Serializable
data object DiaryRoute


fun NavController.navigateToDairyGraph(){
    this.navigate(DiaryRoute)
}

fun NavGraphBuilder.dairyGraph(navController: NavController){
    composable<DiaryRoute>() {
        val viewModel: DiaryScreenVM = hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()


        when(val state = uiState){
            is DiaryScreenUiState.IsLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is DiaryScreenUiState.Success -> {
                DiaryScreen(
                    state.foodList,
                    state.nutrientStatistic,
                    state.mealTypeStatistic,
                    onAddFood = { mealType, date ->
                        viewModel.selectCurrentMeal(mealType)
                        navController.navigateToFoodGraph(date, mealType)
                    },
                    onEditFood = { id ->
                        navController.navigateToFoodDetail(payload = SelectedFoodPayload.DiaryEditFood(id))
                    },
                    onDeleteFood = { id ->
                        viewModel.onDeleteFood(id)
                    },
                    onDateSelected = { date ->
                        viewModel.onDateSelected(date)
                    }
                )
            }
            is DiaryScreenUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(state.resId))
                }
            }
        }
    }
}