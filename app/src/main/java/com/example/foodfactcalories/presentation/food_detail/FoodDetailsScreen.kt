package com.example.foodfactcalories.presentation.food_detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.presentation.components.PageTitle
import com.example.foodfactcalories.presentation.components.SectionTitle
import kotlin.ranges.rangeTo

@Composable
fun FoodDetailsScreen(foodItem: FoodItem?, imageUrl: String, onBack: () -> Unit, onAdded: () -> Unit, onSliderValueChange: (weight: Int) -> Unit) {
    val grams = foodItem?.weight?.toFloat() ?: 100F
    val calories = foodItem?.calories ?: 0F
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(20.dp)) {
        IconButton(onClick = onBack) { Icon(painterResource(R.drawable.round_arrow_back_ios_24), contentDescription = "Back") }
        Spacer(Modifier.height(10.dp))
        Box(Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(26.dp)).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            AsyncImage(
                model = imageUrl,
                contentDescription = foodItem?.title ?: "",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                placeholder = painterResource(R.drawable.round_restaurant_24),
                error = painterResource(R.drawable.round_restaurant_24),

            )
        }
        Spacer(Modifier.height(22.dp))
        PageTitle(foodItem?.title ?: "", "Plain · Food details")
        Spacer(Modifier.height(18.dp))
        SectionTitle(stringResource(R.string.portion_size))
        Text("${grams.toInt()} g", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Slider(value = grams, onValueChange = {
            onSliderValueChange(it.toInt())
        }, valueRange = 25f..500f)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("25 g", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("500 g", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(18.dp))
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
            Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Calories"); Text("$calories kcal", fontWeight = FontWeight.Bold) }
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Protein"); Text("${(foodItem?.protein ?: 0)} g") }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Carbs"); Text("${(foodItem?.carbs ?: 0)} g") }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Fat"); Text("${(foodItem?.fat ?: 0)} g") }
                Text("Sample values for UI preview; connect a real food source before release.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onAdded, modifier = Modifier.fillMaxWidth().height(54.dp), shape = RoundedCornerShape(16.dp)) {
            Icon(painterResource(R.drawable.round_check_24), null); Spacer(Modifier.width(8.dp)); Text(stringResource(R.string.add_to_diary))
        }
    }
}