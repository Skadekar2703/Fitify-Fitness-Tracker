package com.tommy.fitify.ui.screens.tracking

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.tommy.fitify.data.local.entities.ActivityEntity
import com.tommy.fitify.ui.theme.CoralPrimary
import com.tommy.fitify.ui.viewmodels.TrackingViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import java.util.Locale

data class WorkoutSet(
    val setNumber: Int,
    var weight: String = "60",
    var reps: String = "10",
    var isDone: Boolean = false
)

@Composable
fun WorkoutTrackingScreen(
    trackingViewModel: TrackingViewModel,
    onSaveSuccess: (ActivityEntity) -> Unit,
    onDiscard: () -> Unit
) {
    val context = LocalContext.current

    var selectedExercise by remember { mutableStateOf("Bench Press") }
    var showExerciseDropdown by remember { mutableStateOf(false) }

    val exercises = listOf("Bench Press", "Squat", "Deadlift", "Pull Ups", "Push Ups", "Running Machine", "Cycling Machine", "Custom Exercise")

    val setsList = remember {
        mutableStateListOf(
            WorkoutSet(1, "60", "10", false),
            WorkoutSet(2, "60", "10", false),
            WorkoutSet(3, "60", "8", false)
        )
    }

    // Stopwatch timer
    var elapsedSeconds by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds += 1
        }
    }

    // Rest countdown timer states
    var restTimeLeft by remember { mutableStateOf(0) }
    var restDuration by remember { mutableStateOf(60) } // Default 60s
    var isResting by remember { mutableStateOf(false) }

    LaunchedEffect(isResting, restTimeLeft) {
        if (isResting && restTimeLeft > 0) {
            delay(1000L)
            restTimeLeft -= 1
            if (restTimeLeft <= 0) {
                isResting = false
            }
        } else if (restTimeLeft == 0) {
            isResting = false
        }
    }

    LaunchedEffect(Unit) {
        trackingViewModel.saveSuccess.collectLatest { activity ->
            Toast.makeText(context, "Workout saved successfully!", Toast.LENGTH_SHORT).show()
            onSaveSuccess(activity)
        }
    }

    val totalVolume = remember(setsList) {
        setsList.sumOf { set ->
            val w = set.weight.toFloatOrNull() ?: 0f
            val r = set.reps.toIntOrNull() ?: 0
            (w * r).toDouble()
        }.toFloat()
    }

    val estimatedCalories = remember(elapsedSeconds) {
        // approx 6 kcal per minute for weights
        (elapsedSeconds / 60f * 6.5f).toInt()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070707))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "← Discard",
                    color = Color.Gray,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { onDiscard() }
                )

                Text(
                    text = "Gym Workout",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black
                )

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFFC4C02).copy(alpha = 0.15f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "INDOOR",
                        color = Color(0xFFFC4C02),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Time & Calorie Counter
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("DURATION", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    val mins = elapsedSeconds / 60
                    val secs = elapsedSeconds % 60
                    Text(
                        text = String.format(Locale.US, "%02d:%02d min", mins, secs),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("VOLUME", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = String.format(Locale.US, "%,d kg", totalVolume.toInt()),
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("CALORIES", color = Color.Gray, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "$estimatedCalories kcal",
                        color = Color.White,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Exercise Selector Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color.White.copy(alpha = 0.05f), RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF131313)),
                shape = RoundedCornerShape(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showExerciseDropdown = true }
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("EXERCISE", color = Color.Gray, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                            Text(selectedExercise, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Black)
                        }
                        Text("▼", color = Color(0xFFFC4C02), fontSize = 14.sp)
                    }

                    DropdownMenu(
                        expanded = showExerciseDropdown,
                        onDismissRequest = { showExerciseDropdown = false },
                        modifier = Modifier
                            .fillMaxWidth(0.8f)
                            .background(Color(0xFF131313))
                    ) {
                        exercises.forEach { ex ->
                            DropdownMenuItem(
                                text = { Text(ex, color = Color.White) },
                                onClick = {
                                    selectedExercise = ex
                                    showExerciseDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Rest Timer Active Overlay
            AnimatedVisibility(visible = isResting) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .border(1.dp, Color(0xFFFC4C02).copy(alpha = 0.3f), RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF22130F)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(44.dp)) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val r = size.width / 2
                                    drawCircle(Color.Gray.copy(alpha = 0.15f), radius = r, style = Stroke(width = 4.dp.toPx()))
                                    drawArc(
                                        color = Color(0xFFFC4C02),
                                        startAngle = -90f,
                                        sweepAngle = (restTimeLeft.toFloat() / restDuration) * 360f,
                                        useCenter = false,
                                        style = Stroke(width = 4.dp.toPx())
                                    )
                                }
                                Text(
                                    text = "$restTimeLeft",
                                    color = Color.White,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column {
                                Text("Rest Timer Active", color = Color(0xFFFC4C02), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Next set preparation", color = Color.LightGray, fontSize = 12.sp)
                            }
                        }

                        Button(
                            onClick = { isResting = false },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(30.dp),
                            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                        ) {
                            Text("Skip", fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Sets Logging Table
            Text(
                text = "LOG SETS",
                color = Color.Gray,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            setsList.forEachIndexed { index, set ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Set Number
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.05f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${set.setNumber}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    // Weight Input
                    OutlinedTextField(
                        value = set.weight,
                        onValueChange = {
                            setsList[index] = set.copy(weight = it)
                        },
                        placeholder = { Text("Weight") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF131313),
                            unfocusedContainerColor = Color(0xFF131313),
                            focusedBorderColor = Color(0xFFFC4C02),
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Reps Input
                    OutlinedTextField(
                        value = set.reps,
                        onValueChange = {
                            setsList[index] = set.copy(reps = it)
                        },
                        placeholder = { Text("Reps") },
                        modifier = Modifier.weight(1f),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color(0xFF131313),
                            unfocusedContainerColor = Color(0xFF131313),
                            focusedBorderColor = Color(0xFFFC4C02),
                            unfocusedBorderColor = Color.Transparent,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    // Mark Done Checkbox
                    Checkbox(
                        checked = set.isDone,
                        onCheckedChange = { isChecked ->
                            setsList[index] = set.copy(isDone = isChecked)
                            if (isChecked) {
                                // Start Rest countdown
                                restTimeLeft = restDuration
                                isResting = true
                            }
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = Color(0xFF00E676),
                            uncheckedColor = Color.Gray
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Actions row: Add Set & Remove Set
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Button(
                    onClick = {
                        val nextNum = (setsList.lastOrNull()?.setNumber ?: 0) + 1
                        val lastWeight = setsList.lastOrNull()?.weight ?: "60"
                        val lastReps = setsList.lastOrNull()?.reps ?: "10"
                        setsList.add(WorkoutSet(nextNum, lastWeight, lastReps, false))
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                ) {
                    Text("+ Add Set", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        if (setsList.isNotEmpty()) {
                            setsList.removeLast()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp),
                    enabled = setsList.isNotEmpty()
                ) {
                    Text("- Remove Set", color = Color.Gray, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Save Workout Button
            Button(
                onClick = {
                    trackingViewModel.saveWorkoutActivity(
                        exerciseName = "Workout: $selectedExercise",
                        durationMs = elapsedSeconds * 1000L,
                        calories = estimatedCalories
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFC4C02))
            ) {
                Text("FINISH WORKOUT", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
