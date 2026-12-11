package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.datastore.PersonalDetailsPrefs
import com.example.foodfactcalories.domain.model.PersonalDetails
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

fun PersonalDetails.toPersonalDetailsPrefs(): PersonalDetailsPrefs {
    val personalDetailsPrefs = PersonalDetailsPrefs(
        height = this.height,
        age = this.age,
        currentWeight = this.currentWeight,
        targetWeight = this.targetWeight,
        goal = this.goal,
        activityLevel = this.activityLevel
    )

    return personalDetailsPrefs
}

fun Flow<PersonalDetailsPrefs>.toPersonalDomain(): Flow<PersonalDetails>{

    this.map {
        it ->
        val personalItem = it

    }
    val personalDetails = this.map { item ->
        PersonalDetails(
            height = item.height ?: 175,
            age = item.age ?: 25,
            currentWeight = item.currentWeight ?: 70,
            targetWeight = item.targetWeight ?: 70,
            goal = item.goal ?: ("Maintain weight"),
            activityLevel = item.activityLevel ?: ("Lightly active")
        )
    }
    return personalDetails
}