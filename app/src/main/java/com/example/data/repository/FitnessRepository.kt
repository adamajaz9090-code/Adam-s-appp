package com.example.data.repository

import com.example.data.catalog.ExerciseCatalog
import com.example.data.local.AchievementEntity
import com.example.data.local.CustomWorkoutEntity
import com.example.data.local.DailyActivityEntity
import com.example.data.local.FitProDao
import com.example.data.local.NutritionLogEntity
import com.example.data.local.PersonalRecordEntity
import com.example.data.local.ScheduleDayEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WeightLogEntity
import com.example.data.local.WorkoutSessionEntity
import com.example.data.model.CompletedExerciseRecord
import com.example.data.model.DifficultyLevel
import com.example.data.model.EquipmentMode
import com.example.data.model.FoodItem
import com.example.data.model.MealSlot
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutProgram
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class FitnessRepository(private val dao: FitProDao) {

    fun todayIso(): String {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
    }

    fun formatIsoOffset(daysOffset: Int): String {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_YEAR, daysOffset)
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    fun observeWorkoutSessions(userId: String): Flow<List<WorkoutSessionEntity>> =
        dao.observeWorkoutSessions(userId)

    fun observeCustomWorkouts(userId: String): Flow<List<WorkoutProgram>> =
        dao.observeCustomWorkouts(userId).map { list ->
            list.map { entity ->
                val ids = entity.exerciseIdsCsv.split(",").filter { it.isNotBlank() }
                val durationMin = (ids.size * 8).coerceAtLeast(15)
                WorkoutProgram(
                    id = entity.id,
                    title = entity.title,
                    subtitle = entity.subtitle,
                    muscleGroup = MuscleGroup.entries.firstOrNull { it.name == entity.muscleGroup } ?: MuscleGroup.FULL_BODY,
                    difficulty = DifficultyLevel.entries.firstOrNull { it.name == entity.difficulty } ?: DifficultyLevel.INTERMEDIATE,
                    equipmentMode = EquipmentMode.entries.firstOrNull { it.name == entity.equipmentMode } ?: EquipmentMode.BOTH,
                    estimatedMinutes = durationMin,
                    estimatedCalories = durationMin * 8,
                    exerciseIds = ids,
                    isCustom = true
                )
            }
        }

    fun observeScheduleDays(userId: String): Flow<List<ScheduleDayEntity>> =
        dao.observeScheduleDays(userId)

    fun observeScheduleForDate(userId: String, dateIso: String): Flow<ScheduleDayEntity?> =
        dao.observeScheduleForDate(userId, dateIso)

    fun observeNutritionForDate(userId: String, dateIso: String): Flow<List<NutritionLogEntity>> =
        dao.observeNutritionForDate(userId, dateIso)

    fun observeWaterForDate(userId: String, dateIso: String): Flow<Int> =
        dao.observeWaterForDate(userId, dateIso).map { it?.waterMl ?: 0 }

    fun observeWeightLogs(userId: String): Flow<List<WeightLogEntity>> =
        dao.observeWeightLogs(userId)

    fun observePersonalRecords(userId: String): Flow<List<PersonalRecordEntity>> =
        dao.observePersonalRecords(userId)

    fun observeDailyActivity(userId: String, dateIso: String): Flow<DailyActivityEntity?> =
        dao.observeDailyActivity(userId, dateIso)

    fun observeRecentActivity(userId: String): Flow<List<DailyActivityEntity>> =
        dao.observeRecentActivity(userId)

    fun observeAchievements(userId: String): Flow<List<AchievementEntity>> =
        dao.observeAchievements(userId)

    suspend fun saveCustomWorkout(
        userId: String,
        title: String,
        subtitle: String,
        muscleGroup: MuscleGroup,
        difficulty: DifficultyLevel,
        equipmentMode: EquipmentMode,
        exerciseIds: List<String>
    ): String {
        val id = "custom_${UUID.randomUUID().toString().take(8)}"
        dao.upsertCustomWorkout(
            CustomWorkoutEntity(
                id = id,
                userId = userId,
                title = title.trim(),
                subtitle = subtitle.trim().ifBlank { "${exerciseIds.size} exercises • Custom routine" },
                muscleGroup = muscleGroup.name,
                difficulty = difficulty.name,
                equipmentMode = equipmentMode.name,
                exerciseIdsCsv = exerciseIds.joinToString(",")
            )
        )
        return id
    }

    suspend fun deleteCustomWorkout(userId: String, id: String) {
        dao.deleteCustomWorkout(userId, id)
    }

    suspend fun scheduleWorkoutOrRest(
        userId: String,
        dateIso: String,
        workoutId: String?,
        workoutTitle: String,
        isRestDay: Boolean,
        notes: String = ""
    ) {
        dao.upsertScheduleDay(
            ScheduleDayEntity(
                userId = userId,
                dateIso = dateIso,
                workoutId = workoutId,
                workoutTitle = if (isRestDay) "Active Recovery & Rest Day" else workoutTitle,
                isRestDay = isRestDay,
                isCompleted = false,
                notes = notes
            )
        )
    }

    suspend fun clearScheduleDay(userId: String, dateIso: String) {
        dao.deleteScheduleDay(userId, dateIso)
    }

    suspend fun completeWorkoutSession(
        userId: String,
        program: WorkoutProgram,
        durationSeconds: Int,
        completedExercises: List<CompletedExerciseRecord>
    ): List<String> {
        val dateIso = todayIso()
        val minutes = (durationSeconds / 60).coerceAtLeast(1)
        val estimatedBurn = (minutes * 8.5f + completedExercises.sumOf { it.setsCompleted } * 6).toInt()
            .coerceAtLeast(35)
        val totalVolume = completedExercises.sumOf {
            (it.maxWeightKg * it.repsCompleted * it.setsCompleted).toDouble()
        }.toFloat()
        val summaryText = completedExercises.joinToString(" | ") {
            "${it.exerciseName}: ${it.setsCompleted}x${it.repsCompleted} @ ${it.maxWeightKg}kg"
        }

        dao.insertWorkoutSession(
            WorkoutSessionEntity(
                userId = userId,
                workoutTitle = program.title,
                muscleGroup = program.muscleGroup.label,
                difficulty = program.difficulty.label,
                equipmentMode = program.equipmentMode.label,
                durationSeconds = durationSeconds,
                caloriesBurned = estimatedBurn,
                totalVolumeKg = totalVolume,
                exercisesSummaryJson = summaryText,
                dateIso = dateIso
            )
        )

        // Mark today's scheduled workout complete if present
        val scheduledToday = dao.observeScheduleForDate(userId, dateIso).first()
        if (scheduledToday != null && !scheduledToday.isRestDay) {
            dao.upsertScheduleDay(scheduledToday.copy(isCompleted = true))
        }

        // Update today's activity
        val currentActivity = dao.getDailyActivity(userId, dateIso)
            ?: DailyActivityEntity(userId, dateIso, steps = 0, activeMinutes = 0, caloriesBurned = 0)
        dao.upsertDailyActivity(
            currentActivity.copy(
                activeMinutes = currentActivity.activeMinutes + minutes,
                caloriesBurned = currentActivity.caloriesBurned + estimatedBurn
            )
        )

        // Check and store Personal Records
        val newPrTitles = mutableListOf<String>()
        for (record in completedExercises) {
            if (record.maxWeightKg > 0f) {
                val existing = dao.getPersonalRecord(userId, record.exerciseId)
                val setVolume = record.maxWeightKg * record.repsCompleted
                if (existing == null || record.maxWeightKg > existing.maxWeightKg || setVolume > existing.bestVolumeKg) {
                    dao.upsertPersonalRecord(
                        PersonalRecordEntity(
                            userId = userId,
                            exerciseId = record.exerciseId,
                            exerciseName = record.exerciseName,
                            maxWeightKg = maxOf(record.maxWeightKg, existing?.maxWeightKg ?: 0f),
                            repsAtMax = record.repsCompleted,
                            bestVolumeKg = maxOf(setVolume, existing?.bestVolumeKg ?: 0f)
                        )
                    )
                    newPrTitles.add(record.exerciseName)
                }
            }
        }

        // Unlock workout & PR badges
        val totalSessions = dao.observeWorkoutSessions(userId).first().size
        if (totalSessions >= 1) dao.unlockAchievement(AchievementEntity(userId, "badge_first_workout"))
        if (totalSessions >= 5) dao.unlockAchievement(AchievementEntity(userId, "badge_five_workouts"))
        if (newPrTitles.isNotEmpty()) dao.unlockAchievement(AchievementEntity(userId, "badge_pr_breaker"))

        return newPrTitles
    }

    suspend fun updateTodaySteps(userId: String, steps: Int) {
        val dateIso = todayIso()
        val current = dao.getDailyActivity(userId, dateIso)
            ?: DailyActivityEntity(userId, dateIso, steps = 0, activeMinutes = 0, caloriesBurned = 0)
        val stepCalories = (steps * 0.04f).toInt()
        val workoutMinutesCalories = current.activeMinutes * 8
        dao.upsertDailyActivity(
            current.copy(
                steps = steps.coerceAtLeast(0),
                caloriesBurned = maxOf(current.caloriesBurned, stepCalories + workoutMinutesCalories)
            )
        )
        if (steps >= 10000) {
            dao.unlockAchievement(AchievementEntity(userId, "badge_ten_k_steps"))
        }
    }

    suspend fun addManualSteps(userId: String, deltaSteps: Int) {
        val dateIso = todayIso()
        val current = dao.getDailyActivity(userId, dateIso)
            ?: DailyActivityEntity(userId, dateIso, steps = 0, activeMinutes = 0, caloriesBurned = 0)
        updateTodaySteps(userId, current.steps + deltaSteps)
    }

    suspend fun logFoodItem(userId: String, food: FoodItem, mealSlot: MealSlot) {
        val dateIso = todayIso()
        dao.insertNutritionLog(
            NutritionLogEntity(
                userId = userId,
                dateIso = dateIso,
                foodName = food.name,
                mealSlot = mealSlot.label,
                servingLabel = food.servingLabel,
                calories = food.calories,
                proteinG = food.proteinG,
                carbsG = food.carbsG,
                fatG = food.fatG
            )
        )
        val logsCount = dao.observeNutritionForDate(userId, dateIso).first().size
        if (logsCount >= 3) {
            dao.unlockAchievement(AchievementEntity(userId, "badge_macro_tracker"))
        }
    }

    suspend fun logCustomMeal(
        userId: String,
        name: String,
        mealSlot: MealSlot,
        calories: Int,
        proteinG: Int,
        carbsG: Int,
        fatG: Int
    ) {
        val dateIso = todayIso()
        dao.insertNutritionLog(
            NutritionLogEntity(
                userId = userId,
                dateIso = dateIso,
                foodName = name.trim(),
                mealSlot = mealSlot.label,
                servingLabel = "1 serving",
                calories = calories.coerceAtLeast(0),
                proteinG = proteinG.coerceAtLeast(0),
                carbsG = carbsG.coerceAtLeast(0),
                fatG = fatG.coerceAtLeast(0)
            )
        )
        val logsCount = dao.observeNutritionForDate(userId, dateIso).first().size
        if (logsCount >= 3) {
            dao.unlockAchievement(AchievementEntity(userId, "badge_macro_tracker"))
        }
    }

    suspend fun deleteNutritionLog(userId: String, logId: Long) {
        dao.deleteNutritionLog(userId, logId)
    }

    suspend fun addWater(userId: String, deltaMl: Int) {
        val dateIso = todayIso()
        val current = dao.observeWaterForDate(userId, dateIso).first()?.waterMl ?: 0
        val updated = (current + deltaMl).coerceAtLeast(0)
        dao.upsertWaterLog(WaterLogEntity(userId, dateIso, updated))
        if (updated >= 2500) {
            dao.unlockAchievement(AchievementEntity(userId, "badge_hydration_hero"))
        }
    }

    suspend fun logBodyWeight(userId: String, weightKg: Float, note: String = "") {
        dao.insertWeightLog(WeightLogEntity(userId = userId, weightKg = weightKg, note = note))
        val profile = dao.getUserProfile(userId)
        if (profile != null) {
            dao.updateUserProfile(profile.copy(weightKg = weightKg))
        }
    }

    fun resolveExercises(ids: List<String>) = ids.mapNotNull { ExerciseCatalog.findById(it) }
}
