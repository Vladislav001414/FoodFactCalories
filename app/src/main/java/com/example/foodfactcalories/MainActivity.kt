package com.example.foodfactcalories

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.foodfactcalories.presentation.CalorieNavHost
import com.example.foodfactcalories.presentation.destination.SimpleDestinationScreen
import com.example.foodfactcalories.presentation.diary.DiaryScreen
import com.example.foodfactcalories.presentation.profile.ProfileScreen
import com.example.foodfactcalories.presentation.settings.SettingsScreen
import com.example.foodfactcalories.presentation.statistic.StatisticsScreen
import com.example.foodfactcalories.ui.theme.FoodFactCaloriesTheme
import dagger.hilt.android.AndroidEntryPoint


private sealed class Tab(val route: String, val labelRes: Int, val iconRes: Int) {
    data object Diary : Tab("diary", R.string.tab_diary, R.drawable.round_home_24)
    data object Food : Tab("food", R.string.tab_food, R.drawable.round_restaurant_24)
    data object Statistics : Tab("statistics", R.string.tab_statistics, R.drawable.round_bar_chart_24)
    data object Profile : Tab("profile", R.string.tab_profile, R.drawable.round_person_24)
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
    val currentRoute = backStack?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(navController.graph.startDestinationId) { saveState = true }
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












