package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProfileEntity::class,
        WorkoutSessionEntity::class,
        CustomWorkoutEntity::class,
        ScheduleDayEntity::class,
        NutritionLogEntity::class,
        WaterLogEntity::class,
        WeightLogEntity::class,
        PersonalRecordEntity::class,
        DailyActivityEntity::class,
        AchievementEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FitProDatabase : RoomDatabase() {
    abstract fun fitProDao(): FitProDao

    companion object {
        @Volatile
        private var INSTANCE: FitProDatabase? = null

        fun getInstance(context: Context): FitProDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FitProDatabase::class.java,
                    "fitpro_database"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
