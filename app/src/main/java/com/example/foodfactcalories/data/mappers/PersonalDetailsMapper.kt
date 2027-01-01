package com.example.foodfactcalories.data.mappers

import com.example.foodfactcalories.data.local.datastore.PersonalDetailsPrefs
import com.example.foodfactcalories.domain.model.ActivityOption
import com.example.foodfactcalories.domain.model.GoalOption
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
        goal = this.goal.name,
        activityLevel = this.activityLevel.name
    )

    return personalDetailsPrefs
}

fun Flow<PersonalDetailsPrefs>.toPersonalDomain(): Flow<PersonalDetails>{

    val personalDetails = this.map { item ->
        PersonalDetails(
            height = item.height ?: 175.0,
            age = item.age ?: 25,
            currentWeight = item.currentWeight ?: 70.0,
            targetWeight = item.targetWeight ?: 70.0,
            goal = item.goal.toEnumOrDefault(GoalOption.MAINTAIN_WEIGHT),
            activityLevel = item.activityLevel.toEnumOrDefault(ActivityOption.LIGHTLY_ACTIVE)
        )
    }
    return personalDetails
}