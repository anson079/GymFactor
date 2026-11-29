package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exercises")
data class ExerciseEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val muscleGroup: String,
    val equipment: String,
    val secondaryMuscles: String = "",
    val instructions: String = "",
    val isCustom: Boolean = false,
    val visualAssetId: String = "",
    val aliases: String = "",
    val category: String = "",
    val movementType: String = "Compound",
    val primaryMuscle: String = "",
    val mechanics: String = "Compound",
    val forceType: String = "Push",
    val trackingType: String = "WEIGHT_AND_REPS",
    val startingPosition: String = "",
    val executionCues: String = "",
    val commonMistakes: String = "",
    val variations: String = "",
    val alternatives: String = "",
    val isFavorite: Boolean = false
)
