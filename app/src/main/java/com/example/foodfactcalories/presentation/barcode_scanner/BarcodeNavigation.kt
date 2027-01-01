package com.example.foodfactcalories.presentation.barcode_scanner

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.presentation.food_detail.navigateToFoodDetail

fun NavController.navigateToBarcodeGraph(){
    this.navigate("barcode-scanner")
}

fun NavGraphBuilder.barcodeGraph(navController: NavController){

    composable("barcode-scanner") {
        val viewModel: BarcodeScannerScreenVM = hiltViewModel()
        val resource = LocalResources.current
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()
        val snackbarHostState = remember { SnackbarHostState() }

        LaunchedEffect(Unit) {
            viewModel.events.collect { event ->
                when (event) {
                    is ScannerEvent.NavigateToDetails -> {
                        navController.navigateToFoodDetail(
                            payload =
                            SelectedFoodPayload.ScannedBarcode(
                                barcode = event.barcode,
                            )
                        )
                    }
                    is ScannerEvent.ShowNotFoundMessage -> {
                        val message = resource.getString(event.messageResId, *event.args)
                        snackbarHostState.showSnackbar(message)
                    }
                }
            }
        }

        BarcodeScannerScreen(
            snackbarHostState = snackbarHostState,
            onBarcodeScanned = { barcode ->
                viewModel.onBarcodeScanned(barcode)
            },
            onBackClick = {
                navController.popBackStack()
            }
        )
    }
}