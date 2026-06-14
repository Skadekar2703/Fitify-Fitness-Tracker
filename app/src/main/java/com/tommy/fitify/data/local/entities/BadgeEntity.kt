package com.tommy.fitify.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey val badgeId: String,
    val title: String,
    val description: String,
    val iconName: String,
    val unlockedAt: Long? = null // null if locked
)
