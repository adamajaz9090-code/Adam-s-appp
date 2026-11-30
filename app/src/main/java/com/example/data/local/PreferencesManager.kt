package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.fitProDataStore by preferencesDataStore(name = "fitpro_prefs")

data class ReminderSettings(
    val workoutReminderEnabled: Boolean = false,
    val workoutHour: Int = 8,
    val workoutMinute: Int = 0,
    val hydrationReminderEnabled: Boolean = false
)

class PreferencesManager(private val context: Context) {
    private object Keys {
        val ACTIVE_USER_ID = stringPreferencesKey("active_user_id")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val WORKOUT_REMINDER_ENABLED = booleanPreferencesKey("workout_reminder_enabled")
        val WORKOUT_REMINDER_HOUR = intPreferencesKey("workout_reminder_hour")
        val WORKOUT_REMINDER_MINUTE = intPreferencesKey("workout_reminder_minute")
        val HYDRATION_REMINDER_ENABLED = booleanPreferencesKey("hydration_reminder_enabled")
        val STEP_SENSOR_BASELINE_DATE = stringPreferencesKey("step_sensor_baseline_date")
        val STEP_SENSOR_BASELINE_VALUE = intPreferencesKey("step_sensor_baseline_value")
    }

    val activeUserIdFlow: Flow<String?> = context.fitProDataStore.data.map { prefs ->
        prefs[Keys.ACTIVE_USER_ID]
    }

    val themeModeFlow: Flow<ThemeMode> = context.fitProDataStore.data.map { prefs ->
        val raw = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        ThemeMode.entries.firstOrNull { it.name == raw } ?: ThemeMode.DARK
    }

    val reminderSettingsFlow: Flow<ReminderSettings> = context.fitProDataStore.data.map { prefs ->
        ReminderSettings(
            workoutReminderEnabled = prefs[Keys.WORKOUT_REMINDER_ENABLED] ?: false,
            workoutHour = prefs[Keys.WORKOUT_REMINDER_HOUR] ?: 8,
            workoutMinute = prefs[Keys.WORKOUT_REMINDER_MINUTE] ?: 0,
            hydrationReminderEnabled = prefs[Keys.HYDRATION_REMINDER_ENABLED] ?: false
        )
    }

    suspend fun setActiveUserId(userId: String?) {
        context.fitProDataStore.edit { prefs ->
            if (userId == null) prefs.remove(Keys.ACTIVE_USER_ID)
            else prefs[Keys.ACTIVE_USER_ID] = userId
        }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.fitProDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
        }
    }

    suspend fun updateReminderSettings(settings: ReminderSettings) {
        context.fitProDataStore.edit { prefs ->
            prefs[Keys.WORKOUT_REMINDER_ENABLED] = settings.workoutReminderEnabled
            prefs[Keys.WORKOUT_REMINDER_HOUR] = settings.workoutHour
            prefs[Keys.WORKOUT_REMINDER_MINUTE] = settings.workoutMinute
            prefs[Keys.HYDRATION_REMINDER_ENABLED] = settings.hydrationReminderEnabled
        }
    }

    suspend fun getOrUpdateStepBaseline(todayIso: String, rawSensorSteps: Int): Int {
        var baseline = rawSensorSteps
        context.fitProDataStore.edit { prefs ->
            val savedDate = prefs[Keys.STEP_SENSOR_BASELINE_DATE]
            val savedBaseline = prefs[Keys.STEP_SENSOR_BASELINE_VALUE]
            if (savedDate != todayIso || savedBaseline == null || rawSensorSteps < savedBaseline) {
                prefs[Keys.STEP_SENSOR_BASELINE_DATE] = todayIso
                prefs[Keys.STEP_SENSOR_BASELINE_VALUE] = rawSensorSteps
                baseline = rawSensorSteps
            } else {
                baseline = savedBaseline
            }
        }
        return (rawSensorSteps - baseline).coerceAtLeast(0)
    }
}
