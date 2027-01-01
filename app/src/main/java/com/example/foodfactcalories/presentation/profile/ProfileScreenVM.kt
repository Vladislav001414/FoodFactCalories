package com.example.foodfactcalories.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.foodfactcalories.domain.model.ProfileInputChanged
import com.example.foodfactcalories.domain.model.ProfileInputs
import com.example.foodfactcalories.domain.model.ProfileSettingsItem
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.domain.repository.NutrientsDataStoreRepository
import com.example.foodfactcalories.domain.repository.PersonalDataStoreRepository
import com.example.foodfactcalories.domain.repository.SettingsDataStoreRepository
import com.example.foodfactcalories.domain.repository.WaterDataStoreRepository
import com.example.foodfactcalories.domain.repository.WaterReminderRepository
import com.example.foodfactcalories.presentation.util.cmToFtAndIn
import com.example.foodfactcalories.presentation.util.flOzToMl
import com.example.foodfactcalories.presentation.util.formatClean
import com.example.foodfactcalories.presentation.util.ftAndInchToCm
import com.example.foodfactcalories.presentation.util.gramsToOz
import com.example.foodfactcalories.presentation.util.kgToLbs
import com.example.foodfactcalories.presentation.util.lbToKg
import com.example.foodfactcalories.presentation.util.mlToFlOz
import com.example.foodfactcalories.presentation.util.ozToGram
import com.example.foodfactcalories.presentation.util.toProfileErrorResId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

@HiltViewModel
class ProfileScreenVM @Inject constructor(
    private val nutrientsRepository: NutrientsDataStoreRepository,
    private val personalRepository: PersonalDataStoreRepository,
    private val waterRepository: WaterDataStoreRepository,
    private val waterReminderRepository: WaterReminderRepository,
    private val settingsDataStoreRepository: SettingsDataStoreRepository
): ViewModel() {

    val unit = settingsDataStoreRepository.getUnit()
    private val _uiState = MutableStateFlow<ProfileScreenUiState>(ProfileScreenUiState.IsLoading)
    val uiState: StateFlow<ProfileScreenUiState> = _uiState.asStateFlow()


    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            try {
                val personal = personalRepository.observePersonalDetails().first()
                val targets = nutrientsRepository.getTargetNutrients().first()
                val water = waterRepository.observeWaterDetails().first()
                val initialUnit = unit.first()

                val initialState = ProfileScreenUiState.Success(
                    targetsNutrients = targets,
                    personalDetails = personal,
                    waterDetails = water,
                    inputs = ProfileInputs(),
                    unit = initialUnit
                )
                _uiState.value = converterInputs(initialState, initialUnit)

                unit.collect { newUnit ->
                    _uiState.update { state ->
                        if (state is ProfileScreenUiState.Success && state.unit != newUnit) {
                            converterInputs(state, newUnit)
                        } else {
                            state
                        }
                    }
                }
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

    private fun converterInputs(state: ProfileScreenUiState.Success, unit: UnitSystem): ProfileScreenUiState.Success{
        val personal = state.personalDetails
        val targets = state.targetsNutrients
        val water = state.waterDetails

        val heightInFtAndInch = cmToFtAndIn(personal.height)

        val inputs = ProfileInputs(
            height = formatClean(personal.height),
            heightFt = heightInFtAndInch.first.toString(),
            heightInches = heightInFtAndInch.second.toString(),
            age = personal.age.toString(),
            currentWeight = kgToLbs(personal.currentWeight, unit = unit),
            targetWeight = kgToLbs(personal.targetWeight, unit = unit),
            targetKcal = targets.kcal.toString(),
            targetProtein = gramsToOz(targets.protein, unit = unit),
            targetFat = gramsToOz(targets.fat, unit = unit),
            targetCarbs = gramsToOz(targets.carbohydrates, unit = unit),
            targetWater = mlToFlOz(water.targetWater, unit = unit)
        )
        return state.copy(inputs = inputs, unit = unit)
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
                is ProfileInputChanged.HeightFeetChange -> {
                    state.copy(inputs = state.inputs.copy(heightFt = input.heightFeet))
                }
                is ProfileInputChanged.HeightInchesChange -> {
                    state.copy(inputs = state.inputs.copy(heightInches = input.heightInch))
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
        val currentState = uiState.value as? ProfileScreenUiState.Success ?: return
        val currentUnit = currentState.unit

        viewModelScope.launch {
            val inputs = currentState.inputs
            val oldPersonal = currentState.personalDetails
            val oldTargets = currentState.targetsNutrients
            val oldWater = currentState.waterDetails

            val currentHeight = when(currentUnit){
                UnitSystem.METRIC -> inputs.height.toDoubleOrNull()?: oldPersonal.height
                UnitSystem.IMPERIAL -> {
                    val ft = inputs.heightFt.toDoubleOrNull()
                    val inch = inputs.heightInches.toDoubleOrNull()
                    if (ft != null && inch != null) {
                        ftAndInchToCm(ft, inch)
                    }
                    else oldPersonal.height
                }
            }

            val updatedPersonal = oldPersonal.copy(
                height = currentHeight,
                age = inputs.age.toIntOrNull() ?: oldPersonal.age,
                currentWeight = inputs.currentWeight.toDoubleOrNull()?.let { lbToKg(it, unit = currentUnit) } ?: oldPersonal.currentWeight,
                targetWeight = inputs.targetWeight.toDoubleOrNull()?.let { lbToKg(it, unit = currentUnit) } ?: oldPersonal.targetWeight
            )

            val updatedTargets = oldTargets.copy(
                kcal = inputs.targetKcal.toIntOrNull() ?: oldTargets.kcal,
                protein = inputs.targetProtein.toDoubleOrNull()?.let { ozToGram(it, unit = currentUnit) } ?: oldTargets.protein,
                fat = inputs.targetFat.toDoubleOrNull()?.let { ozToGram(it, unit = currentUnit) } ?: oldTargets.fat,
                carbohydrates = inputs.targetCarbs.toDoubleOrNull()?.let { ozToGram(it, unit = currentUnit) } ?: oldTargets.carbohydrates
            )

            val updatedWater = oldWater.copy(
                targetWater = inputs.targetWater.toDoubleOrNull()?.let { flOzToMl(it, unit = currentUnit) } ?: oldWater.targetWater
            )


            try {

                personalRepository.savePersonalDetails(updatedPersonal)
                nutrientsRepository.saveTargetNutrients(updatedTargets)
                waterRepository.saveWaterDetails(updatedWater)

                updateSuccessState {
                    it.copy(
                        personalDetails = updatedPersonal,
                        targetsNutrients = updatedTargets,
                        waterDetails = updatedWater
                    )
                }
                when (updatedWater.waterReminder){
                    true -> waterReminderRepository.scheduleReminder(updatedWater.reminderFrequency.toLong())
                    false -> waterReminderRepository.cancelReminder()
                }
            }
            catch (e: CancellationException) {
                throw e
            }
            catch (e: Exception) {
                _uiState.value = ProfileScreenUiState.Error(e.toProfileErrorResId())
            }
        }
    }
}