package com.example.ui.screens.history

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AthleticBackground
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.AthleticCardSurfaceElevated
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderHighlight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.PrGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
    repository: GymRepository,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val allSessions by repository.completedSessions.collectAsState(initial = emptyList())

    // Calendar state
    val todayCal = remember { Calendar.getInstance() }
    val todayYear = remember { todayCal.get(Calendar.YEAR) }
    val todayMonth = remember { todayCal.get(Calendar.MONTH) }
    val todayDay = remember { todayCal.get(Calendar.DAY_OF_MONTH) }

    var displayedYear by remember { mutableIntStateOf(todayYear) }
    var displayedMonth by remember { mutableIntStateOf(todayMonth) }

    var selectedYear by remember { mutableIntStateOf(todayYear) }
    var selectedMonth by remember { mutableIntStateOf(todayMonth) }
    var selectedDay by remember { mutableIntStateOf(todayDay) }

    // Toggle between "Selected Date" and "All Workouts"
    var showAllWorkouts by remember { mutableStateOf(false) }

    // Compute month start and end millis for reactive range query
    val (startOfMonthMillis, endOfMonthMillis) = remember(displayedYear, displayedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        cal.set(Calendar.DAY_OF_MONTH, maxDay)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val end = cal.timeInMillis
        Pair(start, end)
    }

    val monthSessions by repository.getSessionsInRange(startOfMonthMillis, endOfMonthMillis)
        .collectAsState(initial = emptyList())

    // Set of day numbers in displayed month that contain completed workouts
    val workoutDaysInDisplayedMonth = remember(monthSessions) {
        val days = mutableSetOf<Int>()
        val cal = Calendar.getInstance()
        monthSessions.forEach { session ->
            cal.timeInMillis = session.startTimeMillis
            days.add(cal.get(Calendar.DAY_OF_MONTH))
        }
        days
    }

    // Workouts on the selected date
    val selectedDateWorkouts = remember(allSessions, selectedYear, selectedMonth, selectedDay) {
        val cal = Calendar.getInstance()
        allSessions.filter { session ->
            cal.timeInMillis = session.startTimeMillis
            cal.get(Calendar.YEAR) == selectedYear &&
                cal.get(Calendar.MONTH) == selectedMonth &&
                cal.get(Calendar.DAY_OF_MONTH) == selectedDay
        }
    }

    // Selected date formatted title
    val selectedDateFormatted = remember(selectedYear, selectedMonth, selectedDay) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, selectedYear)
            set(Calendar.MONTH, selectedMonth)
            set(Calendar.DAY_OF_MONTH, selectedDay)
        }
        val isToday = (selectedYear == todayYear && selectedMonth == todayMonth && selectedDay == todayDay)
        val dayNameFormat = SimpleDateFormat("EEEE, MMM d", Locale.getDefault())
        val dateStr = dayNameFormat.format(cal.time)
        if (isToday) "Today • $dateStr" else dateStr
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AthleticBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. History Screen Header
        item {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Workout History",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Black
                            )
                        )
                        Text(
                            text = "${allSessions.size} total sessions recorded",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                        )
                    }

                    if (monthSessions.isNotEmpty()) {
                        NeonBadge(text = "${monthSessions.size} THIS MONTH")
                    }
                }
            }
        }

        // 2. Interactive Workout Calendar Card
        item {
            WorkoutCalendarCard(
                displayedYear = displayedYear,
                displayedMonth = displayedMonth,
                selectedYear = selectedYear,
                selectedMonth = selectedMonth,
                selectedDay = selectedDay,
                todayYear = todayYear,
                todayMonth = todayMonth,
                todayDay = todayDay,
                workoutDays = workoutDaysInDisplayedMonth,
                onPreviousMonth = {
                    if (displayedMonth == 0) {
                        displayedMonth = 11
                        displayedYear--
                    } else {
                        displayedMonth--
                    }
                },
                onNextMonth = {
                    if (displayedMonth == 11) {
                        displayedMonth = 0
                        displayedYear++
                    } else {
                        displayedMonth++
                    }
                },
                onJumpToToday = {
                    displayedYear = todayYear
                    displayedMonth = todayMonth
                    selectedYear = todayYear
                    selectedMonth = todayMonth
                    selectedDay = todayDay
                },
                onSelectDate = { day ->
                    selectedYear = displayedYear
                    selectedMonth = displayedMonth
                    selectedDay = day
                    showAllWorkouts = false
                }
            )
        }

        // 3. View Mode Switcher: "Selected Date" vs "All History"
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HistoryViewChip(
                        label = "Selected Date (${selectedDateWorkouts.size})",
                        isSelected = !showAllWorkouts,
                        onClick = { showAllWorkouts = false }
                    )
                    HistoryViewChip(
                        label = "All Workouts (${allSessions.size})",
                        isSelected = showAllWorkouts,
                        onClick = { showAllWorkouts = true }
                    )
                }

                if (!showAllWorkouts && (selectedYear != todayYear || selectedMonth != todayMonth || selectedDay != todayDay)) {
                    Text(
                        text = "Reset to Today",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                displayedYear = todayYear
                                displayedMonth = todayMonth
                                selectedYear = todayYear
                                selectedMonth = todayMonth
                                selectedDay = todayDay
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // 4. Header for the current list view
        item {
            if (!showAllWorkouts) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = selectedDateFormatted,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    if (selectedDateWorkouts.isNotEmpty()) {
                        Text(
                            text = "${selectedDateWorkouts.size} logged",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextMuted,
                                fontWeight = FontWeight.SemiBold
                            )
                        )
                    }
                }
            } else {
                Text(
                    text = "Complete Chronological History",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }

        // 5. Workouts List (either selected date workouts or all workouts)
        val displayList = if (showAllWorkouts) allSessions else selectedDateWorkouts

        if (displayList.isEmpty()) {
            item {
                CalendarEmptyState(
                    isDateFilter = !showAllWorkouts,
                    dateLabel = selectedDateFormatted,
                    onViewAllClick = { showAllWorkouts = true }
                )
            }
        } else {
            items(displayList, key = { it.id }) { session ->
                HistorySessionCard(
                    session = session,
                    repository = repository,
                    onDelete = {
                        coroutineScope.launch {
                            repository.deleteSession(session.id)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun WorkoutCalendarCard(
    displayedYear: Int,
    displayedMonth: Int,
    selectedYear: Int,
    selectedMonth: Int,
    selectedDay: Int,
    todayYear: Int,
    todayMonth: Int,
    todayDay: Int,
    workoutDays: Set<Int>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (Int) -> Unit
) {
    val monthTitle = remember(displayedYear, displayedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val format = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
        format.format(cal.time)
    }

    val daysInMonthData = remember(displayedYear, displayedMonth) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val firstDayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
        // Convert so Monday = 0, Sunday = 6
        val leadingBlanks = (firstDayOfWeek - Calendar.MONDAY + 7) % 7
        Pair(maxDays, leadingBlanks)
    }

    val maxDays = daysInMonthData.first
    val leadingBlanks = daysInMonthData.second
    val dayNames = listOf("M", "T", "W", "T", "F", "S", "S")

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("workout_calendar_card"),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Month navigation header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Text(
                        text = "${workoutDays.size} active workout days",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Today button
                    val isCurrentlyViewingTodayMonth = (displayedYear == todayYear && displayedMonth == todayMonth)
                    if (!isCurrentlyViewingTodayMonth) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f))
                                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                .clickable(onClick = onJumpToToday)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    // Month left/right buttons
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AthleticCardSurface)
                            .testTag("calendar_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous Month",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(CircleShape)
                            .background(AthleticCardSurface)
                            .testTag("calendar_next_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Next Month",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Day of week labels (M, T, W, T, F, S, S)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                dayNames.forEach { dayName ->
                    Text(
                        text = dayName,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextMuted,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        ),
                        modifier = Modifier.width(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar days grid: 7 items per row
            val totalCells = leadingBlanks + maxDays
            val rowCount = (totalCells + 6) / 7

            for (rowIndex in 0 until rowCount) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    for (colIndex in 0 until 7) {
                        val cellIndex = rowIndex * 7 + colIndex
                        if (cellIndex < leadingBlanks || cellIndex >= totalCells) {
                            // Blank cell
                            Spacer(modifier = Modifier.width(36.dp))
                        } else {
                            val dayNumber = cellIndex - leadingBlanks + 1
                            val isSelected = (displayedYear == selectedYear && displayedMonth == selectedMonth && dayNumber == selectedDay)
                            val isToday = (displayedYear == todayYear && displayedMonth == todayMonth && dayNumber == todayDay)
                            val hasWorkout = workoutDays.contains(dayNumber)

                            CalendarDayCell(
                                dayNumber = dayNumber,
                                isSelected = isSelected,
                                isToday = isToday,
                                hasWorkout = hasWorkout,
                                onClick = { onSelectDate(dayNumber) }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Calendar Legend
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Workout Completed",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                )

                Spacer(modifier = Modifier.width(18.dp))

                Box(
                    modifier = Modifier
                        .size(12.dp)
                        .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Today",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 10.sp)
                )
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    dayNumber: Int,
    isSelected: Boolean,
    isToday: Boolean,
    hasWorkout: Boolean,
    onClick: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    val cellBackground = when {
        isSelected -> primaryColor.copy(alpha = 0.22f)
        else -> Color.Transparent
    }

    val cellBorderModifier = when {
        isSelected -> Modifier.border(1.5.dp, primaryColor, RoundedCornerShape(10.dp))
        isToday -> Modifier.border(1.dp, TextPrimary.copy(alpha = 0.4f), RoundedCornerShape(10.dp))
        else -> Modifier
    }

    val textColor = when {
        isSelected -> primaryColor
        isToday -> TextPrimary
        hasWorkout -> TextPrimary
        else -> TextSecondary
    }

    val fontWeight = when {
        isSelected || isToday -> FontWeight.Bold
        hasWorkout -> FontWeight.SemiBold
        else -> FontWeight.Normal
    }

    Column(
        modifier = Modifier
            .size(36.dp, 44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(cellBackground)
            .then(cellBorderModifier)
            .clickable(onClick = onClick)
            .testTag("calendar_day_$dayNumber"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "$dayNumber",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = textColor,
                fontWeight = fontWeight,
                fontSize = 13.sp
            )
        )

        // Subtle indicator for completed workout
        Spacer(modifier = Modifier.height(3.dp))
        if (hasWorkout) {
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .clip(CircleShape)
                    .background(if (isSelected) primaryColor else primaryColor.copy(alpha = 0.9f))
            )
        } else {
            Spacer(modifier = Modifier.size(5.dp))
        }
    }
}

@Composable
private fun HistoryViewChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(if (isSelected) primaryColor.copy(alpha = 0.16f) else AthleticCardSurface)
            .border(
                1.dp,
                if (isSelected) primaryColor.copy(alpha = 0.6f) else GlassBorderSubtle,
                RoundedCornerShape(14.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                color = if (isSelected) primaryColor else TextMuted,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        )
    }
}

@Composable
private fun CalendarEmptyState(
    isDateFilter: Boolean,
    dateLabel: String,
    onViewAllClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(AthleticCardSurfaceElevated)
                    .border(1.dp, GlassBorderSubtle, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = if (isDateFilter) "No Workouts on $dateLabel" else "No Workouts Logged Yet",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = if (isDateFilter)
                    "Select another date with a green dot (•) or complete a training session today to record activity."
                else
                    "Start a workout from the Home screen or training plans to see your history logged here.",
                style = MaterialTheme.typography.bodySmall.copy(
                    color = TextMuted,
                    textAlign = TextAlign.Center
                ),
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            if (isDateFilter) {
                Spacer(modifier = Modifier.height(16.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .clickable(onClick = onViewAllClick)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "View All History",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun HistorySessionCard(
    session: WorkoutSessionEntity,
    repository: GymRepository,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val sets by repository.getSetsForSession(session.id).collectAsState(initial = emptyList())

    val dateFormat = remember { SimpleDateFormat("EEE, MMM dd • h:mm a", Locale.getDefault()) }
    val dateString = remember(session.startTimeMillis) { dateFormat.format(Date(session.startTimeMillis)) }

    val durationText = remember(session.durationSeconds) {
        val mins = session.durationSeconds / 60
        val secs = session.durationSeconds % 60
        "${mins}m ${secs}s"
    }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("history_card_${session.id}"),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = dateString,
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                    )
                }

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Delete",
                        tint = DangerRed.copy(alpha = 0.7f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = session.routineName,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.weight(1f)
                )

                if (session.totalPrCount > 0) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(PrGold.copy(alpha = 0.16f))
                            .border(1.dp, PrGold.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                            .padding(horizontal = 7.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = PrGold,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${session.totalPrCount} PR",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = PrGold,
                                fontWeight = FontWeight.Black,
                                fontSize = 10.sp
                            )
                        )
                    }
                }
            }

            if (session.notes.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "“${session.notes}”",
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Metrics row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AthleticCardSurface.copy(alpha = 0.6f))
                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(text = "DURATION", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp))
                        Text(text = durationText, style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                    }
                }

                Box(modifier = Modifier.width(1.dp).height(24.dp).background(GlassBorderSubtle))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.TrendingUp,
                        contentDescription = null,
                        tint = Color(0xFF38BDF8),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(text = "VOLUME", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp))
                        Text(text = "${session.totalVolumeKg.toInt()} kg", style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                    }
                }

                Box(modifier = Modifier.width(1.dp).height(24.dp).background(GlassBorderSubtle))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Column {
                        Text(text = "SETS", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontSize = 9.sp))
                        Text(text = "${session.totalSetsCompleted}", style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold))
                    }
                }
            }

            // Expand sets breakdown
            if (sets.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 4.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (expanded) "Hide Breakdown" else "View Sets Breakdown (${sets.size} sets)",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                }

                AnimatedVisibility(
                    visible = expanded,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AthleticBackground.copy(alpha = 0.5f))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        sets.forEach { s ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Set ${s.setNumber}",
                                        style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                    )
                                    if (s.isPr) {
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "PR",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                color = PrGold,
                                                fontWeight = FontWeight.Black,
                                                fontSize = 9.sp
                                            )
                                        )
                                    }
                                }
                                Text(
                                    text = "${s.weightKg} kg × ${s.reps} reps",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
