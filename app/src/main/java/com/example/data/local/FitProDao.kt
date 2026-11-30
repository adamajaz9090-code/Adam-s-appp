package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface FitProDao {
    // Profiles & Local Auth
    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    fun observeUserProfile(userId: String): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getUserProfile(userId: String): UserProfileEntity?

    @Query("SELECT * FROM user_profiles WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Update
    suspend fun updateUserProfile(profile: UserProfileEntity)

    // Workout Sessions
    @Query("SELECT * FROM workout_sessions WHERE userId = :userId ORDER BY completedAt DESC")
    fun observeWorkoutSessions(userId: String): Flow<List<WorkoutSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutSession(session: WorkoutSessionEntity): Long

    // Custom Workouts
    @Query("SELECT * FROM custom_workouts WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeCustomWorkouts(userId: String): Flow<List<CustomWorkoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomWorkout(workout: CustomWorkoutEntity)

    @Query("DELETE FROM custom_workouts WHERE userId = :userId AND id = :id")
    suspend fun deleteCustomWorkout(userId: String, id: String)

    // Schedule / Calendar
    @Query("SELECT * FROM schedule_days WHERE userId = :userId ORDER BY dateIso ASC")
    fun observeScheduleDays(userId: String): Flow<List<ScheduleDayEntity>>

    @Query("SELECT * FROM schedule_days WHERE userId = :userId AND dateIso = :dateIso LIMIT 1")
    fun observeScheduleForDate(userId: String, dateIso: String): Flow<ScheduleDayEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScheduleDay(day: ScheduleDayEntity)

    @Query("DELETE FROM schedule_days WHERE userId = :userId AND dateIso = :dateIso")
    suspend fun deleteScheduleDay(userId: String, dateIso: String)

    // Nutrition
    @Query("SELECT * FROM nutrition_logs WHERE userId = :userId AND dateIso = :dateIso ORDER BY loggedAt DESC")
    fun observeNutritionForDate(userId: String, dateIso: String): Flow<List<NutritionLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNutritionLog(log: NutritionLogEntity)

    @Query("DELETE FROM nutrition_logs WHERE userId = :userId AND id = :id")
    suspend fun deleteNutritionLog(userId: String, id: Long)

    // Water
    @Query("SELECT * FROM water_logs WHERE userId = :userId AND dateIso = :dateIso LIMIT 1")
    fun observeWaterForDate(userId: String, dateIso: String): Flow<WaterLogEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWaterLog(log: WaterLogEntity)

    // Weight
    @Query("SELECT * FROM weight_logs WHERE userId = :userId ORDER BY loggedAt ASC")
    fun observeWeightLogs(userId: String): Flow<List<WeightLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWeightLog(log: WeightLogEntity)

    // Personal Records
    @Query("SELECT * FROM personal_records WHERE userId = :userId ORDER BY achievedAt DESC")
    fun observePersonalRecords(userId: String): Flow<List<PersonalRecordEntity>>

    @Query("SELECT * FROM personal_records WHERE userId = :userId AND exerciseId = :exerciseId LIMIT 1")
    suspend fun getPersonalRecord(userId: String, exerciseId: String): PersonalRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPersonalRecord(record: PersonalRecordEntity)

    // Daily Activity
    @Query("SELECT * FROM daily_activity WHERE userId = :userId AND dateIso = :dateIso LIMIT 1")
    fun observeDailyActivity(userId: String, dateIso: String): Flow<DailyActivityEntity?>

    @Query("SELECT * FROM daily_activity WHERE userId = :userId ORDER BY dateIso DESC LIMIT 30")
    fun observeRecentActivity(userId: String): Flow<List<DailyActivityEntity>>

    @Query("SELECT * FROM daily_activity WHERE userId = :userId AND dateIso = :dateIso LIMIT 1")
    suspend fun getDailyActivity(userId: String, dateIso: String): DailyActivityEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyActivity(activity: DailyActivityEntity)

    // Achievements
    @Query("SELECT * FROM achievements WHERE userId = :userId ORDER BY unlockedAt DESC")
    fun observeAchievements(userId: String): Flow<List<AchievementEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun unlockAchievement(achievement: AchievementEntity)
}
