package com.example.data.catalog

import com.example.data.model.DifficultyLevel
import com.example.data.model.EquipmentMode
import com.example.data.model.Exercise
import com.example.data.model.ExerciseDemoPose
import com.example.data.model.MuscleGroup

object ExerciseCatalog {
    val allExercises: List<Exercise> = listOf(
        // CHEST
        Exercise(
            id = "ex_pushups",
            name = "Push-Ups",
            muscleGroup = MuscleGroup.CHEST,
            equipmentMode = EquipmentMode.HOME,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "12-15",
            defaultWeightKg = 0f,
            restSeconds = 60,
            caloriesPerMinute = 8,
            equipmentLabel = "Bodyweight",
            targetMuscles = listOf("Pectoralis Major", "Anterior Deltoid", "Triceps"),
            instructions = listOf(
                "Place hands slightly wider than shoulder-width apart on the floor.",
                "Engage your core and glutes so your body forms a straight line.",
                "Lower your chest smoothly until elbows reach roughly 45 degrees.",
                "Drive firmly through your palms back to full lockout."
            ),
            proTip = "Keep elbows tucked at 45 degrees rather than flaring out to protect your shoulders.",
            demoPose = ExerciseDemoPose.PUSH_UP
        ),
        Exercise(
            id = "ex_db_bench_press",
            name = "Dumbbell Bench Press",
            muscleGroup = MuscleGroup.CHEST,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = "10",
            defaultWeightKg = 20f,
            restSeconds = 90,
            caloriesPerMinute = 7,
            equipmentLabel = "Dumbbells & Bench",
            targetMuscles = listOf("Mid Chest", "Triceps", "Front Delts"),
            instructions = listOf(
                "Lie flat on the bench with feet planted firmly on the floor.",
                "Hold dumbbells above your chest with palms facing forward.",
                "Lower weights under control for 2-3 seconds until elbows dip slightly below bench level.",
                "Press explosively back up while squeezing your chest at the top."
            ),
            proTip = "Squeeze shoulder blades together into the bench for maximum chest stability.",
            demoPose = ExerciseDemoPose.BENCH_PRESS
        ),
        Exercise(
            id = "ex_incline_db_press",
            name = "Incline Dumbbell Press",
            muscleGroup = MuscleGroup.CHEST,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = "8-10",
            defaultWeightKg = 18f,
            restSeconds = 90,
            caloriesPerMinute = 7,
            equipmentLabel = "Incline Bench & Dumbbells",
            targetMuscles = listOf("Upper Chest", "Anterior Deltoid", "Triceps"),
            instructions = listOf(
                "Set the bench angle between 30 and 45 degrees.",
                "Press dumbbells upward above your upper chest line.",
                "Lower slowly while keeping wrists stacked vertically over elbows."
            ),
            proTip = "A 30-degree incline targets upper chest fibers without overloading front delts.",
            demoPose = ExerciseDemoPose.BENCH_PRESS
        ),
        Exercise(
            id = "ex_barbell_bench",
            name = "Barbell Bench Press",
            muscleGroup = MuscleGroup.CHEST,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.ADVANCED,
            defaultSets = 4,
            defaultReps = "6-8",
            defaultWeightKg = 60f,
            restSeconds = 120,
            caloriesPerMinute = 8,
            equipmentLabel = "Barbell & Rack",
            targetMuscles = listOf("Pectoralis Major", "Triceps", "Anterior Delts"),
            instructions = listOf(
                "Grip the bar just outside shoulder width with a tight full grip.",
                "Unrack over your shoulders and maintain a slight natural thoracic arch.",
                "Lower the bar smoothly to your mid-sternum, pause briefly, and press upward."
            ),
            proTip = "Drive your heels into the floor to create full-body leg drive.",
            demoPose = ExerciseDemoPose.BENCH_PRESS
        ),

        // BACK
        Exercise(
            id = "ex_superman_pull",
            name = "Prone Y-T-W Pulls",
            muscleGroup = MuscleGroup.BACK,
            equipmentMode = EquipmentMode.HOME,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "12",
            defaultWeightKg = 0f,
            restSeconds = 45,
            caloriesPerMinute = 5,
            equipmentLabel = "Exercise Mat",
            targetMuscles = listOf("Rhomboids", "Lower Traps", "Erector Spinae"),
            instructions = listOf(
                "Lie face down on a mat with arms extended overhead.",
                "Lift your chest slightly off the floor while squeezing shoulder blades together.",
                "Pull elbows toward your ribs in a W shape, hold 2 seconds, and extend."
            ),
            proTip = "Keep your gaze down to maintain a neutral cervical spine.",
            demoPose = ExerciseDemoPose.ROW
        ),
        Exercise(
            id = "ex_single_db_row",
            name = "Single-Arm Dumbbell Row",
            muscleGroup = MuscleGroup.BACK,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "12",
            defaultWeightKg = 16f,
            restSeconds = 60,
            caloriesPerMinute = 7,
            equipmentLabel = "Dumbbell & Bench",
            targetMuscles = listOf("Latissimus Dorsi", "Rhomboids", "Biceps"),
            instructions = listOf(
                "Brace one knee and palm on a flat bench with a flat spine.",
                "Pull the dumbbell toward your hip pocket, leading with your elbow.",
                "Lower slowly to achieve a full lat stretch at the bottom."
            ),
            proTip = "Think of your hands as hooks—pull with your elbow toward your back hip.",
            demoPose = ExerciseDemoPose.ROW
        ),
        Exercise(
            id = "ex_barbell_row",
            name = "Bent-Over Barbell Row",
            muscleGroup = MuscleGroup.BACK,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = "8-10",
            defaultWeightKg = 50f,
            restSeconds = 90,
            caloriesPerMinute = 8,
            equipmentLabel = "Barbell",
            targetMuscles = listOf("Lats", "Mid-Back", "Rear Delts", "Core"),
            instructions = listOf(
                "Hinge at the hips until your torso is roughly 45 degrees to the floor.",
                "Brace your abs and pull the barbell into your lower ribcage.",
                "Control the eccentric lowering without rounding your lower back."
            ),
            proTip = "Avoid jerking with momentum—pause half a second at peak contraction.",
            demoPose = ExerciseDemoPose.ROW
        ),
        Exercise(
            id = "ex_pullups",
            name = "Weighted / Strict Pull-Ups",
            muscleGroup = MuscleGroup.BACK,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.ADVANCED,
            defaultSets = 4,
            defaultReps = "8-10",
            defaultWeightKg = 0f,
            restSeconds = 105,
            caloriesPerMinute = 9,
            equipmentLabel = "Pull-Up Bar",
            targetMuscles = listOf("Latissimus Dorsi", "Teres Major", "Biceps"),
            instructions = listOf(
                "Hang from a pull-up bar slightly wider than shoulder width.",
                "Depress your shoulder blades first, then drive elbows down until chin clears the bar.",
                "Lower under full control back to a dead hang."
            ),
            proTip = "Lead with your chest toward the bar rather than craning your neck.",
            demoPose = ExerciseDemoPose.PULL_UP
        ),

        // SHOULDERS
        Exercise(
            id = "ex_pike_pushup",
            name = "Pike Push-Up",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipmentMode = EquipmentMode.HOME,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "10",
            defaultWeightKg = 0f,
            restSeconds = 60,
            caloriesPerMinute = 7,
            equipmentLabel = "Bodyweight",
            targetMuscles = listOf("Anterior Deltoid", "Medial Deltoid", "Triceps"),
            instructions = listOf(
                "Start in a high plank and walk feet forward into an inverted V shape.",
                "Bend elbows backward and lower the crown of your head toward the floor ahead of your hands.",
                "Press powerfully back to full arm extension."
            ),
            proTip = "Keep hips high throughout the entire rep to maximize shoulder load.",
            demoPose = ExerciseDemoPose.PUSH_UP
        ),
        Exercise(
            id = "ex_db_overhead_press",
            name = "Dumbbell Overhead Press",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = "10",
            defaultWeightKg = 14f,
            restSeconds = 90,
            caloriesPerMinute = 7,
            equipmentLabel = "Dumbbells",
            targetMuscles = listOf("Deltoids", "Triceps", "Upper Traps"),
            instructions = listOf(
                "Stand or sit tall with dumbbells racked at shoulder height, elbows slightly forward.",
                "Brace your core and ribcage so your lower back does not hyperextend.",
                "Press weights overhead until biceps align near your ears."
            ),
            proTip = "Tuck your glutes and ribs down before pressing overhead.",
            demoPose = ExerciseDemoPose.SHOULDER_PRESS
        ),
        Exercise(
            id = "ex_lateral_raise",
            name = "Dumbbell Lateral Raises",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "15",
            defaultWeightKg = 7f,
            restSeconds = 60,
            caloriesPerMinute = 5,
            equipmentLabel = "Light Dumbbells",
            targetMuscles = listOf("Lateral Deltoid", "Supraspinatus"),
            instructions = listOf(
                "Stand upright holding light dumbbells at your sides with soft elbows.",
                "Raise arms out in the scapular plane (slightly forward) to shoulder height.",
                "Lower slowly over 2-3 seconds without swinging."
            ),
            proTip = "Lead with your elbows and pinkies level—do not shrug your traps up.",
            demoPose = ExerciseDemoPose.LATERAL_RAISE
        ),
        Exercise(
            id = "ex_arnold_press",
            name = "Arnold Press",
            muscleGroup = MuscleGroup.SHOULDERS,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.ADVANCED,
            defaultSets = 4,
            defaultReps = "8-10",
            defaultWeightKg = 16f,
            restSeconds = 90,
            caloriesPerMinute = 7,
            equipmentLabel = "Dumbbells & Bench",
            targetMuscles = listOf("All 3 Deltoid Heads", "Triceps"),
            instructions = listOf(
                "Start with dumbbells in front of shoulders, palms facing your chest.",
                "Rotate palms outward smoothly as you press overhead.",
                "Reverse the rotation cleanly as you lower back to start."
            ),
            proTip = "Move fluidly through the rotation without bouncing at the bottom.",
            demoPose = ExerciseDemoPose.SHOULDER_PRESS
        ),

        // BICEPS & TRICEPS
        Exercise(
            id = "ex_diamond_pushups",
            name = "Diamond Tricep Push-Ups",
            muscleGroup = MuscleGroup.ARMS,
            equipmentMode = EquipmentMode.HOME,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = "12",
            defaultWeightKg = 0f,
            restSeconds = 60,
            caloriesPerMinute = 8,
            equipmentLabel = "Bodyweight",
            targetMuscles = listOf("Triceps Brachii", "Inner Chest"),
            instructions = listOf(
                "Form a diamond shape with thumbs and index fingers under your chest.",
                "Keep elbows close to your ribs as you lower your chest toward your hands.",
                "Push forcefully back up, locking out the triceps."
            ),
            proTip = "If wrists feel tight, widen hands just slightly while keeping elbows pinned.",
            demoPose = ExerciseDemoPose.PUSH_UP
        ),
        Exercise(
            id = "ex_db_bicep_curl",
            name = "Supinated Dumbbell Curls",
            muscleGroup = MuscleGroup.ARMS,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "12",
            defaultWeightKg = 10f,
            restSeconds = 60,
            caloriesPerMinute = 5,
            equipmentLabel = "Dumbbells",
            targetMuscles = listOf("Biceps Brachii", "Brachialis"),
            instructions = listOf(
                "Stand tall with dumbbells at your sides and elbows locked beside your ribs.",
                "Curl both dumbbells upward while rotating palms toward the ceiling.",
                "Squeeze the biceps for 1 second at the top, then lower slowly."
            ),
            proTip = "Keep elbows stationary—do not swing your shoulders forward.",
            demoPose = ExerciseDemoPose.BICEP_CURL
        ),
        Exercise(
            id = "ex_hammer_curl",
            name = "Dumbbell Hammer Curls",
            muscleGroup = MuscleGroup.ARMS,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = "12",
            defaultWeightKg = 12f,
            restSeconds = 60,
            caloriesPerMinute = 5,
            equipmentLabel = "Dumbbells",
            targetMuscles = listOf("Brachioradialis", "Brachialis", "Biceps"),
            instructions = listOf(
                "Hold dumbbells with a neutral palms-facing-in grip.",
                "Curl weights toward your front deltoids without twisting your wrists.",
                "Lower smoothly back to full elbow extension."
            ),
            proTip = "Great for building thicker forearms and arm peak stability.",
            demoPose = ExerciseDemoPose.BICEP_CURL
        ),
        Exercise(
            id = "ex_overhead_tricep_ext",
            name = "Overhead Dumbbell Tricep Extension",
            muscleGroup = MuscleGroup.ARMS,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = "12",
            defaultWeightKg = 14f,
            restSeconds = 60,
            caloriesPerMinute = 5,
            equipmentLabel = "Single Dumbbell",
            targetMuscles = listOf("Triceps Long Head", "Lateral Head"),
            instructions = listOf(
                "Hold one dumbbell overhead with both hands cupping the top plate.",
                "Keep upper arms vertical and lower the weight behind your head.",
                "Extend elbows upward to contract the triceps fully."
            ),
            proTip = "Keep elbows pointing forward rather than flaring wide.",
            demoPose = ExerciseDemoPose.TRICEP_EXTENSION
        ),

        // LEGS
        Exercise(
            id = "ex_bw_squat",
            name = "Bodyweight Tempo Squats",
            muscleGroup = MuscleGroup.LEGS,
            equipmentMode = EquipmentMode.HOME,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "15",
            defaultWeightKg = 0f,
            restSeconds = 60,
            caloriesPerMinute = 8,
            equipmentLabel = "Bodyweight",
            targetMuscles = listOf("Quadriceps", "Glutes", "Adductors"),
            instructions = listOf(
                "Stand with feet shoulder-width apart and toes angled slightly outward.",
                "Sit hips back and down over 3 seconds until thighs are parallel to the floor.",
                "Drive through mid-foot and heels to stand tall."
            ),
            proTip = "Keep knees tracking cleanly over your second and third toes.",
            demoPose = ExerciseDemoPose.SQUAT
        ),
        Exercise(
            id = "ex_goblet_squat",
            name = "Dumbbell Goblet Squat",
            muscleGroup = MuscleGroup.LEGS,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 4,
            defaultReps = "12",
            defaultWeightKg = 16f,
            restSeconds = 75,
            caloriesPerMinute = 8,
            equipmentLabel = "Dumbbell / Kettlebell",
            targetMuscles = listOf("Quads", "Glutes", "Upper Back"),
            instructions = listOf(
                "Cup a vertical dumbbell tightly against your upper chest.",
                "Squat deep between your knees while keeping your torso upright.",
                "Pause 1 second at the bottom and drive back up."
            ),
            proTip = "Use your elbows inside your knees at the bottom to check depth and alignment.",
            demoPose = ExerciseDemoPose.SQUAT
        ),
        Exercise(
            id = "ex_barbell_squat",
            name = "Barbell Back Squat",
            muscleGroup = MuscleGroup.LEGS,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.ADVANCED,
            defaultSets = 4,
            defaultReps = "6-8",
            defaultWeightKg = 80f,
            restSeconds = 120,
            caloriesPerMinute = 10,
            equipmentLabel = "Barbell & Squat Rack",
            targetMuscles = listOf("Quadriceps", "Glutes", "Core", "Spinal Erectors"),
            instructions = listOf(
                "Rest the barbell securely across your upper traps and unrack with a braced core.",
                "Take a deep breath into your diaphragm, sit down cleanly to parallel or below.",
                "Drive up powerfully while maintaining steady torso angle."
            ),
            proTip = "Brace 360 degrees around your waist before initiating each rep.",
            demoPose = ExerciseDemoPose.SQUAT
        ),
        Exercise(
            id = "ex_romanian_deadlift",
            name = "Romanian Deadlift",
            muscleGroup = MuscleGroup.LEGS,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = "8-10",
            defaultWeightKg = 60f,
            restSeconds = 90,
            caloriesPerMinute = 8,
            equipmentLabel = "Barbell or Dumbbells",
            targetMuscles = listOf("Hamstrings", "Glutes", "Lower Back"),
            instructions = listOf(
                "Hold the barbell at hip height with knees slightly unlocked.",
                "Push hips straight back while gliding the bar down your thighs and shins.",
                "Stop at mid-shin once hamstrings feel fully stretched, then drive hips forward."
            ),
            proTip = "Think horizontal hip hinge—not bending forward with your waist.",
            demoPose = ExerciseDemoPose.DEADLIFT
        ),
        Exercise(
            id = "ex_walking_lunges",
            name = "Walking Lunges",
            muscleGroup = MuscleGroup.LEGS,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 3,
            defaultReps = "12 / leg",
            defaultWeightKg = 10f,
            restSeconds = 75,
            caloriesPerMinute = 9,
            equipmentLabel = "Bodyweight or Dumbbells",
            targetMuscles = listOf("Quads", "Glutes", "Balance Stabilizers"),
            instructions = listOf(
                "Step forward with one leg and lower until both knees form 90-degree angles.",
                "Keep your torso upright and press through the front heel to step into the next lunge."
            ),
            proTip = "Avoid letting your back knee slam into the ground—kiss the floor lightly.",
            demoPose = ExerciseDemoPose.LUNGE
        ),

        // ABS & CORE
        Exercise(
            id = "ex_forearm_plank",
            name = "Forearm Plank Hold",
            muscleGroup = MuscleGroup.ABS_CORE,
            equipmentMode = EquipmentMode.HOME,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "45s",
            defaultWeightKg = 0f,
            restSeconds = 45,
            caloriesPerMinute = 6,
            equipmentLabel = "Exercise Mat",
            targetMuscles = listOf("Transverse Abdominis", "Rectus Abdominis", "Shoulders"),
            instructions = listOf(
                "Set forearms flat on the mat with elbows directly under shoulders.",
                "Tuck your pelvis slightly under and squeeze glutes and quads tightly.",
                "Hold steady without letting hips sag or pike upward."
            ),
            proTip = "Actively pull elbows toward your toes isometrically to double core tension.",
            demoPose = ExerciseDemoPose.PLANK
        ),
        Exercise(
            id = "ex_bicycle_crunch",
            name = "Controlled Bicycle Crunches",
            muscleGroup = MuscleGroup.ABS_CORE,
            equipmentMode = EquipmentMode.HOME,
            difficulty = DifficultyLevel.BEGINNER,
            defaultSets = 3,
            defaultReps = "20",
            defaultWeightKg = 0f,
            restSeconds = 45,
            caloriesPerMinute = 7,
            equipmentLabel = "Exercise Mat",
            targetMuscles = listOf("Obliques", "Rectus Abdominis"),
            instructions = listOf(
                "Lie supine with lower back pressed gently into the mat.",
                "Rotate shoulder toward the opposite knee while extending the other leg cleanly.",
                "Move slowly with a 1-second pause on each rotation."
            ),
            proTip = "Rotate your ribcage rather than pulling on your neck.",
            demoPose = ExerciseDemoPose.CRUNCH
        ),
        Exercise(
            id = "ex_hanging_leg_raise",
            name = "Hanging Leg Raises",
            muscleGroup = MuscleGroup.ABS_CORE,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.ADVANCED,
            defaultSets = 3,
            defaultReps = "12",
            defaultWeightKg = 0f,
            restSeconds = 60,
            caloriesPerMinute = 7,
            equipmentLabel = "Pull-Up Bar",
            targetMuscles = listOf("Lower Abs", "Hip Flexors", "Grip"),
            instructions = listOf(
                "Hang steadily from a pull-up bar without swinging.",
                "Curl your pelvis upward and raise legs toward horizontal or toes-to-bar.",
                "Lower slowly to eliminate momentum."
            ),
            proTip = "Posteriorly tilt your pelvis at the top so abs—not just hip flexors—do the work.",
            demoPose = ExerciseDemoPose.PULL_UP
        ),

        // FULL BODY
        Exercise(
            id = "ex_burpees",
            name = "Athletic Burpees",
            muscleGroup = MuscleGroup.FULL_BODY,
            equipmentMode = EquipmentMode.HOME,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = "12",
            defaultWeightKg = 0f,
            restSeconds = 60,
            caloriesPerMinute = 12,
            equipmentLabel = "Bodyweight",
            targetMuscles = listOf("Full Body", "Cardio Conditioning"),
            instructions = listOf(
                "Squat down, place hands on floor, and kick feet back into a crisp plank.",
                "Perform a quick chest-to-floor push-up or strong plank hold.",
                "Snap feet forward and explode into a vertical jump."
            ),
            proTip = "Maintain an even breathing rhythm so you keep pace across every round.",
            demoPose = ExerciseDemoPose.BURPEE
        ),
        Exercise(
            id = "ex_kettlebell_swing",
            name = "Kettlebell / Dumbbell Swings",
            muscleGroup = MuscleGroup.FULL_BODY,
            equipmentMode = EquipmentMode.BOTH,
            difficulty = DifficultyLevel.INTERMEDIATE,
            defaultSets = 4,
            defaultReps = "15",
            defaultWeightKg = 16f,
            restSeconds = 60,
            caloriesPerMinute = 11,
            equipmentLabel = "Kettlebell or Dumbbell",
            targetMuscles = listOf("Glutes", "Hamstrings", "Core", "Shoulders"),
            instructions = listOf(
                "Hinge hips back with the weight tucked high between your thighs.",
                "Snap hips forward explosively to float the weight to chest height.",
                "Let gravity guide it back into the next crisp hip hinge."
            ),
            proTip = "Your arms are just straps—100% of the power comes from snapping your hips.",
            demoPose = ExerciseDemoPose.KETTLEBELL_SWING
        ),
        Exercise(
            id = "ex_db_thrusters",
            name = "Dumbbell Squat Thrusters",
            muscleGroup = MuscleGroup.FULL_BODY,
            equipmentMode = EquipmentMode.GYM,
            difficulty = DifficultyLevel.ADVANCED,
            defaultSets = 4,
            defaultReps = "10",
            defaultWeightKg = 14f,
            restSeconds = 90,
            caloriesPerMinute = 12,
            equipmentLabel = "Dumbbells",
            targetMuscles = listOf("Quads", "Glutes", "Shoulders", "Core"),
            instructions = listOf(
                "Rack two dumbbells at shoulder height and drop into a full squat.",
                "Drive out of the bottom explosively and channel that momentum into an overhead press.",
                "Lower dumbbells smoothly back to shoulders as you descend into the next rep."
            ),
            proTip = "Exhale sharply as you drive the weights overhead.",
            demoPose = ExerciseDemoPose.SHOULDER_PRESS
        )
    )

    fun findById(id: String): Exercise? = allExercises.find { it.id == id }
}
