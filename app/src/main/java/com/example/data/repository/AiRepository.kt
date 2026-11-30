package com.example.data.repository

import com.example.data.catalog.ExerciseCatalog
import com.example.data.model.DifficultyLevel
import com.example.data.model.EquipmentMode
import com.example.data.model.GeneratedScheduleDay
import com.example.data.model.GeneratedWorkoutPlan
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

data class CoachContextSummary(
    val athleteName: String,
    val fitnessLevel: String,
    val primaryGoal: String,
    val workoutsLast7Days: Int,
    val totalWorkouts: Int,
    val todaySteps: Int
)

interface AiRepository {
    val isLiveCloudAiActive: Boolean
    fun streamCoachResponse(prompt: String, context: CoachContextSummary): Flow<String>
    suspend fun generateStructuredSchedule(
        goal: String,
        difficulty: DifficultyLevel,
        equipmentMode: EquipmentMode
    ): GeneratedWorkoutPlan
}

class OfflineSampleAiTrainerRepository : AiRepository {
    override val isLiveCloudAiActive: Boolean = false

    override fun streamCoachResponse(
        prompt: String,
        context: CoachContextSummary
    ): Flow<String> = flow {
        val fullText = buildTailoredSampleReply(prompt, context)
        val tokens = fullText.split(" ")
        val sb = StringBuilder()
        for ((index, token) in tokens.withIndex()) {
            if (index > 0) sb.append(" ")
            sb.append(token)
            emit(sb.toString())
            delay(18L)
        }
    }

    override suspend fun generateStructuredSchedule(
        goal: String,
        difficulty: DifficultyLevel,
        equipmentMode: EquipmentMode
    ): GeneratedWorkoutPlan {
        delay(350L)
        val isHome = equipmentMode == EquipmentMode.HOME
        return when {
            goal.contains("Strength", ignoreCase = true) || goal.contains("Muscle", ignoreCase = true) -> {
                GeneratedWorkoutPlan(
                    planTitle = "4-Day Athletic Hypertrophy Split",
                    summary = "Sample structured split balancing heavy push/pull/legs with scheduled recovery.",
                    difficulty = difficulty,
                    equipmentMode = equipmentMode,
                    days = listOf(
                        GeneratedScheduleDay(
                            dayLabel = "Day 1",
                            focusTitle = "Upper Push (Chest & Shoulders)",
                            isRestDay = false,
                            exerciseIds = if (isHome) listOf("ex_pushups", "ex_pike_pushup", "ex_diamond_pushups", "ex_forearm_plank")
                            else listOf("ex_barbell_bench", "ex_incline_db_press", "ex_db_overhead_press", "ex_lateral_raise"),
                            notes = "Focus on 2-second controlled negatives."
                        ),
                        GeneratedScheduleDay(
                            dayLabel = "Day 2",
                            focusTitle = "Lower Body Power",
                            isRestDay = false,
                            exerciseIds = if (isHome) listOf("ex_bw_squat", "ex_walking_lunges", "ex_bicycle_crunch")
                            else listOf("ex_barbell_squat", "ex_romanian_deadlift", "ex_goblet_squat", "ex_walking_lunges"),
                            notes = "Brace core for 360-degree spinal stability."
                        ),
                        GeneratedScheduleDay(
                            dayLabel = "Day 3",
                            focusTitle = "Active Recovery & Mobility",
                            isRestDay = true,
                            exerciseIds = emptyList(),
                            notes = "Aim for 8,000+ easy steps, foam rolling, and 2.5L hydration."
                        ),
                        GeneratedScheduleDay(
                            dayLabel = "Day 4",
                            focusTitle = "Upper Pull & Arms",
                            isRestDay = false,
                            exerciseIds = if (isHome) listOf("ex_superman_pull", "ex_db_bicep_curl", "ex_hammer_curl", "ex_forearm_plank")
                            else listOf("ex_pullups", "ex_barbell_row", "ex_single_db_row", "ex_db_bicep_curl"),
                            notes = "Lead every pull with your elbows."
                        )
                    )
                )
            }
            else -> {
                GeneratedWorkoutPlan(
                    planTitle = "3-Day Lean Conditioning Plan",
                    summary = "Sample balanced schedule combining full-body strength, core, and active recovery.",
                    difficulty = difficulty,
                    equipmentMode = equipmentMode,
                    days = listOf(
                        GeneratedScheduleDay(
                            dayLabel = "Day 1",
                            focusTitle = "Full-Body Metabolic Circuit",
                            isRestDay = false,
                            exerciseIds = if (isHome) listOf("ex_pushups", "ex_bw_squat", "ex_burpees", "ex_forearm_plank")
                            else listOf("ex_goblet_squat", "ex_db_bench_press", "ex_kettlebell_swing", "ex_forearm_plank"),
                            notes = "Keep rest intervals crisp at 45-60 seconds."
                        ),
                        GeneratedScheduleDay(
                            dayLabel = "Day 2",
                            focusTitle = "Rest & Hydration Reset",
                            isRestDay = true,
                            exerciseIds = emptyList(),
                            notes = "Sleep 7.5-8 hours and hit your protein target."
                        ),
                        GeneratedScheduleDay(
                            dayLabel = "Day 3",
                            focusTitle = "Upper & Core Precision",
                            isRestDay = false,
                            exerciseIds = listOf("ex_single_db_row", "ex_lateral_raise", "ex_bicycle_crunch", "ex_forearm_plank"),
                            notes = "Controlled tempo on every rep."
                        )
                    )
                )
            }
        }
    }

    private fun buildTailoredSampleReply(prompt: String, ctx: CoachContextSummary): String {
        val lower = prompt.lowercase()
        val matchedExercise = ExerciseCatalog.allExercises.firstOrNull {
            lower.contains(it.name.lowercase()) ||
                it.name.lowercase().split(" ").any { word -> word.length > 4 && lower.contains(word) }
        }

        return when {
            matchedExercise != null -> {
                buildString {
                    append("[Sample Offline Coach Response]\n\n")
                    append("**${matchedExercise.name}** (${matchedExercise.muscleGroup.label} • ${matchedExercise.difficulty.label})\n")
                    append("Target muscles: ${matchedExercise.targetMuscles.joinToString(", ")}\n\n")
                    append("Form Checklist:\n")
                    matchedExercise.instructions.forEachIndexed { idx, step ->
                        append("${idx + 1}. $step\n")
                    }
                    append("\nPro Cue: ${matchedExercise.proTip}\n")
                    append("Recommended prescription: ${matchedExercise.defaultSets} sets of ${matchedExercise.defaultReps} with ${matchedExercise.restSeconds}s rest.")
                }
            }
            lower.contains("recovery") || lower.contains("rest") || lower.contains("sore") -> {
                "[Sample Offline Coach Response]\n\n" +
                    "Recovery Check for ${ctx.athleteName}:\n" +
                    "You have logged ${ctx.workoutsLast7Days} workout(s) in the last 7 days (${ctx.todaySteps} steps today).\n\n" +
                    "• Take a dedicated Rest Day if your resting soreness stays above 6/10 or sleep dropped below 6.5 hours.\n" +
                    "• Active recovery target: 20-minute brisk walk, hip flexor mobility, and 2,500ml water.\n" +
                    "• Keep protein steady (~1.6–2.0g/kg) on rest days to repair muscle fibers."
            }
            lower.contains("consistency") || lower.contains("progress") || lower.contains("streak") -> {
                "[Sample Offline Coach Response]\n\n" +
                    "Consistency Report (${ctx.athleteName}):\n" +
                    "• Last 7 Days: ${ctx.workoutsLast7Days} completed session(s)\n" +
                    "• All-Time Sessions: ${ctx.totalWorkouts}\n" +
                    "• Goal Focus: ${ctx.primaryGoal}\n\n" +
                    "Next Milestone: Lock in 3-4 sessions this week spaced with 48 hours between heavy lower/upper compound lifts, and add 2.5kg only once you hit the top of your target rep range with clean form."
            }
            lower.contains("recommend") || lower.contains("workout") || lower.contains("split") -> {
                "[Sample Offline Coach Response]\n\n" +
                    "Recommended Session for ${ctx.fitnessLevel.lowercase().replaceFirstChar { it.uppercase() }} (${ctx.primaryGoal}):\n" +
                    "1. Goblet Squat or Barbell Squat — 4 x 8-10 (90s rest)\n" +
                    "2. Dumbbell Bench Press or Push-Ups — 4 x 10 (90s rest)\n" +
                    "3. Single-Arm Dumbbell Row — 3 x 12/side (60s rest)\n" +
                    "4. Forearm Plank Hold — 3 x 45s (45s rest)\n\n" +
                    "Tap 'Generate Saveable Schedule' below to add a structured plan straight into your Workouts & Calendar."
            }
            else -> {
                "[Sample Offline Coach Response]\n\n" +
                    "Hey ${ctx.athleteName}, here is your structured guidance for '${prompt.trim()}':\n\n" +
                    "• Prioritize progressive overload on compound movements first (squats, presses, rows, hinges).\n" +
                    "• Keep rest periods at 60–90 seconds for hypertrophy and 90–120 seconds for heavy strength sets.\n" +
                    "• Match training days with daily hydration (2,500ml+) and consistent sleep.\n\n" +
                    "Ask me about any exercise name (e.g., 'Explain Romanian Deadlift'), recovery days, or consistency insights!"
            }
        }
    }
}
