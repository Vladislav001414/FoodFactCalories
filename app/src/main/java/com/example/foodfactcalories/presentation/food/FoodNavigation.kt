package com.example.foodfactcalories.presentation.food

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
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

fun NavGraphBuilder.foodGraph(navController: NavController){

    composable<FoodRoute> {backStackEntry ->
        // 1. Достаём объект маршрута с переданными dateIso и mealType
        val route = backStackEntry.toRoute<FoodRoute>()
        val viewModel: FoodScreenVM = hiltViewModel()
        val foodList by viewModel.foodList.collectAsState()
        val isLoading by viewModel.isLoading.collectAsState()

        FoodScreen(
            foodList = foodList,
            isLoading = isLoading,
            onOpenFood = {
                id, imageUrl ->
                navController.navigateToFoodDetail(mealType = route.mealType, dateIso = route.dateIso ,payload = SelectedFoodPayload.ApiProduct(id, imageUrl))
            },
            onScan = { navController.navigate("barcode-scanner") },
            onRecipes = { navController.navigate("recipes") }
        )
    }
}