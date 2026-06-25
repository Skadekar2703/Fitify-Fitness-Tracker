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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.ui.theme.CoralPrimary

data class AlertNotification(
    val id: String,
    val icon: String,
    val title: String,
    val description: String,
    val timeAgo: String,
    val iconBg: Color
)

@Composable
fun NotificationScreen(
    onNavigateBack: () -> Unit
) {
    val alertsList = listOf(
        AlertNotification("1", "🏆", "Challenge Completed!", "You walked 50 km and earned the Walk Master Medal.", "10m ago", Color(0xFFFFB300)),
        AlertNotification("2", "❤️", "Activity Liked", "Marcus Thorne liked your Evening Trail Run.", "1h ago", Color(0xFFFF5252)),
        AlertNotification("3", "💬", "Comment Received", "Elena Rodriguez commented: 'Incredible speed, congrats!'", "3h ago", Color(0xFF29B6F6)),
        AlertNotification("4", "👤", "Friend Followed You", "David Vance followed you back.", "Yesterday", Color(0xFF00E676)),
        AlertNotification("5", "💪", "Workout Reminder", "Ready for your Upper Body Core session today?", "2 days ago", Color(0xFFAB47BC)),
        AlertNotification("6", "🥇", "New Badge Earned", "You unlocked the Streak 30 Badge!", "3 days ago", Color(0xFFFFD700))
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070707))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(40.dp))

        // Back Arrow
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Start
        ) {
            Text(
                text = "← Back",
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onNavigateBack() }
            )
        }

        Text(
            text = "Notifications",
            color = Color.White,
            fontSize = 32.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(top = 16.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        alertsList.forEachIndexed { i, alert ->
            NotificationItemRow(item = alert)
            if (i < alertsList.lastIndex) {
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun NotificationItemRow(item: AlertNotification) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.03f), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(item.iconBg.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Text(item.icon, fontSize = 18.sp)
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = item.timeAgo,
                        color = Color.Gray,
                        fontSize = 11.sp
                    )
                }
                Text(
                    text = item.description,
                    color = Color.Gray,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(top = 2.dp),
                    lineHeight = 16.sp
                )
            }
        }
    }
}
