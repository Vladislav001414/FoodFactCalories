package com.example.foodfactcalories.presentation.food

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.foodfactcalories.domain.model.FoodKey
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.presentation.components.LocalSnackbarHostState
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
        val snackbarHostState = LocalSnackbarHostState.current
        val resources = LocalResources.current

        val lifecycleOwner = LocalLifecycleOwner.current

        LaunchedEffect(viewModel.errorEvents, lifecycleOwner) {
            lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.errorEvents.collect { errorResId ->
                    snackbarHostState.currentSnackbarData?.dismiss()
                    snackbarHostState.showSnackbar(
                        message = resources.getString(errorResId.messageRes)
                    )
                }
            }
        }

        FoodScreen(
            uiState = uiState,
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
            onSearch = { query ->
                viewModel.onSearchQueryChange(query)
            },
            onWebSearch = { query -> viewModel.searchOnline(query) },
            onSelectTab = { tab ->
                viewModel.selectTab(tab = tab)
            },
            onRetry = { viewModel.onRetry() },
        )
    }
}