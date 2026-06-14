package com.tommy.fitify.ui.screens.dashboard

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.ui.theme.CoralPrimary
import com.tommy.fitify.ui.viewmodels.DashboardViewModel
import java.util.Locale

@Composable
fun StatisticsTab(viewModel: DashboardViewModel) {
    val stats by viewModel.statistics.collectAsState()
    var selectedPeriodTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Statistics",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Analyze your fitness progress over time",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        TabRow(
            selectedTabIndex = selectedPeriodTab,
            containerColor = Color.Transparent,
            contentColor = Color.White,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedPeriodTab]),
                    color = CoralPrimary
                )
            },
            divider = {}
        ) {
            val tabs = listOf("Weekly", "Monthly", "Lifetime")
            tabs.forEachIndexed { index, title ->
                Tab(
                    selected = selectedPeriodTab == index,
                    onClick = { selectedPeriodTab = index },
                    text = { Text(title, fontWeight = FontWeight.Bold) },
                    selectedContentColor = CoralPrimary,
                    unselectedContentColor = Color.Gray
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        when (selectedPeriodTab) {
            0 -> {
                MetricSummarySection(
                    distance = stats.weeklyDistance,
                    duration = stats.weeklyDuration,
                    calories = stats.weeklyCalories,
                    activities = stats.weeklyCount
                )
                Spacer(modifier = Modifier.height(24.dp))
                ChartSection(
                    title = "Weekly Distance (km)",
                    data = stats.weeklyChartData,
                    labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                )
            }
            1 -> {
                MetricSummarySection(
                    distance = stats.monthlyDistance,
                    duration = stats.monthlyDuration,
                    calories = stats.monthlyCalories,
                    activities = stats.monthlyCount
                )
                Spacer(modifier = Modifier.height(24.dp))
                ChartSection(
                    title = "Monthly Distance (km)",
                    data = stats.monthlyChartData,
                    labels = listOf("Week 1", "Week 2", "Week 3", "Week 4")
                )
            }
            2 -> {
                MetricSummarySection(
                    distance = stats.lifetimeDistance,
                    duration = stats.lifetimeDuration,
                    calories = stats.lifetimeCalories,
                    activities = stats.lifetimeCount
                )
                Spacer(modifier = Modifier.height(24.dp))
                PersonalRecordsSection(
                    walk = stats.longestWalk,
                    run = stats.longestRun,
                    ride = stats.longestRide
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun MetricSummarySection(
    distance: Float,
    duration: Long,
    calories: Int,
    activities: Int
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Summary Metrics", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Distance", color = Color.Gray, fontSize = 12.sp)
                    Text(String.format(Locale.US, "%.2f km", distance), color = CoralPrimary, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Duration", color = Color.Gray, fontSize = 12.sp)
                    Text(formatDuration(duration), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Calories", color = Color.Gray, fontSize = 12.sp)
                    Text("$calories kcal", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Activities", color = Color.Gray, fontSize = 12.sp)
                    Text("$activities", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
    }
}

@Composable
fun PersonalRecordsSection(walk: Float, run: Float, ride: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Personal Records (Max Distance)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))

            RecordItem(emoji = "🏃", label = "Longest Run", value = String.format(Locale.US, "%.2f km", run))
            Spacer(modifier = Modifier.height(12.dp))
            RecordItem(emoji = "🚴", label = "Longest Ride", value = String.format(Locale.US, "%.2f km", ride))
            Spacer(modifier = Modifier.height(12.dp))
            RecordItem(emoji = "🚶", label = "Longest Walk", value = String.format(Locale.US, "%.2f km", walk))
        }
    }
}

@Composable
fun RecordItem(emoji: String, label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 20.sp, modifier = Modifier.padding(end = 12.dp))
            Text(label, color = Color.White, fontSize = 14.sp)
        }
        Text(value, color = CoralPrimary, fontWeight = FontWeight.Bold, fontSize = 16.sp)
    }
}

@Composable
fun ChartSection(
    title: String,
    data: List<Float>,
    labels: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(modifier = Modifier.height(16.dp))

            if (data.all { it == 0f }) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("No tracking data available for this chart", color = Color.Gray, fontSize = 12.sp)
                }
            } else {
                BarChart(
                    data = data,
                    labels = labels,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(160.dp)
                )
            }
        }
    }
}

@Composable
fun BarChart(
    data: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val maxVal = (data.maxOrNull() ?: 0f).coerceAtLeast(1f)
    Column(modifier = modifier) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val width = size.width
                val height = size.height
                val spacing = 16.dp.toPx()
                val numBars = data.size
                val barWidth = (width - (spacing * (numBars + 1))) / numBars

                for (i in 0 until numBars) {
                    val barHeight = (data[i] / maxVal) * height
                    val x = spacing + i * (barWidth + spacing)
                    val y = height - barHeight

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(CoralPrimary, CoralPrimary.copy(alpha = 0.4f))
                        ),
                        topLeft = Offset(x, y),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    color = Color.Gray,
                    fontSize = 11.sp,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
