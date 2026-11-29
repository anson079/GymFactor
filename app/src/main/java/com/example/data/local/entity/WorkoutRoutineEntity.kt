package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val targetMuscles: String,
    val exerciseIdsJson: String,
    val estimatedMinutes: Int,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false
)
