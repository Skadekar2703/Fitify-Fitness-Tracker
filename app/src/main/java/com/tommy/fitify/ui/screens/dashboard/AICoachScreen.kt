package com.tommy.fitify.ui.screens.dashboard

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.ui.theme.CoralPrimary
import com.tommy.fitify.ui.theme.CoralLight
import androidx.compose.ui.graphics.Brush
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.rememberCoroutineScope
import java.util.Locale

data class ChatMessage(
    val id: String,
    val sender: String, // "USER" or "AI"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Composable
fun AICoachScreen(
    onNavigateBack: () -> Unit
) {
    var textInput by remember { mutableStateOf("") }
    val chatMessages = remember {
        mutableStateListOf(
            ChatMessage(
                id = "1",
                sender = "AI",
                content = "Hello Soham! I'm your Fitify AI Coach. Ready to build a personalized workout plan, customize a diet, or provide recovery tips today?"
            )
        )
    }

    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            lazyListState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    val triggerCoachReply: (String) -> Unit = { query ->
        val userMsg = ChatMessage(
            id = java.util.UUID.randomUUID().toString(),
            sender = "USER",
            content = query
        )
        chatMessages.add(userMsg)

        val lowerQuery = query.lowercase()
        val replyContent = when {
            lowerQuery.contains("workout") || lowerQuery.contains("plan") -> {
                "Here is a customized 3-Day Strength Plan for you Soham:\n\n" +
                "💪 **Day 1: Upper Body Focus**\n" +
                "• Bench Press: 4 sets x 10 reps\n" +
                "• Dumbbell Rows: 3 sets x 12 reps\n" +
                "• Overhead Press: 3 sets x 10 reps\n\n" +
                "🦵 **Day 2: Lower Body Focus**\n" +
                "• Squat: 4 sets x 8 reps\n" +
                "• Romanian Deadlift: 3 sets x 10 reps\n" +
                "• Calf Raises: 4 sets x 15 reps\n\n" +
                "🔥 **Day 3: Core & Cardio HIIT**\n" +
                "• Plank: 3 sets x 60s\n" +
                "• Kettlebell Swings: 4 sets x 20 reps\n" +
                "• 20 min interval running session."
            }
            lowerQuery.contains("diet") || lowerQuery.contains("food") -> {
                "Here is a suggested High-Protein Lean Muscle Diet plan:\n\n" +
                "🍳 **Breakfast (7:30 AM)**\n" +
                "• 3 scrambled egg whites + 1 whole egg\n" +
                "• Oatmeal with blueberries & 1 scoop whey protein\n\n" +
                "🥗 **Lunch (1:00 PM)**\n" +
                "• 150g grilled chicken breast\n" +
                "• Quinoa (1 cup) + mixed broccoli & spinach salad\n\n" +
                "🍗 **Dinner (7:30 PM)**\n" +
                "• 150g baked salmon or lean turkey\n" +
                "• Sweet potatoes (baked) + asparagus spears"
            }
            lowerQuery.contains("recovery") || lowerQuery.contains("stretch") -> {
                "To optimize your recovery rate from your last run Soham, I recommend this stretching routine:\n\n" +
                "🧘 **Post-Workout Stretching**\n" +
                "1. **Hamstring Fold**: Hold for 30s each side. Relieves lower back tension.\n" +
                "2. **Couch Stretch**: 45s per leg. Opens hip flexors.\n" +
                "3. **Foam Roll Calves**: Roll slowly back and forth for 60s.\n\n" +
                "😴 **Sleep Recovery Tip**: Aim for 7.5 to 8 hours of sleep. Stay hydrated with 3.5L of water daily."
            }
            lowerQuery.contains("pace") || lowerQuery.contains("insight") -> {
                "Analyzing your progress, Soham:\n" +
                "• You ran **18% farther** this week compared to last week.\n" +
                "• Average pace improved from **5:15 /km to 5:02 /km**.\n" +
                "• Recommended: Active recovery day today. Keep up the amazing consistency!"
            }
            else -> {
                "Got it! To help you achieve your goals, select one of the plan generators above or ask me about: 'workout plan', 'diet plan', 'recovery tips', or 'pace analysis'."
            }
        }

        // Simulate network/AI delays
        coroutineScope.launch {
            delay(1000L)
            chatMessages.add(
                ChatMessage(
                    id = java.util.UUID.randomUUID().toString(),
                    sender = "AI",
                    content = replyContent
                )
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070707))
    ) {
        // AI Coach Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 40.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "← Back",
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                modifier = Modifier.clickable { onNavigateBack() }
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFC4C02)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✨", fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "AI Coach",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )
            }

            Spacer(modifier = Modifier.width(48.dp)) // balance spacing
        }

        // Suggestions pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SuggestionPill("🏋️ Workout Plan") { triggerCoachReply("Generate Workout Plan") }
            SuggestionPill("🥗 Diet Plan") { triggerCoachReply("Suggest Diet Plan") }
            SuggestionPill("🧘 Recovery Advice") { triggerCoachReply("Recovery Advice") }
            SuggestionPill("📊 Pace Insight") { triggerCoachReply("Analyze Weekly Pace") }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chat Bubble List
        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(chatMessages, key = { it.id }) { msg ->
                ChatBubble(msg = msg)
            }
        }

        // Input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textInput,
                onValueChange = { textInput = it },
                placeholder = { Text("Ask your AI coach...", color = Color.Gray, fontSize = 14.sp) },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color(0xFF121214),
                    unfocusedContainerColor = Color(0xFF121214),
                    focusedBorderColor = Color(0xFFFC4C02),
                    unfocusedBorderColor = Color.White.copy(alpha = 0.05f),
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                shape = RoundedCornerShape(24.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFF7E33), Color(0xFFFC4C02))
                        )
                    )
                    .clickable {
                        if (textInput.isNotBlank()) {
                            triggerCoachReply(textInput)
                            textInput = ""
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun SuggestionPill(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.03f))
            .border(
                1.dp,
                Brush.horizontalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.08f), Color.White.copy(alpha = 0.02f))
                ),
                RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    val isAI = msg.sender == "AI"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isAI) Arrangement.Start else Arrangement.End
    ) {
        if (isAI) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(0xFFFF7E33), Color(0xFFFC4C02))
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text("✨", fontSize = 14.sp)
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        val bubbleShape = RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (isAI) 4.dp else 16.dp,
            bottomEnd = if (isAI) 16.dp else 4.dp
        )

        val userGradient = Brush.linearGradient(
            colors = listOf(Color(0xFFFC4C02), Color(0xFFFF8933))
        )

        Card(
            shape = bubbleShape,
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            modifier = Modifier
                .width(if (msg.content.length > 30) 270.dp else androidx.compose.ui.unit.Dp.Unspecified)
                .border(
                    width = 1.dp,
                    color = if (isAI) Color.White.copy(alpha = 0.06f) else Color(0xFFFC4C02).copy(alpha = 0.2f),
                    shape = bubbleShape
                )
        ) {
            Box(
                modifier = Modifier
                    .background(
                        if (isAI) Brush.verticalGradient(listOf(Color(0xFF161618), Color(0xFF0F0F10)))
                        else userGradient
                    )
                    .padding(14.dp)
            ) {
                Text(
                    text = msg.content,
                    color = Color.White,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
