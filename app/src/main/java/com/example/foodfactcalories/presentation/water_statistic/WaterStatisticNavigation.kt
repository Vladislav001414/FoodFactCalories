package com.example.foodfactcalories.presentation.water_statistic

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
import com.example.foodfactcalories.presentation.diary.DiaryScreen
import com.example.foodfactcalories.presentation.diary.DiaryScreenUiState
import com.example.foodfactcalories.presentation.food.navigateToFoodGraph
import com.example.foodfactcalories.presentation.food_detail.navigateToFoodDetail
import kotlinx.serialization.Serializable


@Serializable
data object WaterStatisticsRoute

fun NavController.navigateToStatisticGraph(){
    this.navigate(WaterStatisticsRoute)
}

fun NavGraphBuilder.statisticGraph(navController: NavController){
    composable<WaterStatisticsRoute>() {
        val viewModel: WaterStatisticScreenVM = hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()
        when(val state = uiState){
            is WaterStatisticScreenUiState.IsLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is WaterStatisticScreenUiState.Success -> {
                WaterStatisticsScreen(
                    state.waterList,
                    state.waterStatistic,
                    onAddWater = { volume ->
                        viewModel.onAddWater(volume)
                    },
                    onDeleteWater = { id ->
                        viewModel.deleteWater(id)
                    },
                    onDateSelected = { date ->
                        viewModel.onDateSelected(date)
                    }
                )
            }
            is WaterStatisticScreenUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(state.resId))
                }
            }
        }
    }
}