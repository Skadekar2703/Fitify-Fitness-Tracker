package com.tommy.fitify.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.ui.viewmodels.AuthViewModel
import com.tommy.fitify.ui.viewmodels.DashboardViewModel

@Composable
fun DashboardScreen(
    dashboardViewModel: DashboardViewModel,
    authViewModel: AuthViewModel,
    onStartActivity: (type: String, simulate: Boolean) -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAICoach: () -> Unit,
    onNavigateToSearch: () -> Unit
) {
    var selectedTab by remember { mutableStateOf(0) }
    val currentUser by authViewModel.currentUser.collectAsState()
    val userName = currentUser?.name ?: "Soham"

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(68.dp)
                        .clip(RoundedCornerShape(34.dp))
                        .background(Color(0xFF121214).copy(alpha = 0.95f))
                        .border(
                            1.dp,
                            Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.02f))
                            ),
                            RoundedCornerShape(34.dp)
                        )
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BottomNavItem(
                            label = "Home",
                            icon = "🏠",
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 }
                        )

                        BottomNavItem(
                            label = "Feed",
                            icon = "📰",
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 }
                        )

                        // Floating center action button with gradient and border
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color(0xFFFF7E33), Color(0xFFFC4C02))
                                    )
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                                .clickable { selectedTab = 2 },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🏃", fontSize = 22.sp)
                        }

                        BottomNavItem(
                            label = "Challenges",
                            icon = "🏆",
                            selected = selectedTab == 3,
                            onClick = { selectedTab = 3 }
                        )

                        BottomNavItem(
                            label = "Profile",
                            icon = "👤",
                            selected = selectedTab == 4,
                            onClick = { selectedTab = 4 }
                        )
                    }
                }
            }
        },
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFF070707))
        ) {
            when (selectedTab) {
                0 -> HomeTab(
                    viewModel = dashboardViewModel,
                    userName = userName,
                    onStartActivity = onStartActivity,
                    onNavigateToSettings = onNavigateToSettings,
                    onNavigateToNotifications = onNavigateToNotifications,
                    onNavigateToAICoach = onNavigateToAICoach,
                    onNavigateToSearch = onNavigateToSearch
                )
                1 -> FeedTab(
                    onNavigateToNotifications = onNavigateToNotifications,
                    onNavigateToCreatePost = onNavigateToSearch // Use search as fallback action
                )
                2 -> TrackTab(
                    onStartActivity = onStartActivity
                )
                3 -> ChallengesTab()
                4 -> ProfileTab(
                    authViewModel = authViewModel,
                    onNavigateToSettings = onNavigateToSettings
                )
            }
        }
    }
}

@Composable
fun RowScope.BottomNavItem(
    label: String,
    icon: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 6.dp)
    ) {
        Text(
            text = icon,
            fontSize = 18.sp,
            modifier = Modifier.alpha(if (selected) 1f else 0.4f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            fontSize = 10.sp,
            color = if (selected) Color(0xFFFC4C02) else Color.Gray,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
        )
    }
}
