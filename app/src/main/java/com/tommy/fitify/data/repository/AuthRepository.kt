package com.tommy.fitify.data.repository

import com.tommy.fitify.data.local.entities.UserEntity
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    val currentUser: Flow<UserEntity?>
    suspend fun login(email: String, password: String): Result<UserEntity>
    suspend fun register(
        email: String,
        password: String,
        name: String,
        age: Int,
        weight: Float,
        height: Float,
        gender: String
    ): Result<UserEntity>
    suspend fun loginWithGoogle(idToken: String): Result<UserEntity>
    suspend fun logout(): Result<Unit>
    suspend fun updateProfile(
        name: String,
        age: Int,
        weight: Float,
        height: Float,
        gender: String
    ): Result<UserEntity>
}
