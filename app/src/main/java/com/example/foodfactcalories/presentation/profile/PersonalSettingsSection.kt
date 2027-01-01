package com.example.foodfactcalories.presentation.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.ActivityOption
import com.example.foodfactcalories.domain.model.GoalOption
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.presentation.components.ProfileField
import com.example.foodfactcalories.presentation.components.SectionCard
import com.example.foodfactcalories.presentation.components.SelectablePill
import com.example.foodfactcalories.presentation.util.kgLbResId

@Composable
fun PersonalSettingsSection(
    unit: UnitSystem,
    height: String,
    heightFt: String,
    heightInches: String,
    onHeightChange: (String) -> Unit,
    onHeightFeetChange: (String) -> Unit,
    onHeightInchesChange: (String) -> Unit,
    age: String,
    onAgeChange: (String) -> Unit,
    weight: String,
    onWeightChange: (String) -> Unit,
    targetWeight: String,
    onTargetWeightChange: (String) -> Unit,
    goal: GoalOption,
    onGoalChange: (GoalOption) -> Unit,
    activity: ActivityOption,
    onActivityChange: (ActivityOption) -> Unit
) {

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        SectionCard(title = stringResource(R.string.personal_details)) {
            if (unit == UnitSystem.METRIC) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileField(
                        value = height,
                        onValueChange = onHeightChange,
                        label = stringResource(
                            R.string.label_with_unit,
                            stringResource(R.string.height),
                            stringResource(R.string.unit_cm)
                        ),
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileField(
                        value = age,
                        onValueChange = onAgeChange,
                        label = stringResource(R.string.age),
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileField(
                        value = heightFt,
                        onValueChange = onHeightFeetChange,
                        label = stringResource(
                            R.string.label_with_unit,
                            stringResource(R.string.height),
                            stringResource(R.string.unit_ft)
                        ),
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileField(
                        value = heightInches,
                        onValueChange = onHeightInchesChange,
                        label = stringResource(
                            R.string.label_with_unit,
                            stringResource(R.string.height),
                            stringResource(R.string.unit_in)
                        ),
                        keyboardType = KeyboardType.Number,
                        modifier = Modifier.weight(1f)
                    )
                }
                ProfileField(
                    value = age,
                    onValueChange = onAgeChange,
                    label = stringResource(R.string.age),
                    keyboardType = KeyboardType.Number,
                    modifier = Modifier.fillMaxWidth()
                )
            }



            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ProfileField(
                    value = weight,
                    onValueChange = onWeightChange,
                    label = stringResource(
                        R.string.label_with_unit,
                        stringResource(R.string.current_weight),
                        stringResource(kgLbResId(unit = unit))
                    ),
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
                ProfileField(
                    value = targetWeight,
                    onValueChange = onTargetWeightChange,
                    label = stringResource(
                        R.string.label_with_unit,
                        stringResource(R.string.target_weight),
                        stringResource(kgLbResId(unit = unit))
                    ),
                    keyboardType = KeyboardType.Decimal,
                    modifier = Modifier.weight(1f)
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.goal_type),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    GoalOption.entries.forEach { option ->
                        SelectablePill(
                            text = stringResource(option.titleResId),
                            selected = goal == option,
                            onClick = { onGoalChange(option) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        SectionCard(title = stringResource(R.string.activity_level)) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ActivityOption.entries.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { option ->
                            SelectablePill(
                                text = stringResource(option.titleResId),
                                selected = activity == option,
                                onClick = { onActivityChange(option) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }
    }
}