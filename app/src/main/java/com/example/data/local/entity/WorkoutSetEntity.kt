package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sets")
data class WorkoutSetEntity(
    @PrimaryKey
    val id: String,
    val sessionId: String,
    val exerciseId: String,
    val exerciseName: String = "",
    val setNumber: Int = 1,
    val setOrder: Int = 1,
    val weightKg: Double = 0.0,
    val weightLbs: Double = 0.0,
    val reps: Int = 0,
    val rpe: Double? = null,
    val isCompleted: Boolean = true,
    val isPr: Boolean = false,
    val isPersonalRecord: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
