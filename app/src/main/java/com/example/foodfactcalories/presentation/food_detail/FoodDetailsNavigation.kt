package com.example.foodfactcalories.presentation.food_detail

import android.annotation.SuppressLint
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
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.presentation.diary.DiaryRoute
import kotlinx.serialization.Serializable


@SuppressLint("MissingKeepAnnotation")
@Serializable
enum class FoodSource {
    API_PRODUCT,
    SCANNED_BARCODE,
    DIARY_EDIT,
}

@Serializable
data class FoodDetailRoute(
    val source: FoodSource,
    val foodId: Int? = null,
    val imageUrl: String? = null,
    val barcode: String? = null,
    val diaryItemId: Int? = null,
    val dateIso: String? = null,
    val mealType: MealType? = null,
)

fun NavController.navigateToFoodDetail(
    payload: SelectedFoodPayload,
    dateIso: String? = null,
    mealType: MealType? = null,
) {
    val route = when (payload) {
        is SelectedFoodPayload.ApiProduct -> FoodDetailRoute(
            source = FoodSource.API_PRODUCT,
            foodId = payload.foodId,
            imageUrl = payload.imageUrl,
            dateIso = dateIso,
            mealType = mealType,
        )
        is SelectedFoodPayload.ScannedBarcode -> FoodDetailRoute(
            source = FoodSource.SCANNED_BARCODE,
            barcode = payload.barcode,
            dateIso = dateIso,
            mealType = mealType,
        )
        is SelectedFoodPayload.DiaryEditFood -> FoodDetailRoute(
            source = FoodSource.DIARY_EDIT,
            diaryItemId = payload.id,
            dateIso = dateIso,
            mealType = mealType,
        )
    }
    navigate(route)
}



fun NavGraphBuilder.foodDetailsGraph(navController: NavController) {
    composable<FoodDetailRoute> {
        val viewModel: FoodDetailsScreenVM = hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()

        when (val state = uiState) {
            is FoodDetailsUiState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is FoodDetailsUiState.Success -> {
                FoodDetailsScreen(
                    foodItem = state.currentFood,
                    unit = state.unit,
                    onBack = { navController.popBackStack() },
                    onAdded = {
                        viewModel.saveFoodDetails()
                        val popped = navController.popBackStack(DiaryRoute, inclusive = false)
                        if (!popped) {
                            navController.popBackStack()
                        }
                    },
                    onSliderValueChange = { weight ->
                        viewModel.onSliderValueChange(weight)
                    }
                )
            }
            is FoodDetailsUiState.Error -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = stringResource(state.error.messageRes))
                }
            }
        }
    }
}