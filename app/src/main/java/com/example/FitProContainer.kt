package com.example

import android.content.Context
import com.example.data.local.FitProDatabase
import com.example.data.local.PreferencesManager
import com.example.data.repository.AiRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.FitnessRepository
import com.example.data.repository.OfflineSampleAiTrainerRepository
import com.example.notifications.ReminderScheduler
import com.example.system.MediaTransportController
import com.example.system.StepSensorManager

class FitProContainer(context: Context) {
    private val appContext = context.applicationContext
    private val database = FitProDatabase.getInstance(appContext)
    private val dao = database.fitProDao()

    val preferencesManager = PreferencesManager(appContext)
    val authRepository = AuthRepository(dao, preferencesManager)
    val fitnessRepository = FitnessRepository(dao)
    val aiRepository: AiRepository = OfflineSampleAiTrainerRepository()
    val stepSensorManager = StepSensorManager(appContext)
    val mediaTransportController = MediaTransportController(appContext)
    val reminderScheduler = ReminderScheduler(appContext)
}
