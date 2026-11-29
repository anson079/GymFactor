package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workout_sessions")
data class WorkoutSessionEntity(
    @PrimaryKey
    val id: String,
    val routineId: String? = null,
    val routineName: String = "",
    val startTimeMillis: Long = System.currentTimeMillis(),
    val endTimeMillis: Long = System.currentTimeMillis(),
    val dateEpochMillis: Long = System.currentTimeMillis(),
    val durationSeconds: Long = 0L,
    val totalVolumeKg: Double = 0.0,
    val totalVolumeLbs: Double = 0.0,
    val totalSetsCompleted: Int = 0,
    val completedSetsCount: Int = 0,
    val totalPrCount: Int = 0,
    val notes: String = "",
    val isCompleted: Boolean = true
)
