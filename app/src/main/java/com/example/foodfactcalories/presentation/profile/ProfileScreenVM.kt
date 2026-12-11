package com.example.foodfactcalories.presentation.profile

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.model.ProfileInputChanged
import com.example.foodfactcalories.domain.model.ProfileInputs
import com.example.foodfactcalories.domain.model.ProfileSettingsItem
import com.example.foodfactcalories.domain.repository.NutrientsDataStoreRepository
import com.example.foodfactcalories.domain.repository.PersonalDataStoreRepository
import com.example.foodfactcalories.domain.repository.WaterDataStoreRepository
import com.example.foodfactcalories.presentation.util.toProfileErrorResId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class ProfileScreenVM @Inject constructor(
    private val nutrientsRepository: NutrientsDataStoreRepository,
    private val personalRepository: PersonalDataStoreRepository,
    private val waterRepository: WaterDataStoreRepository
): ViewModel() {

    private val _uiState = MutableStateFlow<ProfileScreenUiState>(ProfileScreenUiState.IsLoading)
    val uiState: StateFlow<ProfileScreenUiState> = _uiState.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                // Одноразово читаем все 3 источника при открытии экрана
                val personal = personalRepository.observePersonalDetails().first()
                val targets = nutrientsRepository.getTargetNutrients().first()
                val water = waterRepository.observeWaterDetails().first()

                _uiState.value = ProfileScreenUiState.Success(
                    targetsNutrients = targets,
                    personalDetails = personal,
                    waterDetails = water,
                    inputs = ProfileInputs(
                        height = personal.height.toString(),
                        age = personal.age.toString(),
                        currentWeight = personal.currentWeight.toString(),
                        targetWeight = personal.targetWeight.toString(),
                        targetKcal = targets.kcal.toString(),
                        targetProtein = targets.protein.toString(),
                        targetFat = targets.fat.toString(),
                        targetCarbs = targets.carbohydrates.toString(),
                        targetWater = water.targetWater.toString()
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = ProfileScreenUiState.Error(e.toProfileErrorResId())
            }
        }
    }

    private inline fun updateSuccessState(
        transform: (ProfileScreenUiState.Success) -> ProfileScreenUiState.Success
    ) {
        _uiState.update { currentState ->
            if (currentState is ProfileScreenUiState.Success) {
                transform(currentState)
            } else {
                currentState
            }
        }
    }

    fun onItemSelected(item: ProfileSettingsItem){
        updateSuccessState { state ->
            when(item){
                 is ProfileSettingsItem.GoalSelected -> {
                    state.copy(personalDetails = state.personalDetails.copy(goal = item.newGoal ))
                }
                is ProfileSettingsItem.ActivityLevelSelected -> {
                    state.copy(personalDetails = state.personalDetails.copy(activityLevel = item.newLevel))
                }
                is ProfileSettingsItem.ReminderFrequencySelected -> {
                    state.copy(waterDetails = state.waterDetails.copy(reminderFrequency = item.newFrequency))
                }
                is ProfileSettingsItem.WaterReminderChanged -> {
                    state.copy(waterDetails = state.waterDetails.copy(waterReminder = item.waterReminder))
                }
            }
        }
    }

    fun onInputsChanged(input: ProfileInputChanged) {
        updateSuccessState { state ->
            when(input){
                is ProfileInputChanged.HeightChanged -> {
                    state.copy(inputs = state.inputs.copy(height = input.height))
                }
                is ProfileInputChanged.AgeChanged -> {
                    state.copy(inputs = state.inputs.copy(age = input.age))
                }
                is ProfileInputChanged.CurrentWeightChanged -> {
                    state.copy(inputs = state.inputs.copy(currentWeight = input.currentWeight))
                }
                is ProfileInputChanged.TargetWeightChanged -> {
                    state.copy(inputs = state.inputs.copy(targetWeight = input.targetWeight))
                }
                is ProfileInputChanged.KcalChanged -> {
                    state.copy(inputs = state.inputs.copy(targetKcal = input.kcal))
                }
                is ProfileInputChanged.ProteinChanged -> {
                    state.copy(inputs = state.inputs.copy(targetProtein = input.protein))
                }
                is ProfileInputChanged.FatChanged -> {
                    state.copy(inputs = state.inputs.copy(targetFat = input.fat))
                }
                is ProfileInputChanged.CarbsChanged -> {
                    state.copy(inputs = state.inputs.copy(targetCarbs = input.carbs))
                }
                is ProfileInputChanged.TargetWaterChanged -> {
                    state.copy(inputs = state.inputs.copy(targetWater = input.targetWater))
                }
            }
        }
    }

    fun onSaveClicked() {
        val currentState = _uiState.value as? ProfileScreenUiState.Success ?: return

        viewModelScope.launch {
            val inputs = currentState.inputs
            val oldPersonal = currentState.personalDetails
            val oldTargets = currentState.targetsNutrients
            val oldWater = currentState.waterDetails

            // Собираем обновленный PersonalDetails (включая выбранные goal и activityLevel!)
            val updatedPersonal = oldPersonal.copy(
                height = inputs.height.toIntOrNull() ?: oldPersonal.height,
                age = inputs.age.toIntOrNull() ?: oldPersonal.age,
                currentWeight = inputs.currentWeight.toIntOrNull() ?: oldPersonal.currentWeight,
                targetWeight = inputs.targetWeight.toIntOrNull() ?: oldPersonal.targetWeight
            )

            // Собираем обновленные цели КБЖУ
            val updatedTargets = oldTargets.copy(
                kcal = inputs.targetKcal.toIntOrNull() ?: oldTargets.kcal,
                protein = inputs.targetProtein.toIntOrNull() ?: oldTargets.protein,
                fat = inputs.targetFat.toIntOrNull() ?: oldTargets.fat,
                carbohydrates = inputs.targetCarbs.toIntOrNull() ?: oldTargets.carbohydrates
            )

            // Собираем обновленную воду
            val updatedWater = oldWater.copy(
                targetWater = inputs.targetWater.toIntOrNull() ?: oldWater.targetWater
            )

            // Сохраняем всё разом в DataStore
            try {

                personalRepository.savePersonalDetails(updatedPersonal)
                nutrientsRepository.saveTargetNutrients(updatedTargets)
                waterRepository.saveWaterDetails(updatedWater)

                // Обновляем актуальные модели в текущем стейте
                updateSuccessState {
                    it.copy(
                        personalDetails = updatedPersonal,
                        targetsNutrients = updatedTargets,
                        waterDetails = updatedWater
                    )
                }

                val reuslt = personalRepository.observePersonalDetails().collect { it->
                    Log.e("SCREEN PROFILE VM ", it.toString())
                }
                Log.e("SCREEN PROFILE VM ", reuslt.toString())

            }
            catch (e: CancellationException) {
                throw e
            }
            catch (e: Exception) {
                _uiState.value = ProfileScreenUiState.Error(e.toProfileErrorResId())
                Log.e("SCREEN VM" , e.toString())
            }
        }
    }
}