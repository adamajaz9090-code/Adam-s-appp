package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsWalk
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.FitProCard
import com.example.ui.components.WeightTrendChart
import com.example.ui.theme.LocalFitProColors
import com.example.ui.viewmodel.ProgressUiState
import com.example.ui.viewmodel.ReportWindow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ProgressScreen(
    state: ProgressUiState,
    onSelectWindow: (ReportWindow) -> Unit,
    onLogWeight: (Float, String) -> Unit
) {
    val extColors = LocalFitProColors.current
    var showWeightDialog by remember { mutableStateOf(false) }

    if (showWeightDialog) {
        LogWeightDialog(
            initialWeight = state.currentWeightKg,
            onDismiss = { showWeightDialog = false },
            onSave = { w, note ->
                onLogWeight(w, note)
                showWeightDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text("ANALYTICS & GOALS", style = MaterialTheme.typography.labelSmall, color = extColors.electricAccent)
                Text("Progress Tracking", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            }
        }

        // Weekly / Monthly Report Switcher
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                ReportWindow.entries.forEachIndexed { idx, win ->
                    SegmentedButton(
                        selected = state.reportWindow == win,
                        onClick = { onSelectWindow(win) },
                        shape = SegmentedButtonDefaults.itemShape(index = idx, count = ReportWindow.entries.size)
                    ) {
                        Text("${win.label} Report")
                    }
                }
            }
        }

        // Report Summary Metrics
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ReportStatCard("Workouts", "${state.windowSessionCount}", "sessions", Modifier.weight(1f))
                ReportStatCard("Duration", "${state.windowMinutes}m", "active", Modifier.weight(1f))
                ReportStatCard("Burned", "${state.windowCalories}", "kcal", Modifier.weight(1f))
            }
        }

        // Weight Tracking & Chart
        item {
            FitProCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Weight Tracking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Current: ${state.currentWeightKg} kg • Goal: ${state.targetWeightKg} kg",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extColors.electricAccent
                            )
                        }
                        OutlinedButton(
                            onClick = { showWeightDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.testTag("log_weight_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Log")
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    WeightTrendChart(logs = state.weightLogs)
                }
            }
        }

        // Personal Records
        item {
            Text("Personal Records (PRs)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (state.personalRecords.isEmpty()) {
            item {
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Complete strength sets in a workout to automatically set and track Personal Records.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(state.personalRecords, key = { it.exerciseId }) { pr ->
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = extColors.recordGold)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pr.exerciseName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Best: ${pr.maxWeightKg} kg × ${pr.repsAtMax} reps",
                                style = MaterialTheme.typography.bodyMedium,
                                color = extColors.electricAccent
                            )
                        }
                    }
                }
            }
        }

        // Achievement Badges
        item {
            Text("Achievement Badges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        items(state.badges.chunked(2)) { pair ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                pair.forEach { badgeStatus ->
                    val icon = when (badgeStatus.badge.iconKey) {
                        "bolt" -> Icons.Rounded.Bolt
                        "fitness" -> Icons.Rounded.FitnessCenter
                        "directions_walk" -> Icons.AutoMirrored.Rounded.DirectionsWalk
                        "emoji_events" -> Icons.Rounded.EmojiEvents
                        "water_drop" -> Icons.Rounded.WaterDrop
                        else -> Icons.Rounded.Restaurant
                    }
                    FitProCard(
                        modifier = Modifier
                            .weight(1f)
                            .alpha(if (badgeStatus.unlocked) 1f else 0.52f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (badgeStatus.unlocked) extColors.electricAccent.copy(alpha = 0.18f)
                                            else extColors.cardElevated
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (badgeStatus.unlocked) icon else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (badgeStatus.unlocked) extColors.electricAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Text(
                                    if (badgeStatus.unlocked) "Unlocked" else badgeStatus.badge.requirementLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (badgeStatus.unlocked) extColors.electricAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(badgeStatus.badge.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                badgeStatus.badge.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
            }
        }

        // Workout History
        item {
            Text("Workout History (${state.workoutSessions.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }
        if (state.workoutSessions.isEmpty()) {
            item {
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "No completed sessions yet. Start your first workout from Home or Workouts.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(state.workoutSessions, key = { it.id }) { session ->
                val dateFmt = SimpleDateFormat("MMM d • h:mm a", Locale.US)
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(session.workoutTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${session.caloriesBurned} kcal",
                                style = MaterialTheme.typography.labelLarge,
                                color = extColors.calorieCoral
                            )
                        }
                        Text(
                            "${session.muscleGroup} • ${session.durationSeconds / 60}m • ${dateFmt.format(Date(session.completedAt))}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (session.exercisesSummaryJson.isNotBlank()) {
                            Text(
                                session.exercisesSummaryJson,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ReportStatCard(title: String, value: String, subtitle: String, modifier: Modifier = Modifier) {
    FitProCard(modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = LocalFitProColors.current.electricAccent)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun LogWeightDialog(
    initialWeight: Float,
    onDismiss: () -> Unit,
    onSave: (Float, String) -> Unit
) {
    var weightText by remember { mutableStateOf(initialWeight.toString()) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Body Weight") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = weightText,
                    onValueChange = { weightText = it },
                    label = { Text("Weight (kg)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = weightText.toFloatOrNull()
                    if (parsed != null && parsed > 0f) onSave(parsed, note)
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = LocalFitProColors.current.electricAccent,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
