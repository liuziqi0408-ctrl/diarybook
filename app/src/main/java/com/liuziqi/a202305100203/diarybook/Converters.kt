package com.liuziqi.a202305100203.diarybook

import androidx.room.TypeConverter
import java.util.Date

object Converters {

    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }

    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}