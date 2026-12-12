package com.personal.chronicles.data

import androidx.room.TypeConverter
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class Converters {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    @TypeConverter
    fun fromTimestamp(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it, formatter) }
    }

    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime?): String? {
        return date?.format(formatter)
    }
    
    @TypeConverter
    fun fromIntSet(set: Set<Int>?): String? {
        return set?.joinToString(",")
    }
    
    @TypeConverter
    fun toIntSet(value: String?): Set<Int>? {
        if (value.isNullOrEmpty()) return emptySet()
        return value.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }
}
