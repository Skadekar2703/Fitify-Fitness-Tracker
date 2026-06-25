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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.ui.theme.CoralPrimary

@Composable
fun FeedTab(
    onNavigateToNotifications: () -> Unit,
    onNavigateToCreatePost: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070707))
    ) {
        // Feed Header
        FeedHeader(
            onNotificationClick = onNavigateToNotifications,
            onAddStoryClick = onNavigateToCreatePost
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Stories Section
            item {
                StoriesSection()
            }

            // Card 1: Marcus Thorne (Run Path Card)
            item {
                MarcusThorneCard()
            }

            // Card 2: Elena Rodriguez (HIIT Workout Gym Card)
            item {
                ElenaRodriguezCard()
            }

            // Card 3: David Vance (Sunset Climb Ride Card)
            item {
                DavidVanceCard()
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun FeedHeader(
    onNotificationClick: () -> Unit,
    onAddStoryClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Fitify Feed",
            color = Color.White,
            fontSize = 28.sp,
            fontWeight = FontWeight.Black
        )

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Add Post Icon
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF131313))
                    .clickable { onAddStoryClick() },
                contentAlignment = Alignment.Center
            ) {
                Text("+", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
            // Notifications Bell
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF131313))
                    .clickable { onNotificationClick() },
                contentAlignment = Alignment.Center
            ) {
                Text("🔔", fontSize = 18.sp)
            }
        }
    }
}

@Composable
fun StoriesSection() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        StoryItem(name = "Your Story", emoji = "👦", isUser = true, hasGlow = false)
        StoryItem(name = "Alex", emoji = "🏃", isUser = false, hasGlow = true)
        StoryItem(name = "Jordan", emoji = "🚴", isUser = false, hasGlow = false)
        StoryItem(name = "Chris", emoji = "🏋️", isUser = false, hasGlow = true)
        StoryItem(name = "Emma", emoji = "🤸", isUser = false, hasGlow = false)
    }
}

@Composable
fun StoryItem(name: String, emoji: String, isUser: Boolean, hasGlow: Boolean) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.width(68.dp)
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .background(Color(0xFF131313))
                .border(
                    width = if (hasGlow) 2.dp else 1.dp,
                    brush = if (hasGlow) Brush.linearGradient(listOf(CoralPrimary, Color(0xFFFFB300)))
                    else Brush.linearGradient(listOf(Color.DarkGray, Color.DarkGray)),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1C1C1C)),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 24.sp)
            }

            if (isUser) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(CoralPrimary)
                        .align(Alignment.BottomEnd),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = name,
            color = if (hasGlow) Color.White else Color.Gray,
            fontSize = 11.sp,
            fontWeight = if (hasGlow) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
fun MarcusThorneCard() {
    var liked by remember { mutableStateOf(false) }
    var likesCount by remember { mutableStateOf(142) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🧔", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Marcus Thorne", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("2h ago", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                Text("•••", color = Color.Gray, fontSize = 14.sp, modifier = Modifier.clickable {})
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Map preview with custom path
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFF0F0F0F))
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Draw grid background lines
                    val gridSpacing = 30.dp.toPx()
                    for (x in 0..(w / gridSpacing).toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.03f),
                            start = Offset(x * gridSpacing, 0f),
                            end = Offset(x * gridSpacing, h),
                            strokeWidth = 1.dp.toPx()
                        )
                    }
                    for (y in 0..(h / gridSpacing).toInt()) {
                        drawLine(
                            color = Color.White.copy(alpha = 0.03f),
                            start = Offset(0f, y * gridSpacing),
                            end = Offset(w, y * gridSpacing),
                            strokeWidth = 1.dp.toPx()
                        )
                    }

                    // Draw route path
                    val path = Path().apply {
                        moveTo(w * 0.15f, h * 0.7f)
                        lineTo(w * 0.35f, h * 0.68f)
                        lineTo(w * 0.45f, h * 0.4f)
                        lineTo(w * 0.65f, h * 0.45f)
                        lineTo(w * 0.7f, h * 0.25f)
                        lineTo(w * 0.85f, h * 0.3f)
                    }
                    drawPath(
                        path = path,
                        color = Color(0xFFFC4C02),
                        style = Stroke(width = 4.dp.toPx())
                    )

                    // Draw start and end dots
                    drawCircle(color = Color.Green, radius = 5.dp.toPx(), center = Offset(w * 0.15f, h * 0.7f))
                    drawCircle(color = Color(0xFFFC4C02), radius = 6.dp.toPx(), center = Offset(w * 0.85f, h * 0.3f))
                }

                // Tag
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF00E676).copy(alpha = 0.15f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .align(Alignment.TopEnd)
                ) {
                    Text(
                        text = "Morning Run",
                        color = Color(0xFF00E676),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Stats row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("DISTANCE", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("12.4 km", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("PACE", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("4:45 /km", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TIME", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("58:52", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Black)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Interaction buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    // Like button
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            liked = !liked
                            likesCount = if (liked) likesCount + 1 else likesCount - 1
                        }
                    ) {
                        Text(if (liked) "❤️" else "🖤", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("$likesCount", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Comment button
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💬", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("24", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Share button
                    Text("📤", fontSize = 16.sp, modifier = Modifier.clickable {})
                }

                // Bookmark
                Text("🔖", fontSize = 16.sp, modifier = Modifier.clickable {})
            }
        }
    }
}

@Composable
fun ElenaRodriguezCard() {
    var liked by remember { mutableStateOf(false) }
    var likesCount by remember { mutableStateOf(89) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👩", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Elena Rodriguez", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("5h ago", color = Color.Gray, fontSize = 11.sp)
                    }
                }
                Text("•••", color = Color.Gray, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Body Image Container with Gradient Overlay
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3A3A3A), Color(0xFF1C1C1C))
                        )
                    )
            ) {
                // Gym aesthetic background drawing
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Draw abstract athletic action shapes
                    drawPath(
                        path = Path().apply {
                            moveTo(w * 0.3f, h)
                            lineTo(w * 0.5f, h * 0.2f)
                            lineTo(w * 0.7f, h)
                        },
                        color = Color.White.copy(alpha = 0.03f)
                    )
                }

                // Athlete figure symbol representation
                Text(
                    "🏋️‍♀️🔥🏃‍♀️",
                    fontSize = 54.sp,
                    modifier = Modifier.align(Alignment.Center)
                )

                // Tags
                Row(
                    modifier = Modifier
                        .padding(12.dp)
                        .align(Alignment.BottomStart),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFF00E676).copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("HIIT Session", color = Color(0xFF00E676), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFFC4C02).copy(alpha = 0.2f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text("Burn: 450 kcal", color = Color(0xFFFC4C02), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Caption
            Text(
                text = "Pushed through the final set! Feeling incredible. Consistency is the secret sauce. 🚀 #Fitify #MorningMotivation",
                color = Color.White,
                fontSize = 13.sp,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Interaction buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            liked = !liked
                            likesCount = if (liked) likesCount + 1 else likesCount - 1
                        }
                    ) {
                        Text(if (liked) "❤️" else "🖤", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("$likesCount", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💬", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("12", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DavidVanceCard() {
    var liked by remember { mutableStateOf(false) }
    var likesCount by remember { mutableStateOf(201) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.DarkGray),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🚵", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("David Vance", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text("Yesterday", color = Color.Gray, fontSize = 11.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Sunset Climb Ride Graphic Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF4A2615), Color(0xFF0F0F1A))
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w = size.width
                    val h = size.height

                    // Mountain silhouettes
                    val pathMountain = Path().apply {
                        moveTo(0f, h * 0.7f)
                        lineTo(w * 0.25f, h * 0.4f)
                        lineTo(w * 0.5f, h * 0.65f)
                        lineTo(w * 0.75f, h * 0.35f)
                        lineTo(w, h * 0.8f)
                        lineTo(w, h)
                        lineTo(0f, h)
                    }
                    drawPath(pathMountain, Color(0xFF151224))

                    // Sun setting
                    drawCircle(
                        color = Color(0xFFFF5722).copy(alpha = 0.8f),
                        radius = 24.dp.toPx(),
                        center = Offset(w * 0.75f, h * 0.35f)
                    )

                    // Glowing neon blue road path
                    val road = Path().apply {
                        moveTo(w * 0.1f, h)
                        cubicTo(w * 0.25f, h * 0.9f, w * 0.4f, h * 0.75f, w * 0.6f, h * 0.85f)
                        cubicTo(w * 0.75f, h * 0.9f, w * 0.85f, h * 0.6f, w * 0.95f, h * 0.65f)
                    }
                    drawPath(
                        path = road,
                        color = Color(0xFF00E5FF),
                        style = Stroke(width = 3.dp.toPx())
                    )
                }

                // Stats overlays
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                        .align(Alignment.BottomStart),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Column {
                            Text("CLIMB", color = Color.Gray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text("842 m", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.6f))
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Column {
                            Text("AVG SPEED", color = Color.Gray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                            Text("28.5 km/h", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interaction buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            liked = !liked
                            likesCount = if (liked) likesCount + 1 else likesCount - 1
                        }
                    ) {
                        Text(if (liked) "❤️" else "🖤", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("$likesCount", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Comment count
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("💬", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("18", color = Color.LightGray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                // Friends stacked avatars +5
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.DarkGray)
                            .border(1.dp, Color.Black, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🧒", fontSize = 10.sp)
                    }
                    Box(
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color.DarkGray)
                            .border(1.dp, Color.Black, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("👱", fontSize = 10.sp)
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("+5", color = Color.Gray, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
