package com.example.data.model

enum class DifficultyLevel(val label: String) {
    BEGINNER("Beginner"),
    INTERMEDIATE("Intermediate"),
    ADVANCED("Advanced")
}

enum class MuscleGroup(val label: String) {
    CHEST("Chest"),
    BACK("Back"),
    SHOULDERS("Shoulders"),
    ARMS("Biceps & Triceps"),
    LEGS("Legs"),
    ABS_CORE("Abs & Core"),
    FULL_BODY("Full Body")
}

enum class EquipmentMode(val label: String) {
    HOME("Home"),
    GYM("Gym"),
    BOTH("Home & Gym")
}

enum class ExerciseDemoPose {
    PUSH_UP,
    BENCH_PRESS,
    PULL_UP,
    ROW,
    SHOULDER_PRESS,
    LATERAL_RAISE,
    BICEP_CURL,
    TRICEP_EXTENSION,
    SQUAT,
    DEADLIFT,
    LUNGE,
    PLANK,
    CRUNCH,
    BURPEE,
    KETTLEBELL_SWING
}

data class Exercise(
    val id: String,
    val name: String,
    val muscleGroup: MuscleGroup,
    val equipmentMode: EquipmentMode,
    val difficulty: DifficultyLevel,
    val defaultSets: Int,
    val defaultReps: String,
    val defaultWeightKg: Float,
    val restSeconds: Int,
    val caloriesPerMinute: Int,
    val equipmentLabel: String,
    val targetMuscles: List<String>,
    val instructions: List<String>,
    val proTip: String,
    val demoPose: ExerciseDemoPose
)

data class WorkoutProgram(
    val id: String,
    val title: String,
    val subtitle: String,
    val muscleGroup: MuscleGroup,
    val difficulty: DifficultyLevel,
    val equipmentMode: EquipmentMode,
    val estimatedMinutes: Int,
    val estimatedCalories: Int,
    val exerciseIds: List<String>,
    val isCustom: Boolean = false
)

enum class MealSlot(val label: String) {
    BREAKFAST("Breakfast"),
    LUNCH("Lunch"),
    DINNER("Dinner"),
    SNACK("Snack")
}

data class FoodItem(
    val id: String,
    val name: String,
    val category: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val fiberG: Int,
    val isHealthyPick: Boolean = true
)

data class MealPlanItem(
    val slot: MealSlot,
    val title: String,
    val description: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int
)

data class BalancedMealPlan(
    val id: String,
    val title: String,
    val goalTag: String,
    val totalCalories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val meals: List<MealPlanItem>
)

data class AchievementBadge(
    val id: String,
    val title: String,
    val description: String,
    val requirementLabel: String,
    val iconKey: String
)

data class CompletedExerciseRecord(
    val exerciseId: String,
    val exerciseName: String,
    val setsCompleted: Int,
    val repsCompleted: Int,
    val maxWeightKg: Float
)

data class GeneratedScheduleDay(
    val dayLabel: String,
    val focusTitle: String,
    val isRestDay: Boolean,
    val exerciseIds: List<String>,
    val notes: String
)

data class GeneratedWorkoutPlan(
    val planTitle: String,
    val summary: String,
    val difficulty: DifficultyLevel,
    val equipmentMode: EquipmentMode,
    val days: List<GeneratedScheduleDay>
)
