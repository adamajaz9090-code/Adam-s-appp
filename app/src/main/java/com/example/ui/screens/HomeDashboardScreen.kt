package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.WorkoutProgram
import com.example.ui.components.ActivityRing
import com.example.ui.components.FitProCard
import com.example.ui.components.WeeklyBarChart
import com.example.ui.theme.LocalFitProColors
import com.example.ui.viewmodel.DashboardUiState

@Composable
fun HomeDashboardScreen(
    user: UserProfileEntity,
    state: DashboardUiState,
    onQuickStartWorkout: (WorkoutProgram) -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenSettings: () -> Unit,
    onStartStepSensor: () -> Unit,
    onAddQuickSteps: (Int) -> Unit
) {
    val context = LocalContext.current
    val extColors = LocalFitProColors.current
    val firstName = user.fullName.split(" ").firstOrNull() ?: "Athlete"

    var hasActivityPerm by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.ACTIVITY_RECOGNITION
                ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasActivityPerm = granted
        if (granted) onStartStepSensor()
    }

    LaunchedEffect(hasActivityPerm) {
        if (hasActivityPerm) onStartStepSensor()
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_fitpro_logo),
                        contentDescription = "FITPRO badge",
                        modifier = Modifier.size(34.dp)
                    )
                    Column {
                        Text(
                            text = "WELCOME BACK, ${firstName.uppercase()}",
                            style = MaterialTheme.typography.labelSmall,
                            color = extColors.electricAccent
                        )
                        Text(
                            text = "Today's Overview",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    IconButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier.testTag("home_calendar_button")
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Workout Calendar")
                    }
                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("home_settings_button")
                    ) {
                        Icon(Icons.Rounded.Settings, contentDescription = "Settings & Profile")
                    }
                }
            }
        }

        // Daily Workout Plan Hero Card
        item {
            val isRestDay = state.scheduledToday?.isRestDay == true
            FitProCard(modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_fitness_1796045715215),
                        contentDescription = "Today's Workout Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.25f),
                                        Color.Black.copy(alpha = 0.88f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(210.dp)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Surface(
                            color = extColors.electricAccent.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isRestDay) Icons.Rounded.SelfImprovement else Icons.Rounded.Bolt,
                                    contentDescription = null,
                                    tint = extColors.electricAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isRestDay) "SCHEDULED REST DAY" else "DAILY WORKOUT PLAN",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = extColors.electricAccent
                                )
                            }
                        }

                        Column {
                            Text(
                                text = if (isRestDay) "Active Recovery & Mobility" else state.todayWorkout.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (isRestDay) {
                                    "Light walking, stretching, and 2,500ml hydration today."
                                } else {
                                    "${state.todayWorkout.muscleGroup.label} • ${state.todayWorkout.difficulty.label} • ${state.todayWorkout.estimatedMinutes} min"
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.82f)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onQuickStartWorkout(state.todayWorkout) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extColors.electricAccent,
                                    contentColor = Color(0xFF090A0D)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("home_quick_start_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isRestDay) "Start Light Session Anyway" else "Quick-Start Workout",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Activity Rings & Metrics
        item {
            FitProCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Daily Activity",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        ActivityRing(
                            progress = state.caloriesBurned.toFloat() / state.caloriesGoal.coerceAtLeast(1),
                            color = extColors.calorieCoral,
                            centerTitle = "${state.caloriesBurned}",
                            centerSubtitle = "kcal"
                        )
                        ActivityRing(
                            progress = state.activeMinutes.toFloat() / 45f,
                            color = extColors.electricAccent,
                            centerTitle = "${state.activeMinutes}m",
                            centerSubtitle = "Duration"
                        )
                        ActivityRing(
                            progress = state.stepsToday.toFloat() / state.stepsGoal.coerceAtLeast(1),
                            color = extColors.hydrationCyan,
                            centerTitle = "${state.stepsToday}",
                            centerSubtitle = "Steps"
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    // Telemetry Mini Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelemetryChip(
                            icon = Icons.Rounded.LocalFireDepartment,
                            tint = extColors.calorieCoral,
                            label = "Burned",
                            value = "${state.caloriesBurned} / ${state.caloriesGoal} kcal",
                            modifier = Modifier.weight(1f)
                        )
                        TelemetryChip(
                            icon = Icons.Rounded.Timer,
                            tint = extColors.electricAccent,
                            label = "Duration",
                            value = "${state.activeMinutes} min",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Steps Counter & Sensor Card
        item {
            FitProCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(extColors.hydrationCyan.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.AutoMirrored.Rounded.DirectionsRun,
                                    contentDescription = null,
                                    tint = extColors.hydrationCyan
                                )
                            }
                            Column {
                                Text("Steps Counter", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = if (state.isHardwareStepSensorAvailable && hasActivityPerm) {
                                        "Live step sensor active"
                                    } else {
                                        "Tap + to log walk steps"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilledTonalIconButton(
                                onClick = { onAddQuickSteps(500) },
                                modifier = Modifier.testTag("add_steps_500_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "Add 500 steps")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${state.stepsToday} steps",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Goal: ${state.stepsGoal}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { (state.stepsToday.toFloat() / state.stepsGoal.coerceAtLeast(1)).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(50)),
                        color = extColors.hydrationCyan,
                        trackColor = extColors.hydrationCyan.copy(alpha = 0.16f)
                    )

                    if (!hasActivityPerm && Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { permLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Enable Live Device Step Sensor")
                        }
                    } else {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onAddQuickSteps(1000) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+1,000 steps")
                            }
                            OutlinedButton(
                                onClick = { onAddQuickSteps(2500) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("+2,500 steps")
                            }
                        }
                    }
                }
            }
        }

        // Weekly Fitness Progress & Today's Goal
        item {
            FitProCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Weekly Fitness Progress", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${state.weeklyWorkoutCount} of ${state.weeklyWorkoutGoal} sessions completed",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            color = extColors.electricAccent.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${((state.weeklyWorkoutCount.toFloat() / state.weeklyWorkoutGoal.coerceAtLeast(1)) * 100).toInt().coerceAtMost(100)}%",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = extColors.electricAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    WeeklyBarChart(bars = state.weeklyBars)
                }
            }
        }

        // Today's Fitness Goal Card
        item {
            FitProCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(extColors.electricAccent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Rounded.FitnessCenter,
                            contentDescription = null,
                            tint = extColors.electricAccent
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Today's Fitness Goal", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "${user.primaryGoal} • ${user.dailyCaloriesGoal} kcal intake • ${user.dailyWaterMlGoal} ml water",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TelemetryChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = LocalFitProColors.current.cardElevated
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }
    }
}
