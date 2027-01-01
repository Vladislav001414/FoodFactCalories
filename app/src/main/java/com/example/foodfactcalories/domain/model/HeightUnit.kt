package com.example.foodfactcalories.domain.model

interface HeightUnit {
    data class HeightOnCm(val value: Double): HeightUnit
    data class HeightOnFtAndIn(val ft: Int, val inch: Int): HeightUnit
}