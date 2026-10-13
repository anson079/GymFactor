package com.example.data

import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.GymNoteEntity
import com.example.data.local.entity.WorkoutRoutineEntity

object InitialData {
    val muscleGroups = listOf("All", "Chest", "Back", "Legs", "Shoulders", "Arms", "Core")
    val equipments = listOf("All", "Barbell", "Dumbbell", "Cable", "Machine", "Bodyweight")

    val defaultExercises = listOf(
        // Chest
        ExerciseEntity(
            id = "ex_barbell_bench",
            name = "Barbell Bench Press",
            muscleGroup = "Chest",
            equipment = "Barbell",
            secondaryMuscles = "Triceps, Shoulders",
            instructions = "Retract scapula, lower barbell to mid-chest, drive upward forcefully.",
            visualAssetId = "barbell_bench"
        ),
        ExerciseEntity(
            id = "ex_incline_dumbbell_press",
            name = "Incline Dumbbell Press",
            muscleGroup = "Chest",
            equipment = "Dumbbell",
            secondaryMuscles = "Upper Chest, Shoulders",
            instructions = "Set bench to 30 degrees, press dumbbells overhead with controlled descent.",
            visualAssetId = "incline_dumbbell_press"
        ),
        ExerciseEntity(
            id = "ex_cable_crossover",
            name = "Cable Chest Fly",
            muscleGroup = "Chest",
            equipment = "Cable",
            secondaryMuscles = "Front Delts",
            instructions = "Slight bend in elbows, bring hands together in front of sternum, squeeze peak contraction.",
            visualAssetId = "cable_crossover"
        ),
        ExerciseEntity(
            id = "ex_dips_chest",
            name = "Chest Dips",
            muscleGroup = "Chest",
            equipment = "Bodyweight",
            secondaryMuscles = "Triceps, Shoulders",
            instructions = "Lean forward at 30 degrees, lower until elbows are at 90 degrees, press back up.",
            visualAssetId = "chest_dips"
        ),
        ExerciseEntity(
            id = "ex_machine_chest_press",
            name = "Machine Chest Press",
            muscleGroup = "Chest",
            equipment = "Machine",
            secondaryMuscles = "Triceps",
            instructions = "Adjust seat so handles align with mid-chest, press forward through palms.",
            visualAssetId = "machine_chest_press"
        ),

        // Back
        ExerciseEntity(
            id = "ex_barbell_deadlift",
            name = "Barbell Deadlift",
            muscleGroup = "Back",
            equipment = "Barbell",
            secondaryMuscles = "Hamstrings, Glutes, Core",
            instructions = "Hinge hips back, brace abdominal wall, pull bar straight along shins to lockout.",
            visualAssetId = "barbell_deadlift"
        ),
        ExerciseEntity(
            id = "ex_barbell_row",
            name = "Bent-Over Barbell Row",
            muscleGroup = "Back",
            equipment = "Barbell",
            secondaryMuscles = "Lats, Rhomboids, Biceps",
            instructions = "Torso at 45 degrees, pull barbell to lower ribcage, squeeze shoulder blades.",
            visualAssetId = "barbell_row"
        ),
        ExerciseEntity(
            id = "ex_lat_pulldown",
            name = "Lat Pulldown",
            muscleGroup = "Back",
            equipment = "Cable",
            secondaryMuscles = "Biceps, Rear Delts",
            instructions = "Wide grip, pull attachment downward to upper clavicle while depressing lats.",
            visualAssetId = "lat_pulldown"
        ),
        ExerciseEntity(
            id = "ex_pullups",
            name = "Pull-Ups",
            muscleGroup = "Back",
            equipment = "Bodyweight",
            secondaryMuscles = "Biceps, Core",
            instructions = "Overhand grip slightly wider than shoulders, pull chest to bar with control.",
            visualAssetId = "pullups"
        ),
        ExerciseEntity(
            id = "ex_seated_cable_row",
            name = "Seated Cable Row",
            muscleGroup = "Back",
            equipment = "Cable",
            secondaryMuscles = "Mid-Back, Biceps",
            instructions = "Keep spine neutral, drive elbows back towards hips and squeeze scapulae.",
            visualAssetId = "seated_cable_row"
        ),

        // Legs
        ExerciseEntity(
            id = "ex_barbell_squat",
            name = "Barbell Back Squat",
            muscleGroup = "Legs",
            equipment = "Barbell",
            secondaryMuscles = "Quads, Glutes, Hamstrings",
            instructions = "Bar rested on traps, squat down below parallel with knees tracking toes.",
            visualAssetId = "barbell_squat"
        ),
        ExerciseEntity(
            id = "ex_leg_press",
            name = "Leg Press (45°)",
            muscleGroup = "Legs",
            equipment = "Machine",
            secondaryMuscles = "Quads, Glutes",
            instructions = "Feet hip-width on sled, lower knees toward chest, press through mid-foot.",
            visualAssetId = "leg_press"
        ),
        ExerciseEntity(
            id = "ex_romanian_deadlift",
            name = "Romanian Deadlift",
            muscleGroup = "Legs",
            equipment = "Barbell",
            secondaryMuscles = "Hamstrings, Glutes",
            instructions = "Soft bend in knees, push hips backward until deep hamstring stretch, thrust forward.",
            visualAssetId = "romanian_deadlift"
        ),
        ExerciseEntity(
            id = "ex_walking_lunges",
            name = "Dumbbell Walking Lunges",
            muscleGroup = "Legs",
            equipment = "Dumbbell",
            secondaryMuscles = "Quads, Glutes, Calves",
            instructions = "Step forward, drop trailing knee close to floor, power upward into next step.",
            visualAssetId = "walking_lunges"
        ),
        ExerciseEntity(
            id = "ex_leg_extension",
            name = "Leg Extension",
            muscleGroup = "Legs",
            equipment = "Machine",
            secondaryMuscles = "Quads",
            instructions = "Extend knees until legs are straight, hold peak contraction for 1 second.",
            visualAssetId = "leg_extension"
        ),
        ExerciseEntity(
            id = "ex_standing_calf_raise",
            name = "Standing Calf Raise",
            muscleGroup = "Legs",
            equipment = "Machine",
            secondaryMuscles = "Calves",
            instructions = "Full stretch at bottom of platform, rise up onto balls of feet.",
            visualAssetId = "standing_calf_raise"
        ),

        // Shoulders
        ExerciseEntity(
            id = "ex_overhead_press",
            name = "Overhead Barbell Press",
            muscleGroup = "Shoulders",
            equipment = "Barbell",
            secondaryMuscles = "Triceps, Upper Chest",
            instructions = "Press bar vertically overhead to lockout, tucking chin briefly during ascent.",
            visualAssetId = "overhead_press"
        ),
        ExerciseEntity(
            id = "ex_lateral_raise",
            name = "Dumbbell Lateral Raise",
            muscleGroup = "Shoulders",
            equipment = "Dumbbell",
            secondaryMuscles = "Lateral Delts",
            instructions = "Raise dumbbells out to sides until parallel to floor, lead with elbows.",
            visualAssetId = "lateral_raise"
        ),
        ExerciseEntity(
            id = "ex_face_pulls",
            name = "Cable Face Pull",
            muscleGroup = "Shoulders",
            equipment = "Cable",
            secondaryMuscles = "Rear Delts, Rotator Cuff",
            instructions = "Rope attachment at eye level, pull toward forehead and rotate hands backward.",
            visualAssetId = "face_pulls"
        ),
        ExerciseEntity(
            id = "ex_dumbbell_arnold_press",
            name = "Arnold Press",
            muscleGroup = "Shoulders",
            equipment = "Dumbbell",
            secondaryMuscles = "Front & Lateral Delts",
            instructions = "Start palms facing chest, rotate outward as you press overhead.",
            visualAssetId = "arnold_press"
        ),

        // Arms
        ExerciseEntity(
            id = "ex_barbell_bicep_curl",
            name = "Barbell Bicep Curl",
            muscleGroup = "Arms",
            equipment = "Barbell",
            secondaryMuscles = "Biceps, Forearms",
            instructions = "Shoulder-width grip, curl bar towards shoulders keeping elbows locked at sides.",
            visualAssetId = "barbell_bicep_curl"
        ),
        ExerciseEntity(
            id = "ex_incline_dumbbell_curl",
            name = "Incline Dumbbell Curl",
            muscleGroup = "Arms",
            equipment = "Dumbbell",
            secondaryMuscles = "Biceps Long Head",
            instructions = "Incline 45 degrees, allow full stretch at bottom, curl without moving elbows.",
            visualAssetId = "incline_dumbbell_curl"
        ),
        ExerciseEntity(
            id = "ex_tricep_rope_pushdown",
            name = "Cable Tricep Rope Pushdown",
            muscleGroup = "Arms",
            equipment = "Cable",
            secondaryMuscles = "Triceps Lateral Head",
            instructions = "Elbows pinned to ribs, push down and spread rope ends apart at bottom.",
            visualAssetId = "tricep_rope_pushdown"
        ),
        ExerciseEntity(
            id = "ex_skull_crushers",
            name = "Lying EZ-Bar Skull Crushers",
            muscleGroup = "Arms",
            equipment = "Barbell",
            secondaryMuscles = "Triceps Long Head",
            instructions = "Lower bar toward crown of head bending only at elbows, extend back up.",
            visualAssetId = "skull_crushers"
        ),
        ExerciseEntity(
            id = "ex_hammer_curl",
            name = "Dumbbell Hammer Curl",
            muscleGroup = "Arms",
            equipment = "Dumbbell",
            secondaryMuscles = "Brachialis, Forearms",
            instructions = "Palms facing inward neutral grip, curl upward with steady tempo.",
            visualAssetId = "hammer_curl"
        ),

        // Core
        ExerciseEntity(
            id = "ex_hanging_leg_raise",
            name = "Hanging Leg Raise",
            muscleGroup = "Core",
            equipment = "Bodyweight",
            secondaryMuscles = "Hip Flexors, Lower Abs",
            instructions = "Hang from pull-up bar, curl hips and raise toes to bar without swinging.",
            visualAssetId = "hanging_leg_raise"
        ),
        ExerciseEntity(
            id = "ex_cable_woodchopper",
            name = "Cable Woodchopper",
            muscleGroup = "Core",
            equipment = "Cable",
            secondaryMuscles = "Obliques",
            instructions = "Rotate torso diagonally down across body keeping arms relatively straight.",
            visualAssetId = "cable_woodchopper"
        ),
        ExerciseEntity(
            id = "ex_ab_wheel_rollout",
            name = "Ab Wheel Rollout",
            muscleGroup = "Core",
            equipment = "Bodyweight",
            secondaryMuscles = "Rectus Abdominis, Lats",
            instructions = "Kneel on mat, roll wheel forward maintaining hollow body posture, return by flexing abs.",
            visualAssetId = "ab_wheel_rollout"
        )
    )

    val defaultRoutines = listOf(
        WorkoutRoutineEntity(
            id = "routine_push_hypertrophy",
            name = "Push Day — Hypertrophy",
            description = "High intensity chest, shoulders, and triceps building workout.",
            targetMuscles = "Chest, Shoulders, Arms",
            exerciseIdsJson = "ex_barbell_bench,ex_incline_dumbbell_press,ex_overhead_press,ex_lateral_raise,ex_tricep_rope_pushdown",
            estimatedMinutes = 55,
            isFavorite = true,
            isCustom = false
        ),
        WorkoutRoutineEntity(
            id = "routine_pull_power",
            name = "Pull Day — Lat Focus",
            description = "Complete back width and thickness plus bicep overload.",
            targetMuscles = "Back, Arms",
            exerciseIdsJson = "ex_barbell_deadlift,ex_lat_pulldown,ex_barbell_row,ex_face_pulls,ex_barbell_bicep_curl,ex_hammer_curl",
            estimatedMinutes = 60,
            isFavorite = true,
            isCustom = false
        ),
        WorkoutRoutineEntity(
            id = "routine_legs_core",
            name = "Leg Day — Quad & Glute Overload",
            description = "Heavy compound squats and unilateral leg work.",
            targetMuscles = "Legs, Core",
            exerciseIdsJson = "ex_barbell_squat,ex_romanian_deadlift,ex_leg_press,ex_standing_calf_raise,ex_hanging_leg_raise",
            estimatedMinutes = 50,
            isFavorite = true,
            isCustom = false
        ),
        WorkoutRoutineEntity(
            id = "routine_upper_power",
            name = "Upper Body Athletic Power",
            description = "Complete upper torso compound strength builder.",
            targetMuscles = "Chest, Back, Shoulders, Arms",
            exerciseIdsJson = "ex_barbell_bench,ex_pullups,ex_overhead_press,ex_seated_cable_row,ex_dips_chest",
            estimatedMinutes = 48,
            isFavorite = false,
            isCustom = false
        )
    )

    val defaultNotes = listOf(
        GymNoteEntity(
            id = "note_bench_cues",
            title = "Bench Press Form Cues",
            content = "1. Drive shoulder blades together and pin into pad.\n2. Plant heels firmly on gym floor.\n3. Pull bar apart with hands to engage lats.\n4. Touch sternum, pause for a split-second, drive with leg drive.",
            isPinned = true,
            checklistItemsJson = "[{\"text\":\"Retract scapulae\",\"checked\":true},{\"text\":\"Bar path diagonal\",\"checked\":true},{\"text\":\"Keep wrists straight\",\"checked\":false}]"
        ),
        GymNoteEntity(
            id = "note_nutrition_hydration",
            title = "Pre-Workout Nutrition Protocol",
            content = "Drink 500ml water 45 min before lifting. 40g carbs (banana + oats) 60 min prior for glycogen replenishment.",
            isPinned = false,
            checklistItemsJson = "[{\"text\":\"5g Creatine\",\"checked\":true},{\"text\":\"Electrolyte mix\",\"checked\":true},{\"text\":\"Hydration tracked\",\"checked\":true}]"
        )
    )

    val defaultFriends = listOf(
        FriendEntity(
            id = "friend_marcus",
            username = "Marcus_Lift",
            avatarInitials = "ML",
            level = "Pro Athlete",
            statusText = "Hit 140kg Bench PR today! 🔥",
            isOnline = true,
            streakDays = 18
        ),
        FriendEntity(
            id = "friend_elena",
            username = "Elena_Fit",
            avatarInitials = "EF",
            level = "Endurance Beast",
            statusText = "Completed Pull Day in 42 mins ⚡",
            isOnline = true,
            streakDays = 9
        ),
        FriendEntity(
            id = "friend_alex",
            username = "AlexPower",
            avatarInitials = "AP",
            level = "Hypertrophy Coach",
            statusText = "Rest day & mobility routine 🧘",
            isOnline = false,
            streakDays = 25
        )
    )

    fun createDefaultSessions(): List<com.example.data.local.entity.WorkoutSessionEntity> {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        return listOf(
            com.example.data.local.entity.WorkoutSessionEntity(
                id = "init_session_yesterday",
                routineId = "routine_push_hypertrophy",
                routineName = "Push Day — Hypertrophy",
                startTimeMillis = now - 1 * day - (45 * 60 * 1000L),
                endTimeMillis = now - 1 * day,
                durationSeconds = 3120, // 52 mins
                totalVolumeKg = 14250.0,
                totalSetsCompleted = 5,
                totalPrCount = 1,
                notes = "Felt great on incline press! Solid lockouts.",
                isCompleted = true
            ),
            com.example.data.local.entity.WorkoutSessionEntity(
                id = "init_session_3days_ago",
                routineId = "routine_pull_power",
                routineName = "Pull Day — Lat Focus",
                startTimeMillis = now - 3 * day - (55 * 60 * 1000L),
                endTimeMillis = now - 3 * day,
                durationSeconds = 3480, // 58 mins
                totalVolumeKg = 16800.0,
                totalSetsCompleted = 6,
                totalPrCount = 2,
                notes = "Deadlift form felt locked in. New PR at 160kg.",
                isCompleted = true
            ),
            com.example.data.local.entity.WorkoutSessionEntity(
                id = "init_session_5days_ago",
                routineId = "routine_legs_core",
                routineName = "Leg Day — Quad & Glute Overload",
                startTimeMillis = now - 5 * day - (48 * 60 * 1000L),
                endTimeMillis = now - 5 * day,
                durationSeconds = 2940, // 49 mins
                totalVolumeKg = 18500.0,
                totalSetsCompleted = 5,
                totalPrCount = 1,
                notes = "Deep squats down to parallel. Good knee tracking.",
                isCompleted = true
            ),
            com.example.data.local.entity.WorkoutSessionEntity(
                id = "init_session_8days_ago",
                routineId = "routine_upper_power",
                routineName = "Upper Body Athletic Power",
                startTimeMillis = now - 8 * day - (42 * 60 * 1000L),
                endTimeMillis = now - 8 * day,
                durationSeconds = 2580, // 43 mins
                totalVolumeKg = 12900.0,
                totalSetsCompleted = 4,
                totalPrCount = 0,
                notes = "Solid explosive pulls and overhead presses.",
                isCompleted = true
            )
        )
    }

    fun createDefaultSets(): List<com.example.data.local.entity.WorkoutSetEntity> {
        val now = System.currentTimeMillis()
        val day = 86_400_000L
        return listOf(
            // Yesterday session sets
            com.example.data.local.entity.WorkoutSetEntity(id = "s_1", sessionId = "init_session_yesterday", exerciseId = "ex_barbell_bench", setNumber = 1, weightKg = 80.0, reps = 10, isCompleted = true, isPr = false, timestamp = now - 1 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_2", sessionId = "init_session_yesterday", exerciseId = "ex_barbell_bench", setNumber = 2, weightKg = 90.0, reps = 8, isCompleted = true, isPr = false, timestamp = now - 1 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_3", sessionId = "init_session_yesterday", exerciseId = "ex_barbell_bench", setNumber = 3, weightKg = 100.0, reps = 6, isCompleted = true, isPr = true, timestamp = now - 1 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_4", sessionId = "init_session_yesterday", exerciseId = "ex_incline_dumbbell_press", setNumber = 1, weightKg = 32.0, reps = 10, isCompleted = true, isPr = false, timestamp = now - 1 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_5", sessionId = "init_session_yesterday", exerciseId = "ex_tricep_rope_pushdown", setNumber = 1, weightKg = 35.0, reps = 12, isCompleted = true, isPr = false, timestamp = now - 1 * day),

            // 3 days ago sets
            com.example.data.local.entity.WorkoutSetEntity(id = "s_6", sessionId = "init_session_3days_ago", exerciseId = "ex_barbell_deadlift", setNumber = 1, weightKg = 140.0, reps = 6, isCompleted = true, isPr = false, timestamp = now - 3 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_7", sessionId = "init_session_3days_ago", exerciseId = "ex_barbell_deadlift", setNumber = 2, weightKg = 160.0, reps = 4, isCompleted = true, isPr = true, timestamp = now - 3 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_8", sessionId = "init_session_3days_ago", exerciseId = "ex_lat_pulldown", setNumber = 1, weightKg = 75.0, reps = 10, isCompleted = true, isPr = false, timestamp = now - 3 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_9", sessionId = "init_session_3days_ago", exerciseId = "ex_lat_pulldown", setNumber = 2, weightKg = 85.0, reps = 8, isCompleted = true, isPr = true, timestamp = now - 3 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_10", sessionId = "init_session_3days_ago", exerciseId = "ex_barbell_row", setNumber = 1, weightKg = 80.0, reps = 10, isCompleted = true, isPr = false, timestamp = now - 3 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_11", sessionId = "init_session_3days_ago", exerciseId = "ex_barbell_bicep_curl", setNumber = 1, weightKg = 40.0, reps = 10, isCompleted = true, isPr = false, timestamp = now - 3 * day),

            // 5 days ago sets
            com.example.data.local.entity.WorkoutSetEntity(id = "s_12", sessionId = "init_session_5days_ago", exerciseId = "ex_barbell_squat", setNumber = 1, weightKg = 120.0, reps = 8, isCompleted = true, isPr = false, timestamp = now - 5 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_13", sessionId = "init_session_5days_ago", exerciseId = "ex_barbell_squat", setNumber = 2, weightKg = 140.0, reps = 6, isCompleted = true, isPr = true, timestamp = now - 5 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_14", sessionId = "init_session_5days_ago", exerciseId = "ex_leg_press", setNumber = 1, weightKg = 240.0, reps = 12, isCompleted = true, isPr = false, timestamp = now - 5 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_15", sessionId = "init_session_5days_ago", exerciseId = "ex_romanian_deadlift", setNumber = 1, weightKg = 100.0, reps = 10, isCompleted = true, isPr = false, timestamp = now - 5 * day),
            com.example.data.local.entity.WorkoutSetEntity(id = "s_16", sessionId = "init_session_5days_ago", exerciseId = "ex_standing_calf_raise", setNumber = 1, weightKg = 80.0, reps = 15, isCompleted = true, isPr = false, timestamp = now - 5 * day)
        )
    }
}
