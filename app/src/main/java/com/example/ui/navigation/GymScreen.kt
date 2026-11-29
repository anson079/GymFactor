package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ListAlt
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.ui.graphics.vector.ImageVector

enum class GymScreen(
    val title: String,
    val icon: ImageVector
) {
    HOME("Home", Icons.Default.Home),
    EXERCISES("Workouts", Icons.Default.FitnessCenter),
    ROUTINES("Routines", Icons.AutoMirrored.Filled.ListAlt),
    PROGRESS("Progress", Icons.Default.Timeline),
    HISTORY("History", Icons.Default.History),
    NOTES("Notes", Icons.AutoMirrored.Filled.Assignment),
    ACTIVE_WORKOUT("Workout", Icons.Default.FitnessCenter),
    ROUTINE_EDIT("Edit Plan", Icons.AutoMirrored.Filled.ListAlt),
    PROFILE("Profile", Icons.Default.Home),
    FRIENDS("Friends", Icons.Default.Home),
    SETTINGS("Settings", Icons.Default.Home),
    COACH("Gemini Coach", Icons.Default.Home)
}
