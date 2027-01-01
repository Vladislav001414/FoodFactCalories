package com.example.foodfactcalories.data.local.database

import androidx.room3.ColumnTypeConverter
import java.time.LocalDate
import java.time.LocalTime

class DateTimeConverters {

    @ColumnTypeConverter
    fun fromLocalDate(date: LocalDate?): String? = date?.toString()

    @ColumnTypeConverter
    fun toLocalDate(value: String?): LocalDate? = value?.let { LocalDate.parse(it) }

    @ColumnTypeConverter
    fun fromLocalTime(time: LocalTime?): String? = time?.toString()

    @ColumnTypeConverter
    fun toLocalTime(value: String?): LocalTime? = value?.let { LocalTime.parse(it) }
}
