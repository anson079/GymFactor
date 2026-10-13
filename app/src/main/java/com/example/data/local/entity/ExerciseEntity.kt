package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val muscleGroup: String, // e.g. "Chest", "Back", "Legs", "Shoulders", "Arms", "Core"
    val equipment: String, // e.g. "Barbell", "Dumbbell", "Cable", "Machine", "Bodyweight"
    val secondaryMuscles: String = "",
    val instructions: String = "",
    val isCustom: Boolean = false,
    val visualAssetId: String = "" // e.g. "barbell_bench", "dumbbell_curl", "squat"
)
