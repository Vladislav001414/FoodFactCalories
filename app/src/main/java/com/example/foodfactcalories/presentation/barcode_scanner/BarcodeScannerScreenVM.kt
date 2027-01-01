package com.example.foodfactcalories.presentation.barcode_scanner

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.repository.BarcodeRepository
import com.example.foodfactcalories.domain.repository.ScannedFoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class BarcodeScannerScreenVM @Inject constructor(
    val repository: BarcodeRepository,
    val scannerFoodRepository: ScannedFoodRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(BarcodeScannerUiState())
    val uiState: StateFlow<BarcodeScannerUiState> = _uiState.asStateFlow()

    private val _events = Channel<ScannerEvent>()
    val events = _events.receiveAsFlow()

    fun onBarcodeScanned(barcode: String) {
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            repository.getBarcodeFoodInfo(barcode)
                .onSuccess { foodItem ->
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(ScannerEvent.NavigateToDetails(barcode, foodItem))
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(ScannerEvent.ShowNotFoundMessage(R.string.product_not_found, barcode))
                }
        }
    }
}

