package com.example.foodfactcalories

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.foodfactcalories.presentation.CalorieNavHost
import com.example.foodfactcalories.presentation.diary.DiaryRoute
import com.example.foodfactcalories.presentation.food.FoodRoute
import com.example.foodfactcalories.presentation.profile.ProfileRoute
import com.example.foodfactcalories.presentation.water_statistic.WaterStatisticsRoute
import com.example.foodfactcalories.ui.theme.FoodFactCaloriesTheme
import dagger.hilt.android.AndroidEntryPoint


private sealed class Tab(val route: Any, val labelRes: Int, val iconRes: Int) {
    data object Diary : Tab(DiaryRoute, R.string.tab_diary, R.drawable.round_home_24)
    data object Food : Tab(FoodRoute(), R.string.tab_food, R.drawable.round_restaurant_24)
    data object Statistics : Tab(WaterStatisticsRoute, R.string.tab_statistics, R.drawable.round_bar_chart_24)
    data object Profile : Tab(ProfileRoute, R.string.tab_profile, R.drawable.round_person_24)
}
private val tabs = listOf(Tab.Diary, Tab.Food, Tab.Statistics, Tab.Profile)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var darkTheme by remember { mutableStateOf(false) }
            FoodFactCaloriesTheme(darkTheme = darkTheme) {
                CalorieApp(darkTheme = darkTheme, onThemeChange = { darkTheme = it })
            }
        }
    }
}

@Composable
private fun CalorieApp(darkTheme: Boolean, onThemeChange: (Boolean) -> Unit) {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentDestination = backStack?.destination

    val showBottomBar = tabs.any { tab -> currentDestination?.hasRoute(tab.route::class) == true }

// Внутри NavigationBar:


    Scaffold(
        bottomBar = {
            if (showBottomBar) {

                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentDestination?.hasRoute(tab.route::class) == true,
                            onClick = {
                                navController.navigate(tab.route) { // <-- больше не путается со String!
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(painterResource(tab.iconRes), contentDescription = null) },
                            label = { Text(stringResource(tab.labelRes)) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        CalorieNavHost(
            navController = navController,
            darkTheme = darkTheme,
            onThemeChange = onThemeChange,
            modifier = Modifier.padding(padding)
        )
    }
}














