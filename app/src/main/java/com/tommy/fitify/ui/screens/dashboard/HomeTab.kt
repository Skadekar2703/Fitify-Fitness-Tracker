package com.tommy.fitify.ui.screens.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.ui.theme.CoralPrimary
import com.tommy.fitify.ui.viewmodels.DashboardViewModel
import java.util.Locale

@Composable
fun HomeTab(
    viewModel: DashboardViewModel,
    userName: String,
    onStartActivity: (String, Boolean) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAICoach: () -> Unit,
    onNavigateToSearch: () -> Unit
) {
    val stats by viewModel.statistics.collectAsState()

    // Mock progress data matching screenshot values
    val currentSteps = 8432
    val stepsGoal = 10000
    val currentKcal = 1240
    val kcalGoal = 1500
    val currentDistance = 6.2f
    val distanceGoal = 8.0f
    val currentActive = 42
    val activeGoal = 60

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070707))
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        HomeHeader(
            userName = userName,
            onSettingsClick = onNavigateToSettings,
            onNotificationClick = onNavigateToNotifications,
            onSearchClick = onNavigateToSearch
        )

        // 2. Today's Progress Card
        TodayProgressCard(
            steps = currentSteps,
            stepsGoal = stepsGoal,
            kcal = currentKcal,
            kcalGoal = kcalGoal,
            distance = currentDistance,
            distanceGoal = distanceGoal,
            active = currentActive,
            activeGoal = activeGoal
        )

        // 3. AI Performance Insight (Navigates to AI Coach)
        AIInsightCard(onClick = onNavigateToAICoach)

        // 4. Quick Start Section
        QuickStartSection(onStartActivity = onStartActivity)

        // 5. Weekly Activity Section
        WeeklyActivitySection(weeklyChartData = stats.weeklyChartData)

        // 6. Recommended For You Section
        RecommendedSection()
    }
}

@Composable
fun HomeHeader(
    userName: String,
    onSettingsClick: () -> Unit,
    onNotificationClick: () -> Unit,
    onSearchClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 24.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.05f))
                    .border(1.dp, Color.White.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("👦", fontSize = 26.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Welcome back,",
                    color = Color.Gray,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = userName,
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            HeaderButton(emoji = "🔍", onClick = onSearchClick)
            HeaderButton(emoji = "🔔", onClick = onNotificationClick)
            HeaderButton(emoji = "⚙️", onClick = onSettingsClick)
        }
    }
}

@Composable
fun HeaderButton(emoji: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.05f))
            .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Text(emoji, fontSize = 16.sp)
    }
}

@Composable
fun AIInsightCard(onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp)
            .clickable { onClick() }
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Color(0xFFFC4C02).copy(alpha = 0.3f), Color.Transparent)
                ),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF1E0E0B), Color(0xFF121214))
                    )
                )
                .padding(18.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFC4C02).copy(alpha = 0.15f))
                        .border(1.dp, Color(0xFFFC4C02).copy(alpha = 0.3f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✨", fontSize = 18.sp)
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column {
                    Text(
                        text = "AI Performance Insight",
                        color = Color(0xFFFC4C02),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp,
                        letterSpacing = 0.3.sp
                    )
                    Text(
                        text = "Great job! You ran 18% farther than last week. Your recovery rate is also improving by 5%. Click to chat with coach.",
                        color = Color(0xFFE5D5D0),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatPill(
    icon: String,
    label: String,
    value: String,
    goal: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp))
            .padding(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(icon, fontSize = 14.sp)
                Text(
                    text = label,
                    color = Color.Gray,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
            Text(
                text = value,
                color = Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Text(
                text = goal,
                color = accentColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TodayProgressCard(
    steps: Int,
    stepsGoal: Int,
    kcal: Int,
    kcalGoal: Int,
    distance: Float,
    distanceGoal: Float,
    active: Int,
    activeGoal: Int
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.02f))
                ),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF16161A), Color(0xFF0F0F12))
                    )
                )
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ConcentricProgressRings(
                    stepsProgress = (steps.toFloat() / stepsGoal).coerceIn(0f, 1f),
                    caloriesProgress = (kcal.toFloat() / kcalGoal).coerceIn(0f, 1f),
                    distanceProgress = (distance / distanceGoal).coerceIn(0f, 1f),
                    activeProgress = (active.toFloat() / activeGoal).coerceIn(0f, 1f),
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatPill(
                        icon = "🏃",
                        label = "STEPS",
                        value = String.format(Locale.US, "%,d", steps),
                        goal = "Goal ${stepsGoal / 1000}k",
                        accentColor = Color(0xFFFFB300),
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        icon = "🔥",
                        label = "CALORIES",
                        value = String.format(Locale.US, "%,d", kcal),
                        goal = "Goal ${String.format(Locale.US, "%.1f", kcalGoal / 1000f)}k",
                        accentColor = Color(0xFF00E676),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatPill(
                        icon = "📍",
                        label = "DISTANCE",
                        value = String.format(Locale.US, "%.1f km", distance),
                        goal = "Goal ${distanceGoal} km",
                        accentColor = Color(0xFF29B6F6),
                        modifier = Modifier.weight(1f)
                    )
                    StatPill(
                        icon = "⏱️",
                        label = "ACTIVE",
                        value = "$active min",
                        goal = "Goal $activeGoal min",
                        accentColor = Color(0xFFAB47BC),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ConcentricProgressRings(
    stepsProgress: Float,
    caloriesProgress: Float,
    distanceProgress: Float,
    activeProgress: Float,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
    ) {
        Canvas(modifier = Modifier.size(190.dp)) {
            val strokeW = 9.dp.toPx()
            val spacing = 10.dp.toPx()
            val centerOffset = Offset(size.width / 2, size.height / 2)

            val r1 = (size.width / 2) - strokeW
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = r1,
                center = centerOffset,
                style = Stroke(width = strokeW)
            )
            drawArc(
                color = Color(0xFFFC4C02),
                startAngle = -90f,
                sweepAngle = stepsProgress * 360f,
                useCenter = false,
                topLeft = Offset(centerOffset.x - r1, centerOffset.y - r1),
                size = Size(r1 * 2, r1 * 2),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            val r2 = r1 - strokeW - spacing
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = r2,
                center = centerOffset,
                style = Stroke(width = strokeW)
            )
            drawArc(
                color = Color(0xFF00E676),
                startAngle = -90f,
                sweepAngle = caloriesProgress * 360f,
                useCenter = false,
                topLeft = Offset(centerOffset.x - r2, centerOffset.y - r2),
                size = Size(r2 * 2, r2 * 2),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            val r3 = r2 - strokeW - spacing
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = r3,
                center = centerOffset,
                style = Stroke(width = strokeW)
            )
            drawArc(
                color = Color(0xFF29B6F6),
                startAngle = -90f,
                sweepAngle = distanceProgress * 360f,
                useCenter = false,
                topLeft = Offset(centerOffset.x - r3, centerOffset.y - r3),
                size = Size(r3 * 2, r3 * 2),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )

            val r4 = r3 - strokeW - spacing
            drawCircle(
                color = Color.White.copy(alpha = 0.05f),
                radius = r4,
                center = centerOffset,
                style = Stroke(width = strokeW)
            )
            drawArc(
                color = Color(0xFFAB47BC),
                startAngle = -90f,
                sweepAngle = activeProgress * 360f,
                useCenter = false,
                topLeft = Offset(centerOffset.x - r4, centerOffset.y - r4),
                size = Size(r4 * 2, r4 * 2),
                style = Stroke(width = strokeW, cap = StrokeCap.Round)
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            val avg = ((stepsProgress + caloriesProgress + distanceProgress + activeProgress) / 4f) * 100
            Text(
                text = "${avg.toInt()}%",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Daily Goal",
                color = Color.Gray,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun QuickStartSection(onStartActivity: (String, Boolean) -> Unit) {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = "Quick Start",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(modifier = Modifier.fillMaxWidth()) {
            QuickStartCard(
                title = "Start Run",
                icon = "🏃",
                tintColor = Color(0xFFFC4C02),
                modifier = Modifier.weight(1f),
                onClick = { onStartActivity("RUNNING", true) }
            )
            Spacer(modifier = Modifier.width(16.dp))
            QuickStartCard(
                title = "Start Walk",
                icon = "🚶",
                tintColor = Color(0xFF00E676),
                modifier = Modifier.weight(1f),
                onClick = { onStartActivity("WALKING", true) }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            QuickStartCard(
                title = "Start Ride",
                icon = "🚴",
                tintColor = Color(0xFF29B6F6),
                modifier = Modifier.weight(1f),
                onClick = { onStartActivity("CYCLING", true) }
            )
            Spacer(modifier = Modifier.width(16.dp))
            QuickStartCard(
                title = "Start Workout",
                icon = "🏋️",
                tintColor = Color(0xFFAB47BC),
                modifier = Modifier.weight(1f),
                onClick = { onStartActivity("WORKOUT", false) }
            )
        }
    }
}

@Composable
fun QuickStartCard(
    title: String,
    icon: String,
    tintColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val gradient = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1E1E22),
            Color(0xFF121214)
        )
    )
    Card(
        modifier = modifier
            .height(115.dp)
            .clickable { onClick() }
            .border(
                1.dp,
                Brush.linearGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.08f),
                        tintColor.copy(alpha = 0.25f)
                    )
                ),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradient)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.Start
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(tintColor.copy(alpha = 0.12f))
                        .border(1.dp, tintColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(icon, fontSize = 20.sp)
                }
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
fun WeeklyActivitySection(weeklyChartData: List<Float>) {
    val labels = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val defaultData = listOf(4.2f, 8.4f, 0f, 6.2f, 12.0f, 0f, 3.5f)
    val chartData = if (weeklyChartData.all { it == 0f }) defaultData else weeklyChartData

    Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 24.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Weekly Activity",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )
            Text(
                text = "VIEW DETAILS",
                color = Color(0xFFFC4C02),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                modifier = Modifier.clickable { /* Detail analytics */ }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    1.dp,
                    Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.06f), Color.White.copy(alpha = 0.02f))
                    ),
                    RoundedCornerShape(20.dp)
                ),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            shape = RoundedCornerShape(20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF151517), Color(0xFF0E0E10))
                        )
                    )
                    .padding(18.dp)
            ) {
                Column {
                    HomeBarChart(data = chartData, labels = labels, modifier = Modifier.height(150.dp))
                }
            }
        }
    }
}

@Composable
fun HomeBarChart(
    data: List<Float>,
    labels: List<String>,
    modifier: Modifier = Modifier
) {
    val maxVal = (data.maxOrNull() ?: 1f).coerceAtLeast(1f)
    Column(modifier = modifier) {
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                val spacing = 12.dp.toPx()
                val numBars = data.size
                val barW = (w - (spacing * (numBars + 1))) / numBars

                for (i in 0 until numBars) {
                    val barH = (data[i] / maxVal) * h
                    val x = spacing + i * (barW + spacing)
                    val y = h - barH

                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0xFFFC4C02), Color(0xFFFC4C02).copy(alpha = 0.4f))
                        ),
                        topLeft = Offset(x, y),
                        size = Size(barW, barH),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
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
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun RecommendedSection() {
    Column(modifier = Modifier.padding(horizontal = 24.dp)) {
        Text(
            text = "Recommended for You",
            color = Color.White,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            RecommendedCard(
                category = "RECOVERY",
                categoryColor = Color(0xFF00E676),
                duration = "15 min",
                title = "Full Body Mobility",
                description = "Perfect for after your run.",
                brushGlow = Brush.verticalGradient(listOf(Color(0xFF1E2E24), Color(0xFF131313)))
            )

            RecommendedCard(
                category = "STRENGTH",
                categoryColor = Color(0xFFFC4C02),
                duration = "25 min",
                title = "Upper Body Core",
                description = "Build endurance and pushups.",
                brushGlow = Brush.verticalGradient(listOf(Color(0xFF331D16), Color(0xFF131313)))
            )
        }
    }
}

@Composable
fun RecommendedCard(
    category: String,
    categoryColor: Color,
    duration: String,
    title: String,
    description: String,
    brushGlow: Brush
) {
    Card(
        modifier = Modifier
            .width(220.dp)
            .height(160.dp)
            .border(
                1.dp,
                Brush.verticalGradient(
                    listOf(categoryColor.copy(alpha = 0.3f), Color.White.copy(alpha = 0.02f))
                ),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(brushGlow)
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(categoryColor.copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = category,
                        color = categoryColor,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Text(
                    text = duration,
                    color = Color.LightGray,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
                Text(
                    text = description,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp),
                    lineHeight = 15.sp
                )
            }
        }
    }
}
