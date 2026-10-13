package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_routines")
data class WorkoutRoutineEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val description: String,
    val targetMuscles: String, // comma separated e.g. "Chest, Shoulders, Triceps"
    val exerciseIdsJson: String, // comma separated or json exercise ids
    val estimatedMinutes: Int = 45,
    val isFavorite: Boolean = false,
    val isCustom: Boolean = false
)
