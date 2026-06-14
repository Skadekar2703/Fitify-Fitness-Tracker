package com.tommy.fitify.data.local

import androidx.room.TypeConverter
import com.tommy.fitify.data.local.entities.LatLngPoint

class Converters {
    @TypeConverter
    fun fromLatLngList(value: List<LatLngPoint>?): String {
        if (value.isNullOrEmpty()) return ""
        return value.joinToString(";") { "${it.latitude},${it.longitude},${it.timestamp}" }
    }

    @TypeConverter
    fun toLatLngList(value: String?): List<LatLngPoint> {
        if (value.isNullOrEmpty()) return emptyList()
        return value.split(";").mapNotNull {
            val parts = it.split(",")
            if (parts.size == 3) {
                LatLngPoint(
                    latitude = parts[0].toDoubleOrNull() ?: 0.0,
                    longitude = parts[1].toDoubleOrNull() ?: 0.0,
                    timestamp = parts[2].toLongOrNull() ?: 0L
                )
            } else null
        }
    }
}
