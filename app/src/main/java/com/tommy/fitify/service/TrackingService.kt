package com.tommy.fitify.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.location.Location
import android.os.Build
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.tommy.fitify.MainActivity
import com.tommy.fitify.data.local.entities.LatLngPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.suspendCoroutine

class TrackingService : Service() {

    companion object {
        const val ACTION_START_OR_RESUME = "ACTION_START_OR_RESUME"
        const val ACTION_PAUSE = "ACTION_PAUSE"
        const val ACTION_STOP = "ACTION_STOP"

        private const val NOTIFICATION_CHANNEL_ID = "tracking_channel"
        private const val NOTIFICATION_CHANNEL_NAME = "Activity Tracking"
        private const val NOTIFICATION_ID = 1

        private val _isTracking = MutableStateFlow(false)
        val isTracking = _isTracking.asStateFlow()

        private val _routePoints = MutableStateFlow<List<LatLngPoint>>(emptyList())
        val routePoints = _routePoints.asStateFlow()

        private val _durationSeconds = MutableStateFlow(0L)
        val durationSeconds = _durationSeconds.asStateFlow()

        private val _distanceMeters = MutableStateFlow(0f)
        val distanceMeters = _distanceMeters.asStateFlow()

        private val _caloriesBurned = MutableStateFlow(0)
        val caloriesBurned = _caloriesBurned.asStateFlow()

        private val _activityType = MutableStateFlow("RUNNING")
        val activityType = _activityType.asStateFlow()

        private val _isSimulationMode = MutableStateFlow(false)
        val isSimulationMode = _isSimulationMode.asStateFlow()

        private val _startTime = MutableStateFlow(0L)
        val startTime = _startTime.asStateFlow()

        fun setSimulationMode(enabled: Boolean) {
            _isSimulationMode.value = enabled
        }

        fun setActivityType(type: String) {
            _activityType.value = type
        }

        fun resetServiceState() {
            _isTracking.value = false
            _routePoints.value = emptyList()
            _durationSeconds.value = 0L
            _distanceMeters.value = 0f
            _caloriesBurned.value = 0
            _startTime.value = 0L
        }
    }

    private lateinit var fusedLocationProviderClient: FusedLocationProviderClient
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var timerJob: Job? = null
    private var simulatorJob: Job? = null

    private val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            super.onLocationResult(result)
            if (_isTracking.value && !_isSimulationMode.value) {
                result.locations.forEach { location ->
                    addLocationPoint(location)
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.action?.let { action ->
            when (action) {
                ACTION_START_OR_RESUME -> {
                    startOrResumeTracking()
                }
                ACTION_PAUSE -> {
                    pauseTracking()
                }
                ACTION_STOP -> {
                    stopTracking()
                }
            }
        }
        return START_NOT_STICKY
    }

    private fun startOrResumeTracking() {
        if (_isTracking.value) return

        _isTracking.value = true
        if (_startTime.value == 0L) {
            _startTime.value = System.currentTimeMillis()
        }

        startForegroundService()
        startTimer()

        if (_isSimulationMode.value) {
            startSimulation()
        } else {
            requestLocationUpdates()
        }
    }

    private fun pauseTracking() {
        _isTracking.value = false
        timerJob?.cancel()
        simulatorJob?.cancel()
        removeLocationUpdates()
        updateNotification("Paused")
    }

    private fun stopTracking() {
        _isTracking.value = false
        timerJob?.cancel()
        simulatorJob?.cancel()
        removeLocationUpdates()
        stopForeground(true)
        stopSelf()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (_isTracking.value) {
                delay(1000L)
                _durationSeconds.value += 1
                val distKm = String.format(Locale.US, "%.2f km", _distanceMeters.value / 1000f)
                updateNotification("${_activityType.value.lowercase().replaceFirstChar { it.uppercase() }} activity: $distKm tracked")
            }
        }
    }

    private suspend fun suspendGetLastLocation(): Location? = suspendCoroutine { continuation ->
        try {
            fusedLocationProviderClient.lastLocation
                .addOnSuccessListener { location ->
                    continuation.resume(location)
                }
                .addOnFailureListener {
                    continuation.resume(null)
                }
        } catch (e: SecurityException) {
            continuation.resume(null)
        }
    }

    private fun startSimulation() {
        simulatorJob?.cancel()
        simulatorJob = serviceScope.launch {
            var currentLat = 28.6139
            var currentLng = 77.2090
            if (_routePoints.value.isNotEmpty()) {
                val lastPoint = _routePoints.value.last()
                currentLat = lastPoint.latitude
                currentLng = lastPoint.longitude
            } else {
                val lastLoc = suspendGetLastLocation()
                if (lastLoc != null) {
                    currentLat = lastLoc.latitude
                    currentLng = lastLoc.longitude
                }
                val startPoint = LatLngPoint(currentLat, currentLng, System.currentTimeMillis())
                _routePoints.value = listOf(startPoint)
            }

            val speedFactor = when (_activityType.value.uppercase()) {
                "WALKING" -> 1.4f
                "CYCLING" -> 6.0f
                else -> 2.8f
            }

            while (_isTracking.value) {
                delay(3000L)

                val latDelta = (speedFactor * 3.0) / 111000.0 + (Math.random() - 0.5) * 0.000005
                val lngDelta = (speedFactor * 3.0) / 88000.0 + (Math.random() - 0.5) * 0.000005

                currentLat += latDelta
                currentLng += lngDelta

                val newPoint = LatLngPoint(currentLat, currentLng, System.currentTimeMillis())
                val updatedPoints = _routePoints.value + newPoint
                _routePoints.value = updatedPoints

                val distanceInMeters = calculateTotalDistance(updatedPoints)
                _distanceMeters.value = distanceInMeters

                val calFactor = when (_activityType.value.uppercase()) {
                    "WALKING" -> 0.05f
                    "CYCLING" -> 0.03f
                    else -> 0.07f
                }
                _caloriesBurned.value = (distanceInMeters * calFactor).toInt()
            }
        }
    }

    private fun requestLocationUpdates() {
        try {
            val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3000L)
                .setMinUpdateIntervalMillis(1500L)
                .build()

            fusedLocationProviderClient.requestLocationUpdates(
                locationRequest,
                locationCallback,
                Looper.getMainLooper()
            )
        } catch (unlikely: SecurityException) {
            _isSimulationMode.value = true
            startSimulation()
        }
    }

    private fun removeLocationUpdates() {
        fusedLocationProviderClient.removeLocationUpdates(locationCallback)
    }

    private fun addLocationPoint(location: Location) {
        val newPoint = LatLngPoint(location.latitude, location.longitude, System.currentTimeMillis())
        val updatedPoints = _routePoints.value + newPoint
        _routePoints.value = updatedPoints

        val distanceInMeters = calculateTotalDistance(updatedPoints)
        _distanceMeters.value = distanceInMeters

        val calFactor = when (_activityType.value.uppercase()) {
            "WALKING" -> 0.05f
            "CYCLING" -> 0.03f
            else -> 0.07f
        }
        _caloriesBurned.value = (distanceInMeters * calFactor).toInt()
    }

    private fun calculateTotalDistance(points: List<LatLngPoint>): Float {
        var total = 0f
        for (i in 0 until points.size - 1) {
            val results = FloatArray(1)
            Location.distanceBetween(
                points[i].latitude, points[i].longitude,
                points[i + 1].latitude, points[i + 1].longitude,
                results
            )
            total += results[0]
        }
        return total
    }

    private fun startForegroundService() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                NOTIFICATION_CHANNEL_NAME,
                NotificationManager.IMPORTANCE_LOW
            )
            notificationManager.createNotificationChannel(channel)
        }

        val notification = createNotification("Tracking active...")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION
            )
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun createNotification(content: String): android.app.Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setAutoCancel(false)
            .setOngoing(true)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentTitle("Fitify Tracking")
            .setContentText(content)
            .setContentIntent(pendingIntent)
            .build()
    }

    private fun updateNotification(content: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (_isTracking.value) {
            notificationManager.notify(NOTIFICATION_ID, createNotification(content))
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _isTracking.value = false
        timerJob?.cancel()
        simulatorJob?.cancel()
        removeLocationUpdates()
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }
}
