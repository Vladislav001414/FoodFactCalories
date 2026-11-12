package com.example.foodfactcalories.presentation.profile

import androidx.compose.foundation.background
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.foodfactcalories.R
import com.example.foodfactcalories.presentation.components.PageTitle
import com.example.foodfactcalories.presentation.components.ScreenColumn

@Composable
fun ProfileScreen(onSettings: () -> Unit) {
    var height by remember { mutableStateOf("175") }
    var weight by remember { mutableStateOf("65.0") }
    var targetWeight by remember { mutableStateOf("62.0") }
    var age by remember { mutableStateOf("21") }
    var activity by remember { mutableStateOf("Moderately active") }
    var goal by remember { mutableStateOf("Lose weight") }
    ScreenColumn {
        Spacer(Modifier.height(22.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(58.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
                Icon(painterResource(R.drawable.round_person_24), null, modifier = Modifier.size(32.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Column(Modifier.weight(1f).padding(start = 14.dp)) {
                PageTitle(stringResource(R.string.profile_title), "Set up your nutrition goals")
            }
            IconButton(onClick = onSettings) { Icon(painterResource(R.drawable.round_settings_24), contentDescription = "Settings") }
        }
        Spacer(Modifier.height(22.dp))
        Text(stringResource(R.string.personal_details), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(height, { height = it }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.height) + " (cm)") }, singleLine = true)
            OutlinedTextField(age, { age = it }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.age)) }, singleLine = true)
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(weight, { weight = it }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.current_weight) + " (kg)") }, singleLine = true)
            OutlinedTextField(targetWeight, { targetWeight = it }, modifier = Modifier.weight(1f), label = { Text(stringResource(R.string.target_weight) + " (kg)") }, singleLine = true)
        }
        Spacer(Modifier.height(18.dp))
        Text(stringResource(R.string.activity_level), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        listOf("Sedentary", "Lightly active", "Moderately active", "Very active").forEach { option ->
            Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { activity = option }.padding(vertical = 8.dp, horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = activity == option, onClick = { activity = option })
                Text(option, modifier = Modifier.padding(start = 8.dp))
            }
        }
        Spacer(Modifier.height(12.dp))
        Text(stringResource(R.string.goal_type), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Lose weight", "Maintain weight", "Gain weight").forEach { option ->
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { goal = option }.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = goal == option, onClick = { goal = option })
                    Text(option, modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        Button(onClick = { }, modifier = Modifier.fillMaxWidth().height(52.dp), shape = RoundedCornerShape(16.dp)) { Text(stringResource(R.string.save_profile)) }
        Spacer(Modifier.height(20.dp))
    }
}
