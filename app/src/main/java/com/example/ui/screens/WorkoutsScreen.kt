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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.DifficultyLevel
import com.example.data.model.EquipmentMode
import com.example.data.model.Exercise
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutProgram
import com.example.ui.components.ExerciseDemoCanvas
import com.example.ui.components.FitProCard
import com.example.ui.theme.LocalFitProColors
import com.example.ui.viewmodel.WorkoutsCatalogUiState

@Composable
fun WorkoutsScreen(
    state: WorkoutsCatalogUiState,
    onSearchChange: (String) -> Unit,
    onSelectLevel: (DifficultyLevel?) -> Unit,
    onSelectMuscle: (MuscleGroup?) -> Unit,
    onSelectEquipment: (EquipmentMode?) -> Unit,
    onOpenProgram: (WorkoutProgram) -> Unit,
    onStartProgram: (WorkoutProgram) -> Unit,
    onOpenExerciseDetail: (Exercise) -> Unit,
    onOpenCreateWorkout: () -> Unit,
    onOpenCalendar: () -> Unit,
    onDeleteCustomWorkout: (String) -> Unit
) {
    val extColors = LocalFitProColors.current
    var showExercisesLibrary by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("WORKOUT SYSTEM", style = MaterialTheme.typography.labelSmall, color = extColors.electricAccent)
                        Text("Training Library", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    }
                    IconButton(
                        onClick = onOpenCalendar,
                        modifier = Modifier.testTag("workouts_calendar_button")
                    ) {
                        Icon(Icons.Rounded.CalendarMonth, contentDescription = "Workout Calendar")
                    }
                }
            }

            // Search bar
            item {
                OutlinedTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Search workouts or exercises...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (state.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("workouts_search_input")
                )
            }

            // Programs vs Exercises Toggle + Equipment Mode
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = !showExercisesLibrary,
                        onClick = { showExercisesLibrary = false },
                        label = { Text("Programs (${state.filteredPrograms.size})") }
                    )
                    FilterChip(
                        selected = showExercisesLibrary,
                        onClick = { showExercisesLibrary = true },
                        label = { Text("Exercises (${state.filteredExercises.size})") }
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    FilterChip(
                        selected = state.selectedEquipment == EquipmentMode.HOME,
                        onClick = { onSelectEquipment(EquipmentMode.HOME) },
                        leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Home") }
                    )
                    FilterChip(
                        selected = state.selectedEquipment == EquipmentMode.GYM,
                        onClick = { onSelectEquipment(EquipmentMode.GYM) },
                        leadingIcon = { Icon(Icons.Rounded.FitnessCenter, contentDescription = null, modifier = Modifier.size(16.dp)) },
                        label = { Text("Gym") }
                    )
                }
            }

            // Difficulty Level Filters
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DifficultyLevel.entries) { level ->
                        FilterChip(
                            selected = state.selectedLevel == level,
                            onClick = { onSelectLevel(level) },
                            label = { Text(level.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = extColors.electricAccent.copy(alpha = 0.22f),
                                selectedLabelColor = extColors.electricAccent
                            )
                        )
                    }
                }
            }

            // Muscle Group Filters
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(MuscleGroup.entries) { muscle ->
                        FilterChip(
                            selected = state.selectedMuscle == muscle,
                            onClick = { onSelectMuscle(muscle) },
                            label = { Text(muscle.label) }
                        )
                    }
                }
            }

            if (!showExercisesLibrary) {
                if (state.filteredPrograms.isEmpty()) {
                    item {
                        FitProCard(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text("No workouts match those filters", style = MaterialTheme.typography.titleMedium)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    "Clear filters or tap + to build your own custom workout.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(state.filteredPrograms, key = { it.id }) { program ->
                        WorkoutProgramCard(
                            program = program,
                            onOpen = { onOpenProgram(program) },
                            onStart = { onStartProgram(program) },
                            onDelete = if (program.isCustom) { { onDeleteCustomWorkout(program.id) } } else null
                        )
                    }
                }
            } else {
                items(state.filteredExercises, key = { it.id }) { exercise ->
                    ExerciseLibraryCard(
                        exercise = exercise,
                        onClick = { onOpenExerciseDetail(exercise) }
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onOpenCreateWorkout,
            containerColor = extColors.electricAccent,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("create_workout_fab")
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Create Custom Workout")
        }
    }
}

@Composable
private fun WorkoutProgramCard(
    program: WorkoutProgram,
    onOpen: () -> Unit,
    onStart: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val extColors = LocalFitProColors.current
    FitProCard(
        onClick = onOpen,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workout_card_${program.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TagBadge(text = program.muscleGroup.label, accent = true)
                    TagBadge(text = program.difficulty.label, accent = false)
                    TagBadge(text = program.equipmentMode.label, accent = false)
                }
                if (onDelete != null) {
                    IconButton(onClick = onDelete, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete custom workout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(program.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                program.subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${program.exerciseIds.size} exercises • ${program.estimatedMinutes} min • ~${program.estimatedCalories} kcal",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(
                    onClick = onStart,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extColors.electricAccent,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Start", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
private fun ExerciseLibraryCard(
    exercise: Exercise,
    onClick: () -> Unit
) {
    FitProCard(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = LocalFitProColors.current.cardElevated,
                modifier = Modifier.size(64.dp)
            ) {
                ExerciseDemoCanvas(
                    pose = exercise.demoPose,
                    modifier = Modifier.fillMaxSize().padding(6.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(exercise.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                    "${exercise.muscleGroup.label} • ${exercise.equipmentLabel} • ${exercise.difficulty.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${exercise.defaultSets} sets × ${exercise.defaultReps} • Rest ${exercise.restSeconds}s",
                    style = MaterialTheme.typography.labelMedium,
                    color = LocalFitProColors.current.electricAccent
                )
            }
        }
    }
}

@Composable
fun TagBadge(text: String, accent: Boolean) {
    val extColors = LocalFitProColors.current
    Surface(
        color = if (accent) extColors.electricAccent.copy(alpha = 0.16f) else extColors.cardElevated,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (accent) extColors.electricAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}
