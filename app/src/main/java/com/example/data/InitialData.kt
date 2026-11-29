package com.example.data

import com.example.data.exercises.ExerciseCatalog
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.FriendEntity
import com.example.data.local.entity.GymNoteEntity
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutSetEntity

object InitialData {
    val muscleGroups: List<String> = ExerciseCatalog.categories

    val equipments: List<String> = ExerciseCatalog.equipmentList

    val defaultExercises: List<ExerciseEntity>
        get() = ExerciseCatalog.allBuiltInExercises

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
            name = "Pull Day — Lat & Bicep Overload",
            description = "Complete back width and thickness plus Bayesian curl and bicep progression.",
            targetMuscles = "Back, Arms",
            exerciseIdsJson = "ex_barbell_deadlift,ex_lat_pulldown,ex_barbell_row,ex_face_pulls,ex_bayesian_curl,ex_hammer_curl",
            estimatedMinutes = 60,
            isFavorite = true,
            isCustom = false
        ),
        WorkoutRoutineEntity(
            id = "routine_legs_core",
            name = "Leg Day — Quad & Glute Overload",
            description = "Heavy compound squats, Romanian deadlifts, and unilateral leg work.",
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
            exerciseIdsJson = "ex_barbell_bench,ex_pullups,ex_overhead_press,ex_seated_cable_row,ex_bayesian_curl,ex_tricep_rope_pushdown",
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

    val defaultFriends = emptyList<FriendEntity>()

    fun createDefaultSessions(): List<WorkoutSessionEntity> {
        val now = System.currentTimeMillis()
        val oneDay = 86400000L
        return listOf(
            WorkoutSessionEntity(
                id = "init_session_1",
                routineId = "routine_pull_power",
                routineName = "Pull Day — Lat & Bicep Overload",
                startTimeMillis = now - 2 * oneDay,
                endTimeMillis = now - 2 * oneDay + 3600000L,
                dateEpochMillis = now - 2 * oneDay,
                durationSeconds = 3600L,
                totalVolumeKg = 12500.0,
                totalVolumeLbs = 27557.0,
                totalSetsCompleted = 16,
                completedSetsCount = 16,
                totalPrCount = 1,
                isCompleted = true
            ),
            WorkoutSessionEntity(
                id = "init_session_2",
                routineId = "routine_push_strength",
                routineName = "Push Day — Chest & Delts",
                startTimeMillis = now - oneDay,
                endTimeMillis = now - oneDay + 3300000L,
                dateEpochMillis = now - oneDay,
                durationSeconds = 3300L,
                totalVolumeKg = 11800.0,
                totalVolumeLbs = 26014.0,
                totalSetsCompleted = 14,
                completedSetsCount = 14,
                totalPrCount = 1,
                isCompleted = true
            )
        )
    }

    fun createDefaultSets(): List<WorkoutSetEntity> = listOf(
        WorkoutSetEntity(
            id = "init_set_1",
            sessionId = "init_session_1",
            exerciseId = "ex_bayesian_curl",
            exerciseName = "Bayesian Curl",
            setNumber = 1,
            setOrder = 1,
            weightKg = 15.0,
            weightLbs = 33.0,
            reps = 12,
            isCompleted = true,
            isPr = true,
            isPersonalRecord = true
        )
    )
}
