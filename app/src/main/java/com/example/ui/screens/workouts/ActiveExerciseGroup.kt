package com.example.ui.screens.workouts

import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.data.local.entity.ExerciseEntity

data class ActiveExerciseGroup(
    val exercise: ExerciseEntity,
    val sets: SnapshotStateList<ActiveSetItem>
)
