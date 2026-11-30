package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.UserProfileEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.EquipmentMode
import com.example.data.model.GeneratedWorkoutPlan
import com.example.data.model.MuscleGroup
import com.example.data.repository.AiRepository
import com.example.data.repository.CoachContextSummary
import com.example.data.repository.FitnessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class CoachChatMessage(
    val id: Long,
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false
)

data class AiCoachUiState(
    val messages: List<CoachChatMessage> = listOf(
        CoachChatMessage(
            id = 1L,
            isUser = false,
            text = "Welcome to FITPRO Coach. Ask me to recommend a workout, explain any exercise form, suggest recovery days, or analyze your weekly consistency."
        )
    ),
    val isGenerating: Boolean = false,
    val generatedPlan: GeneratedWorkoutPlan? = null,
    val planSavedNotice: String? = null,
    val isLiveCloudAiActive: Boolean = false
)

class AiCoachViewModel(
    private val userId: String,
    private val userProfileFlow: StateFlow<UserProfileEntity?>,
    private val aiRepository: AiRepository,
    private val fitnessRepository: FitnessRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AiCoachUiState(isLiveCloudAiActive = aiRepository.isLiveCloudAiActive)
    )
    val uiState: StateFlow<AiCoachUiState> = _uiState.asStateFlow()

    fun sendPrompt(prompt: String) {
        val trimmed = prompt.trim()
        if (trimmed.isBlank() || _uiState.value.isGenerating) return

        viewModelScope.launch {
            val userMsgId = System.currentTimeMillis()
            val botMsgId = userMsgId + 1
            val currentList = _uiState.value.messages +
                CoachChatMessage(userMsgId, isUser = true, text = trimmed) +
                CoachChatMessage(botMsgId, isUser = false, text = "", isStreaming = true)

            _uiState.value = _uiState.value.copy(
                messages = currentList,
                isGenerating = true,
                planSavedNotice = null
            )

            val profile = userProfileFlow.value
            val sessions = fitnessRepository.observeWorkoutSessions(userId).first()
            val sevenDaysAgo = System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
            val todayAct = fitnessRepository.observeDailyActivity(userId, fitnessRepository.todayIso()).first()

            val context = CoachContextSummary(
                athleteName = profile?.fullName?.split(" ")?.firstOrNull() ?: "Athlete",
                fitnessLevel = profile?.fitnessLevel ?: "INTERMEDIATE",
                primaryGoal = profile?.primaryGoal ?: "Build Lean Muscle",
                workoutsLast7Days = sessions.count { it.completedAt >= sevenDaysAgo },
                totalWorkouts = sessions.size,
                todaySteps = todayAct?.steps ?: 0
            )

            try {
                aiRepository.streamCoachResponse(trimmed, context).collect { partial ->
                    val updated = _uiState.value.messages.map { msg ->
                        if (msg.id == botMsgId) msg.copy(text = partial, isStreaming = true) else msg
                    }
                    _uiState.value = _uiState.value.copy(messages = updated)
                }
                val finalized = _uiState.value.messages.map { msg ->
                    if (msg.id == botMsgId) msg.copy(isStreaming = false) else msg
                }
                _uiState.value = _uiState.value.copy(messages = finalized, isGenerating = false)
            } catch (e: Exception) {
                val errUpdated = _uiState.value.messages.map { msg ->
                    if (msg.id == botMsgId) {
                        msg.copy(
                            text = "Unable to generate response: ${e.localizedMessage ?: "Unknown error"}",
                            isStreaming = false
                        )
                    } else msg
                }
                _uiState.value = _uiState.value.copy(messages = errUpdated, isGenerating = false)
            }
        }
    }

    fun generateStructuredSchedule(difficulty: DifficultyLevel, equipmentMode: EquipmentMode) {
        if (_uiState.value.isGenerating) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isGenerating = true, planSavedNotice = null)
            val goal = userProfileFlow.value?.primaryGoal ?: "Build Lean Muscle"
            val plan = aiRepository.generateStructuredSchedule(goal, difficulty, equipmentMode)
            _uiState.value = _uiState.value.copy(
                isGenerating = false,
                generatedPlan = plan
            )
        }
    }

    fun saveGeneratedPlanToWorkoutsAndCalendar() {
        val plan = _uiState.value.generatedPlan ?: return
        viewModelScope.launch {
            var savedCount = 0
            plan.days.forEachIndexed { index, day ->
                val dateIso = fitnessRepository.formatIsoOffset(index)
                if (day.isRestDay) {
                    fitnessRepository.scheduleWorkoutOrRest(
                        userId = userId,
                        dateIso = dateIso,
                        workoutId = null,
                        workoutTitle = day.focusTitle,
                        isRestDay = true,
                        notes = day.notes
                    )
                } else if (day.exerciseIds.isNotEmpty()) {
                    val customId = fitnessRepository.saveCustomWorkout(
                        userId = userId,
                        title = "${plan.planTitle}: ${day.focusTitle}",
                        subtitle = day.notes,
                        muscleGroup = MuscleGroup.FULL_BODY,
                        difficulty = plan.difficulty,
                        equipmentMode = plan.equipmentMode,
                        exerciseIds = day.exerciseIds
                    )
                    fitnessRepository.scheduleWorkoutOrRest(
                        userId = userId,
                        dateIso = dateIso,
                        workoutId = customId,
                        workoutTitle = day.focusTitle,
                        isRestDay = false,
                        notes = day.notes
                    )
                    savedCount++
                }
            }
            _uiState.value = _uiState.value.copy(
                planSavedNotice = "Saved $savedCount custom workouts and ${plan.days.size} calendar days!"
            )
        }
    }

    class Factory(
        private val userId: String,
        private val userProfileFlow: StateFlow<UserProfileEntity?>,
        private val aiRepository: AiRepository,
        private val fitnessRepository: FitnessRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AiCoachViewModel(userId, userProfileFlow, aiRepository, fitnessRepository) as T
        }
    }
}
