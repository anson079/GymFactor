package com.example.ui.screens.workouts

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.util.UUID

class ActiveSetItem(
    val id: String = UUID.randomUUID().toString(),
    val setNumber: Int,
    initialWeight: String = "50.0",
    initialReps: String = "10",
    initialCompleted: Boolean = false,
    initialPr: Boolean = false,
    val previousTarget: String = "-"
) {
    var weightText by mutableStateOf(initialWeight)
    var repsText by mutableStateOf(initialReps)
    var isCompleted by mutableStateOf(initialCompleted)
    var isPr by mutableStateOf(initialPr)

    fun copy(
        id: String = this.id,
        setNumber: Int = this.setNumber,
        weightText: String = this.weightText,
        repsText: String = this.repsText,
        isCompleted: Boolean = this.isCompleted,
        isPr: Boolean = this.isPr,
        previousTarget: String = this.previousTarget
    ): ActiveSetItem = ActiveSetItem(
        id = id,
        setNumber = setNumber,
        initialWeight = weightText,
        initialReps = repsText,
        initialCompleted = isCompleted,
        initialPr = isPr,
        previousTarget = previousTarget
    )
}
