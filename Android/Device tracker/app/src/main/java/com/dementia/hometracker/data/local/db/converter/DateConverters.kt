package com.dementia.hometracker.data.local.db.converter

import androidx.room.ProvidedTypeConverter
import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@ProvidedTypeConverter
class DateConverters {
    @TypeConverter
    fun fromJson(value: String?): List<String> =
        value?.let { Json.decodeFromString(it) } ?: emptyList()

    @TypeConverter
    fun toJson(list: List<String>): String = Json.encodeToString(list)
}
