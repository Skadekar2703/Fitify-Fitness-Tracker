package com.tommy.fitify.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.tommy.fitify.data.local.dao.ActivityDao
import com.tommy.fitify.data.local.dao.BadgeDao
import com.tommy.fitify.data.local.dao.ChallengeDao
import com.tommy.fitify.data.local.entities.BadgeEntity
import com.tommy.fitify.data.local.entities.ChallengeEntity
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChallengeRepositoryImpl @Inject constructor(
    private val challengeDao: ChallengeDao,
    private val badgeDao: BadgeDao,
    private val activityDao: ActivityDao,
    @ApplicationContext private val context: Context
) : ChallengeRepository {

    private val sharedPrefs: SharedPreferences =
        context.getSharedPreferences("fitify_streak_prefs", Context.MODE_PRIVATE)

    private val _streakFlow = MutableStateFlow(
        Pair(
            sharedPrefs.getInt("current_streak", 0),
            sharedPrefs.getInt("longest_streak", 0)
        )
    )

    override val challengesFlow: Flow<List<ChallengeEntity>> = challengeDao.getAllChallengesFlow()
    override val badgesFlow: Flow<List<BadgeEntity>> = badgeDao.getAllBadgesFlow()

    override fun getStreakFlow(): Flow<Pair<Int, Int>> = _streakFlow.asStateFlow()

    override suspend fun initializeChallengesAndBadges() = withContext(Dispatchers.IO) {
        val existingBadges = badgeDao.getAllBadges()
        if (existingBadges.isEmpty()) {
            val defaultBadges = listOf(
                BadgeEntity("badge_first_walk", "First Walk", "Complete your first walking activity", "ic_walk"),
                BadgeEntity("badge_first_run", "First Run", "Complete your first running activity", "ic_run"),
                BadgeEntity("badge_first_cycle", "First Cycle", "Complete your first cycling activity", "ic_cycle"),
                BadgeEntity("badge_10_activities", "Perfect 10", "Complete 10 fitness activities", "ic_star"),
                BadgeEntity("badge_100_km", "Century Club", "Reach 100 km total distance", "ic_gold"),
                BadgeEntity("badge_500_km", "Elite Runner", "Reach 500 km total distance", "ic_trophy")
            )
            badgeDao.insertBadges(defaultBadges)
        }

        val existingChallenges = challengeDao.getAllChallenges()
        if (existingChallenges.isEmpty()) {
            val defaultChallenges = listOf(
                ChallengeEntity("weekly_walk", "Walk 10 km", "Walk a total of 10 km this week", 10f, "WALKING", 0, true, "badge_first_walk"),
                ChallengeEntity("weekly_run", "Run 20 km", "Run a total of 20 km this week", 20f, "RUNNING", 0, true, "badge_first_run"),
                ChallengeEntity("weekly_cycle", "Cycle 50 km", "Cycle a total of 50 km this week", 50f, "CYCLING", 0, true, "badge_first_cycle"),
                ChallengeEntity("monthly_walk", "Walk 50 km", "Walk a total of 50 km this month", 50f, "WALKING", 0, false, "badge_100_km"),
                ChallengeEntity("monthly_run", "Run 100 km", "Run a total of 100 km this month", 100f, "RUNNING", 0, false, "badge_500_km"),
                ChallengeEntity("monthly_calories", "Burn 5000 Calories", "Burn 5000 calories this month", 0f, "ALL", 5000, false, "badge_10_activities")
            )
            challengeDao.insertChallenges(defaultChallenges)
        }
    }

    override suspend fun updateChallengesAndBadgesAfterActivity(
        activityType: String,
        distance: Float,
        calories: Int,
        timestamp: Long
    ) = withContext(Dispatchers.IO) {
        updateStreaks(timestamp)

        val challenges = challengeDao.getAllChallenges()
        for (challenge in challenges) {
            if (challenge.isCompleted) continue

            val typeMatch = challenge.activityType == "ALL" || challenge.activityType.equals(activityType, ignoreCase = true)
            if (typeMatch) {
                val progressIncrement = if (challenge.targetCalories > 0) {
                    calories.toFloat()
                } else {
                    distance
                }
                val newProgress = challenge.progress + progressIncrement
                val target = if (challenge.targetCalories > 0) challenge.targetCalories.toFloat() else challenge.targetDistance
                val isCompletedNow = newProgress >= target

                challengeDao.updateProgress(
                    id = challenge.challengeId,
                    progress = newProgress.coerceAtMost(target),
                    isCompleted = isCompletedNow
                )

                if (isCompletedNow) {
                    unlockBadgeInternal(challenge.rewardBadgeId, System.currentTimeMillis())
                }
            }
        }

        updateBadgesMilestones(activityType)
    }

    private suspend fun unlockBadgeInternal(badgeId: String, timestamp: Long) {
        val badge = badgeDao.getBadgeById(badgeId)
        if (badge != null && badge.unlockedAt == null) {
            badgeDao.unlockBadge(badgeId, timestamp)
        }
    }

    private suspend fun updateBadgesMilestones(latestActivityType: String) {
        val now = System.currentTimeMillis()

        when (latestActivityType.uppercase()) {
            "WALKING" -> unlockBadgeInternal("badge_first_walk", now)
            "RUNNING" -> unlockBadgeInternal("badge_first_run", now)
            "CYCLING" -> unlockBadgeInternal("badge_first_cycle", now)
        }

        val allActivities = activityDao.getAllActivities()
        val totalCount = allActivities.size
        val totalDistance = allActivities.sumOf { it.distance.toDouble() }.toFloat()

        if (totalCount >= 10) {
            unlockBadgeInternal("badge_10_activities", now)
        }
        if (totalDistance >= 100f) {
            unlockBadgeInternal("badge_100_km", now)
        }
        if (totalDistance >= 500f) {
            unlockBadgeInternal("badge_500_km", now)
        }
    }

    private fun updateStreaks(timestamp: Long) {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val activityDateStr = format.format(Date(timestamp))

        val lastActivityDateStr = sharedPrefs.getString("last_activity_date", "")
        var currentStreak = sharedPrefs.getInt("current_streak", 0)
        var longestStreak = sharedPrefs.getInt("longest_streak", 0)

        if (lastActivityDateStr.isNullOrEmpty()) {
            currentStreak = 1
        } else {
            try {
                val activityDate = format.parse(activityDateStr)
                val lastActivityDate = format.parse(lastActivityDateStr)

                if (activityDate != null && lastActivityDate != null) {
                    val diff = activityDate.time - lastActivityDate.time
                    val diffDays = diff / (24 * 60 * 60 * 1000)

                    if (diffDays == 1L) {
                        currentStreak += 1
                    } else if (diffDays > 1L) {
                        currentStreak = 1
                    }
                }
            } catch (e: Exception) {
                currentStreak = 1
            }
        }

        if (currentStreak > longestStreak) {
            longestStreak = currentStreak
        }

        sharedPrefs.edit()
            .putString("last_activity_date", activityDateStr)
            .putInt("current_streak", currentStreak)
            .putInt("longest_streak", longestStreak)
            .apply()

        _streakFlow.value = Pair(currentStreak, longestStreak)
    }
}
