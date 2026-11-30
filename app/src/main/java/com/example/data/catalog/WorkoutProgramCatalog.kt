package com.example.data.catalog

import com.example.data.model.DifficultyLevel
import com.example.data.model.EquipmentMode
import com.example.data.model.MuscleGroup
import com.example.data.model.WorkoutProgram

object WorkoutProgramCatalog {
    val curatedPrograms: List<WorkoutProgram> = listOf(
        WorkoutProgram(
            id = "prog_chest_builder",
            title = "Chest Power & Sculpt",
            subtitle = "Heavy compound presses paired with incline isolation",
            muscleGroup = MuscleGroup.CHEST,
            difficulty = DifficultyLevel.INTERMEDIATE,
            equipmentMode = EquipmentMode.GYM,
            estimatedMinutes = 35,
            estimatedCalories = 290,
            exerciseIds = listOf("ex_barbell_bench", "ex_incline_db_press", "ex_db_bench_press", "ex_pushups")
        ),
        WorkoutProgram(
            id = "prog_home_chest_push",
            title = "Home Push Foundation",
            subtitle = "Zero-equipment upper push strength & shoulder stability",
            muscleGroup = MuscleGroup.CHEST,
            difficulty = DifficultyLevel.BEGINNER,
            equipmentMode = EquipmentMode.HOME,
            estimatedMinutes = 22,
            estimatedCalories = 185,
            exerciseIds = listOf("ex_pushups", "ex_pike_pushup", "ex_diamond_pushups", "ex_forearm_plank")
        ),
        WorkoutProgram(
            id = "prog_back_v_taper",
            title = "Back V-Taper Strength",
            subtitle = "Build lats, posture, and upper-back thickness",
            muscleGroup = MuscleGroup.BACK,
            difficulty = DifficultyLevel.INTERMEDIATE,
            equipmentMode = EquipmentMode.GYM,
            estimatedMinutes = 38,
            estimatedCalories = 310,
            exerciseIds = listOf("ex_pullups", "ex_barbell_row", "ex_single_db_row", "ex_superman_pull")
        ),
        WorkoutProgram(
            id = "prog_shoulder_armor",
            title = "3D Shoulder Armor",
            subtitle = "Balanced anterior, lateral, and overhead deltoid work",
            muscleGroup = MuscleGroup.SHOULDERS,
            difficulty = DifficultyLevel.INTERMEDIATE,
            equipmentMode = EquipmentMode.BOTH,
            estimatedMinutes = 28,
            estimatedCalories = 215,
            exerciseIds = listOf("ex_db_overhead_press", "ex_lateral_raise", "ex_arnold_press", "ex_pike_pushup")
        ),
        WorkoutProgram(
            id = "prog_arms_superset",
            title = "Biceps & Triceps Pump",
            subtitle = "High-precision arm hypertrophy with controlled tempo",
            muscleGroup = MuscleGroup.ARMS,
            difficulty = DifficultyLevel.BEGINNER,
            equipmentMode = EquipmentMode.BOTH,
            estimatedMinutes = 26,
            estimatedCalories = 175,
            exerciseIds = listOf("ex_db_bicep_curl", "ex_overhead_tricep_ext", "ex_hammer_curl", "ex_diamond_pushups")
        ),
        WorkoutProgram(
            id = "prog_legs_iron",
            title = "Iron Lower Body",
            subtitle = "Squats, hinge mechanics, and unilateral leg power",
            muscleGroup = MuscleGroup.LEGS,
            difficulty = DifficultyLevel.ADVANCED,
            equipmentMode = EquipmentMode.GYM,
            estimatedMinutes = 45,
            estimatedCalories = 410,
            exerciseIds = listOf("ex_barbell_squat", "ex_romanian_deadlift", "ex_goblet_squat", "ex_walking_lunges")
        ),
        WorkoutProgram(
            id = "prog_legs_home",
            title = "Home Leg Sculpt",
            subtitle = "Lower body endurance and balance without machines",
            muscleGroup = MuscleGroup.LEGS,
            difficulty = DifficultyLevel.BEGINNER,
            equipmentMode = EquipmentMode.HOME,
            estimatedMinutes = 24,
            estimatedCalories = 210,
            exerciseIds = listOf("ex_bw_squat", "ex_walking_lunges", "ex_forearm_plank")
        ),
        WorkoutProgram(
            id = "prog_core_shred",
            title = "Core Stability & Definition",
            subtitle = "Anti-extension holds, obliques, and lower-ab control",
            muscleGroup = MuscleGroup.ABS_CORE,
            difficulty = DifficultyLevel.INTERMEDIATE,
            equipmentMode = EquipmentMode.HOME,
            estimatedMinutes = 18,
            estimatedCalories = 140,
            exerciseIds = listOf("ex_forearm_plank", "ex_bicycle_crunch", "ex_hanging_leg_raise")
        ),
        WorkoutProgram(
            id = "prog_fullbody_ignite",
            title = "Full-Body Athletic Ignite",
            subtitle = "High-output strength & metabolic conditioning circuit",
            muscleGroup = MuscleGroup.FULL_BODY,
            difficulty = DifficultyLevel.ADVANCED,
            equipmentMode = EquipmentMode.BOTH,
            estimatedMinutes = 32,
            estimatedCalories = 365,
            exerciseIds = listOf("ex_db_thrusters", "ex_kettlebell_swing", "ex_burpees", "ex_pullups", "ex_forearm_plank")
        )
    )
}
