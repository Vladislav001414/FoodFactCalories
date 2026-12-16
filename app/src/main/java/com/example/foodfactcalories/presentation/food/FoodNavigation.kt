package com.example.foodfactcalories.presentation.food

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.foodfactcalories.domain.model.FoodKey
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.presentation.food_detail.navigateToFoodDetail
import kotlinx.serialization.Serializable
import java.time.LocalDate


@Serializable
data class FoodRoute(
    val dateIso: String? = null,
    val mealType: MealType? = null,
)


fun NavController.navigateToFoodGraph(date: LocalDate?, mealType: MealType?){
    navigate(
        FoodRoute(
            dateIso = date?.toString(),
            mealType = mealType,
        )
    )
}

fun NavGraphBuilder.foodGraph(navController: NavController) {
    composable<FoodRoute> { backStackEntry ->
        val route = backStackEntry.toRoute<FoodRoute>()
        val viewModel: FoodScreenVM = hiltViewModel()
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        FoodScreen(
            uiState = uiState, // передаём состояние внутрь, чтобы шапка и табы всегда были видны
            onOpenFood = { key, imageUrl ->
                val payload = when (key) {
                    is FoodKey.ApiKey -> SelectedFoodPayload.ApiProduct(key.id, imageUrl)
                    is FoodKey.ScannedKey -> SelectedFoodPayload.ScannedBarcode(key.barcode)
                }
                navController.navigateToFoodDetail(
                    mealType = route.mealType,
                    dateIso = route.dateIso,
                    payload = payload,
                )
            },
            onScan = { navController.navigate("barcode-scanner") },
            onRecipes = { navController.navigate("recipes") },
            onSelectTab = { tab ->
                viewModel.selectTab(tab = tab)
            },
            onRetry = { viewModel.loadApiFood() },
        )
    }
}