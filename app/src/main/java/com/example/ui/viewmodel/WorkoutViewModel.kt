package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.ExerciseCatalog
import com.example.data.catalog.WorkoutProgramCatalog
import com.example.data.local.ScheduleDayEntity
import com.example.data.model.CompletedExerciseRecord
import com.example.data.model.DifficultyLevel
import com.example.data.model.EquipmentMode
import com.example.data.model.Exercise
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutProgram
import com.example.data.repository.FitnessRepository
import com.example.system.MediaTransportController
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ActiveSetLog(
    val setNumber: Int,
    val reps: Int,
    val weightKg: Float,
    val completed: Boolean = false
)

data class ActiveExerciseState(
    val exercise: Exercise,
    val sets: List<ActiveSetLog>
)

data class ActiveSessionState(
    val program: WorkoutProgram,
    val exercises: List<ActiveExerciseState>,
    val currentExerciseIndex: Int = 0,
    val elapsedSeconds: Int = 0,
    val isWorkoutPaused: Boolean = false,
    val restSecondsRemaining: Int = 0,
    val restTotalSeconds: Int = 60,
    val isResting: Boolean = false,
    val isMusicPlaying: Boolean = false,
    val completedBannerMessage: String? = null,
    val newlyUnlockedPrs: List<String> = emptyList()
)

data class WorkoutsCatalogUiState(
    val searchQuery: String = "",
    val selectedLevel: DifficultyLevel? = null,
    val selectedMuscle: MuscleGroup? = null,
    val selectedEquipment: EquipmentMode? = null,
    val filteredPrograms: List<WorkoutProgram> = WorkoutProgramCatalog.curatedPrograms,
    val filteredExercises: List<Exercise> = ExerciseCatalog.allExercises,
    val customWorkouts: List<WorkoutProgram> = emptyList(),
    val scheduleDays: List<ScheduleDayEntity> = emptyList()
)

class WorkoutViewModel(
    private val userId: String,
    private val fitnessRepository: FitnessRepository,
    private val mediaController: MediaTransportController
) : ViewModel() {

    private val searchQuery = MutableStateFlow("")
    private val selectedLevel = MutableStateFlow<DifficultyLevel?>(null)
    private val selectedMuscle = MutableStateFlow<MuscleGroup?>(null)
    private val selectedEquipment = MutableStateFlow<EquipmentMode?>(null)

    private val _activeSession = MutableStateFlow<ActiveSessionState?>(null)
    val activeSession: StateFlow<ActiveSessionState?> = _activeSession.asStateFlow()

    private var timerJob: Job? = null

    val catalogState: StateFlow<WorkoutsCatalogUiState> = combine(
        searchQuery,
        selectedLevel,
        selectedMuscle,
        selectedEquipment,
        combine(
            fitnessRepository.observeCustomWorkouts(userId),
            fitnessRepository.observeScheduleDays(userId)
        ) { a, b -> a to b }
    ) { query, level, muscle, equip, (customs, schedule) ->
        val allPrograms = customs + WorkoutProgramCatalog.curatedPrograms
        val filteredProgs = allPrograms.filter { prog ->
            val matchQuery = query.isBlank() ||
                prog.title.contains(query, ignoreCase = true) ||
                prog.subtitle.contains(query, ignoreCase = true) ||
                prog.muscleGroup.label.contains(query, ignoreCase = true)
            val matchLevel = level == null || prog.difficulty == level
            val matchMuscle = muscle == null || prog.muscleGroup == muscle
            val matchEquip = equip == null || prog.equipmentMode == equip || prog.equipmentMode == EquipmentMode.BOTH
            matchQuery && matchLevel && matchMuscle && matchEquip
        }
        val filteredEx = ExerciseCatalog.allExercises.filter { ex ->
            val matchQuery = query.isBlank() ||
                ex.name.contains(query, ignoreCase = true) ||
                ex.muscleGroup.label.contains(query, ignoreCase = true) ||
                ex.targetMuscles.any { it.contains(query, ignoreCase = true) }
            val matchLevel = level == null || ex.difficulty == level
            val matchMuscle = muscle == null || ex.muscleGroup == muscle
            val matchEquip = equip == null || ex.equipmentMode == equip || ex.equipmentMode == EquipmentMode.BOTH
            matchQuery && matchLevel && matchMuscle && matchEquip
        }
        WorkoutsCatalogUiState(
            searchQuery = query,
            selectedLevel = level,
            selectedMuscle = muscle,
            selectedEquipment = equip,
            filteredPrograms = filteredProgs,
            filteredExercises = filteredEx,
            customWorkouts = customs,
            scheduleDays = schedule
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WorkoutsCatalogUiState())

    fun setSearchQuery(q: String) { searchQuery.value = q }
    fun setLevelFilter(level: DifficultyLevel?) { selectedLevel.value = if (selectedLevel.value == level) null else level }
    fun setMuscleFilter(muscle: MuscleGroup?) { selectedMuscle.value = if (selectedMuscle.value == muscle) null else muscle }
    fun setEquipmentFilter(mode: EquipmentMode?) { selectedEquipment.value = if (selectedEquipment.value == mode) null else mode }

    fun getProgramById(id: String): WorkoutProgram? {
        return catalogState.value.customWorkouts.find { it.id == id }
            ?: WorkoutProgramCatalog.curatedPrograms.find { it.id == id }
    }

    fun startWorkout(program: WorkoutProgram) {
        val resolved = fitnessRepository.resolveExercises(program.exerciseIds)
        if (resolved.isEmpty()) return
        val activeExercises = resolved.map { ex ->
            val targetRepsInt = ex.defaultReps.filter { it.isDigit() }.take(2).toIntOrNull() ?: 10
            val sets = (1..ex.defaultSets).map { idx ->
                ActiveSetLog(setNumber = idx, reps = targetRepsInt, weightKg = ex.defaultWeightKg, completed = false)
            }
            ActiveExerciseState(exercise = ex, sets = sets)
        }
        _activeSession.value = ActiveSessionState(
            program = program,
            exercises = activeExercises,
            isMusicPlaying = mediaController.isMusicPlaying()
        )
        startTicker()
    }

    private fun startTicker() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = _activeSession.value ?: break
                if (current.completedBannerMessage != null) continue
                val nextElapsed = if (!current.isWorkoutPaused) current.elapsedSeconds + 1 else current.elapsedSeconds
                val nextRest = if (current.isResting && current.restSecondsRemaining > 0) {
                    current.restSecondsRemaining - 1
                } else {
                    0
                }
                _activeSession.value = current.copy(
                    elapsedSeconds = nextElapsed,
                    restSecondsRemaining = nextRest,
                    isResting = current.isResting && nextRest > 0
                )
            }
        }
    }

    fun toggleWorkoutPause() {
        val current = _activeSession.value ?: return
        _activeSession.value = current.copy(isWorkoutPaused = !current.isWorkoutPaused)
    }

    fun selectExerciseIndex(index: Int) {
        val current = _activeSession.value ?: return
        if (index in current.exercises.indices) {
            _activeSession.value = current.copy(currentExerciseIndex = index)
        }
    }

    fun updateSetLog(exerciseIdx: Int, setIdx: Int, reps: Int, weightKg: Float) {
        val current = _activeSession.value ?: return
        val updatedExercises = current.exercises.mapIndexed { eIdx, exState ->
            if (eIdx != exerciseIdx) exState
            else exState.copy(
                sets = exState.sets.mapIndexed { sIdx, setLog ->
                    if (sIdx != setIdx) setLog else setLog.copy(reps = reps.coerceAtLeast(1), weightKg = weightKg.coerceAtLeast(0f))
                }
            )
        }
        _activeSession.value = current.copy(exercises = updatedExercises)
    }

    fun toggleSetComplete(exerciseIdx: Int, setIdx: Int) {
        val current = _activeSession.value ?: return
        var startedRest = false
        var restDuration = 60
        val updatedExercises = current.exercises.mapIndexed { eIdx, exState ->
            if (eIdx != exerciseIdx) exState
            else {
                restDuration = exState.exercise.restSeconds
                exState.copy(
                    sets = exState.sets.mapIndexed { sIdx, setLog ->
                        if (sIdx != setIdx) setLog
                        else {
                            val nowDone = !setLog.completed
                            if (nowDone) startedRest = true
                            setLog.copy(completed = nowDone)
                        }
                    }
                )
            }
        }
        _activeSession.value = current.copy(
            exercises = updatedExercises,
            isResting = if (startedRest) true else current.isResting,
            restSecondsRemaining = if (startedRest) restDuration else current.restSecondsRemaining,
            restTotalSeconds = if (startedRest) restDuration else current.restTotalSeconds
        )
    }

    fun startRestTimer(seconds: Int) {
        val current = _activeSession.value ?: return
        _activeSession.value = current.copy(
            isResting = true,
            restSecondsRemaining = seconds,
            restTotalSeconds = seconds
        )
    }

    fun skipRestTimer() {
        val current = _activeSession.value ?: return
        _activeSession.value = current.copy(isResting = false, restSecondsRemaining = 0)
    }

    fun adjustRestTimer(deltaSeconds: Int) {
        val current = _activeSession.value ?: return
        val next = (current.restSecondsRemaining + deltaSeconds).coerceAtLeast(5)
        _activeSession.value = current.copy(
            isResting = true,
            restSecondsRemaining = next,
            restTotalSeconds = maxOf(current.restTotalSeconds, next)
        )
    }

    fun mediaPlayPause() {
        mediaController.togglePlayPause()
        val current = _activeSession.value ?: return
        _activeSession.value = current.copy(isMusicPlaying = !current.isMusicPlaying)
    }

    fun mediaNext() { mediaController.nextTrack() }
    fun mediaPrevious() { mediaController.previousTrack() }
    fun mediaVolumeUp() { mediaController.adjustVolumeUp() }
    fun mediaVolumeDown() { mediaController.adjustVolumeDown() }

    fun finishWorkout() {
        val current = _activeSession.value ?: return
        viewModelScope.launch {
            val records = current.exercises.mapNotNull { exState ->
                val doneSets = exState.sets.filter { it.completed }
                if (doneSets.isEmpty()) null
                else CompletedExerciseRecord(
                    exerciseId = exState.exercise.id,
                    exerciseName = exState.exercise.name,
                    setsCompleted = doneSets.size,
                    repsCompleted = doneSets.maxOf { it.reps },
                    maxWeightKg = doneSets.maxOf { it.weightKg }
                )
            }
            val finalRecords = records.ifEmpty {
                current.exercises.map { exState ->
                    CompletedExerciseRecord(
                        exerciseId = exState.exercise.id,
                        exerciseName = exState.exercise.name,
                        setsCompleted = 1,
                        repsCompleted = exState.sets.firstOrNull()?.reps ?: 10,
                        maxWeightKg = exState.sets.firstOrNull()?.weightKg ?: 0f
                    )
                }
            }
            val newPrs = fitnessRepository.completeWorkoutSession(
                userId = userId,
                program = current.program,
                durationSeconds = current.elapsedSeconds.coerceAtLeast(60),
                completedExercises = finalRecords
            )
            timerJob?.cancel()
            _activeSession.value = current.copy(
                completedBannerMessage = "Session saved! Great work completing ${current.program.title}.",
                newlyUnlockedPrs = newPrs
            )
        }
    }

    fun dismissActiveSession() {
        timerJob?.cancel()
        _activeSession.value = null
    }

    fun saveCustomWorkout(
        title: String,
        subtitle: String,
        muscleGroup: MuscleGroup,
        difficulty: DifficultyLevel,
        equipmentMode: EquipmentMode,
        exerciseIds: List<String>,
        onSaved: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = fitnessRepository.saveCustomWorkout(
                userId, title, subtitle, muscleGroup, difficulty, equipmentMode, exerciseIds
            )
            onSaved(id)
        }
    }

    fun deleteCustomWorkout(id: String) {
        viewModelScope.launch {
            fitnessRepository.deleteCustomWorkout(userId, id)
        }
    }

    fun scheduleDay(dateIso: String, workoutId: String?, workoutTitle: String, isRestDay: Boolean, notes: String = "") {
        viewModelScope.launch {
            fitnessRepository.scheduleWorkoutOrRest(userId, dateIso, workoutId, workoutTitle, isRestDay, notes)
        }
    }

    fun clearScheduleDay(dateIso: String) {
        viewModelScope.launch {
            fitnessRepository.clearScheduleDay(userId, dateIso)
        }
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
    }

    class Factory(
        private val userId: String,
        private val fitnessRepository: FitnessRepository,
        private val mediaController: MediaTransportController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return WorkoutViewModel(userId, fitnessRepository, mediaController) as T
        }
    }
}
