package com.example.foodfactcalories.presentation.profile

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable


@Serializable
data object ProfileRoute

fun NavController.navigateToProfileGraph(){
    this.navigate(ProfileRoute)
}

fun NavGraphBuilder.profileGraph(navController: NavController){

    composable<ProfileRoute>() {

        val viewModel: ProfileScreenVM = hiltViewModel()
        val uiState by viewModel.uiState.collectAsState()

        when(val state = uiState){
            is ProfileScreenUiState.IsLoading -> {

            }
            is ProfileScreenUiState.Success -> {
                ProfileScreen(
                    targetsNutrients = state.targetsNutrients,
                    personalDetails = state.personalDetails,
                    waterDetails = state.waterDetails,
                    inputs = state.inputs,
                    onSaveProfileItem = { profileItem ->
                        viewModel.onItemSelected(profileItem)
                    },
                    onSaveProfileInput = { profileInput ->
                        viewModel.onInputsChanged(profileInput)
                    },
                    onSaveAllProfileData = {
                        viewModel.onSaveClicked()
                    },
                    onSettings = { navController.navigate("settings")
                    }
                )
            }
            is ProfileScreenUiState.Error -> {

            }
        }
    }
}