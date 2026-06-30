package com.tommy.fitify.ui.screens.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import com.tommy.fitify.data.local.entities.ActivityEntity
import com.tommy.fitify.ui.screens.dashboard.formatDuration
import com.tommy.fitify.ui.theme.CoralPrimary
import com.tommy.fitify.ui.theme.DarkBackground
import com.tommy.fitify.ui.theme.DarkSurface
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SummaryScreen(
    activity: ActivityEntity,
    onDoneClick: () -> Unit
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val mapView = remember { MapView(context) }
    var mapLibreMapInstance by remember { mutableStateOf<MapLibreMap?>(null) }

    DisposableEffect(lifecycle, mapView) {
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(null)
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycle.addObserver(lifecycleObserver)
        onDispose {
            lifecycle.removeObserver(lifecycleObserver)
            mapView.onDestroy()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Workout Summary",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = SimpleDateFormat("EEEE, MMMM dd, yyyy", Locale.getDefault()).format(Date(activity.startTime)),
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = {
                    mapView.apply {
                        getMapAsync { map ->
                            mapLibreMapInstance = map
                            map.uiSettings.isZoomGesturesEnabled = true
                            map.uiSettings.isScrollGesturesEnabled = true
                            map.uiSettings.isCompassEnabled = false

                            map.setStyle("asset://style.json") { style ->
                                // Style loaded successfully
                            }
                        }
                    }
                },
                update = { view ->
                    val map = mapLibreMapInstance ?: return@AndroidView
                    val style = map.style ?: return@AndroidView

                    val routePoints = activity.routePoints
                    if (routePoints.isNotEmpty()) {
                        val points = routePoints.map { Point.fromLngLat(it.longitude, it.latitude) }
                        val lineString = LineString.fromLngLats(points)

                        val source = style.getSourceAs<GeoJsonSource>("route-source")
                        if (source == null) {
                            val newSource = GeoJsonSource("route-source", Feature.fromGeometry(lineString))
                            style.addSource(newSource)

                            val lineLayer = LineLayer("route-layer", "route-source").apply {
                                setProperties(
                                    PropertyFactory.lineColor(android.graphics.Color.parseColor("#FF6B00")),
                                    PropertyFactory.lineWidth(6f),
                                    PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND),
                                    PropertyFactory.lineCap(Property.LINE_CAP_ROUND)
                                )
                            }
                            style.addLayer(lineLayer)
                        } else {
                            source.setGeoJson(Feature.fromGeometry(lineString))
                        }

                        // Fit camera bounds around the route points
                        try {
                            val boundsBuilder = LatLngBounds.Builder()
                            routePoints.forEach { pt ->
                                boundsBuilder.include(LatLng(pt.latitude, pt.longitude))
                            }
                            val bounds = boundsBuilder.build()
                            map.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 50))
                        } catch (e: Exception) {
                            val pt = routePoints.first()
                            map.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(pt.latitude, pt.longitude), 15.0))
                        }
                    }
                }
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(CoralPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = when (activity.activityType.uppercase()) {
                                "WALKING" -> "🚶"
                                "CYCLING" -> "🚴"
                                else -> "🏃"
                            },
                            fontSize = 22.sp
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = activity.activityType.lowercase().replaceFirstChar { it.uppercase() },
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "Completed: " + SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(activity.endTime)),
                            fontSize = 12.sp,
                            color = Color.Gray
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryStatItem(modifier = Modifier.weight(1f), label = "Distance", value = String.format(Locale.US, "%.2f km", activity.distance))
                    SummaryStatItem(modifier = Modifier.weight(1f), label = "Duration", value = formatDuration(activity.duration))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryStatItem(modifier = Modifier.weight(1f), label = "Avg Speed", value = String.format(Locale.US, "%.1f km/h", activity.avgSpeed))
                    SummaryStatItem(modifier = Modifier.weight(1f), label = "Max Speed", value = String.format(Locale.US, "%.1f km/h", activity.maxSpeed))
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    SummaryStatItem(modifier = Modifier.weight(1f), label = "Calories Burned", value = "${activity.calories} kcal")
                    SummaryStatItem(modifier = Modifier.weight(1f), label = "Time Started", value = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date(activity.startTime)))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onDoneClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(27.dp),
            colors = ButtonDefaults.buttonColors(containerColor = CoralPrimary)
        ) {
            Text("DONE", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SummaryStatItem(modifier: Modifier = Modifier, label: String, value: String) {
    Column(modifier = modifier) {
        Text(text = label, color = Color.Gray, fontSize = 12.sp)
        Text(
            text = value,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            modifier = Modifier.padding(top = 2.dp)
        )
    }
}
