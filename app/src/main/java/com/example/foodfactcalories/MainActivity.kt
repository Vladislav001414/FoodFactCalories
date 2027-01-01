package com.example.foodfactcalories

import android.os.Bundle
import android.util.Log
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.foodfactcalories.domain.model.AppLanguage
import com.example.foodfactcalories.domain.model.ThemeMode
import com.example.foodfactcalories.presentation.CalorieNavHost
import com.example.foodfactcalories.presentation.components.LocalSnackbarHostState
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
class MainActivity : AppCompatActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        val splashScreen = installSplashScreen()
        super.onCreate(savedInstanceState)

        Log.d("LANG", "onCreate")

        splashScreen.setKeepOnScreenCondition {
            viewModel.uiState.value is MainActivityUiState.IsLoading
        }

        enableEdgeToEdge()

        setContent {
            val state by viewModel.uiState.collectAsStateWithLifecycle()

            if (state is MainActivityUiState.Success) {
                val settings = (state as MainActivityUiState.Success).settings

                val isDarkTheme = when (settings.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }

                LaunchedEffect(settings.language) {
                    applyAppLanguage(settings.language)
                }

                FoodFactCaloriesTheme(darkTheme = isDarkTheme) {
                    CalorieApp()
                }
            }
        }
    }
}

@Composable
private fun CalorieApp() {
    val navController = rememberNavController()
    val backStack by navController.currentBackStackEntryAsState()
    val currentDestination = backStack?.destination
    val snackbarHostState = remember { SnackbarHostState() }


    val showBottomBar = remember(currentDestination) {
        tabs.any { tab -> currentDestination?.hasRoute(tab.route::class) == true }
    }
    CompositionLocalProvider(LocalSnackbarHostState provides snackbarHostState) {
        Scaffold(
            snackbarHost = {
                SnackbarHost(hostState = snackbarHostState)
            },
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        tabs.forEach { tab ->
                            val isSelected = currentDestination?.hasRoute(tab.route::class) == true
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = {
                                    if (!isSelected) {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                },
                                icon = {
                                    Icon(
                                        painterResource(tab.iconRes),
                                        contentDescription = null
                                    )
                                },
                                label = { Text(stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            }
        ) { padding ->
            CalorieNavHost(
                navController = navController,
                modifier = Modifier.padding(padding),
            )
        }
    }
}

private fun applyAppLanguage(language: AppLanguage) {
    val targetLocales = if (language == AppLanguage.SYSTEM) {
        LocaleListCompat.getEmptyLocaleList()
    } else {
        LocaleListCompat.forLanguageTags(language.code)
    }

    if (AppCompatDelegate.getApplicationLocales() != targetLocales) {
        AppCompatDelegate.setApplicationLocales(targetLocales)
    }
}















