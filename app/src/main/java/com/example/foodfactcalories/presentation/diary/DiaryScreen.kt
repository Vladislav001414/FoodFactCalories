package com.example.foodfactcalories.presentation.diary

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.DiaryMainFoodItem
import com.example.foodfactcalories.domain.model.MealType
import com.example.foodfactcalories.domain.model.MealTypeStatistic
import com.example.foodfactcalories.domain.model.NutrientStatistic
import com.example.foodfactcalories.presentation.components.DayChip
import com.example.foodfactcalories.presentation.components.ScreenColumn
import com.example.foodfactcalories.presentation.components.SectionTitle
import com.example.foodfactcalories.presentation.components.recentDays
import com.example.foodfactcalories.ui.theme.CarbsColor
import com.example.foodfactcalories.ui.theme.FatColor
import com.example.foodfactcalories.ui.theme.ProteinColor
import java.time.LocalDate

@Composable
fun DiaryScreen(
    foodsList: List<DiaryMainFoodItem>,
    nutrientStatistic: NutrientStatistic,
    mealTypeStatistic: MealTypeStatistic,
    onAddFood: (mealType: MealType?, date: LocalDate) -> Unit,
    onEditFood: (id: Int?) -> Unit,
    onDeleteFood: (id: Int) -> Unit,
    onDateSelected: (date: LocalDate) -> Unit
) {
    val days = remember { recentDays() } // recentDays(8), если нужно 3.12..10.12

    ScreenColumn {
        Spacer(Modifier.height(20.dp))

        // Закреплённая шапка
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(
                    text = stringResource(R.string.greeting),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Your diary",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_calendar_month_24),
                    contentDescription = null,
                    modifier = Modifier.padding(12.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }

        Spacer(Modifier.height(18.dp))

        // Закреплённый ряд дат
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.forEach { day ->
                key(day.date) {
                    DayChip(
                        label = day.label,
                        selected = day.date == nutrientStatistic.date,
                        onClick = { onDateSelected(day.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        // Всё остальное листается единым списком
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
        ) {
            item(key = "calories_card") {
                CaloriesCard(
                    currentKcal = nutrientStatistic.currentKcal,
                    targetKcal = nutrientStatistic.targetKcal
                )
            }

            item(key = "macro_summary") {
                MacroSummary(nutrientStatistic = nutrientStatistic)
            }

            item(key = "food_diary_header") {
                Spacer(Modifier.height(4.dp))
                SectionTitle(
                    title = stringResource(R.string.food_diary),
                    trailing = "＋ Add",
                    onTrailing = { onAddFood(null, nutrientStatistic.date) }
                )
            }

            item(key = "meal_breakfast") {
                MealCard(
                    title = stringResource(R.string.breakfast),
                    time = "8:30 AM",
                    total = mealTypeStatistic.breakfastKcal,
                    foods = foodsList.filter{ it.mealType == MealType.BREAKFAST},
                    onAdd = { onAddFood(MealType.BREAKFAST, nutrientStatistic.date) },
                    onEdit = { id -> onEditFood(id) },
                    onDelete = { id -> onDeleteFood(id) }
                )
            }

            item(key = "meal_lunch") {
                MealCard(
                    title = stringResource(R.string.lunch),
                    time = "12:45 PM",
                    total = mealTypeStatistic.lunchKcal,
                    foods = foodsList.filter { it.mealType == MealType.LUNCH },
                    onAdd = { onAddFood(MealType.LUNCH, nutrientStatistic.date) },
                    onEdit = { id -> onEditFood(id) },
                    onDelete = { id -> onDeleteFood(id) }
                )
            }

            item(key = "meal_snacks") {
                MealCard(
                    title = stringResource(R.string.snacks),
                    time = "3:15 PM",
                    total = mealTypeStatistic.snacksKcal,
                    foods = foodsList.filter { it.mealType == MealType.SNACK },
                    onAdd = { onAddFood(MealType.SNACK, nutrientStatistic.date) },
                    onEdit = { id -> onEditFood(id) },
                    onDelete = { id -> onDeleteFood(id) }
                )
            }

            item(key = "meal_dinner") {
                MealCard(
                    title = stringResource(R.string.dinner),
                    time = "Not added yet",
                    total = mealTypeStatistic.dinnerKcal,
                    foods = foodsList.filter { it.mealType == MealType.DINNER },
                    onAdd = { onAddFood(MealType.DINNER, nutrientStatistic.date) },
                    onEdit = { id -> onEditFood(id) },
                    onDelete = { id -> onDeleteFood(id) }
                )
            }
        }
    }
}


@Composable
private fun CaloriesCard(currentKcal: Int, targetKcal: Int) {
    val safeTarget = targetKcal.coerceAtLeast(1)
    val progress = (currentKcal.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)

    Card(
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.calories),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "$currentKcal",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text(
                    text = "of $targetKcal kcal",
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = .8f)
                )
                Spacer(Modifier.height(14.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.onPrimary,
                    trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = .2f)
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${targetKcal - currentKcal} kcal remaining",
                    color = MaterialTheme.colorScheme.onPrimary,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Spacer(Modifier.width(12.dp))
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(94.dp)
            ) {
                CircularProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxSize(),
                    strokeWidth = 9.dp,
                    color = MaterialTheme.colorScheme.onPrimary,
                    trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = .18f)
                )
                Icon(
                    painter = painterResource(R.drawable.round_local_fire_department_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
private fun MacroSummary(nutrientStatistic: NutrientStatistic) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        SectionTitle(stringResource(R.string.macros))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MacroCard(
                name = stringResource(R.string.protein),
                current = "${nutrientStatistic.currentProtein}",
                target = "${nutrientStatistic.targetProtein}",
                color = ProteinColor,
                modifier = Modifier.weight(1f)
            )
            MacroCard(
                name = stringResource(R.string.carbs),
                current = "${nutrientStatistic.currentCarbohydrates}",
                target = "${nutrientStatistic.targetCarbohydrates}",
                color = CarbsColor,
                modifier = Modifier.weight(1f)
            )
            MacroCard(
                name = stringResource(R.string.fat),
                current = "${nutrientStatistic.currentFat}",
                target = "${nutrientStatistic.targetFat}",
                color = FatColor,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun MacroCard(
    name: String,
    current: String,
    target: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = name,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "$current g",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Text(
                text = "of $target",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun MealCard(
    title: String,
    time: String,
    total: Int,
    foods: List<DiaryMainFoodItem>,
    onAdd: () -> Unit,
    onEdit: (id: Int) -> Unit,
    onDelete: (id: Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Шапка приёма пищи
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = title,
                        fontWeight = FontWeight.SemiBold,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = time,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Text(
                    text = stringResource(R.string.kcal_value, total),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.width(10.dp))

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
                        .clickable(onClick = onAdd),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.round_add_24),
                        contentDescription = stringResource(R.string.add_food),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            // Список продуктов внутри приёма пищи
            if (foods.isEmpty()) {
                Text(
                    text = stringResource(R.string.empty_meal_log),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    foods.forEach { item ->
                        MealFoodRow(
                            item = item,
                            onEdit = { onEdit(item.id) },
                            onDelete = { onDelete(item.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MealFoodRow(
    item: DiaryMainFoodItem,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val deleteInteractionSource = remember { MutableInteractionSource() }
    val isDeletePressed by deleteInteractionSource.collectIsPressedAsState()

    val deleteContainerColor = if (isDeletePressed) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
    }

    val deleteIconTint = if (isDeletePressed) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.55f))
            .clickable(onClick = onEdit)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = item.image,
                contentDescription = item.title,
                contentScale = ContentScale.Fit,
                placeholder = painterResource(R.drawable.round_restaurant_24),
                error = painterResource(R.drawable.round_restaurant_24),
                modifier = Modifier.size(20.dp)
            )
        }

        Text(
            text = item.title,
            modifier = Modifier
                .weight(1f)
                .padding(start = 12.dp, end = 8.dp),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Text(
            text = stringResource(R.string.kcal_value, item.calories),
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.width(10.dp))

        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(deleteContainerColor)
                .clickable(
                    interactionSource = deleteInteractionSource,
                    indication = null,
                    onClick = onDelete
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.round_delete_outline_24),
                contentDescription = stringResource(R.string.delete_food),
                tint = deleteIconTint,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}