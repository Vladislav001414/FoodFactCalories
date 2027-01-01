package com.example.foodfactcalories.presentation.profile

import com.example.foodfactcalories.domain.model.PersonalDetails
import com.example.foodfactcalories.domain.model.ProfileInputs
import com.example.foodfactcalories.domain.model.TargetsNutrients
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.domain.model.WaterDetails

sealed interface ProfileScreenUiState {
    object IsLoading: ProfileScreenUiState
    data class Success(
        val targetsNutrients: TargetsNutrients,
        val personalDetails: PersonalDetails,
        val waterDetails: WaterDetails,
        val inputs: ProfileInputs,
        val unit: UnitSystem
    ): ProfileScreenUiState
    data class Error(val resId: Int): ProfileScreenUiState
}