package com.tommy.fitify.ui.screens.dashboard

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.data.local.entities.BadgeEntity
import com.tommy.fitify.data.local.entities.ChallengeEntity
import com.tommy.fitify.ui.theme.CoralPrimary
import com.tommy.fitify.ui.theme.DarkSurface
import com.tommy.fitify.ui.theme.GoldGlow
import com.tommy.fitify.ui.theme.SilverGlow
import com.tommy.fitify.ui.viewmodels.DashboardViewModel
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GamificationTab(viewModel: DashboardViewModel) {
    val challenges by viewModel.challenges.collectAsState()
    val badges by viewModel.badges.collectAsState()
    val streakPair by viewModel.streak.collectAsState()
    val currentStreak = streakPair.first
    val longestStreak = streakPair.second

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Gamification Hub",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
        Text(
            text = "Track streaks, challenges, and earn achievements",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        StreakCard(currentStreak = currentStreak, longestStreak = longestStreak)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Active Challenges",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (challenges.isEmpty()) {
            Text("No challenges loaded.", color = Color.Gray)
        } else {
            challenges.forEach { challenge ->
                ChallengeProgressItem(challenge = challenge)
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Unlocked Badges",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        if (badges.isEmpty()) {
            Text("No badges loaded.", color = Color.Gray)
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                maxItemsInEachRow = 3
            ) {
                badges.forEach { badge ->
                    BadgeGridItem(badge = badge, modifier = Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun StreakCard(currentStreak: Int, longestStreak: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CoralPrimary.copy(alpha = 0.08f)),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, CoralPrimary.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(CoralPrimary.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🔥", fontSize = 36.sp)
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column {
                Text(
                    text = if (currentStreak > 0) "$currentStreak Day Streak!" else "Start a Streak!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = CoralPrimary
                )
                Text(
                    text = if (currentStreak > 0) "Keep tracking activities daily to stay active!" else "Track an activity today to start your streak.",
                    fontSize = 13.sp,
                    color = Color.LightGray,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Personal Best: $longestStreak days",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ChallengeProgressItem(challenge: ChallengeEntity) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = challenge.title,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        fontSize = 16.sp
                    )
                    Text(
                        text = challenge.description,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                if (challenge.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = Color.Green,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    val target = if (challenge.targetCalories > 0) challenge.targetCalories.toFloat() else challenge.targetDistance
                    Text(
                        text = String.format(Locale.US, "%.1f / %.1f", challenge.progress, target),
                        color = CoralPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            val target = if (challenge.targetCalories > 0) challenge.targetCalories.toFloat() else challenge.targetDistance
            val progressPercent = (challenge.progress / target).coerceIn(0f, 1f)

            LinearProgressIndicator(
                progress = { progressPercent },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = CoralPrimary,
                trackColor = Color.DarkGray
            )
        }
    }
}

@Composable
fun BadgeGridItem(badge: BadgeEntity, modifier: Modifier = Modifier) {
    val isUnlocked = badge.unlockedAt != null

    Card(
        modifier = modifier
            .width(100.dp)
            .border(
                width = if (isUnlocked) 1.dp else 0.dp,
                color = if (isUnlocked) GoldGlow.copy(alpha = 0.4f) else Color.Transparent,
                shape = RoundedCornerShape(12.dp)
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isUnlocked) CoralPrimary.copy(alpha = 0.05f) else DarkSurface.copy(alpha = 0.5f)
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(if (isUnlocked) GoldGlow.copy(alpha = 0.1f) else Color.DarkGray.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (isUnlocked) {
                    Text(
                        text = when (badge.iconName) {
                            "ic_walk" -> "🚶"
                            "ic_run" -> "🏃"
                            "ic_cycle" -> "🚴"
                            "ic_star" -> "⭐"
                            "ic_gold" -> "🥇"
                            else -> "🏆"
                        },
                        fontSize = 28.sp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Locked",
                        tint = Color.Gray,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = badge.title,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (isUnlocked) Color.White else Color.Gray,
                textAlign = TextAlign.Center,
                maxLines = 1
            )
            Text(
                text = badge.description,
                fontSize = 10.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                modifier = Modifier
                    .padding(top = 2.dp)
                    .alpha(if (isUnlocked) 1f else 0.5f),
                maxLines = 2
            )
        }
    }
}
