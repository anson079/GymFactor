package com.example

import com.example.data.InitialData
import com.example.data.exercises.ExerciseCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {

    @Test
    fun exerciseCatalogContainsAtLeast638UniqueExercises() {
        val totalCount = ExerciseCatalog.allBuiltInExercises.size
        println("Audited total built-in exercise count: $totalCount")
        assertTrue(
            "Exercise library must contain at least 638 built-in exercises. Found: $totalCount",
            totalCount >= 638
        )
    }

    @Test
    fun allExerciseIdsAreStrictlyUnique() {
        val allExercises = ExerciseCatalog.allBuiltInExercises
        val idSet = mutableSetOf<String>()
        val duplicates = mutableListOf<String>()

        for (ex in allExercises) {
            if (!idSet.add(ex.id)) {
                duplicates.add(ex.id)
            }
        }

        assertTrue("Found duplicate exercise IDs: $duplicates", duplicates.isEmpty())
        assertEquals(allExercises.size, idSet.size)
    }

    @Test
    fun allExerciseNamesAreNonBlankAndUnique() {
        val allExercises = ExerciseCatalog.allBuiltInExercises
        val nameSet = mutableSetOf<String>()
        val duplicateNames = mutableListOf<String>()

        for (ex in allExercises) {
            assertTrue("Exercise ${ex.id} has blank name", ex.name.isNotBlank())
            if (!nameSet.add(ex.name.lowercase().trim())) {
                duplicateNames.add("${ex.id}: ${ex.name}")
            }
        }

        assertTrue("Found duplicate exercise names: $duplicateNames", duplicateNames.isEmpty())
    }

    @Test
    fun allLegacy39ExerciseIdsArePreserved() {
        val legacyIds = listOf(
            // Arms / Biceps
            "ex_bayesian_curl",
            "ex_barbell_bicep_curl",
            "ex_incline_dumbbell_curl",
            "ex_hammer_curl",
            "ex_preacher_curl",
            "ex_cable_bicep_curl",
            "ex_reverse_curl",
            // Triceps
            "ex_tricep_rope_pushdown",
            "ex_skull_crushers",
            "ex_overhead_cable_tricep_ext",
            "ex_close_grip_bench",
            // Chest
            "ex_barbell_bench",
            "ex_incline_dumbbell_press",
            "ex_machine_chest_press",
            "ex_cable_chest_flye",
            "ex_dips_chest",
            "ex_pushups",
            // Back
            "ex_barbell_deadlift",
            "ex_barbell_row",
            "ex_lat_pulldown",
            "ex_pullups",
            "ex_seated_cable_row",
            "ex_single_arm_db_row",
            // Shoulders
            "ex_overhead_press",
            "ex_lateral_raise",
            "ex_cable_lateral_raise",
            "ex_face_pulls",
            "ex_dumbbell_arnold_press",
            // Legs / Quads / Hamstrings / Glutes / Calves
            "ex_barbell_squat",
            "ex_leg_press",
            "ex_romanian_deadlift",
            "ex_leg_extension",
            "ex_seated_leg_curl",
            "ex_standing_calf_raise",
            "ex_walking_lunges",
            "ex_hip_thrust",
            // Core
            "ex_hanging_leg_raise",
            "ex_ab_wheel_rollout",
            "ex_cable_woodchopper"
        )

        for (id in legacyIds) {
            val ex = ExerciseCatalog.findById(id)
            assertNotNull("Legacy exercise ID '$id' must exist in catalogue", ex)
        }
    }

    @Test
    fun coversAll15MajorExerciseFamilies() {
        val all = ExerciseCatalog.allBuiltInExercises
        val categories = all.map { it.category }.distinct()

        val expectedFamilies = listOf(
            "Chest",
            "Back",
            "Shoulders",
            "Biceps",
            "Triceps",
            "Forearms",
            "Quadriceps",
            "Hamstrings",
            "Glutes",
            "Calves",
            "Core",
            "Full-Body / Compound",
            "Cardio / Conditioning",
            "Plyometrics / Athletic",
            "Mobility / Stretching"
        )


        for (family in expectedFamilies) {
            val count = all.count { it.category.equals(family, ignoreCase = true) }
            println("Family '$family' contains $count exercises")
            assertTrue("Expected family '$family' to have at least 15 exercises, found $count", count >= 15)
        }
    }

    @Test
    fun trackingTypesAreProperlyAssigned() {
        val all = ExerciseCatalog.allBuiltInExercises
        val trackingTypes = all.map { it.trackingType }.distinct()

        assertTrue("Tracking types should include WEIGHT_AND_REPS", trackingTypes.contains("WEIGHT_AND_REPS"))
        assertTrue("Tracking types should include REPS_ONLY", trackingTypes.contains("REPS_ONLY"))
        assertTrue("Tracking types should include DURATION_ONLY", trackingTypes.contains("DURATION_ONLY"))
        assertTrue("Tracking types should include DURATION_AND_DISTANCE", trackingTypes.contains("DURATION_AND_DISTANCE"))

        // All exercises must have non-blank instructions and equipment
        for (ex in all) {
            assertTrue("Exercise ${ex.id} must have non-blank instructions", ex.instructions.isNotBlank())
            assertTrue("Exercise ${ex.id} must have non-blank equipment", ex.equipment.isNotBlank())
            assertTrue("Exercise ${ex.id} must have non-blank primary muscle", ex.primaryMuscle.isNotBlank())
        }
    }

    @Test
    fun initialDataDefaultExercisesExceeds638() {
        val count = InitialData.defaultExercises.size
        assertTrue("InitialData.defaultExercises must be >= 638, was $count", count >= 638)
    }

    @Test
    fun searchUtilityFindsTargetExercisesByMultipleCriteria() {
        // Search by name
        val bayesian = ExerciseCatalog.search("Bayesian")
        assertTrue(bayesian.any { it.id == "ex_bayesian_curl" })

        // Search by category
        val chestExercises = ExerciseCatalog.search(category = "Chest")
        assertTrue(chestExercises.size >= 50)

        // Search by equipment
        val barbells = ExerciseCatalog.search(equipment = "Barbell")
        assertTrue(barbells.size >= 80)

        // Search by alias
        val rdl = ExerciseCatalog.search("RDL")
        assertTrue(rdl.any { it.id == "ex_romanian_deadlift" })
    }
}
