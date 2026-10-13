package com.example.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.AthleticSecondaryButton
import com.example.ui.components.ColorThemeSelectorCard
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroGlassCard
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AthleticBackground
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.AthleticCardSurfaceElevated
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.PrGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: GymRepository,
    onStartWorkout: (routineId: String) -> Unit,
    onNavigateToRoutines: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToFriends: () -> Unit,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val routines by repository.allRoutines.collectAsState(initial = emptyList())
    val completedSessions by repository.completedSessions.collectAsState(initial = emptyList())

    // Selected routine for hero card
    var selectedRoutineId by remember { mutableStateOf<String?>(null) }
    val activeRoutine = routines.find { it.id == selectedRoutineId } ?: routines.firstOrNull()

    var showRoutinePickerSheet by remember { mutableStateOf(false) }
    var showThemeDialog by remember { mutableStateOf(false) }
    var showGeminiCoachSheet by remember { mutableStateOf(false) }

    // Metrics calculations from genuine database records
    val athleteStats = remember(completedSessions) {
        val cal = java.util.Calendar.getInstance().apply {
            firstDayOfWeek = java.util.Calendar.MONDAY
            set(java.util.Calendar.DAY_OF_WEEK, java.util.Calendar.MONDAY)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val startOfWeek = cal.timeInMillis
        val countThisWeek = completedSessions.count { it.startTimeMillis >= startOfWeek }

        val dayFormatter = java.text.SimpleDateFormat("yyyyMMdd", java.util.Locale.getDefault())
        val daysWithWorkouts = completedSessions.map { dayFormatter.format(java.util.Date(it.startTimeMillis)) }.toSet()

        var streak = 0
        val checkCal = java.util.Calendar.getInstance()
        val todayStr = dayFormatter.format(checkCal.time)
        if (!daysWithWorkouts.contains(todayStr)) {
            checkCal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        }
        while (daysWithWorkouts.contains(dayFormatter.format(checkCal.time))) {
            streak++
            checkCal.add(java.util.Calendar.DAY_OF_YEAR, -1)
        }

        val totalVol = completedSessions.sumOf { it.totalVolumeKg }
        val latest = completedSessions.maxByOrNull { it.startTimeMillis }
        val latestDateStr = latest?.let {
            java.text.SimpleDateFormat("MMM d, yyyy", java.util.Locale.getDefault()).format(java.util.Date(it.startTimeMillis))
        }

        com.example.data.ai.AthleteStats(
            streakDays = streak,
            weeklySessionsCount = countThisWeek,
            totalSessionsCount = completedSessions.size,
            totalVolumeKg = totalVol,
            latestWorkoutName = latest?.routineName,
            latestWorkoutDate = latestDateStr
        )
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AthleticBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp)
    ) {
        // 1. Refined Brand Header
        item {
            HomeHeader(
                onProfileClick = onNavigateToProfile,
                onFriendsClick = onNavigateToFriends,
                onThemeClick = { showThemeDialog = true }
            )
            Spacer(modifier = Modifier.height(20.dp))
        }

        // 2. Primary Workout Focal Point (Hero Card)
        item {
            if (activeRoutine != null) {
                HeroWorkoutSection(
                    routine = activeRoutine,
                    onStartClick = { onStartWorkout(activeRoutine.id) },
                    onChangeRoutineClick = { showRoutinePickerSheet = true }
                )
            }
            Spacer(modifier = Modifier.height(22.dp))
        }

        // 3. Compact Metrics & Streak Section
        item {
            CompactMetricsSection(
                streakDays = athleteStats.streakDays,
                weeklySessions = athleteStats.weeklySessionsCount,
                weeklyVolumeKg = athleteStats.totalVolumeKg
            )
            Spacer(modifier = Modifier.height(18.dp))
        }

        // 4. Weekly Activity Tracker (Mon-Sun glanceable pill bar)
        item {
            WeeklyActivityBar(currentDayIndex = 3)
            Spacer(modifier = Modifier.height(18.dp))
        }

        // 5. Gemini AI Coach Focal Point
        item {
            com.example.ui.components.GeminiCoachBanner(
                athleteStats = athleteStats,
                onOpenCoach = { showGeminiCoachSheet = true }
            )
            Spacer(modifier = Modifier.height(24.dp))
        }

        // 6. Training Section: Routine Shelf
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Training Plans",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Black
                    )
                )
                Text(
                    text = "View All (${routines.size})",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier
                        .clickable(onClick = onNavigateToRoutines)
                        .testTag("view_all_routines_button")
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(routines.take(4), key = { it.id }) { routine ->
            HomeRoutineRow(
                routine = routine,
                onStartClick = { onStartWorkout(routine.id) },
                onSelectClick = { selectedRoutineId = routine.id }
            )
            Spacer(modifier = Modifier.height(10.dp))
        }
    }

    // Routine Picker Bottom Sheet
    if (showRoutinePickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRoutinePickerSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = AthleticCardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Select Routine For Today",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(14.dp))
                routines.forEach { routine ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                selectedRoutineId = routine.id
                                showRoutinePickerSheet = false
                            },
                        highlight = (routine.id == activeRoutine?.id)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = routine.name,
                                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = routine.targetMuscles,
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                            if (routine.id == activeRoutine?.id) {
                                NeonBadge(text = "ACTIVE")
                            }
                        }
                    }
                }
            }
        }
    }

    // Theme Switcher Bottom Sheet
    if (showThemeDialog) {
        ModalBottomSheet(
            onDismissRequest = { showThemeDialog = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = AthleticCardSurface
        ) {
            Box(modifier = Modifier.padding(20.dp)) {
                ColorThemeSelectorCard()
            }
        }
    }

    // Gemini Coach Bottom Sheet
    if (showGeminiCoachSheet) {
        com.example.ui.components.GeminiCoachBottomSheet(
            athleteStats = athleteStats,
            onDismiss = { showGeminiCoachSheet = false }
        )
    }
}

@Composable
private fun HomeHeader(
    onProfileClick: () -> Unit,
    onFriendsClick: () -> Unit,
    onThemeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "GYMFACTOR",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    color = TextPrimary
                )
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = onThemeClick,
                modifier = Modifier.testTag("home_theme_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Palette,
                    contentDescription = "Theme palette",
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onFriendsClick,
                modifier = Modifier.testTag("home_friends_button")
            ) {
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = "Friends",
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier.testTag("home_profile_button")
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(AthleticCardSurfaceElevated)
                        .border(1.dp, GlassBorder, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Profile",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroWorkoutSection(
    routine: WorkoutRoutineEntity,
    onStartClick: () -> Unit,
    onChangeRoutineClick: () -> Unit
) {
    val exerciseCount = routine.exerciseIdsJson.split(",").filter { it.isNotBlank() }.size

    HeroGlassCard(
        modifier = Modifier.fillMaxWidth(),
        accentColor = MaterialTheme.colorScheme.primary
    ) {
        Column(
            modifier = Modifier.padding(22.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    NeonBadge(text = "TODAY'S WORKOUT")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "${routine.estimatedMinutes} MIN",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }

                Text(
                    text = "Change",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.SemiBold
                    ),
                    modifier = Modifier
                        .clickable(onClick = onChangeRoutineClick)
                        .testTag("hero_change_routine_button")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = routine.name,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Black
                )
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "$exerciseCount exercises • ${routine.targetMuscles}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextSecondary
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            AthleticPrimaryButton(
                text = "START WORKOUT",
                icon = Icons.Default.PlayArrow,
                onClick = onStartClick,
                modifier = Modifier.fillMaxWidth(),
                testTag = "hero_start_workout_button"
            )
        }
    }
}

@Composable
private fun CompactMetricsSection(
    streakDays: Int,
    weeklySessions: Int,
    weeklyVolumeKg: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Streak Metric
        GlassCard(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = PrGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Streak",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$streakDays",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Black
                        )
                    )
                    Text(
                        text = " days",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                    )
                }
            }
        }

        // Sessions Metric
        GlassCard(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Sessions",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "$weeklySessions",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Black
                        )
                    )
                    Text(
                        text = " / 5 target",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextSecondary,
                            fontWeight = FontWeight.SemiBold
                        ),
                        modifier = Modifier.padding(bottom = 4.dp, start = 2.dp)
                    )
                }
            }
        }

        // Volume Metric
        GlassCard(
            modifier = Modifier.weight(1f),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Volume",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "${(weeklyVolumeKg / 1000).toInt()}k",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Black
                    )
                )
            }
        }
    }
}

@Composable
private fun WeeklyActivityBar(currentDayIndex: Int) {
    val days = listOf("M", "T", "W", "T", "F", "S", "S")

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Weekly Activity",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    text = "4 Completed",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                days.forEachIndexed { index, day ->
                    val isDone = index < currentDayIndex
                    val isToday = index == currentDayIndex

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(
                                    when {
                                        isDone -> MaterialTheme.colorScheme.primary
                                        isToday -> MaterialTheme.colorScheme.primaryContainer
                                        else -> AthleticCardSurfaceElevated
                                    }
                                )
                                .border(
                                    width = if (isToday) 2.dp else 1.dp,
                                    color = if (isToday) MaterialTheme.colorScheme.primary else GlassBorderSubtle,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = day,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = when {
                                        isDone -> Color.Black
                                        isToday -> MaterialTheme.colorScheme.primary
                                        else -> TextMuted
                                    },
                                    fontWeight = FontWeight.Black
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeRoutineRow(
    routine: WorkoutRoutineEntity,
    onStartClick: () -> Unit,
    onSelectClick: () -> Unit
) {
    val exerciseCount = routine.exerciseIdsJson.split(",").filter { it.isNotBlank() }.size

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelectClick),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = routine.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "$exerciseCount exercises • ${routine.targetMuscles}",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }

            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clickable(onClick = onStartClick)
                    .testTag("routine_quick_start_${routine.id}"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Start",
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
