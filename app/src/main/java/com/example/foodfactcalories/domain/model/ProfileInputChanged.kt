package com.example.foodfactcalories.domain.model

sealed interface ProfileInputChanged {
    data class HeightChanged(val height: String): ProfileInputChanged

    data class HeightFeetChange(val heightFeet: String): ProfileInputChanged

    data class HeightInchesChange(val heightInch: String): ProfileInputChanged
    data class AgeChanged(val age: String): ProfileInputChanged
    data class CurrentWeightChanged(val currentWeight: String): ProfileInputChanged
    data class TargetWeightChanged(val targetWeight: String): ProfileInputChanged
    data class KcalChanged(val kcal: String): ProfileInputChanged
    data class ProteinChanged(val protein: String): ProfileInputChanged
    data class FatChanged(val fat: String): ProfileInputChanged
    data class CarbsChanged(val carbs: String): ProfileInputChanged
    data class TargetWaterChanged(val targetWater: String): ProfileInputChanged

}