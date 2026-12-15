package com.example.foodfactcalories.presentation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.foodfactcalories.presentation.barcode_scanner.barcodeGraph
import com.example.foodfactcalories.presentation.diary.DiaryRoute
import com.example.foodfactcalories.presentation.diary.dairyGraph
import com.example.foodfactcalories.presentation.food.foodGraph
import com.example.foodfactcalories.presentation.food_detail.foodDetailsGraph
import com.example.foodfactcalories.presentation.profile.profileGraph
import com.example.foodfactcalories.presentation.recipes.recipesGraph
import com.example.foodfactcalories.presentation.settings.settingsGraph
import com.example.foodfactcalories.presentation.water_statistic.statisticGraph

@Composable
fun CalorieNavHost(
    navController: NavHostController,
    darkTheme: Boolean,
    onThemeChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = DiaryRoute,
        modifier = modifier
    ) {
        // Подключаем дневник (код из этого шага)
        dairyGraph(navController)

        // Подключаем еду, сканер и рецепты (код из прошлого шага с FoodScreenVM)
        foodGraph(navController)
        recipesGraph(navController)
        foodDetailsGraph(navController)

        // Остальные одиночные экраны
        statisticGraph(navController)
        profileGraph(navController)
        settingsGraph(navController, darkTheme, onThemeChange)

        barcodeGraph(navController)

    }
}