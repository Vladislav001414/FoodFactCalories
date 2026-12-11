package com.example.foodfactcalories.domain.repository

import com.example.foodfactcalories.domain.model.PersonalDetails
import kotlinx.coroutines.flow.Flow

interface PersonalDataStoreRepository {

    suspend fun savePersonalDetails(personalDetails: PersonalDetails)

    fun observePersonalDetails(): Flow<PersonalDetails>
}