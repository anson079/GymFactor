package com.example.ui.screens.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WeightUnit
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.GlassCard
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.LocalGymThemeState
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Modes of history viewing: Calendar-centric day-by-day exploration or full chronological list.
 */
enum class HistoryViewMode {
    CALENDAR,
    ALL_LOGS
}

@Composable
fun HistoryScreen(
    repository: GymRepository,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val completedSessions by repository.completedSessions.collectAsState(initial = emptyList())
    val themeState = LocalGymThemeState.current

    var viewMode by remember { mutableStateOf(HistoryViewMode.CALENDAR) }

    // Calendar state: defaults to current local date
    val todayCal = remember { Calendar.getInstance() }
    val todayYear = remember { todayCal.get(Calendar.YEAR) }
    val todayMonth = remember { todayCal.get(Calendar.MONTH) }
    val todayDay = remember { todayCal.get(Calendar.DAY_OF_MONTH) }

    var displayedYear by remember { mutableIntStateOf(todayYear) }
    var displayedMonth by remember { mutableIntStateOf(todayMonth) }

    var selectedYear by remember { mutableIntStateOf(todayYear) }
    var selectedMonth by remember { mutableIntStateOf(todayMonth) }
    var selectedDay by remember { mutableIntStateOf(todayDay) }

    // Group real completed sessions by local date key "$year-$month-$dayOfMonth"
    val sessionsByDateKey = remember(completedSessions) {
        val map = mutableMapOf<String, MutableList<WorkoutSessionEntity>>()
        val cal = Calendar.getInstance()
        completedSessions.forEach { session ->
            val ts = if (session.dateEpochMillis > 0L) session.dateEpochMillis else session.startTimeMillis
            cal.timeInMillis = ts
            val key = "${cal.get(Calendar.YEAR)}-${cal.get(Calendar.MONTH)}-${cal.get(Calendar.DAY_OF_MONTH)}"
            map.getOrPut(key) { mutableListOf() }.add(session)
        }
        map
    }

    // Sessions for currently selected date
    val selectedDateKey = "$selectedYear-$selectedMonth-$selectedDay"
    val selectedDateSessions = remember(sessionsByDateKey, selectedDateKey) {
        sessionsByDateKey[selectedDateKey] ?: emptyList()
    }

    // Formatted selected date header
    val selectedDateFormatted = remember(selectedYear, selectedMonth, selectedDay) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth)
            set(Calendar.DAY_OF_MONTH, selectedDay)
        }
        val isToday = (selectedYear == todayYear && selectedMonth == todayMonth && selectedDay == todayDay)
        val dateText = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(cal.time)
        if (isToday) "Today • $dateText" else dateText
    }

    // Monthly activity metrics for displayed month
    val monthlySessions = remember(completedSessions, displayedYear, displayedMonth) {
        val cal = Calendar.getInstance()
        completedSessions.filter { session ->
            val ts = if (session.dateEpochMillis > 0L) session.dateEpochMillis else session.startTimeMillis
            cal.timeInMillis = ts
            cal.get(Calendar.YEAR) == displayedYear && cal.get(Calendar.MONTH) == displayedMonth
        }
    }
    val monthlyWorkoutsCount = monthlySessions.size
    val monthlyDurationSeconds = remember(monthlySessions) {
        monthlySessions.sumOf { it.durationSeconds }
    }
    val monthlyVolumeDisplay = remember(monthlySessions, themeState.weightUnit) {
        monthlySessions.sumOf { s ->
            if (themeState.weightUnit == WeightUnit.KG) {
                if (s.totalVolumeKg > 0.0) s.totalVolumeKg else WeightUnit.lbsToKg(s.totalVolumeLbs)
            } else {
                if (s.totalVolumeLbs > 0.0) s.totalVolumeLbs else WeightUnit.kgToLbs(s.totalVolumeKg)
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Workout History",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${completedSessions.size} logged sessions",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }
        }

        // Segmented Liquid Glass View Selector (Calendar vs All Logs)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(GlassSurface)
                .border(1.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                .padding(4.dp)
                .testTag("history_view_mode_toggle"),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HistoryViewModeTab(
                text = "Calendar",
                icon = Icons.Default.CalendarMonth,
                isSelected = viewMode == HistoryViewMode.CALENDAR,
                onClick = { viewMode = HistoryViewMode.CALENDAR },
                modifier = Modifier.weight(1f),
                testTag = "history_tab_calendar"
            )
            HistoryViewModeTab(
                text = "All Logs (${completedSessions.size})",
                icon = Icons.Default.FormatListBulleted,
                isSelected = viewMode == HistoryViewMode.ALL_LOGS,
                onClick = { viewMode = HistoryViewMode.ALL_LOGS },
                modifier = Modifier.weight(1f),
                testTag = "history_tab_all_logs"
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        when (viewMode) {
            HistoryViewMode.CALENDAR -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    contentPadding = PaddingValues(bottom = 110.dp)
                ) {
                    // 1. Monthly Workout Calendar Card
                    item {
                        WorkoutHistoryCalendarView(
                            displayedYear = displayedYear,
                            displayedMonth = displayedMonth,
                            selectedYear = selectedYear,
                            selectedMonth = selectedMonth,
                            selectedDay = selectedDay,
                            sessionsByDateKey = sessionsByDateKey,
                            onPreviousMonth = {
                                if (displayedMonth == 0) {
                                    displayedMonth = 11
                                    displayedYear -= 1
                                } else {
                                    displayedMonth -= 1
                                }
                            },
                            onNextMonth = {
                                if (displayedMonth == 11) {
                                    displayedMonth = 0
                                    displayedYear += 1
                                } else {
                                    displayedMonth += 1
                                }
                            },
                            onSelectDate = { y, m, d ->
                                selectedYear = y
                                selectedMonth = m
                                selectedDay = d
                                if (m != displayedMonth || y != displayedYear) {
                                    displayedYear = y
                                    displayedMonth = m
                                }
                            },
                            onJumpToToday = {
                                val now = Calendar.getInstance()
                                displayedYear = now.get(Calendar.YEAR)
                                displayedMonth = now.get(Calendar.MONTH)
                                selectedYear = displayedYear
                                selectedMonth = displayedMonth
                                selectedDay = now.get(Calendar.DAY_OF_MONTH)
                            },
                            monthlyWorkoutsCount = monthlyWorkoutsCount,
                            monthlyDurationSeconds = monthlyDurationSeconds,
                            monthlyVolumeDisplay = monthlyVolumeDisplay,
                            weightUnit = themeState.weightUnit
                        )
                    }

                    // 2. Selected Date Header & Workouts Count Badge
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedDateFormatted,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )

                            if (selectedDateSessions.isNotEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f))
                                        .border(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                                            RoundedCornerShape(8.dp)
                                        )
                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "${selectedDateSessions.size} ${if (selectedDateSessions.size == 1) "workout" else "workouts"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // 3. Workouts on Selected Date (or Rest Day Empty State)
                    if (selectedDateSessions.isEmpty()) {
                        item {
                            GlassCard(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("calendar_rest_day_card"),
                                shape = RoundedCornerShape(18.dp),
                                backgroundColor = GlassSurface,
                                borderColor = GlassBorderSubtle
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 24.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EventBusy,
                                        contentDescription = null,
                                        tint = TextMuted,
                                        modifier = Modifier.size(36.dp)
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Rest Day",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "No completed workouts logged on this date.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(selectedDateSessions) { session ->
                            HistorySessionItem(
                                session = session,
                                repository = repository,
                                onDeleteSession = {
                                    coroutineScope.launch {
                                        repository.deleteSession(session.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }

            HistoryViewMode.ALL_LOGS -> {
                if (completedSessions.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No Workouts Logged Yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Complete a workout session to see real weight, rep, and volume history.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 110.dp)
                    ) {
                        items(completedSessions) { session ->
                            HistorySessionItem(
                                session = session,
                                repository = repository,
                                onDeleteSession = {
                                    coroutineScope.launch {
                                        repository.deleteSession(session.id)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Segmented Glass Tab Item
 */
@Composable
private fun HistoryViewModeTab(
    text: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .then(
                if (isSelected) {
                    Modifier
                        .background(GlassSurfaceElevated)
                        .border(1.dp, ElectricLime.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                } else {
                    Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 8.dp, horizontal = 12.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) ElectricLime else TextMuted,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelMedium,
                color = if (isSelected) TextPrimary else TextMuted,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
fun HistorySessionItem(
    session: WorkoutSessionEntity,
    repository: GymRepository,
    onDeleteSession: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val sets by repository.getSetsForSession(session.id).collectAsState(initial = emptyList())

    val dateFormat = remember { SimpleDateFormat("EEE, MMM d • h:mm a", Locale.getDefault()) }
    val dateStr = remember(session.dateEpochMillis) { dateFormat.format(Date(session.dateEpochMillis)) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expanded = !expanded }
            .testTag("history_session_${session.id}"),
        shape = RoundedCornerShape(18.dp),
        backgroundColor = GlassSurface,
        borderColor = GlassBorderSubtle
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = session.routineName,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDeleteSession) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete session",
                            tint = DangerRed.copy(alpha = 0.7f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle sets",
                        tint = TextMuted,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Metrics Row
            val themeState = LocalGymThemeState.current
            val displayVolume = if (themeState.weightUnit == WeightUnit.KG) {
                if (session.totalVolumeKg > 0.0) session.totalVolumeKg else WeightUnit.lbsToKg(session.totalVolumeLbs)
            } else {
                if (session.totalVolumeLbs > 0.0) session.totalVolumeLbs else WeightUnit.kgToLbs(session.totalVolumeKg)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                MetricItem(label = "TIME", value = formatDuration(session.durationSeconds))
                MetricItem(label = "VOLUME", value = "${"%.1f".format(displayVolume)} ${themeState.weightUnit.shortLabel}")
                MetricItem(label = "SETS", value = "${session.completedSetsCount}")
            }

            // Expanded Sets Breakdown
            AnimatedVisibility(visible = expanded) {
                Column(modifier = Modifier.padding(top = 14.dp)) {
                    Text(
                        text = "Logged Sets Breakdown",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    val groupedByExercise = sets.groupBy { it.exerciseName }
                    groupedByExercise.forEach { (exerciseName, exSets) ->
                        Text(
                            text = exerciseName,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        exSets.forEach { setItem ->
                            val displayWeight = if (themeState.weightUnit == WeightUnit.KG) {
                                if (setItem.weightKg > 0.0) setItem.weightKg else WeightUnit.lbsToKg(setItem.weightLbs)
                            } else {
                                if (setItem.weightLbs > 0.0) setItem.weightLbs else WeightUnit.kgToLbs(setItem.weightKg)
                            }
                            val weightStr = WeightUnit.formatWeight(displayWeight)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp, horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Set ${setItem.setOrder}:",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                                Text(
                                    text = "$weightStr ${themeState.weightUnit.shortLabel} × ${setItem.reps} reps",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricItem(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted, fontSize = 9.sp)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
    }
}

private fun formatDuration(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "${mins}m ${secs}s"
}
