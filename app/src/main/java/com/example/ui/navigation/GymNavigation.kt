package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.GymRepository
import com.example.ui.screens.exercises.ExerciseLibraryScreen
import com.example.ui.screens.history.HistoryScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.notes.NotesScreen
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.progress.ProgressScreen
import com.example.ui.screens.routines.RoutineDetailEditScreen
import com.example.ui.screens.routines.RoutinesScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.social.FriendsScreen
import com.example.ui.screens.workouts.ActiveWorkoutScreen
import com.example.ui.theme.AthleticBackground
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class GymScreen(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    ROUTINES("Plans", Icons.Default.ListAlt),
    EXERCISES("Exercises", Icons.Default.FitnessCenter),
    HISTORY("History", Icons.Default.History),
    PROGRESS("Progress", Icons.Default.Timeline),
    NOTES("Notes", Icons.Default.Assignment),
    ACTIVE_WORKOUT("Workout", Icons.Default.FitnessCenter),
    ROUTINE_EDIT("Edit Plan", Icons.Default.ListAlt),
    PROFILE("Profile", Icons.Default.Home),
    FRIENDS("Friends", Icons.Default.Home),
    SETTINGS("Settings", Icons.Default.Home)
}

@Composable
fun GymAppContainer(
    repository: GymRepository,
    modifier: Modifier = Modifier
) {
    var currentScreen by remember { mutableStateOf(GymScreen.HOME) }
    var activeWorkoutRoutineId by remember { mutableStateOf<String?>(null) }
    var editingRoutineId by remember { mutableStateOf<String?>(null) }

    // Handle back button on sub-screens
    if (currentScreen != GymScreen.HOME) {
        BackHandler {
            currentScreen = GymScreen.HOME
        }
    }

    val isFullscreenScreen = currentScreen == GymScreen.ACTIVE_WORKOUT ||
        currentScreen == GymScreen.ROUTINE_EDIT ||
        currentScreen == GymScreen.PROFILE ||
        currentScreen == GymScreen.FRIENDS ||
        currentScreen == GymScreen.SETTINGS

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AthleticBackground,
        bottomBar = {
            if (!isFullscreenScreen) {
                GymBottomNavigationBar(
                    currentScreen = currentScreen,
                    onScreenSelected = { currentScreen = it }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = if (!isFullscreenScreen) 0.dp else 0.dp)
        ) {
            when (currentScreen) {
                GymScreen.HOME -> HomeScreen(
                    repository = repository,
                    onStartWorkout = { routineId ->
                        activeWorkoutRoutineId = routineId
                        currentScreen = GymScreen.ACTIVE_WORKOUT
                    },
                    onNavigateToRoutines = { currentScreen = GymScreen.ROUTINES },
                    onNavigateToProfile = { currentScreen = GymScreen.PROFILE },
                    onNavigateToFriends = { currentScreen = GymScreen.FRIENDS },
                    onNavigateToSettings = { currentScreen = GymScreen.SETTINGS }
                )

                GymScreen.ROUTINES -> RoutinesScreen(
                    repository = repository,
                    onStartRoutine = { routineId ->
                        activeWorkoutRoutineId = routineId
                        currentScreen = GymScreen.ACTIVE_WORKOUT
                    },
                    onCreateNewRoutine = {
                        editingRoutineId = null
                        currentScreen = GymScreen.ROUTINE_EDIT
                    },
                    onEditRoutine = { routineId ->
                        editingRoutineId = routineId
                        currentScreen = GymScreen.ROUTINE_EDIT
                    }
                )

                GymScreen.EXERCISES -> ExerciseLibraryScreen(
                    repository = repository
                )

                GymScreen.HISTORY -> HistoryScreen(
                    repository = repository
                )

                GymScreen.PROGRESS -> ProgressScreen(
                    repository = repository
                )

                GymScreen.NOTES -> NotesScreen(
                    repository = repository
                )

                GymScreen.ACTIVE_WORKOUT -> ActiveWorkoutScreen(
                    routineId = activeWorkoutRoutineId,
                    repository = repository,
                    onFinishWorkout = { currentScreen = GymScreen.HISTORY },
                    onCancelWorkout = { currentScreen = GymScreen.HOME }
                )

                GymScreen.ROUTINE_EDIT -> RoutineDetailEditScreen(
                    routineId = editingRoutineId,
                    repository = repository,
                    onNavigateBack = { currentScreen = GymScreen.ROUTINES }
                )

                GymScreen.PROFILE -> ProfileScreen(
                    repository = repository,
                    onNavigateBack = { currentScreen = GymScreen.HOME },
                    onNavigateToSettings = { currentScreen = GymScreen.SETTINGS }
                )

                GymScreen.FRIENDS -> FriendsScreen(
                    repository = repository,
                    onNavigateBack = { currentScreen = GymScreen.HOME }
                )

                GymScreen.SETTINGS -> SettingsScreen(
                    repository = repository,
                    onNavigateBack = { currentScreen = GymScreen.HOME }
                )
            }
        }
    }
}

@Composable
fun GymBottomNavigationBar(
    currentScreen: GymScreen,
    onScreenSelected: (GymScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        GymScreen.HOME,
        GymScreen.ROUTINES,
        GymScreen.EXERCISES,
        GymScreen.HISTORY,
        GymScreen.NOTES
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(GlassSurface)
                .border(1.dp, GlassBorder, RoundedCornerShape(26.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                navItems.forEach { screen ->
                    val isSelected = currentScreen == screen
                    val iconColor = if (isSelected) MaterialTheme.colorScheme.primary else TextMuted

                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onScreenSelected(screen) }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .testTag("nav_item_${screen.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 36.dp else 30.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title,
                                tint = iconColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))

                        Text(
                            text = screen.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = if (isSelected) MaterialTheme.colorScheme.primary else TextMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
