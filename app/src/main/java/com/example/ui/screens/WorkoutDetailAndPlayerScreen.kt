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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.Exercise
import com.example.data.model.WorkoutProgram
import com.example.ui.components.ActivityRing
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.components.FitProCard
import com.example.ui.theme.LocalFitProColors
import com.example.ui.viewmodel.ActiveSessionState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutDetailScreen(
    program: WorkoutProgram,
    onBack: () -> Unit,
    onStartWorkout: (WorkoutProgram) -> Unit,
    onScheduleProgram: (WorkoutProgram) -> Unit
) {
    val exercises = program.exerciseIds.mapNotNull { ExerciseCatalog.findById(it) }
    val extColors = LocalFitProColors.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(program.title, maxLines = 1) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TagBadge(program.muscleGroup.label, accent = true)
                            TagBadge(program.difficulty.label, accent = false)
                            TagBadge(program.equipmentMode.label, accent = false)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(program.subtitle, style = MaterialTheme.typography.bodyLarge)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "${exercises.size} exercises • ${program.estimatedMinutes} min • ~${program.estimatedCalories} kcal",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onStartWorkout(program) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extColors.electricAccent,
                                    contentColor = MaterialTheme.colorScheme.onPrimary
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("detail_start_workout_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Start Workout", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onScheduleProgram(program) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.height(50.dp)
                            ) {
                                Text("Schedule")
                            }
                        }
                    }
                }
            }

            itemsIndexed(exercises) { index, ex ->
                ExerciseInstructionCard(index = index + 1, exercise = ex)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseDetailScreen(
    exercise: Exercise,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(exercise.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                ExerciseInstructionCard(index = null, exercise = exercise)
            }
        }
    }
}

@Composable
fun ExerciseInstructionCard(index: Int?, exercise: Exercise) {
    val extColors = LocalFitProColors.current
    FitProCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (index != null) "$index. ${exercise.name}" else exercise.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TagBadge("${exercise.defaultSets}×${exercise.defaultReps}", accent = true)
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extColors.cardElevated,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                ExerciseDemoCanvas(
                    pose = exercise.demoPose,
                    modifier = Modifier.fillMaxSize().padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Targets: ${exercise.targetMuscles.joinToString(", ")} • Rest ${exercise.restSeconds}s",
                style = MaterialTheme.typography.labelMedium,
                color = extColors.electricAccent
            )
            Spacer(modifier = Modifier.height(8.dp))
            exercise.instructions.forEachIndexed { stepIdx, step ->
                Text(
                    text = "${stepIdx + 1}. $step",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = extColors.electricAccent.copy(alpha = 0.12f)
            ) {
                Text(
                    text = "Pro Tip: ${exercise.proTip}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(10.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutPlayerScreen(
    session: ActiveSessionState,
    onBack: () -> Unit,
    onTogglePause: () -> Unit,
    onSelectExercise: (Int) -> Unit,
    onUpdateSet: (Int, Int, Int, Float) -> Unit,
    onToggleSetComplete: (Int, Int) -> Unit,
    onStartRest: (Int) -> Unit,
    onSkipRest: () -> Unit,
    onAdjustRest: (Int) -> Unit,
    onMediaPlayPause: () -> Unit,
    onMediaNext: () -> Unit,
    onMediaPrev: () -> Unit,
    onMediaVolDown: () -> Unit,
    onMediaVolUp: () -> Unit,
    onFinishWorkout: () -> Unit,
    onDoneDismiss: () -> Unit
) {
    val extColors = LocalFitProColors.current
    val currentEx = session.exercises.getOrNull(session.currentExerciseIndex)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(session.program.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                        Text(
                            text = "Workout Timer • ${formatTimer(session.elapsedSeconds)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = extColors.electricAccent
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Minimize workout")
                    }
                },
                actions = {
                    IconButton(onClick = onTogglePause) {
                        Icon(
                            imageVector = if (session.isWorkoutPaused) Icons.Rounded.PlayArrow else Icons.Rounded.Pause,
                            contentDescription = "Pause or resume timer"
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (session.completedBannerMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = extColors.electricAccent,
                            modifier = Modifier.size(64.dp)
                        )
                        Text("Workout Complete!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text(session.completedBannerMessage, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "Duration: ${formatTimer(session.elapsedSeconds)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = extColors.electricAccent
                        )
                        if (session.newlyUnlockedPrs.isNotEmpty()) {
                            Surface(
                                color = extColors.recordGold.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Rounded.EmojiEvents, contentDescription = null, tint = extColors.recordGold)
                                    Text(
                                        "New Personal Record: ${session.newlyUnlockedPrs.joinToString(", ")}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Button(
                            onClick = onDoneDismiss,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extColors.electricAccent,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("workout_complete_done_button")
                        ) {
                            Text("Back to Dashboard", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            return@Scaffold
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Exercise Switcher Pills
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    itemsIndexed(session.exercises) { idx, exState ->
                        val allDone = exState.sets.all { it.completed }
                        FilterChip(
                            selected = idx == session.currentExerciseIndex,
                            onClick = { onSelectExercise(idx) },
                            label = {
                                Text(
                                    "${idx + 1}. ${exState.exercise.name.take(18)}",
                                    maxLines = 1
                                )
                            },
                            leadingIcon = if (allDone) {
                                { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }

            // Active Rest Timer Card
            item {
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val restProgress = if (session.isResting && session.restTotalSeconds > 0) {
                            session.restSecondsRemaining.toFloat() / session.restTotalSeconds.toFloat()
                        } else 0f
                        ActivityRing(
                            progress = restProgress,
                            color = extColors.electricAccent,
                            size = 76.dp,
                            strokeWidth = 7.dp,
                            centerTitle = if (session.isResting) "${session.restSecondsRemaining}s" else "Ready",
                            centerSubtitle = "Rest"
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Rest Timer", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                text = if (session.isResting) "Recover before next set" else "Auto-starts when you check a set",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onAdjustRest(15) },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) { Text("+15s") }
                                if (session.isResting) {
                                    OutlinedButton(
                                        onClick = onSkipRest,
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) { Text("Skip") }
                                } else {
                                    OutlinedButton(
                                        onClick = { onStartRest(currentEx?.exercise?.restSeconds ?: 60) },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Rounded.Timer, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Start")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Current Exercise Live Demonstration & Sets
            if (currentEx != null) {
                item {
                    FitProCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(currentEx.exercise.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(
                                "${currentEx.exercise.equipmentLabel} • ${currentEx.exercise.proTip}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = extColors.cardElevated,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(145.dp)
                            ) {
                                ExerciseDemoCanvas(
                                    pose = currentEx.exercise.demoPose,
                                    modifier = Modifier.fillMaxSize().padding(10.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))

                            currentEx.sets.forEachIndexed { sIdx, setLog ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(extColors.cardElevated)
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        "Set ${setLog.setNumber}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )

                                    // Weight adjuster
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                onUpdateSet(session.currentExerciseIndex, sIdx, setLog.reps, (setLog.weightKg - 2.5f).coerceAtLeast(0f))
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease weight", modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            "${setLog.weightKg.toInt()}kg",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        IconButton(
                                            onClick = {
                                                onUpdateSet(session.currentExerciseIndex, sIdx, setLog.reps, setLog.weightKg + 2.5f)
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Increase weight", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    // Reps adjuster
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = {
                                                onUpdateSet(session.currentExerciseIndex, sIdx, (setLog.reps - 1).coerceAtLeast(1), setLog.weightKg)
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Rounded.Remove, contentDescription = "Decrease reps", modifier = Modifier.size(16.dp))
                                        }
                                        Text(
                                            "${setLog.reps}r",
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                        IconButton(
                                            onClick = {
                                                onUpdateSet(session.currentExerciseIndex, sIdx, setLog.reps + 1, setLog.weightKg)
                                            },
                                            modifier = Modifier.size(36.dp)
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = "Increase reps", modifier = Modifier.size(16.dp))
                                        }
                                    }

                                    Checkbox(
                                        checked = setLog.completed,
                                        onCheckedChange = { onToggleSetComplete(session.currentExerciseIndex, sIdx) },
                                        colors = CheckboxDefaults.colors(checkedColor = extColors.electricAccent)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Music Transport Controls Card
            item {
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(extColors.electricAccent.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Rounded.MusicNote, contentDescription = null, tint = extColors.electricAccent)
                            }
                            Column {
                                Text("Workout Audio", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("Device media controls", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onMediaVolDown) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeDown, contentDescription = "Volume down")
                            }
                            IconButton(onClick = onMediaPrev) {
                                Icon(Icons.Rounded.SkipPrevious, contentDescription = "Previous track")
                            }
                            IconButton(onClick = onMediaPlayPause) {
                                Icon(
                                    imageVector = if (session.isMusicPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = "Play or pause music",
                                    tint = extColors.electricAccent
                                )
                            }
                            IconButton(onClick = onMediaNext) {
                                Icon(Icons.Rounded.SkipNext, contentDescription = "Next track")
                            }
                            IconButton(onClick = onMediaVolUp) {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Volume up")
                            }
                        }
                    }
                }
            }

            // Finish Workout CTA
            item {
                Button(
                    onClick = onFinishWorkout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extColors.electricAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("finish_workout_button")
                ) {
                    Text("Complete & Save Workout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

private fun formatTimer(totalSeconds: Int): String {
    val mins = totalSeconds / 60
    val secs = totalSeconds % 60
    return "%02d:%02d".format(mins, secs)
}
