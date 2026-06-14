package com.tommy.fitify.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "activities")
data class ActivityEntity(
    @PrimaryKey val activityId: String,
    val userId: String,
    val activityType: String, // WALKING, RUNNING, CYCLING
    val distance: Float,      // in kilometers
    val duration: Long,       // in milliseconds
    val avgSpeed: Float,      // in km/h
    val maxSpeed: Float,      // in km/h
    val calories: Int,
    val startTime: Long,
    val endTime: Long,
    val routePoints: List<LatLngPoint>
)
