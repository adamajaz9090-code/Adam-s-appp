package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profiles")
data class UserProfileEntity(
    @PrimaryKey val userId: String,
    val fullName: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val authMethod: String,
    val heightCm: Int = 176,
    val weightKg: Float = 74.5f,
    val targetWeightKg: Float = 72.0f,
    val fitnessLevel: String = "INTERMEDIATE",
    val primaryGoal: String = "Build Lean Muscle",
    val dailyStepsGoal: Int = 10000,
    val dailyCaloriesGoal: Int = 2200,
    val dailyProteinGoal: Int = 165,
    val dailyCarbsGoal: Int = 220,
    val dailyFatGoal: Int = 70,
    val dailyWaterMlGoal: Int = 2500,
    val weeklyWorkoutGoal: Int = 4,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val workoutTitle: String,
    val muscleGroup: String,
    val difficulty: String,
    val equipmentMode: String,
    val durationSeconds: Int,
    val caloriesBurned: Int,
    val totalVolumeKg: Float,
    val exercisesSummaryJson: String,
    val dateIso: String,
    val completedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "custom_workouts")
data class CustomWorkoutEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val subtitle: String,
    val muscleGroup: String,
    val difficulty: String,
    val equipmentMode: String,
    val exerciseIdsCsv: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "schedule_days", primaryKeys = ["userId", "dateIso"])
data class ScheduleDayEntity(
    val userId: String,
    val dateIso: String,
    val workoutId: String?,
    val workoutTitle: String,
    val isRestDay: Boolean,
    val isCompleted: Boolean = false,
    val notes: String = ""
)

@Entity(tableName = "nutrition_logs")
data class NutritionLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val dateIso: String,
    val foodName: String,
    val mealSlot: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs", primaryKeys = ["userId", "dateIso"])
data class WaterLogEntity(
    val userId: String,
    val dateIso: String,
    val waterMl: Int
)

@Entity(tableName = "weight_logs")
data class WeightLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: String,
    val weightKg: Float,
    val note: String = "",
    val loggedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "personal_records", primaryKeys = ["userId", "exerciseId"])
data class PersonalRecordEntity(
    val userId: String,
    val exerciseId: String,
    val exerciseName: String,
    val maxWeightKg: Float,
    val repsAtMax: Int,
    val bestVolumeKg: Float,
    val achievedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_activity", primaryKeys = ["userId", "dateIso"])
data class DailyActivityEntity(
    val userId: String,
    val dateIso: String,
    val steps: Int,
    val activeMinutes: Int,
    val caloriesBurned: Int
)

@Entity(tableName = "achievements", primaryKeys = ["userId", "badgeId"])
data class AchievementEntity(
    val userId: String,
    val badgeId: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
