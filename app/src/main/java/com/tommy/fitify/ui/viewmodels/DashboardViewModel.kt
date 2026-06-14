package com.tommy.fitify.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tommy.fitify.data.local.entities.ActivityEntity
import com.tommy.fitify.data.repository.ActivityRepository
import com.tommy.fitify.data.repository.ChallengeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

data class Statistics(
    val weeklyDistance: Float = 0f,
    val weeklyDuration: Long = 0L,
    val weeklyCalories: Int = 0,
    val weeklyCount: Int = 0,
    val monthlyDistance: Float = 0f,
    val monthlyDuration: Long = 0L,
    val monthlyCalories: Int = 0,
    val monthlyCount: Int = 0,
    val lifetimeDistance: Float = 0f,
    val lifetimeDuration: Long = 0L,
    val lifetimeCalories: Int = 0,
    val lifetimeCount: Int = 0,
    val longestRun: Float = 0f,
    val longestRide: Float = 0f,
    val longestWalk: Float = 0f,
    val weeklyChartData: List<Float> = listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f),
    val monthlyChartData: List<Float> = listOf(0f, 0f, 0f, 0f)
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val activityRepository: ActivityRepository,
    private val challengeRepository: ChallengeRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _filterType = MutableStateFlow("ALL")
    val filterType = _filterType.asStateFlow()

    val filteredActivities: StateFlow<List<ActivityEntity>> = combine(
        activityRepository.getActivitiesFlow(),
        _searchQuery,
        _filterType
    ) { activities, query, type ->
        activities.filter { activity ->
            val matchesType = type == "ALL" || activity.activityType.equals(type, ignoreCase = true)
            val matchesQuery = query.isEmpty() ||
                    activity.activityType.contains(query, ignoreCase = true) ||
                    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(activity.startTime)).contains(query)
            matchesType && matchesQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val challenges = challengeRepository.challengesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val badges = challengeRepository.badgesFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val streak = challengeRepository.getStreakFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(0, 0))

    val statistics: StateFlow<Statistics> = activityRepository.getActivitiesFlow().map { activities ->
        computeStatistics(activities)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Statistics())

    init {
        viewModelScope.launch {
            challengeRepository.initializeChallengesAndBadges()
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateFilterType(type: String) {
        _filterType.value = type
    }

    fun deleteActivity(activityId: String) {
        viewModelScope.launch {
            activityRepository.deleteActivity(activityId)
        }
    }

    private fun computeStatistics(activities: List<ActivityEntity>): Statistics {
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L
        val sevenDaysAgo = now - 7 * oneDayMs
        val thirtyDaysAgo = now - 30 * oneDayMs

        val weekly = activities.filter { it.startTime >= sevenDaysAgo }
        val monthly = activities.filter { it.startTime >= thirtyDaysAgo }

        val longestRun = activities.filter { it.activityType.uppercase() == "RUNNING" }.maxOfOrNull { it.distance } ?: 0f
        val longestRide = activities.filter { it.activityType.uppercase() == "CYCLING" }.maxOfOrNull { it.distance } ?: 0f
        val longestWalk = activities.filter { it.activityType.uppercase() == "WALKING" }.maxOfOrNull { it.distance } ?: 0f

        val weeklyChart = FloatArray(7)
        val calendar = Calendar.getInstance()

        for (activity in weekly) {
            calendar.timeInMillis = activity.startTime
            val day = calendar.get(Calendar.DAY_OF_WEEK)
            val index = when (day) {
                Calendar.MONDAY -> 0
                Calendar.TUESDAY -> 1
                Calendar.WEDNESDAY -> 2
                Calendar.THURSDAY -> 3
                Calendar.FRIDAY -> 4
                Calendar.SATURDAY -> 5
                Calendar.SUNDAY -> 6
                else -> 0
            }
            weeklyChart[index] += activity.distance
        }

        val monthlyChart = FloatArray(4)
        for (activity in monthly) {
            calendar.timeInMillis = activity.startTime
            val dayOfMonth = calendar.get(Calendar.DAY_OF_MONTH)
            val weekIndex = ((dayOfMonth - 1) / 7).coerceAtMost(3)
            monthlyChart[weekIndex] += activity.distance
        }

        return Statistics(
            weeklyDistance = weekly.sumOf { it.distance.toDouble() }.toFloat(),
            weeklyDuration = weekly.sumOf { it.duration },
            weeklyCalories = weekly.sumOf { it.calories },
            weeklyCount = weekly.size,
            monthlyDistance = monthly.sumOf { it.distance.toDouble() }.toFloat(),
            monthlyDuration = monthly.sumOf { it.duration },
            monthlyCalories = monthly.sumOf { it.calories },
            monthlyCount = monthly.size,
            lifetimeDistance = activities.sumOf { it.distance.toDouble() }.toFloat(),
            lifetimeDuration = activities.sumOf { it.duration },
            lifetimeCalories = activities.sumOf { it.calories },
            lifetimeCount = activities.size,
            longestRun = longestRun,
            longestRide = longestRide,
            longestWalk = longestWalk,
            weeklyChartData = weeklyChart.toList(),
            monthlyChartData = monthlyChart.toList()
        )
    }
}
