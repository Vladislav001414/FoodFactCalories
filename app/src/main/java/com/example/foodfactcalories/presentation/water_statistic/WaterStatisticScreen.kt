package com.example.foodfactcalories.presentation.water_statistic

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.foodfactcalories.R
import com.example.foodfactcalories.domain.model.WaterItem
import com.example.foodfactcalories.domain.model.WaterStatistic
import com.example.foodfactcalories.presentation.components.DayChip
import com.example.foodfactcalories.presentation.components.PageTitle
import com.example.foodfactcalories.presentation.components.PersonalScreenColumn
import com.example.foodfactcalories.presentation.components.SectionTitle
import com.example.foodfactcalories.presentation.components.recentDays
import java.time.LocalDate
import kotlin.math.roundToInt

private data class WaterLogEntry(
    val id: Int,
    val volumeMl: Int,
    val timeLabel: String
)

private data class DayItem(
    val dayShortRes: Int,
    val dayNumber: String
)

@Composable
fun WaterStatisticsScreen(waterList: List<WaterItem>, waterStatistic: WaterStatistic, onAddWater: (volume: Int) -> Unit, onDeleteWater: (id: Int) -> Unit, onDateSelected: (date: LocalDate) -> Unit) {
    val dailyGoalMl = waterStatistic.targetWater
    val days = remember { recentDays() }
    val presets = listOf(100, 250, 500, 750, 1000)

    val weekDays = remember {
        listOf(
            DayItem(R.string.day_mon_short, "27"),
            DayItem(R.string.day_tue_short, "28"),
            DayItem(R.string.day_wed_short, "29"),
            DayItem(R.string.day_thu_short, "30"),
            DayItem(R.string.day_fri_short, "1"),
            DayItem(R.string.day_sat_short, "2"),
            DayItem(R.string.day_sun_short, "3")
        )
    }
    var selectedDayIndex by remember { mutableIntStateOf(5) }

    var showCustomDialog by remember { mutableStateOf(false) }

    val consumedMl = waterStatistic.currentWater
    val remainingMl = (dailyGoalMl - consumedMl).coerceAtLeast(0)
    val progress = (consumedMl.toFloat() / dailyGoalMl.toFloat()).coerceIn(0f, 1f)
    val percentCompleted = ((consumedMl.toFloat() / dailyGoalMl.toFloat()) * 100).roundToInt()

    fun addWater(amountMl: Int) {
        if (amountMl <= 0) return
        onAddWater(amountMl)
    }

    PersonalScreenColumn {
        Spacer(Modifier.height(18.dp))

        // Шапка как на экране Your diary
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.hydration_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(2.dp))
                PageTitle(title = stringResource(R.string.hydration_title))
            }

            IconButton(
                onClick = { selectedDayIndex = 5 },
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_calendar_today_24),
                    contentDescription = stringResource(R.string.select_day),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // Полоска дней недели как в Your diary
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            days.forEach { day ->
                key(day.date) {
                    DayChip(
                        label = day.label,
                        selected = day.date == waterStatistic.date,
                        onClick = { onDateSelected(day.date) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Spacer(Modifier.height(18.dp))

        // Главная акцентная карточка (аналог карточки Calories с Your diary)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.water_intake),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                        Text(
                            text = stringResource(R.string.volume_ml_value, consumedMl),
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Text(
                            text = stringResource(R.string.of_water_goal, dailyGoalMl),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                        )
                    }

                    // Круговой прогресс с каплей внутри
                    Box(
                        modifier = Modifier.size(84.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.size(84.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f),
                            strokeWidth = 7.dp,
                            strokeCap = StrokeCap.Round
                        )
                        Icon(
                            painter = painterResource(R.drawable.round_water_drop_24),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape),
                    color = MaterialTheme.colorScheme.onPrimary,
                    trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f)
                )

                Text(
                    text = if (remainingMl > 0) {
                        stringResource(R.string.water_remaining, remainingMl)
                    } else {
                        stringResource(R.string.water_goal_reached)
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Быстрое добавление: 100, 250, 500, 750, 1000 и Custom
        SectionTitle(
            title = stringResource(R.string.quick_add_water),
            trailing = if (waterList.isNotEmpty()) stringResource(R.string.undo_last) else null,
            onTrailing = {
                if (waterList.isNotEmpty()) {
                    TODO()
                }
            }
        )

        Spacer(Modifier.height(10.dp))

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.take(3).forEach { amount ->
                    WaterPresetPill(
                        label = stringResource(R.string.add_amount_ml, amount),
                        onClick = { addWater(amount) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                presets.drop(3).forEach { amount ->
                    WaterPresetPill(
                        label = stringResource(R.string.add_amount_ml, amount),
                        onClick = { addWater(amount) },
                        modifier = Modifier.weight(1f)
                    )
                }

                WaterPresetPill(
                    label = stringResource(R.string.custom_amount),
                    onClick = { showCustomDialog = true },
                    highlighted = true,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Сводка в три колонки (как блок Macronutrients на Your diary)
        Text(
            text = stringResource(R.string.today_summary),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                SummaryMetric(
                    dotColor = MaterialTheme.colorScheme.primary,
                    title = stringResource(R.string.completed_label),
                    value = "$percentCompleted%",
                    subtitle = stringResource(R.string.of_water_goal, dailyGoalMl),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetric(
                    dotColor = MaterialTheme.colorScheme.secondary,
                    title = stringResource(R.string.glasses_label),
                    value = String.format("%.1f", consumedMl / 250f),
                    subtitle = stringResource(R.string.volume_ml_value, 250),
                    modifier = Modifier.weight(1f)
                )
                SummaryMetric(
                    dotColor = MaterialTheme.colorScheme.tertiary,
                    title = stringResource(R.string.weekly_avg_label),
                    value = "1950 ml",
                    subtitle = "88%",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Журнал выпитой воды (аналог Food diary + Add)
        SectionTitle(
            title = stringResource(R.string.water_log_title),
            trailing = stringResource(R.string.add_plus),
            onTrailing = { showCustomDialog = true }
        )

        Spacer(Modifier.height(10.dp))

        if (waterList.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Text(
                    text = stringResource(R.string.empty_water_log),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                waterList.forEach { entry ->
                    WaterLogEntryCard(entry = entry, onDelete = { onDeleteWater(entry.id) })
                }
            }
        }

        Spacer(Modifier.height(28.dp))
    }

    if (showCustomDialog) {
        CustomWaterDialog(
            onDismiss = { showCustomDialog = false },
            onConfirm = { customMl ->
                addWater(customMl)
                showCustomDialog = false
            }
        )
    }
}





@Composable
internal fun WaterLogEntryCard(
    entry: WaterItem,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val deleteInteractionSource = remember { MutableInteractionSource() }
    val isDeletePressed by deleteInteractionSource.collectIsPressedAsState()

    val deleteContainerColor = if (isDeletePressed) {
        MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
    }

    val deleteIconTint = if (isDeletePressed) {
        MaterialTheme.colorScheme.error
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    val formattedTime = remember(entry.time) {
        entry.time.toString()
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.round_water_drop_24),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = stringResource(R.string.water_entry_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = stringResource(R.string.volume_ml_value, entry.volume),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(Modifier.width(10.dp))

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
                    contentDescription = stringResource(R.string.delete_water_entry),
                    tint = deleteIconTint,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
    }
}
@Composable
private fun WaterPresetPill(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val backgroundColor = if (highlighted) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (highlighted) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    val textColor = if (highlighted) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(backgroundColor)
            .border(1.dp, borderColor, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp, horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
private fun SummaryMetric(
    dotColor: androidx.compose.ui.graphics.Color,
    title: String,
    value: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(dotColor, CircleShape)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun CustomWaterDialog(
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var input by remember { mutableStateOf("300") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = stringResource(R.string.custom_water_dialog_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            OutlinedTextField(
                value = input,
                onValueChange = { value ->
                    if (value.length <= 4 && value.all(Char::isDigit)) {
                        input = value
                    }
                },
                label = { Text(stringResource(R.string.custom_water_input_label)) },
                suffix = { Text(stringResource(R.string.ml_unit)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = input.toIntOrNull() ?: 0
                    if (amount > 0) onConfirm(amount)
                }
            ) {
                Text(
                    text = stringResource(R.string.add_action),
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel_action))
            }
        }
    )
}