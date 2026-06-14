package com.tommy.fitify.data.repository

import com.tommy.fitify.data.local.entities.BadgeEntity
import com.tommy.fitify.data.local.entities.ChallengeEntity
import kotlinx.coroutines.flow.Flow

interface ChallengeRepository {
    val challengesFlow: Flow<List<ChallengeEntity>>
    val badgesFlow: Flow<List<BadgeEntity>>
    suspend fun initializeChallengesAndBadges()
    suspend fun updateChallengesAndBadgesAfterActivity(
        activityType: String,
        distance: Float,
        calories: Int,
        timestamp: Long
    )
    fun getStreakFlow(): Flow<Pair<Int, Int>> // currentStreak to longestStreak
}
