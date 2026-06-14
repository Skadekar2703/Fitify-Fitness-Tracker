package com.tommy.fitify.ui.screens.tracking

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
        // Start service immediately when entering this screen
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

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            if (mapPoints.isNotEmpty()) {
                Polyline(
                    points = mapPoints,
                    color = CoralPrimary,
                    width = 10f
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.9f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (isSimulated) Color.Cyan else Color.Green)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isSimulated) "Simulation Mode" else "GPS Active",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Text(
                        text = liveType.lowercase().replaceFirstChar { it.uppercase() },
                        color = CoralPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface.copy(alpha = 0.95f)),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = formatDuration(durationSeconds * 1000L),
                        fontSize = 54.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Distance", color = Color.Gray, fontSize = 12.sp)
                            Text(
                                text = String.format(Locale.US, "%.2f km", distanceMeters / 1000f),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Speed", color = Color.Gray, fontSize = 12.sp)
                            val durationHours = durationSeconds / 3600f
                            val speed = if (durationHours > 0) (distanceMeters / 1000f) / durationHours else 0f
                            Text(
                                text = String.format(Locale.US, "%.1f km/h", speed),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Calories", color = Color.Gray, fontSize = 12.sp)
                            Text(
                                text = "$caloriesBurned kcal",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isTracking) {
                            Button(
                                onClick = { trackingViewModel.pauseTracking(context) },
                                colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary),
                                shape = RoundedCornerShape(25.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("PAUSE ACTIVITY", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                            }
                        } else {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Button(
                                    onClick = { trackingViewModel.startOrResumeTracking(context, liveType, isSimulated) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Green),
                                    shape = RoundedCornerShape(25.dp),
                                    modifier = Modifier.weight(1f).height(50.dp)
                                ) {
                                    Text("RESUME", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }

                                Spacer(modifier = Modifier.width(12.dp))

                                Button(
                                    onClick = {
                                        if (routePoints.isEmpty()) {
                                            trackingViewModel.discardTracking(context)
                                            onDiscard()
                                        } else {
                                            trackingViewModel.stopAndSaveTracking(context)
                                        }
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                                    shape = RoundedCornerShape(25.dp),
                                    modifier = Modifier.weight(1f).height(50.dp)
                                ) {
                                    Text("STOP & SAVE", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
