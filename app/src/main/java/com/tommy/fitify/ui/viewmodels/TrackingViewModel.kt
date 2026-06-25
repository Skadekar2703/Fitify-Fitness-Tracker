package com.tommy.fitify.ui.viewmodels

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tommy.fitify.data.local.entities.ActivityEntity
import com.tommy.fitify.data.repository.ActivityRepository
import com.tommy.fitify.data.repository.AuthRepository
import com.tommy.fitify.service.TrackingService
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject

@HiltViewModel
class TrackingViewModel @Inject constructor(
    private val activityRepository: ActivityRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    val isTracking = TrackingService.isTracking
    val routePoints = TrackingService.routePoints
    val durationSeconds = TrackingService.durationSeconds
    val distanceMeters = TrackingService.distanceMeters
    val caloriesBurned = TrackingService.caloriesBurned
    val activityType = TrackingService.activityType
    val isSimulationMode = TrackingService.isSimulationMode

    private val _saveSuccess = MutableSharedFlow<ActivityEntity>()
    val saveSuccess = _saveSuccess.asSharedFlow()

    fun toggleSimulationMode(enabled: Boolean) {
        TrackingService.setSimulationMode(enabled)
    }

    fun setActivityType(type: String) {
        TrackingService.setActivityType(type)
    }

    fun startOrResumeTracking(context: Context, type: String, simulate: Boolean) {
        TrackingService.setActivityType(type)
        TrackingService.setSimulationMode(simulate)

        val intent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_START_OR_RESUME
        }
        context.startService(intent)
    }

    fun pauseTracking(context: Context) {
        val intent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_PAUSE
        }
        context.startService(intent)
    }

    fun stopAndSaveTracking(context: Context) {
        viewModelScope.launch {
            val points = routePoints.value
            val duration = durationSeconds.value * 1000L
            val distanceKm = distanceMeters.value / 1000f
            val type = activityType.value
            val calories = caloriesBurned.value
            val startTimeVal = TrackingService.startTime.value
            val endTimeVal = System.currentTimeMillis()

            val intent = Intent(context, TrackingService::class.java).apply {
                action = TrackingService.ACTION_STOP
            }
            context.startService(intent)

            if (points.isNotEmpty() && duration > 0) {
                val avgSpeed = if (duration > 0) (distanceKm / (duration / 3600000f)) else 0f
                val maxSpeed = avgSpeed * 1.2f

                val userIdVal = authRepository.currentUser.first()?.uid ?: "guest_user"

                val activity = ActivityEntity(
                    activityId = UUID.randomUUID().toString(),
                    userId = userIdVal,
                    activityType = type,
                    distance = distanceKm,
                    duration = duration,
                    avgSpeed = avgSpeed,
                    maxSpeed = maxSpeed,
                    calories = calories,
                    startTime = startTimeVal,
                    endTime = endTimeVal,
                    routePoints = points
                )

                activityRepository.saveActivity(activity)
                _saveSuccess.emit(activity)
            }
            TrackingService.resetServiceState()
        }
    }

    fun discardTracking(context: Context) {
        val intent = Intent(context, TrackingService::class.java).apply {
            action = TrackingService.ACTION_STOP
        }
        context.startService(intent)
        TrackingService.resetServiceState()
    }

    fun saveWorkoutActivity(exerciseName: String, durationMs: Long, calories: Int) {
        viewModelScope.launch {
            val userIdVal = authRepository.currentUser.first()?.uid ?: "guest_user"
            val activity = ActivityEntity(
                activityId = java.util.UUID.randomUUID().toString(),
                userId = userIdVal,
                activityType = exerciseName,
                distance = 0f,
                duration = durationMs,
                avgSpeed = 0f,
                maxSpeed = 0f,
                calories = calories,
                startTime = System.currentTimeMillis() - durationMs,
                endTime = System.currentTimeMillis(),
                routePoints = emptyList()
            )
            activityRepository.saveActivity(activity)
            _saveSuccess.emit(activity)
        }
    }
}
