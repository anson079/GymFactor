package com.example.ui.screens.progress

data class PersonalRecordItem(
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String,
    val maxWeightKg: Double,
    val repsAchieved: Int,
    val estimated1Rm: Double,
    val dateAchieved: String
)
