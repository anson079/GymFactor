package com.example.ui.screens.home

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ai.AthleteStats
import com.example.data.local.UserProfileManager
import com.example.data.local.WeightUnit
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.FloatingCoachOrbButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroGlassCard
import com.example.ui.theme.LocalGymThemeState
import com.example.ui.components.HolographicCoachOrb
import com.example.ui.theme.BrightCyanAccent
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.ElectricLimeContainer
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.GlassSurfaceSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    repository: GymRepository,
    onStartWorkout: (routineId: String?) -> Unit,
    onNavigateToRoutines: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToFriends: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToNotes: () -> Unit,
    onOpenCoach: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userProfileManager = remember { UserProfileManager.getInstance(context) }
    val userProfile by userProfileManager.userProfile.collectAsState()

    val routines by repository.allRoutines.collectAsState(initial = emptyList())
    val completedSessions by repository.completedSessions.collectAsState(initial = emptyList())

    val athleteStats = remember(completedSessions) {
        AthleteStats.compute(completedSessions)
    }

    var selectedTodayRoutineId by remember { mutableStateOf<String?>(null) }
    var showChangeRoutineSheet by remember { mutableStateOf(false) }

    // Featured Routine: user-selected or default (prioritize Leg Day if present, or first routine)
    val featuredRoutine = remember(routines, selectedTodayRoutineId) {
        if (selectedTodayRoutineId != null) {
            routines.find { it.id == selectedTodayRoutineId }
        } else {
            routines.find { it.name.contains("Leg", ignoreCase = true) }
                ?: routines.firstOrNull()
        }
    }

    // Determine today's day of week and completed weekdays for the Weekly Activity strip (Monday = 0 ... Sunday = 6)
    val todayDayIndex = remember {
        dayOfWeekMonToSunIndex(System.currentTimeMillis())
    }
    val weeklySessionsMonToSun = remember(completedSessions) {
        computeWeeklyCompletedSessionsMonToSun(completedSessions)
    }
    val weeklyCompletedWeekdayIndices = remember(weeklySessionsMonToSun) {
        computeWeeklyCompletedWeekdayIndices(weeklySessionsMonToSun)
    }

    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 110.dp)
        ) {
            // 1. Top Bar: Glowing Lime Dot + GYMFACTOR Wordmark + Action Icons + Profile
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Left Brand Wordmark
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.testTag("brand_wordmark")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .drawBehind {
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                ElectricLime,
                                                ElectricLime.copy(alpha = 0.35f),
                                                Color.Transparent
                                            )
                                        ),
                                        radius = 12.dp.toPx()
                                    )
                                    drawCircle(color = ElectricLime)
                                }
                        )
                        Spacer(modifier = Modifier.width(9.dp))
                        Text(
                            text = "GYMFACTOR",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.4.sp,
                            fontSize = 19.sp
                        )
                    }

                    // Right Actions: Notes, Palette, Friends, Profile
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        // Gym Notes icon
                        IconButton(
                            onClick = onNavigateToNotes,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("home_top_notes_btn")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Assignment,
                                contentDescription = "Gym Notes",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Theme / Settings icon
                        IconButton(
                            onClick = onNavigateToSettings,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("home_top_theme_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Palette,
                                contentDescription = "Theme & Settings",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Friends / Social icon
                        IconButton(
                            onClick = onNavigateToFriends,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("home_top_friends_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Group,
                                contentDescription = "Friends",
                                tint = TextSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        // Profile Avatar (Upright, circular with lime border)
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(GlassSurfaceElevated)
                                .border(1.5.dp, MaterialTheme.colorScheme.primary, CircleShape)
                                .clickable(onClick = onNavigateToProfile)
                                .testTag("home_profile_avatar_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            val avatarBitmap = remember(userProfile.avatarPath) {
                                userProfile.avatarPath?.let { path ->
                                    val file = File(path)
                                    if (file.exists()) BitmapFactory.decodeFile(path)?.asImageBitmap() else null
                                }
                            }

                            if (avatarBitmap != null) {
                                Image(
                                    bitmap = avatarBitmap,
                                    contentDescription = "Profile",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = "Profile",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Featured Today's Workout Section (Main Visual Anchor)
            item {
                HeroGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("today_workout_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Top row: Badge, Duration, Change Action
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(ElectricLimeContainer)
                                    .border(1.dp, ElectricLime.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 9.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "TODAY'S WORKOUT",
                                    color = ElectricLime,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 0.6.sp,
                                    fontSize = 11.sp
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            Text(
                                text = "${featuredRoutine?.estimatedMinutes ?: 50} MIN",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )

                            Spacer(modifier = Modifier.weight(1f))

                            Text(
                                text = "Change",
                                style = MaterialTheme.typography.labelMedium,
                                color = TextSecondary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .clickable { showChangeRoutineSheet = true }
                                    .padding(4.dp)
                                    .testTag("change_routine_btn")
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // Workout Title
                        Text(
                            text = featuredRoutine?.name ?: "Leg Day — Quad & Glute Overload",
                            style = MaterialTheme.typography.headlineMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Black,
                            fontSize = 22.sp,
                            lineHeight = 28.sp
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        // Target Muscles / Exercise count
                        val exerciseCount = featuredRoutine?.exerciseIdsJson?.split(",")?.count { it.isNotBlank() } ?: 5
                        Text(
                            text = "$exerciseCount exercises • ${featuredRoutine?.targetMuscles ?: "Legs, Core"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            fontSize = 13.sp
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        // Prominent Luminous START WORKOUT Button
                        AthleticPrimaryButton(
                            text = "START WORKOUT",
                            icon = Icons.Default.PlayArrow,
                            onClick = { onStartWorkout(featuredRoutine?.id) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "start_featured_workout_button"
                        )
                    }
                }
            }

            // 3. Three Statistics Cards Row (Streak, Sessions, Volume)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Card 1: Streak
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_streak"),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = GlassSurface
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.LocalFireDepartment,
                                    contentDescription = "Streak",
                                    tint = Color(0xFFFF9500),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Streak",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${athleteStats.streakDays}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 22.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "days",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    // Card 2: Sessions
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_sessions"),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = GlassSurface
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = "Sessions",
                                    tint = ElectricLime,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Sessions",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "${athleteStats.totalSessionsCount}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 22.sp
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "/ 5 target",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    // Card 3: Volume
                    GlassCard(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("stat_card_volume"),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = GlassSurface
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.ShowChart,
                                    contentDescription = "Volume",
                                    tint = BrightCyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Volume",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            val themeState = LocalGymThemeState.current
                            val rawVolume = if (themeState.weightUnit == WeightUnit.KG) {
                                if (athleteStats.totalVolumeKg > 0.0) athleteStats.totalVolumeKg
                                else WeightUnit.lbsToKg(completedSessions.sumOf { it.totalVolumeLbs })
                            } else {
                                val totalLbs = completedSessions.sumOf {
                                    if (it.totalVolumeLbs > 0.0) it.totalVolumeLbs else WeightUnit.kgToLbs(it.totalVolumeKg)
                                }
                                totalLbs
                            }
                            val volumeText = if (rawVolume <= 0.0) {
                                "0k"
                            } else {
                                String.format(Locale.US, "%.1fk", rawVolume / 1000.0)
                            }
                            Text(
                                text = volumeText,
                                style = MaterialTheme.typography.titleLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Black,
                                fontSize = 22.sp
                            )
                        }
                    }
                }
            }

            // 4. Weekly Activity Strip
            item {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("weekly_activity_card"),
                    shape = RoundedCornerShape(18.dp),
                    backgroundColor = GlassSurface
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        // Header: Weekly Activity + 0 Completed
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Weekly Activity",
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${weeklySessionsMonToSun.size} Completed",
                                style = MaterialTheme.typography.labelMedium,
                                color = ElectricLime,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 7 Day Circles: M, T, W, T, F, S, S
                        val dayLabels = listOf("M", "T", "W", "T", "F", "S", "S")
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            dayLabels.forEachIndexed { index, label ->
                                val isToday = index == todayDayIndex
                                val isCompleted = index in weeklyCompletedWeekdayIndices

                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                isCompleted -> ElectricLime.copy(alpha = 0.25f)
                                                isToday -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                                else -> GlassSurfaceSubtle
                                            }
                                        )
                                        .border(
                                            width = if (isToday) 2.dp else 1.dp,
                                            color = when {
                                                isToday -> MaterialTheme.colorScheme.primary
                                                isCompleted -> ElectricLime.copy(alpha = 0.5f)
                                                else -> GlassBorderSubtle
                                            },
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isToday || isCompleted) MaterialTheme.colorScheme.primary else TextMuted,
                                        fontWeight = if (isToday || isCompleted) FontWeight.Black else FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Training Plans Section Header
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Training Plans",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )
                    Text(
                        text = "View All (${routines.size})",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable(onClick = onNavigateToRoutines)
                            .padding(4.dp)
                            .testTag("home_view_all_routines")
                    )
                }
            }

            // Training Plans Routine Items (Showing 3-4 top routines)
            val displayedRoutines = routines.take(4)
            items(displayedRoutines) { routine ->
                HomeRoutineRow(
                    routine = routine,
                    onStart = { onStartWorkout(routine.id) }
                )
            }
        }

        // Floating Gemini Coach Crystal Orb on the bottom-right above bottom nav
        FloatingCoachOrbButton(
            onClick = onOpenCoach,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 20.dp, bottom = 82.dp)
        )
    }

    // Modal Sheet to change today's featured workout routine
    if (showChangeRoutineSheet) {
        ModalBottomSheet(
            onDismissRequest = { showChangeRoutineSheet = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = GlassSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Select Today's Workout",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(14.dp))

                routines.forEach { routine ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        shape = RoundedCornerShape(14.dp),
                        backgroundColor = if (routine.id == featuredRoutine?.id) ElectricLimeContainer else GlassSurface,
                        borderColor = if (routine.id == featuredRoutine?.id) ElectricLime else GlassBorderSubtle,
                        onClick = {
                            selectedTodayRoutineId = routine.id
                            showChangeRoutineSheet = false
                        }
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
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${routine.targetMuscles} • ${routine.estimatedMinutes} min",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            if (routine.id == featuredRoutine?.id) {
                                Text("Selected", color = ElectricLime, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(30.dp))
            }
        }
    }
}

@Composable
fun HomeRoutineRow(
    routine: WorkoutRoutineEntity,
    onStart: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        backgroundColor = GlassSurface,
        borderColor = GlassBorderSubtle,
        onClick = onStart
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
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = "${routine.targetMuscles} • ~${routine.estimatedMinutes} min",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 12.sp
                )
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                    .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Start Routine",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

internal fun dayOfWeekMonToSunIndex(timeMillis: Long): Int {
    val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
    return when (cal.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> 0
        Calendar.TUESDAY -> 1
        Calendar.WEDNESDAY -> 2
        Calendar.THURSDAY -> 3
        Calendar.FRIDAY -> 4
        Calendar.SATURDAY -> 5
        Calendar.SUNDAY -> 6
        else -> 0
    }
}

internal fun computeWeeklyCompletedSessionsMonToSun(
    sessions: List<com.example.data.local.entity.WorkoutSessionEntity>,
    nowMillis: Long = System.currentTimeMillis()
): List<com.example.data.local.entity.WorkoutSessionEntity> {
    val todayIdx = dayOfWeekMonToSunIndex(nowMillis)
    val startOfWeekCal = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
        add(Calendar.DAY_OF_YEAR, -todayIdx)
    }
    val startOfWeekMillis = startOfWeekCal.timeInMillis
    val endOfWeekMillis = Calendar.getInstance().apply {
        timeInMillis = startOfWeekMillis
        add(Calendar.DAY_OF_YEAR, 7)
    }.timeInMillis

    return sessions.filter { s ->
        if (!s.isCompleted) return@filter false
        val ts = if (s.dateEpochMillis > 0L) s.dateEpochMillis else s.startTimeMillis
        ts >= startOfWeekMillis && ts < endOfWeekMillis
    }
}

internal fun computeWeeklyCompletedWeekdayIndices(
    weeklySessions: List<com.example.data.local.entity.WorkoutSessionEntity>
): Set<Int> {
    return weeklySessions
        .filter { it.isCompleted }
        .map { s ->
            val ts = if (s.dateEpochMillis > 0L) s.dateEpochMillis else s.startTimeMillis
            dayOfWeekMonToSunIndex(ts)
        }
        .toSet()
}

