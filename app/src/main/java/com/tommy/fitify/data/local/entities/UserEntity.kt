package com.tommy.fitify.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val name: String,
    val email: String,
    val profileImage: String?,
    val age: Int,
    val weight: Float, // in kg
    val height: Float, // in cm
    val gender: String,
    val createdAt: Long
)
