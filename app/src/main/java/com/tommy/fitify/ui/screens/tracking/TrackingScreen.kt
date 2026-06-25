package com.tommy.fitify.ui.screens.tracking

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.tommy.fitify.data.local.entities.ActivityEntity
import com.tommy.fitify.ui.screens.dashboard.formatDuration
import com.tommy.fitify.ui.theme.CoralPrimary
import com.tommy.fitify.ui.theme.DarkSurface
import com.tommy.fitify.ui.viewmodels.TrackingViewModel
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

@Composable
fun TrackingScreen(
    trackingViewModel: TrackingViewModel,
    activityTypeParam: String,
    isSimulationParam: Boolean,
    onSaveSuccess: (ActivityEntity) -> Unit,
    onDiscard: () -> Unit
) {
    val context = LocalContext.current

    val isTracking by trackingViewModel.isTracking.collectAsState()
    val routePoints by trackingViewModel.routePoints.collectAsState()
    val durationSeconds by trackingViewModel.durationSeconds.collectAsState()
    val distanceMeters by trackingViewModel.distanceMeters.collectAsState()
    val caloriesBurned by trackingViewModel.caloriesBurned.collectAsState()
    val liveType by trackingViewModel.activityType.collectAsState()
    val isSimulated by trackingViewModel.isSimulationMode.collectAsState()

    val mapPoints = routePoints.map { LatLng(it.latitude, it.longitude) }
    val cameraPositionState = rememberCameraPositionState()

    LaunchedEffect(Unit) {
        trackingViewModel.startOrResumeTracking(context, activityTypeParam, isSimulationParam)
    }

    LaunchedEffect(mapPoints) {
        if (mapPoints.isNotEmpty()) {
            cameraPositionState.position = CameraPosition.fromLatLngZoom(mapPoints.last(), 17f)
        }
    }

    LaunchedEffect(Unit) {
        trackingViewModel.saveSuccess.collectLatest { activity ->
            Toast.makeText(context, "Activity saved successfully!", Toast.LENGTH_SHORT).show()
            onSaveSuccess(activity)
        }
    }

    // Pace calculation
    val paceString = remember(distanceMeters, durationSeconds) {
        if (distanceMeters > 0f) {
            val distKm = distanceMeters / 1000f
            val totalMins = durationSeconds / 60f
            val paceDec = totalMins / distKm
            val paceM = paceDec.toInt()
            val paceS = ((paceDec - paceM) * 60).toInt()
            String.format(Locale.US, "%d:%02d", paceM, paceS)
        } else {
            "5:02" // default mock in UI
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // 1. Google Map
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            if (mapPoints.isNotEmpty()) {
                Polyline(
                    points = mapPoints,
                    color = Color(0xFFFC4C02), // Strava orange route line
                    width = 12f
                )
            }
        }

        // 2. Custom Top Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 40.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back Button
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable {
                        trackingViewModel.discardTracking(context)
                        onDiscard()
                    },
                contentAlignment = Alignment.Center
            ) {
                Text("←", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }

            // Track Type Title
            val title = when (liveType.uppercase()) {
                "RUNNING" -> "Run Track"
                "WALKING" -> "Walk Track"
                "CYCLING" -> "Ride Track"
                else -> "Workout Track"
            }
            Text(
                text = title,
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )

            // GPS Live badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF00E676))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "GPS LIVE",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // 3. Top pills row (HIIT Intensity & BPM)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 100.dp, start = 20.dp, end = 20.dp),
            horizontalArrangement = Arrangement.Start
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("⚡ HIIT INTENSITY", color = Color.LightGray, fontSize = 10.sp, fontWeight = FontWeight.Black)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black.copy(alpha = 0.6f))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("❤️ 145 BPM", color = Color(0xFFFF5252), fontSize = 10.sp, fontWeight = FontWeight.Black)
            }
        }

        // 4. Large START/PAUSE/STOP overlay in the center-bottom of map (above panel)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(bottom = 220.dp),
            contentAlignment = Alignment.Center
        ) {
            if (isTracking) {
                // Large Pause Circle
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFC4C02))
                        .clickable { trackingViewModel.pauseTracking(context) },
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("⏸️", fontSize = 24.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("PAUSE", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                    }
                }
            } else {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Resume
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF00E676))
                            .clickable { trackingViewModel.startOrResumeTracking(context, liveType, isSimulated) },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("▶️", fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("RESUME", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }

                    // Stop and Save
                    Box(
                        modifier = Modifier
                            .size(90.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFFF5252))
                            .clickable {
                                if (routePoints.isEmpty()) {
                                    trackingViewModel.discardTracking(context)
                                    onDiscard()
                                } else {
                                    trackingViewModel.stopAndSaveTracking(context)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("⏹️", fontSize = 20.sp)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("STOP", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }
        }

        // 5. Bottom Stats Card (2x2 Grid Layout)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF131313).copy(alpha = 0.95f)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(20.dp)
                .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(24.dp))
        ) {
            Column(
                modifier = Modifier.padding(20.dp)
            ) {
                // Row 1
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("DISTANCE", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = String.format(Locale.US, "%.2f km", distanceMeters / 1000f),
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(Color.DarkGray.copy(alpha = 0.3f))
                            .align(Alignment.CenterVertically)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 20.dp)
                    ) {
                        Text("DURATION", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        val formattedTime = remember(durationSeconds) {
                            val totalSec = durationSeconds
                            val sec = totalSec % 60
                            val min = (totalSec / 60) % 60
                            val hrs = totalSec / 3600
                            if (hrs > 0) String.format(Locale.US, "%d:%02d:%02d", hrs, min, sec)
                            else String.format(Locale.US, "%02d:%02d", min, sec)
                        }
                        Text(
                            text = "$formattedTime min",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Box(modifier = Modifier.fillMaxWidth().height(1.dp).background(Color.DarkGray.copy(alpha = 0.3f)))
                Spacer(modifier = Modifier.height(12.dp))

                // Row 2
                Row(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("AVG PACE", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$paceString /km",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(40.dp)
                            .background(Color.DarkGray.copy(alpha = 0.3f))
                            .align(Alignment.CenterVertically)
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 20.dp)
                    ) {
                        Text("CALORIES", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$caloriesBurned kcal",
                            color = Color.White,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}
