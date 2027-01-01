package com.example.foodfactcalories.presentation.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.presentation.components.LocalSnackbarHostState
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
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        LaunchedEffect(Unit) {
            viewModel.errorEvents.collect { errorResId ->
                snackbarHostState.showSnackbar(
                    message = resources.getString(errorResId.messageRes)
                )
            }
        }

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
                    calendarDate = state.calendarDate,
                    onAddFood = { mealType, date ->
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
                    },
                    onCalendarDateSelected = { date ->
                        viewModel.onCalendarDateSelected(date)
                    }
                )
            }
            is DiaryScreenUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(text = stringResource(state.error.messageRes))
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = { viewModel.retry() }) {
                        Text(text = stringResource(R.string.action_retry))
                    }
                }
            }
        }
    }
}