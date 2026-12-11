package com.example.foodfactcalories.data.repository

import com.example.foodfactcalories.data.local.datastore.PersonalDetailsDataStore
import com.example.foodfactcalories.data.mappers.toPersonalDetailsPrefs
import com.example.foodfactcalories.data.mappers.toPersonalDomain
import com.example.foodfactcalories.domain.model.PersonalDetails
import com.example.foodfactcalories.domain.repository.PersonalDataStoreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class PersonalDataStoreRepositoryImpl @Inject constructor(
    private val personalDataStore: PersonalDetailsDataStore
): PersonalDataStoreRepository {
    override suspend fun savePersonalDetails(personalDetails: PersonalDetails) {
        val personalPrefs = personalDetails.toPersonalDetailsPrefs()
        personalDataStore.saveTargets(personalPrefs)
    }

    override fun observePersonalDetails(): Flow<PersonalDetails> {
        return personalDataStore.targetsFlow.toPersonalDomain()
    }
}