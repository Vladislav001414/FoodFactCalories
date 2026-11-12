package com.example.foodfactcalories.presentation.statistic

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable

fun NavController.navigateToStatisticGraph(){
    this.navigate("statistic")
}

fun NavGraphBuilder.statisticGraph(navController: NavController){
    composable("statistics") {
        val viewModel: StatisticScreenVM = hiltViewModel()
        val stateText by viewModel.uiState.collectAsState()
        StatisticsScreen()
    }
}