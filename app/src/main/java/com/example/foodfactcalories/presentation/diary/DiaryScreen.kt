package com.example.foodfactcalories.presentation.diary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.NutrientStatistic
import com.example.foodfactcalories.presentation.components.ScreenColumn
import com.example.foodfactcalories.presentation.components.SectionTitle
import com.example.foodfactcalories.ui.theme.CarbsColor
import com.example.foodfactcalories.ui.theme.FatColor
import com.example.foodfactcalories.ui.theme.ProteinColor
import java.time.LocalDate

@Composable
fun DiaryScreen(foodsList: List<DiaryFoodItem>, nutrientStatistic: NutrientStatistic, onAddFood: (mealType: MealType?, date: LocalDate) -> Unit, onEditFood: (id: Int?) -> Unit, onDateSelected: (date: LocalDate) -> Unit) {
    val days = remember { recentDays() } // recentDays(8), если нужно 3.12..10.12

    ScreenColumn {
        Spacer(Modifier.height(20.dp))
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(stringResource(R.string.greeting), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Your diary", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(
                    painterResource(R.drawable.round_calendar_month_24),
                    null,
                    modifier = Modifier.padding(12.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            days.forEach { day ->
                key(day.date) {
                    DayChip(
                        label = day.label,
                        selected = day.date == nutrientStatistic.date,
                        onClick = {
                            onDateSelected(day.date)
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        CaloriesCard(
            currentKcal = nutrientStatistic.currentKcal,
            targetKcal = nutrientStatistic.targetKcal
        )
        Spacer(Modifier.height(18.dp))
        MacroSummary(nutrientStatistic = nutrientStatistic)
        Spacer(Modifier.height(22.dp))
        SectionTitle(stringResource(R.string.food_diary), "＋ Add", onTrailing = { onAddFood(null, nutrientStatistic.date) })
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                MealCard(
                    stringResource(R.string.breakfast),
                    "8:30 AM",
                    420,
                    foodsList.toMainFoodItems(MealType.BREAKFAST),
                    onAdd = {onAddFood(MealType.BREAKFAST, nutrientStatistic.date)},
                    onEdit = {id ->
                        onEditFood(id)
                    }
                )
            }
            item {
                MealCard(
                    stringResource(R.string.lunch),
                    "12:45 PM",
                    560,
                    foodsList.toMainFoodItems(MealType.LUNCH),
                    onAdd = {onAddFood(MealType.LUNCH, nutrientStatistic.date)},
                    onEdit = { id -> onEditFood(id)
                    }
                )
            }
            item {
                MealCard(
                    stringResource(R.string.snacks),
                    "3:15 PM",
                    180,
                    foodsList.toMainFoodItems(MealType.SNACK),
                    onAdd = {onAddFood(MealType.SNACK, nutrientStatistic.date)},
                    onEdit = { id -> onEditFood(id)
                    }
                )
            }
            item {
                MealCard(
                    stringResource(R.string.dinner),
                    "Not added yet",
                    0,
                    foodsList.toMainFoodItems(MealType.DINNER),
                    onAdd = {onAddFood(MealType.DINNER, nutrientStatistic.date)},
                    onEdit = { id -> onEditFood(id)
                    }
                )
            }
        }
    }
}

@Composable
private fun DayChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier
            .height(58.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                lineHeight = 19.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun CaloriesCard(currentKcal: Int, targetKcal: Int) {
    val progress = (currentKcal / targetKcal).toFloat()
    Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
        Row(Modifier
            .fillMaxWidth()
            .padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.calories), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                Spacer(Modifier.height(6.dp))
                Text("$currentKcal", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                Text("of $targetKcal kcal", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(progress = { progress }, modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(CircleShape),
                    color = MaterialTheme.colorScheme.onPrimary, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = .2f))
                Spacer(Modifier.height(6.dp))
                Text("${targetKcal - currentKcal} kcal remaining", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(12.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(94.dp)) {
                CircularProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxSize(), strokeWidth = 9.dp,
                    color = MaterialTheme.colorScheme.onPrimary, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = .18f))
                Icon(painterResource(R.drawable.round_local_fire_department_24), null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(32.dp))
            }
        }
    }
}

@Composable
private fun MacroSummary(nutrientStatistic: NutrientStatistic) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(stringResource(R.string.macros))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroCard(stringResource(R.string.protein), "${nutrientStatistic.currentProtein}", "${nutrientStatistic.targetProtein}", ProteinColor, Modifier.weight(1f))
            MacroCard(stringResource(R.string.carbs), "${nutrientStatistic.currentCarbohydrates}", "${nutrientStatistic.targetCarbohydrates}", CarbsColor, Modifier.weight(1f))
            MacroCard(stringResource(R.string.fat), "${nutrientStatistic.currentFat}", "${nutrientStatistic.targetFat}", FatColor, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MacroCard(name: String, current: String, target: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
            )
            Text(name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$current g", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("of $target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MealCard(title: String, time: String, total: Int, foods: List<DiaryMainFoodItem>, onAdd: () -> Unit, onEdit: (id: Int) -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier
            .fillMaxWidth()
            .padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                    Text(time, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                }
                Text("$total kcal", fontWeight = FontWeight.SemiBold)
                IconButton(onClick = onAdd) { Icon(painterResource(R.drawable.round_add_24), contentDescription = "Add food", tint = MaterialTheme.colorScheme.primary) }
            }
            foods.forEach { item ->
                Row(Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp)
                    .clickable{onEdit(item.id)},
                    verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = item.image,
                            contentDescription = item.title,
                            contentScale = ContentScale.Fit,
                            placeholder = painterResource(R.drawable.round_restaurant_24),
                            error = painterResource(R.drawable.round_restaurant_24),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(item.title, Modifier
                        .weight(1f)
                        .padding(start = 10.dp), style = MaterialTheme.typography.bodyMedium)
                    Text("${item.calories} kcal", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (foods.isEmpty()) {
                Text("Nothing logged yet. Add your first meal.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
