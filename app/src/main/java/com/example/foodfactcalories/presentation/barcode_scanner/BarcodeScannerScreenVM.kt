package com.example.foodfactcalories.presentation.barcode_scanner

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.data.cache.SelectedFoodCache
import com.example.foodfactcalories.data.mappers.toScannedFood
import com.example.foodfactcalories.domain.model.SelectedFoodPayload
import com.example.foodfactcalories.domain.repository.BarcodeRepository
import com.example.foodfactcalories.domain.repository.FoodRepository
import com.example.foodfactcalories.domain.repository.ScannedFoodRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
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
    val selectedFoodCache: SelectedFoodCache,
    val scannerFoodRepository: ScannedFoodRepository
): ViewModel() {

    private val _uiState = MutableStateFlow(BarcodeScannerUiState())
    val uiState: StateFlow<BarcodeScannerUiState> = _uiState.asStateFlow()

    // Одноразовые события для UI (переход на экран или показ Snackbar)
    private val _events = Channel<ScannerEvent>()
    val events = _events.receiveAsFlow()

    fun onBarcodeScanned(barcode: String) {
        // Защита от спама запросами, пока камера наведена на код
        if (_uiState.value.isLoading) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            repository.getBarcodeFoodInfo(barcode)
                .onSuccess { foodItem ->
                    Log.d("MyLog", "PRODUCT SCANNED, $barcode")
                    scannerFoodRepository.addScannedFood(foodItem.toScannedFood(barcode))
                    Log.d("MyLog", "PRODUCT ADDED, $barcode")
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(ScannerEvent.NavigateToDetails(barcode, foodItem))
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false) }
                    _events.send(ScannerEvent.ShowNotFoundMessage("Товар со штрихкодом $barcode не найден"))
                }
        }
    }
}

