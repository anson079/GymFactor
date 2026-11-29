package com.example.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AthleteStats
import com.example.data.local.UserProfileManager
import com.example.data.repository.GymRepository
import com.example.ui.components.FloatingCrystalGlassCard
import com.example.ui.components.GeminiCoachScreen
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.exercises.ExerciseLibraryScreen
import com.example.ui.screens.history.HistoryScreen
import com.example.ui.screens.home.HomeScreen
import com.example.ui.screens.notes.NotesScreen
import com.example.ui.screens.onboarding.OnboardingFlow
import com.example.ui.screens.profile.ProfileScreen
import com.example.ui.screens.progress.ProgressScreen
import com.example.ui.screens.routines.RoutineDetailEditScreen
import com.example.ui.screens.routines.RoutinesScreen
import com.example.ui.screens.settings.SettingsScreen
import com.example.ui.screens.social.FriendsScreen
import com.example.ui.screens.workouts.ActiveWorkoutScreen
import com.example.ui.theme.FloatingGlassBorder
import com.example.ui.theme.FloatingGlassSurface
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import kotlinx.coroutines.launch

val mainTabs = listOf(
    GymScreen.HOME,
    GymScreen.EXERCISES,
    GymScreen.ROUTINES,
    GymScreen.PROGRESS,
    GymScreen.HISTORY
)

@Composable
fun GymAppContainer(
    repository: GymRepository,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val userProfileManager = remember { UserProfileManager.getInstance(context) }
    val userProfile by userProfileManager.userProfile.collectAsState()

    var subScreen by remember { mutableStateOf<GymScreen?>(null) }
    var activeWorkoutRoutineId by remember { mutableStateOf<String?>(null) }
    var editingRoutineId by remember { mutableStateOf<String?>(null) }

    val completedSessions by repository.completedSessions.collectAsState(initial = emptyList())
    val athleteStats = remember(completedSessions) {
        AthleteStats.compute(completedSessions)
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { mainTabs.size })

    // Intercept back button if on a secondary subScreen
    if (subScreen != null) {
        BackHandler {
            subScreen = null
        }
    }

    LiquidGlassBackground(modifier = modifier.fillMaxSize()) {
        if (!userProfile.isOnboardingCompleted) {
            OnboardingFlow(
                onFinished = {
                    // Profile completed, ready to load main tabs
                }
            )
        } else {
            Scaffold(
                containerColor = Color.Transparent,
                bottomBar = {
                    if (subScreen == null) {
                        GymLiquidGlassNavigationBar(
                            currentTab = mainTabs[pagerState.currentPage],
                            onTabSelected = { tab ->
                                val targetIndex = mainTabs.indexOf(tab)
                                if (targetIndex != -1) {
                                    coroutineScope.launch {
                                        pagerState.animateScrollToPage(targetIndex)
                                    }
                                }
                            }
                        )
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(bottom = if (subScreen == null) innerPadding.calculateBottomPadding() else 0.dp)
                ) {
                    when (subScreen) {
                        GymScreen.ACTIVE_WORKOUT -> {
                            ActiveWorkoutScreen(
                                repository = repository,
                                routineId = activeWorkoutRoutineId,
                                onNavigateBack = { subScreen = null }
                            )
                        }
                        GymScreen.ROUTINE_EDIT -> {
                            RoutineDetailEditScreen(
                                repository = repository,
                                routineId = editingRoutineId,
                                onNavigateBack = { subScreen = null }
                            )
                        }
                        GymScreen.PROFILE -> {
                            ProfileScreen(
                                repository = repository,
                                onNavigateBack = { subScreen = null },
                                onNavigateToSettings = { subScreen = GymScreen.SETTINGS }
                            )
                        }
                        GymScreen.FRIENDS -> {
                            FriendsScreen(
                                repository = repository,
                                onNavigateBack = { subScreen = null }
                            )
                        }
                        GymScreen.SETTINGS -> {
                            SettingsScreen(
                                repository = repository,
                                onNavigateBack = { subScreen = null }
                            )
                        }
                        GymScreen.NOTES -> {
                            NotesScreen(
                                repository = repository,
                                onNavigateBack = { subScreen = null }
                            )
                        }
                        GymScreen.COACH -> {
                            GeminiCoachScreen(
                                athleteStats = athleteStats,
                                onNavigateBack = { subScreen = null }
                            )
                        }
                        null -> {
                            HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxSize()
                            ) { page ->
                                when (page) {
                                    0 -> HomeScreen(
                                        repository = repository,
                                        onStartWorkout = { rId ->
                                            activeWorkoutRoutineId = rId
                                            subScreen = GymScreen.ACTIVE_WORKOUT
                                        },
                                        onNavigateToRoutines = {
                                            coroutineScope.launch { pagerState.animateScrollToPage(2) }
                                        },
                                        onNavigateToProfile = { subScreen = GymScreen.PROFILE },
                                        onNavigateToFriends = { subScreen = GymScreen.FRIENDS },
                                        onNavigateToSettings = { subScreen = GymScreen.SETTINGS },
                                        onNavigateToNotes = { subScreen = GymScreen.NOTES },
                                        onOpenCoach = { subScreen = GymScreen.COACH }
                                    )
                                    1 -> ExerciseLibraryScreen(
                                        repository = repository
                                    )
                                    2 -> RoutinesScreen(
                                        repository = repository,
                                        onStartRoutine = { rId ->
                                            activeWorkoutRoutineId = rId
                                            subScreen = GymScreen.ACTIVE_WORKOUT
                                        },
                                        onEditRoutine = { rId ->
                                            editingRoutineId = rId
                                            subScreen = GymScreen.ROUTINE_EDIT
                                        }
                                    )
                                    3 -> ProgressScreen(
                                        repository = repository,
                                        onOpenCoach = { subScreen = GymScreen.COACH }
                                    )
                                    4 -> HistoryScreen(
                                        repository = repository
                                    )
                                }
                            }
                        }
                        else -> {}
                    }
                }
            }
        }
    }
}

@Composable
fun GymLiquidGlassNavigationBar(
    currentTab: GymScreen,
    onTabSelected: (GymScreen) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        FloatingCrystalGlassCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(26.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val primaryColor = MaterialTheme.colorScheme.primary
                val primaryGlow = primaryColor.copy(alpha = 0.45f)
                val primaryBg = primaryColor.copy(alpha = 0.18f)

                mainTabs.forEach { tab ->
                    val isSelected = currentTab == tab
                    val tabColor = if (isSelected) primaryColor else TextMuted
                    val tabScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.05f else 1f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                        label = "tab_scale_${tab.name}"
                    )

                    Column(
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = tabScale
                                scaleY = tabScale
                            }
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onTabSelected(tab) }
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("nav_tab_${tab.name.lowercase()}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSelected) primaryBg else Color.Transparent)
                                .then(
                                    if (isSelected) Modifier.border(1.dp, primaryGlow, RoundedCornerShape(10.dp))
                                    else Modifier
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tab.title,
                                tint = tabColor,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.labelSmall,
                            color = tabColor,
                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium,
                            fontSize = 10.sp
                        )
                        // Luminous active indicator dot with electric lime halo
                        Spacer(modifier = Modifier.height(2.dp))
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .graphicsLayer {
                                    alpha = if (isSelected) 1f else 0f
                                }
                                .clip(CircleShape)
                                .background(primaryColor)
                                .drawBehind {
                                    if (isSelected) {
                                        drawCircle(
                                            color = primaryGlow,
                                            radius = 4.dp.toPx()
                                        )
                                    }
                                }
                        )
                    }
                }
            }
        }
    }
}
