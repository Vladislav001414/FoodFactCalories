package com.example.foodfactcalories.presentation.util

import androidx.annotation.StringRes
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.UnitSystem
import java.util.Locale
import kotlin.math.pow
import kotlin.math.roundToInt

@StringRes
fun gramsOzResId(unit: UnitSystem): Int{
    return when(unit){
        UnitSystem.METRIC -> R.string.unit_g
        UnitSystem.IMPERIAL -> R.string.unit_oz
    }
}
@StringRes
fun mlFlOzResId(unit: UnitSystem): Int{
    return when(unit){
        UnitSystem.METRIC -> R.string.unit_ml
        UnitSystem.IMPERIAL -> R.string.unit_floz
    }
}
@StringRes
fun kgLbResId(unit: UnitSystem): Int{
    return when(unit){
        UnitSystem.METRIC -> R.string.unit_kg
        UnitSystem.IMPERIAL -> R.string.unit_lb
    }
}

fun Double.roundTo(decimals: Int): Double {
    val factor = 10.0.pow(decimals)
    return (this * factor).roundToInt() / factor
}

fun flOzToMl(flOz: Double, decimals: Int = 1, unit: UnitSystem): Double {
    return when(unit){
        UnitSystem.METRIC -> flOz
        UnitSystem.IMPERIAL -> (flOz * 29.5735295625).roundTo(decimals)
    }
}
fun ozToGram(oz: Double, decimals: Int = 1, unit: UnitSystem): Double {
    return when(unit){
        UnitSystem.METRIC -> oz
        UnitSystem.IMPERIAL -> (oz * 28.349523125).roundTo(decimals)
    }
}
fun lbToKg(lb: Double, decimals: Int = 1, unit: UnitSystem): Double {
    return when(unit){
        UnitSystem.METRIC -> lb
        UnitSystem.IMPERIAL -> (lb / 2.20462262).roundTo(decimals)
    }
}
fun ftAndInchToCm(ft: Double, inch: Double, decimals: Int = 1): Double {
    val cm = ((ft * 12 + inch) * 2.54).roundTo(decimals)
    return cm
}

fun kgToLbs(kg: Double, decimals: Int = 1, unit: UnitSystem): String {
    return when(unit){
        UnitSystem.METRIC -> formatClean(kg)
        UnitSystem.IMPERIAL -> formatClean((kg * 2.20462262).roundTo(decimals))
    }
}

fun cmToFtAndIn(cm: Double): Pair<Int, Int> {
    val inch = (cm / 2.54).roundToInt()
    return Pair(inch / 12, inch % 12)
}


fun mlToFlOz(ml: Double, decimals: Int = 1, unit: UnitSystem): String {
    return when(unit){
        UnitSystem.METRIC -> formatClean(ml)
        UnitSystem.IMPERIAL -> formatClean((ml / 29.5735295625).roundTo(decimals))
    }
}


fun gramsToOz(grams: Double, decimals: Int = 1, unit: UnitSystem): String {
    return when(unit){
        UnitSystem.METRIC -> formatClean(grams)
        UnitSystem.IMPERIAL -> formatClean((grams / 28.349523125).roundTo(decimals))
    }
}

fun cmToFeetAndInches(cm: Double, unit: UnitSystem): String {
    return when (unit) {
        UnitSystem.METRIC -> formatClean(cm)
        UnitSystem.IMPERIAL -> {
            val totalInches = (cm / 2.54).roundToInt()
            val feet = totalInches / 12
            val inches = totalInches % 12
            "$feet' $inches\""
        }
    }
}

fun formatClean(value: Double): String {
    return if (value % 1.0 == 0.0) {
        value.toInt().toString()
    } else {
        String.format(Locale.US, "%.1f", value)
    }
}
