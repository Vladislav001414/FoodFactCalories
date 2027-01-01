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
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.foodfactcalories.domain.model.UnitSystem
import com.example.foodfactcalories.presentation.components.PageTitle
import com.example.foodfactcalories.presentation.components.SectionTitle
import com.example.foodfactcalories.presentation.util.gramsOzResId
import com.example.foodfactcalories.presentation.util.gramsToOz

@Composable
fun FoodDetailsScreen(
    foodItem: FoodItem?,
    unit: UnitSystem,
    onBack: () -> Unit,
    onAdded: () -> Unit,
    onSliderValueChange: (weight: Int) -> Unit
) {
    val grams = foodItem?.weight?.toFloat() ?: 100F
    val calories = foodItem?.calories ?: 0F
    val sliderState = rememberSliderState(
        value = grams,
        trackRange = 25f..500f
    )

    LaunchedEffect(grams) {
        if (!sliderState.isDragging && sliderState.value.toInt() != grams.toInt()) {
            sliderState.value = grams.coerceIn(25f, 500f)
        }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(20.dp)
    ) {
        IconButton(onClick = onBack) {
            Icon(
                painterResource(R.drawable.round_arrow_back_ios_24),
                contentDescription = stringResource(R.string.back)
            ) }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
                .clip(RoundedCornerShape(26.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = foodItem?.image,
                contentDescription = foodItem?.title ?: "",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize(),
                placeholder = painterResource(R.drawable.round_restaurant_24),
                error = painterResource(R.drawable.round_restaurant_24),

            )
        }
        Spacer(Modifier.height(22.dp))
        PageTitle(foodItem?.title ?: "", stringResource(R.string.plain_food_details))
        Spacer(Modifier.height(18.dp))
        SectionTitle(stringResource(R.string.portion_size))
        Text(
            "${gramsToOz(grams.toDouble(), unit = unit)} ${stringResource(gramsOzResId(unit = unit))}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )
        Slider(
            state = sliderState,
            onValueChange = { newValue ->
                sliderState.value = newValue
                onSliderValueChange(newValue.toInt())
            }
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                "${gramsToOz(25.0, unit = unit)} ${stringResource(gramsOzResId(unit = unit))}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                "${gramsToOz(500.0, unit = unit)} ${stringResource(gramsOzResId(unit = unit))}",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(18.dp))
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.calories))
                    Text("$calories ${stringResource(R.string.unit_kcal)}", fontWeight = FontWeight.Bold)
                }
                HorizontalDivider()
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.protein))
                    Text("${gramsToOz(foodItem?.protein ?: 0.0, unit = unit)} ${stringResource(gramsOzResId(unit = unit))}")
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.carbs))
                    Text("${gramsToOz(foodItem?.carbs ?: 0.0, unit = unit)} ${stringResource(gramsOzResId(unit = unit))}")
                }
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(stringResource(R.string.fat))
                    Text("${gramsToOz(foodItem?.fat ?: 0.0, unit = unit)} ${stringResource(gramsOzResId(unit = unit))}")
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onAdded,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .weight(1f),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(painterResource(R.drawable.round_check_24), null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.add_to_diary))
        }
    }
}