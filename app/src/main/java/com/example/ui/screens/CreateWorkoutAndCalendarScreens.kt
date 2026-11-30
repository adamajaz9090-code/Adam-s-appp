package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.SelfImprovement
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.WorkoutProgramCatalog
import com.example.data.local.ScheduleDayEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.EquipmentMode
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutProgram
import com.example.ui.components.FitProCard
import com.example.ui.theme.LocalFitProColors
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateWorkoutScreen(
    onBack: () -> Unit,
    onSaveWorkout: (String, String, MuscleGroup, DifficultyLevel, EquipmentMode, List<String>) -> Unit
) {
    val extColors = LocalFitProColors.current
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf(MuscleGroup.FULL_BODY) }
    var level by remember { mutableStateOf(DifficultyLevel.INTERMEDIATE) }
    var equipment by remember { mutableStateOf(EquipmentMode.BOTH) }
    val selectedIds = remember { mutableStateListOf<String>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Custom Workout Creator") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Workout Name (e.g., Push Power A)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_workout_title_input")
                )
            }
            item {
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("Notes / Focus (optional)") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                Text("Difficulty & Location", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DifficultyLevel.entries) { item ->
                        FilterChip(
                            selected = level == item,
                            onClick = { level = item },
                            label = { Text(item.label) }
                        )
                    }
                    items(EquipmentMode.entries) { eq ->
                        FilterChip(
                            selected = equipment == eq,
                            onClick = { equipment = eq },
                            label = { Text(eq.label) }
                        )
                    }
                }
            }
            item {
                Text("Primary Focus", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MuscleGroup.entries) { mg ->
                        FilterChip(
                            selected = muscle == mg,
                            onClick = { muscle = mg },
                            label = { Text(mg.label) }
                        )
                    }
                }
            }
            item {
                Text(
                    "Select Exercises (${selectedIds.size} selected)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(ExerciseCatalog.allExercises, key = { it.id }) { ex ->
                val isSelected = selectedIds.contains(ex.id)
                FitProCard(
                    onClick = {
                        if (isSelected) selectedIds.remove(ex.id) else selectedIds.add(ex.id)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(ex.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${ex.muscleGroup.label} • ${ex.equipmentLabel} • ${ex.defaultSets}×${ex.defaultReps}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Checkbox(
                            checked = isSelected,
                            onCheckedChange = {
                                if (isSelected) selectedIds.remove(ex.id) else selectedIds.add(ex.id)
                            },
                            colors = CheckboxDefaults.colors(checkedColor = extColors.electricAccent)
                        )
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        onSaveWorkout(
                            title.ifBlank { "My Custom Routine" },
                            subtitle,
                            muscle,
                            level,
                            equipment,
                            selectedIds.toList()
                        )
                    },
                    enabled = selectedIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extColors.electricAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_custom_workout_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Save Custom Workout", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutCalendarScreen(
    scheduleDays: List<ScheduleDayEntity>,
    customWorkouts: List<WorkoutProgram>,
    onBack: () -> Unit,
    onScheduleDay: (String, String?, String, Boolean, String) -> Unit,
    onClearDay: (String) -> Unit
) {
    val extColors = LocalFitProColors.current
    val isoFmt = remember { SimpleDateFormat("yyyy-MM-dd", Locale.US) }
    val displayFmt = remember { SimpleDateFormat("EEE, MMM d", Locale.US) }
    val upcomingDates = remember {
        (0..13).map { offset ->
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            isoFmt.format(cal.time) to displayFmt.format(cal.time)
        }
    }
    var selectedDateIso by remember { mutableStateOf(upcomingDates.first().first) }
    val scheduleMap = scheduleDays.associateBy { it.dateIso }
    val allPrograms = customWorkouts + WorkoutProgramCatalog.curatedPrograms

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workout & Rest Calendar") },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("Select Date", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(upcomingDates) { (iso, label) ->
                        val planned = scheduleMap[iso]
                        FilterChip(
                            selected = selectedDateIso == iso,
                            onClick = { selectedDateIso = iso },
                            label = {
                                Text(
                                    if (planned == null) label
                                    else if (planned.isRestDay) "$label (Rest)"
                                    else "$label •"
                                )
                            }
                        )
                    }
                }
            }

            item {
                val existing = scheduleMap[selectedDateIso]
                FitProCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Plan for $selectedDateIso",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (existing != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(
                                        imageVector = if (existing.isRestDay) Icons.Rounded.SelfImprovement else Icons.Rounded.FitnessCenter,
                                        contentDescription = null,
                                        tint = extColors.electricAccent
                                    )
                                    Text(existing.workoutTitle, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                }
                                IconButton(onClick = { onClearDay(selectedDateIso) }) {
                                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Clear schedule")
                                }
                            }
                        } else {
                            Text(
                                "No workout or rest day assigned yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = {
                                onScheduleDay(selectedDateIso, null, "Active Recovery & Rest Day", true, "Stretch & hydrate")
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.SelfImprovement, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Schedule Rest Day")
                        }
                    }
                }
            }

            item {
                Text("Assign a Workout to $selectedDateIso", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }

            items(allPrograms, key = { it.id }) { prog ->
                FitProCard(
                    onClick = {
                        onScheduleDay(selectedDateIso, prog.id, prog.title, false, "${prog.estimatedMinutes} min")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prog.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${prog.muscleGroup.label} • ${prog.difficulty.label} • ${prog.estimatedMinutes} min",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text("Assign", color = extColors.electricAccent, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
