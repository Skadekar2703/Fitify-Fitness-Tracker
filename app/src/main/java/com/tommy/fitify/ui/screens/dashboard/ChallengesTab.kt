package com.tommy.fitify.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.ui.theme.CoralPrimary
import java.util.Locale

@Composable
fun ChallengesTab() {
    var selectedLeaderboardTab by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070707))
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        // Title
        Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
            Text(
                text = "Challenges",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black
            )
            Text(
                text = "Push your boundaries and unlock medals",
                color = Color.Gray,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        // Active Challenges Section
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = "Active Challenges",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            ChallengeCard(
                title = "Walk 50 km",
                desc = "Track walking sessions to reach the target.",
                progress = 32.4f,
                target = 50f,
                daysLeft = "4 days left",
                reward = "🥇 Walk Master Medal",
                joined = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            ChallengeCard(
                title = "Run 100 km",
                desc = "Push your endurance limit this month.",
                progress = 62.1f,
                target = 100f,
                daysLeft = "12 days left",
                reward = "🏆 Centurion Run Badge",
                joined = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            ChallengeCard(
                title = "Burn 5,000 Calories",
                desc = "Track any activity to burn total calories.",
                progress = 0f,
                target = 5000f,
                daysLeft = "8 days left",
                reward = "🔥 Calorie Burn Medal",
                joined = false
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Leaderboard Section
        Column(modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = "Leaderboard",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            TabRow(
                selectedTabIndex = selectedLeaderboardTab,
                containerColor = Color(0xFF131313),
                contentColor = Color.White,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp)),
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedLeaderboardTab]),
                        color = CoralPrimary
                    )
                },
                divider = {}
            ) {
                listOf("Global", "Friends", "Nearby").forEachIndexed { index, name ->
                    Tab(
                        selected = selectedLeaderboardTab == index,
                        onClick = { selectedLeaderboardTab = index },
                        text = { Text(name, fontSize = 13.sp, fontWeight = FontWeight.Bold) },
                        selectedContentColor = CoralPrimary,
                        unselectedContentColor = Color.Gray
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(20.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val leaders = when (selectedLeaderboardTab) {
                        0 -> listOf(
                            LeaderItem("1", "Alex Rivera", "142.8 km", "🔥 30d", true),
                            LeaderItem("2", "Marcus Thorne", "128.4 km", "🔥 12d"),
                            LeaderItem("3", "Soham (You)", "112.5 km", "🔥 8d", isUser = true),
                            LeaderItem("4", "Jordan", "98.2 km", "🔥 5d"),
                            LeaderItem("5", "Elena Rodriguez", "84.5 km", "🔥 24d")
                        )
                        1 -> listOf(
                            LeaderItem("1", "Soham (You)", "112.5 km", "🔥 8d", isUser = true),
                            LeaderItem("2", "Jordan", "98.2 km", "🔥 5d"),
                            LeaderItem("3", "Chris", "76.4 km", "🔥 3d")
                        )
                        else -> listOf(
                            LeaderItem("1", "Alex Rivera", "142.8 km", "🔥 30d", true),
                            LeaderItem("2", "Soham (You)", "112.5 km", "🔥 8d", isUser = true),
                            LeaderItem("3", "David Vance", "65.1 km", "🔥 0d")
                        )
                    }

                    leaders.forEachIndexed { i, leader ->
                        LeaderRow(item = leader)
                        if (i < leaders.lastIndex) {
                            Spacer(modifier = Modifier.height(12.dp))
                        }
                    }
                }
            }
        }
    }
}

data class LeaderItem(
    val rank: String,
    val name: String,
    val value: String,
    val streak: String,
    val isTop: Boolean = false,
    val isUser: Boolean = false
)

@Composable
fun LeaderRow(item: LeaderItem) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(if (item.isUser) CoralPrimary.copy(alpha = 0.08f) else Color.Transparent)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = item.rank,
                color = if (item.isTop) Color(0xFFFFB300) else Color.Gray,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                modifier = Modifier.width(24.dp),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color.DarkGray),
                contentAlignment = Alignment.Center
            ) {
                Text(if (item.isUser) "👦" else "👤", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = item.name,
                    color = if (item.isUser) CoralPrimary else Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = item.streak,
                    color = Color.Gray,
                    fontSize = 11.sp
                )
            }
        }

        Text(
            text = item.value,
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 14.sp
        )
    }
}

@Composable
fun ChallengeCard(
    title: String,
    desc: String,
    progress: Float,
    target: Float,
    daysLeft: String,
    reward: String,
    joined: Boolean
) {
    var isJoined by remember { mutableStateOf(joined) }
    var curProgress by remember { mutableStateOf(progress) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131313))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Text(
                        text = desc,
                        color = Color.Gray,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFFFC4C02).copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = daysLeft,
                        color = Color(0xFFFC4C02),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (isJoined) {
                val ratio = (curProgress / target).coerceIn(0f, 1f)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format(Locale.US, "%.1f / %.1f km", curProgress, target),
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${(ratio * 100).toInt()}%",
                        color = Color(0xFFFC4C02),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(0xFFFC4C02),
                    trackColor = Color.DarkGray
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Reward: $reward",
                    color = Color.Gray,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )

                if (!isJoined) {
                    Button(
                        onClick = {
                            isJoined = true
                            curProgress = 0f
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC4C02)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(30.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("Join", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                } else {
                    Text(
                        text = "Joined",
                        color = Color(0xFF00E676),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
