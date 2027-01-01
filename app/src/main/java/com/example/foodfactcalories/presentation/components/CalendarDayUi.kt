package com.example.foodfactcalories.presentation.components

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.foodfactcalories.R
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@get:StringRes
private val DayOfWeek.shortLetter: Int
    get() = when (this) {
        DayOfWeek.MONDAY -> R.string.day_mon_short
        DayOfWeek.TUESDAY -> R.string.day_tue_short
        DayOfWeek.WEDNESDAY -> R.string.day_wed_short
        DayOfWeek.THURSDAY -> R.string.day_thu_short
        DayOfWeek.FRIDAY -> R.string.day_fri_short
        DayOfWeek.SATURDAY -> R.string.day_sat_short
        DayOfWeek.SUNDAY -> R.string.day_sun_short
    }

@Immutable
data class CalendarDayUi(
    val date: LocalDate,
    val shortResId: Int,
    val currentDay: String
)

fun recentDays(count: Int = 7, selectedDate: LocalDate = LocalDate.now()): List<CalendarDayUi> {
    return (count - 1 downTo 0).map { offset ->
        val date = selectedDate.minusDays(offset.toLong())
        CalendarDayUi(
            date = date,
            shortResId = date.dayOfWeek.shortLetter,
            currentDay = date.dayOfMonth.toString(),
        )
    }
}


@Composable
fun DayChip(
    dayName: String,
    dayNumber: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (selected) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Surface(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primary
        } else {
            MaterialTheme.colorScheme.surface
        },
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = dayName,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor.copy(alpha = if (selected) 0.9f else 0.6f),
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = dayNumber,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1
            )
        }
    }
}
private fun createPastAndTodaySelectableDates(): SelectableDates {
    val today = LocalDate.now(ZoneOffset.UTC)
    val todayMillis = today.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val currentYear = today.year

    return object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean =
            utcTimeMillis <= todayMillis

        override fun isSelectableYear(year: Int): Boolean =
            year <= currentYear
    }
}



@Composable
fun DatePickerButton(
    selectedDate: LocalDate,
    onDateSelected: (date: LocalDate) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val initialMillis = selectedDate.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli()
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis,
        selectableDates = remember {createPastAndTodaySelectableDates()}
    )

    Surface(
        onClick = { showDatePicker = true },
        shape = CircleShape,
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Icon(
            painter = painterResource(R.drawable.round_calendar_month_24),
            contentDescription = stringResource(R.string.select_date),
            modifier = Modifier.padding(12.dp),
            tint = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDatePicker = false
                        val selectedMillis = datePickerState.selectedDateMillis
                        if (selectedMillis != null) {
                            val selectedDate: LocalDate = Instant.ofEpochMilli(selectedMillis)
                                .atZone(ZoneOffset.UTC)
                                .toLocalDate()
                            onDateSelected(selectedDate)
                        }
                    }
                ) {
                    Text(stringResource(R.string.choose_action))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.cancel_action))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

