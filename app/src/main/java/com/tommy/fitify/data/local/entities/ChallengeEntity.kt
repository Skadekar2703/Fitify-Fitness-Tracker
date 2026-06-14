package com.tommy.fitify.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "challenges")
data class ChallengeEntity(
    @PrimaryKey val challengeId: String,
    val title: String,
    val description: String,
    val targetDistance: Float, // in km
    val activityType: String,  // WALKING, RUNNING, CYCLING, or ALL
    val targetCalories: Int,   // 0 if distance-based
    val isWeekly: Boolean,
    val rewardBadgeId: String,
    val progress: Float = 0f,  // distance or calories tracked toward this challenge
    val isCompleted: Boolean = false
)
