package com.example.foodfactcalories.presentation.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.PersonalDetails
import com.example.foodfactcalories.domain.model.ProfileInputChanged
import com.example.foodfactcalories.domain.model.ProfileInputs
import com.example.foodfactcalories.domain.model.ProfileSettingsItem
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.domain.model.WaterDetails
import com.example.foodfactcalories.domain.model.WaterReminderInterval
import com.example.foodfactcalories.presentation.components.PageTitle
import com.example.foodfactcalories.presentation.components.PersonalScreenColumn

@Composable
fun ProfileScreen(
    personalDetails: PersonalDetails,
    waterDetails: WaterDetails,
    inputs: ProfileInputs,
    unit: UnitSystem,
    onSaveProfileItem: (profileSettingsItem: ProfileSettingsItem) -> Unit,
    onSaveProfileInput: (profileInputChanged: ProfileInputChanged) -> Unit,
    onSaveAllProfileData: () -> Unit,
    onSettings: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    val tabs = listOf(
        stringResource(R.string.tab_body_profile),
        stringResource(R.string.tab_nutrition_goals)
    )

    PersonalScreenColumn {
        Spacer(Modifier.height(18.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_person_24),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 14.dp)
            ) {
                PageTitle(
                    title = stringResource(R.string.profile_title),
                    subtitle = stringResource(R.string.profile_subtitle)
                )
            }
            IconButton(
                onClick = onSettings,
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface)
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_settings_24),
                    contentDescription = stringResource(R.string.settings),
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        ProfileTabSwitcher(
            tabs = tabs,
            selectedIndex = selectedTab,
            onTabSelected = { selectedTab = it }
        )

        Spacer(Modifier.height(16.dp))

        when (selectedTab) {
            0 -> PersonalSettingsSection(
                unit = unit,
                height = inputs.height,
                heightFt = inputs.heightFt,
                heightInches = inputs.heightInches,
                onHeightChange = {
                    onSaveProfileInput(ProfileInputChanged.HeightChanged(it))
                },
                onHeightFeetChange = {
                    onSaveProfileInput(ProfileInputChanged.HeightFeetChange(it))
                },
                onHeightInchesChange = {
                    onSaveProfileInput(ProfileInputChanged.HeightInchesChange(it))
                },
                age = inputs.age,
                onAgeChange = {
                    onSaveProfileInput(ProfileInputChanged.AgeChanged(it))
                },
                weight = inputs.currentWeight,
                onWeightChange = {
                    onSaveProfileInput(ProfileInputChanged.CurrentWeightChanged(it))
                },
                targetWeight = inputs.targetWeight,
                onTargetWeightChange = {
                    onSaveProfileInput(ProfileInputChanged.TargetWeightChanged(it))
                },
                goal = personalDetails.goal,
                onGoalChange = {
                    onSaveProfileItem(ProfileSettingsItem.GoalSelected(it))
                },
                activity = personalDetails.activityLevel,
                onActivityChange = {
                    onSaveProfileItem(ProfileSettingsItem.ActivityLevelSelected(it))
                }
            )

            1 -> NutrientsSection(
                unit = unit,
                calories = inputs.targetKcal,
                onCaloriesChange = {
                    onSaveProfileInput(ProfileInputChanged.KcalChanged(it))
                },
                protein = inputs.targetProtein,
                onProteinChange = {
                    onSaveProfileInput(ProfileInputChanged.ProteinChanged(it))
                },
                fat = inputs.targetFat,
                onFatChange = {
                    onSaveProfileInput(ProfileInputChanged.FatChanged(it))
                },
                carbs = inputs.targetCarbs,
                onCarbsChange = {
                    onSaveProfileInput(ProfileInputChanged.CarbsChanged(it))
                },
                waterTargetMl = inputs.targetWater,
                onWaterTargetChange = {
                    onSaveProfileInput(ProfileInputChanged.TargetWaterChanged(it))
                },
                remindersEnabled = waterDetails.waterReminder,
                onRemindersEnabledChange = {
                    onSaveProfileItem(ProfileSettingsItem.WaterReminderChanged(it))
                },
                reminderInterval = WaterReminderInterval.fromMinutes(waterDetails.reminderFrequency),
                onReminderIntervalChange = {
                    onSaveProfileItem(ProfileSettingsItem.ReminderFrequencySelected(it.minutes))
                }
            )
        }

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = {
                onSaveAllProfileData()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        ) {
            Text(
                text = stringResource(R.string.save_profile),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        Spacer(Modifier.height(28.dp))
    }
}

@Composable
private fun ProfileTabSwitcher(
    tabs: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        tabs.forEachIndexed { index, title ->
            val selected = selectedIndex == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (selected) MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surface
                    )
                    .clickable { onTabSelected(index) }
                    .padding(vertical = 10.dp, horizontal = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}