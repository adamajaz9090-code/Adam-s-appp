package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.WorkoutProgramCatalog
import com.example.data.local.DailyActivityEntity
import com.example.data.local.PreferencesManager
import com.example.data.local.ScheduleDayEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.model.WorkoutProgram
import com.example.data.repository.FitnessRepository
import com.example.system.StepSensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DailyBarPoint(
    val dayLabel: String,
    val minutes: Int,
    val isToday: Boolean
)

data class DashboardUiState(
    val todayWorkout: WorkoutProgram = WorkoutProgramCatalog.curatedPrograms.first(),
    val scheduledToday: ScheduleDayEntity? = null,
    val caloriesBurned: Int = 0,
    val activeMinutes: Int = 0,
    val stepsToday: Int = 0,
    val stepsGoal: Int = 10000,
    val caloriesGoal: Int = 550,
    val weeklyWorkoutCount: Int = 0,
    val weeklyWorkoutGoal: Int = 4,
    val weeklyBars: List<DailyBarPoint> = emptyList(),
    val isHardwareStepSensorAvailable: Boolean = false
)

class DashboardViewModel(
    private val userId: String,
    private val userProfileFlow: StateFlow<UserProfileEntity?>,
    private val fitnessRepository: FitnessRepository,
    private val stepSensorManager: StepSensorManager,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val todayIso = fitnessRepository.todayIso()
    private val sensorActive = MutableStateFlow(false)

    val uiState: StateFlow<DashboardUiState> = combine(
        userProfileFlow,
        fitnessRepository.observeDailyActivity(userId, todayIso),
        fitnessRepository.observeScheduleForDate(userId, todayIso),
        fitnessRepository.observeWorkoutSessions(userId),
        fitnessRepository.observeCustomWorkouts(userId)
    ) { profile, todayActivity, scheduledToday, sessions, customWorkouts ->
        val allPrograms = customWorkouts + WorkoutProgramCatalog.curatedPrograms
        val matchedScheduledProgram = scheduledToday?.workoutId?.let { id ->
            allPrograms.find { it.id == id }
        }
        val dayOfWeekIndex = Calendar.getInstance().get(Calendar.DAY_OF_WEEK)
        val fallbackProgram = allPrograms.getOrElse((dayOfWeekIndex - 1) % allPrograms.size) {
            WorkoutProgramCatalog.curatedPrograms.first()
        }

        val weeklyBars = buildWeeklyBars(sessions)
        val sevenDaysAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        val recentSessions = sessions.filter { it.completedAt >= sevenDaysAgo }
        val todaySessions = sessions.filter { it.dateIso == todayIso }
        val computedActiveMinutes = maxOf(
            todayActivity?.activeMinutes ?: 0,
            todaySessions.sumOf { (it.durationSeconds / 60).coerceAtLeast(1) }
        )
        val computedCalories = maxOf(
            todayActivity?.caloriesBurned ?: 0,
            todaySessions.sumOf { it.caloriesBurned }
        )

        DashboardUiState(
            todayWorkout = matchedScheduledProgram ?: fallbackProgram,
            scheduledToday = scheduledToday,
            caloriesBurned = computedCalories,
            activeMinutes = computedActiveMinutes,
            stepsToday = todayActivity?.steps ?: 0,
            stepsGoal = profile?.dailyStepsGoal ?: 10000,
            caloriesGoal = 550,
            weeklyWorkoutCount = recentSessions.size,
            weeklyWorkoutGoal = profile?.weeklyWorkoutGoal ?: 4,
            weeklyBars = weeklyBars,
            isHardwareStepSensorAvailable = stepSensorManager.isHardwareSensorAvailable
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(
            isHardwareStepSensorAvailable = stepSensorManager.isHardwareSensorAvailable
        )
    )

    fun startStepSensorCollection() {
        if (sensorActive.value || !stepSensorManager.isHardwareSensorAvailable) return
        sensorActive.value = true
        viewModelScope.launch {
            stepSensorManager.observeTotalDeviceSteps().collect { rawSteps ->
                val deltaToday = prefs.getOrUpdateStepBaseline(fitnessRepository.todayIso(), rawSteps)
                fitnessRepository.updateTodaySteps(userId, deltaToday)
            }
        }
    }

    fun addQuickSteps(steps: Int) {
        viewModelScope.launch {
            fitnessRepository.addManualSteps(userId, steps)
        }
    }

    private fun buildWeeklyBars(sessions: List<WorkoutSessionEntity>): List<DailyBarPoint> {
        val dayFmt = SimpleDateFormat("EEE", Locale.US)
        val isoFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val todayStr = isoFmt.format(Calendar.getInstance().time)
        val points = mutableListOf<DailyBarPoint>()
        for (offset in -6..0) {
            val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
            val iso = isoFmt.format(cal.time)
            val label = dayFmt.format(cal.time).take(1)
            val mins = sessions.filter { it.dateIso == iso }.sumOf { (it.durationSeconds / 60).coerceAtLeast(1) }
            points.add(DailyBarPoint(dayLabel = label, minutes = mins, isToday = iso == todayStr))
        }
        return points
    }

    class Factory(
        private val userId: String,
        private val userProfileFlow: StateFlow<UserProfileEntity?>,
        private val fitnessRepository: FitnessRepository,
        private val stepSensorManager: StepSensorManager,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DashboardViewModel(userId, userProfileFlow, fitnessRepository, stepSensorManager, prefs) as T
        }
    }
}
