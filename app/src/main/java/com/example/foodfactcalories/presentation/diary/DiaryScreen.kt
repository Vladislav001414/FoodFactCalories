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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.DiaryFoodItem
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.FoodItem
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.presentation.components.ScreenColumn
import com.example.foodfactcalories.presentation.components.SectionTitle
import com.example.foodfactcalories.ui.theme.CarbsColor
import com.example.foodfactcalories.ui.theme.FatColor
import com.example.foodfactcalories.ui.theme.ProteinColor

@Composable
fun DiaryScreen(foodsList: List<DiaryFoodItem>, onAddFood: (MealType?) -> Unit) {
    val days = listOf("M\n20", "T\n21", "W\n22", "T\n23", "F\n24", "S\n25", "S\n26")
    var selectedDay by remember { mutableIntStateOf(6) }
    ScreenColumn {
        Spacer(Modifier.height(20.dp))
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text(stringResource(R.string.greeting), color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Your diary", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                Icon(painterResource(R.drawable.round_calendar_month_24), null, modifier = Modifier.padding(12.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        Spacer(Modifier.height(18.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            days.forEachIndexed { index, day ->
                val selected = index == selectedDay
                Surface(
                    modifier = Modifier.weight(1f).height(58.dp).clickable { selectedDay = index },
                    shape = RoundedCornerShape(16.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(day, lineHeight = 19.sp, fontWeight = FontWeight.SemiBold,
                            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        CaloriesCard()
        Spacer(Modifier.height(18.dp))
        MacroSummary()
        Spacer(Modifier.height(22.dp))
        SectionTitle(stringResource(R.string.food_diary), "＋ Add", onTrailing = { onAddFood(null) })
        Spacer(Modifier.height(8.dp))
        LazyColumn(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item { MealCard(stringResource(R.string.breakfast), "8:30 AM", 420, foodsList.toMainFoodItems(
                MealType.BREAKFAST), onAdd = {onAddFood(MealType.BREAKFAST)}) }
            item { MealCard(stringResource(R.string.lunch), "12:45 PM", 560, foodsList.toMainFoodItems(
                MealType.LUNCH), onAdd = {onAddFood(MealType.LUNCH)}) }
            item { MealCard(stringResource(R.string.snacks), "3:15 PM", 180, foodsList.toMainFoodItems(
                MealType.SNACK), onAdd = {onAddFood(MealType.SNACK)}) }
            item { MealCard(stringResource(R.string.dinner), "Not added yet", 0, foodsList.toMainFoodItems(
                MealType.DINNER), onAdd = {onAddFood(MealType.DINNER)}) }
        }
    }
}

@Composable
private fun CaloriesCard() {
    val eaten = 1160
    val goal = 2100
    val progress = eaten.toFloat() / goal
    Card(shape = RoundedCornerShape(26.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
        Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.calories), color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                Spacer(Modifier.height(6.dp))
                Text("$eaten", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimary)
                Text("of $goal kcal", color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f))
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(7.dp).clip(CircleShape),
                    color = MaterialTheme.colorScheme.onPrimary, trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = .2f))
                Spacer(Modifier.height(6.dp))
                Text("${goal - eaten} kcal remaining", color = MaterialTheme.colorScheme.onPrimary, style = MaterialTheme.typography.labelLarge)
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
private fun MacroSummary() {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(stringResource(R.string.macros))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroCard(stringResource(R.string.protein), "72", "120 g", ProteinColor, Modifier.weight(1f))
            MacroCard(stringResource(R.string.carbs), "128", "240 g", CarbsColor, Modifier.weight(1f))
            MacroCard(stringResource(R.string.fat), "38", "70 g", FatColor, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MacroCard(name: String, current: String, target: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Card(modifier, shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(color))
            Text(name, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("$current g", fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Text("of $target", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun MealCard(title: String, time: String, total: Int, foods: List<DiaryMainFoodItem>, onAdd: () -> Unit) {
    Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.fillMaxWidth().padding(15.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                    Text(time, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.labelSmall)
                }
                Text("$total kcal", fontWeight = FontWeight.SemiBold)
                IconButton(onClick = onAdd) { Icon(painterResource(R.drawable.round_add_24), contentDescription = "Add food", tint = MaterialTheme.colorScheme.primary) }
            }
            foods.forEach { item ->
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                        AsyncImage(
                            model = item.image,
                            contentDescription = item.title,
                            contentScale = ContentScale.Fit,
                            placeholder = painterResource(R.drawable.round_restaurant_24),
                            error = painterResource(R.drawable.round_restaurant_24),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Text(item.title, Modifier.weight(1f).padding(start = 10.dp), style = MaterialTheme.typography.bodyMedium)
                    Text("${item.calories} kcal", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (foods.isEmpty()) {
                Text("Nothing logged yet. Add your first meal.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}
