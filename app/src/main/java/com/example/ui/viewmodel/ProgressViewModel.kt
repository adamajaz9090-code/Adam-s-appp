package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.catalog.NutritionCatalog
import com.example.data.local.AchievementEntity
import com.example.data.local.PersonalRecordEntity
import com.example.data.local.UserProfileEntity
import com.example.data.local.WeightLogEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.model.AchievementBadge
import com.example.data.repository.FitnessRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ReportWindow(val label: String, val days: Int) {
    WEEKLY("Weekly", 7),
    MONTHLY("Monthly", 30)
}

data class BadgeStatus(
    val badge: AchievementBadge,
    val unlocked: Boolean,
    val unlockedAt: Long?
)

data class ProgressUiState(
    val reportWindow: ReportWindow = ReportWindow.WEEKLY,
    val workoutSessions: List<WorkoutSessionEntity> = emptyList(),
    val windowSessionCount: Int = 0,
    val windowMinutes: Int = 0,
    val windowCalories: Int = 0,
    val windowVolumeKg: Float = 0f,
    val personalRecords: List<PersonalRecordEntity> = emptyList(),
    val weightLogs: List<WeightLogEntity> = emptyList(),
    val currentWeightKg: Float = 74.5f,
    val targetWeightKg: Float = 72.0f,
    val weeklyGoal: Int = 4,
    val badges: List<BadgeStatus> = emptyList()
)

class ProgressViewModel(
    private val userId: String,
    private val userProfileFlow: StateFlow<UserProfileEntity?>,
    private val fitnessRepository: FitnessRepository
) : ViewModel() {

    private val reportWindow = MutableStateFlow(ReportWindow.WEEKLY)

    val uiState: StateFlow<ProgressUiState> = combine(
        reportWindow,
        userProfileFlow,
        fitnessRepository.observeWorkoutSessions(userId),
        fitnessRepository.observePersonalRecords(userId),
        combine(
            fitnessRepository.observeWeightLogs(userId),
            fitnessRepository.observeAchievements(userId)
        ) { a, b -> a to b }
    ) { window, profile, sessions, prs, (weights, unlockedAchievements) ->
        val cutoff = System.currentTimeMillis() - window.days.toLong() * 24 * 60 * 60 * 1000
        val inWindow = sessions.filter { it.completedAt >= cutoff }
        val badgeMap = unlockedAchievements.associateBy { it.badgeId }
        val badgeStatuses = NutritionCatalog.badges.map { badge ->
            val entity = badgeMap[badge.id]
            BadgeStatus(badge = badge, unlocked = entity != null, unlockedAt = entity?.unlockedAt)
        }
        ProgressUiState(
            reportWindow = window,
            workoutSessions = sessions,
            windowSessionCount = inWindow.size,
            windowMinutes = inWindow.sumOf { (it.durationSeconds / 60).coerceAtLeast(1) },
            windowCalories = inWindow.sumOf { it.caloriesBurned },
            windowVolumeKg = inWindow.sumOf { it.totalVolumeKg.toDouble() }.toFloat(),
            personalRecords = prs,
            weightLogs = weights,
            currentWeightKg = weights.lastOrNull()?.weightKg ?: profile?.weightKg ?: 74.5f,
            targetWeightKg = profile?.targetWeightKg ?: 72.0f,
            weeklyGoal = profile?.weeklyWorkoutGoal ?: 4,
            badges = badgeStatuses
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProgressUiState())

    fun setReportWindow(window: ReportWindow) {
        reportWindow.value = window
    }

    fun logWeight(weightKg: Float, note: String = "") {
        if (weightKg <= 0f) return
        viewModelScope.launch {
            fitnessRepository.logBodyWeight(userId, weightKg, note)
        }
    }

    class Factory(
        private val userId: String,
        private val userProfileFlow: StateFlow<UserProfileEntity?>,
        private val fitnessRepository: FitnessRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ProgressViewModel(userId, userProfileFlow, fitnessRepository) as T
        }
    }
}
