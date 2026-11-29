package com.example.ui.screens.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WeightUnit
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.ui.components.GlassCard
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSpecularTop
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Calendar day item representation for month grid calculation.
 */
data class CalendarDayItem(
    val year: Int,
    val month: Int, // 0..11
    val dayOfMonth: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val workoutCount: Int
)

/**
 * Signature Liquid Glass 2.0 Monthly Workout Calendar
 * Displays monthly navigation, weekday headers, days with electric-lime completed-workout indicators,
 * distinct selection highlight, today's subtle halo, and monthly activity metrics.
 */
@Composable
fun WorkoutHistoryCalendarView(
    displayedYear: Int,
    displayedMonth: Int, // 0..11
    selectedYear: Int,
    selectedMonth: Int,
    selectedDay: Int,
    sessionsByDateKey: Map<String, List<WorkoutSessionEntity>>,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectDate: (year: Int, month: Int, dayOfMonth: Int) -> Unit,
    onJumpToToday: () -> Unit,
    monthlyWorkoutsCount: Int,
    monthlyDurationSeconds: Long,
    monthlyVolumeDisplay: Double,
    weightUnit: WeightUnit,
    modifier: Modifier = Modifier
) {
    val locale = remember { Locale.getDefault() }

    // Month and Year Title
    val monthTitle = remember(displayedYear, displayedMonth, locale) {
        val cal = Calendar.getInstance(locale).apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        SimpleDateFormat("MMMM yyyy", locale).format(cal.time)
    }

    // Determine current date
    val todayCal = remember { Calendar.getInstance(locale) }
    val todayYear = todayCal.get(Calendar.YEAR)
    val todayMonth = todayCal.get(Calendar.MONTH)
    val todayDay = todayCal.get(Calendar.DAY_OF_MONTH)
    val isViewingCurrentMonth = (displayedYear == todayYear && displayedMonth == todayMonth)

    // Compute localized weekday headers ordered by locale's first day of week
    val weekdayHeaders = remember(locale) {
        val cal = Calendar.getInstance(locale)
        val firstDay = cal.firstDayOfWeek
        val dayFormat = SimpleDateFormat("EEE", locale)
        (0..6).map { col ->
            cal.set(Calendar.DAY_OF_WEEK, (firstDay - 1 + col) % 7 + 1)
            dayFormat.format(cal.time)
        }
    }

    // Compute grid days for displayed month
    val daysGrid = remember(displayedYear, displayedMonth, selectedYear, selectedMonth, selectedDay, sessionsByDateKey, locale) {
        val cal = Calendar.getInstance(locale).apply {
            set(Calendar.YEAR, displayedYear)
            set(Calendar.MONTH, displayedMonth)
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val firstDayOfWeek = cal.firstDayOfWeek
        val firstDayIndex = cal.get(Calendar.DAY_OF_WEEK)
        val leadingDaysCount = (firstDayIndex - firstDayOfWeek + 7) % 7
        val daysInMonth = cal.getActualMaximum(Calendar.DAY_OF_MONTH)

        // Previous month trailing days
        val prevMonthCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
        val daysInPrevMonth = prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        val prevYear = prevMonthCal.get(Calendar.YEAR)
        val prevMonth = prevMonthCal.get(Calendar.MONTH)

        val list = mutableListOf<CalendarDayItem>()

        for (i in 0 until leadingDaysCount) {
            val d = daysInPrevMonth - leadingDaysCount + 1 + i
            val key = "$prevYear-$prevMonth-$d"
            val workouts = sessionsByDateKey[key]?.size ?: 0
            list.add(
                CalendarDayItem(
                    year = prevYear,
                    month = prevMonth,
                    dayOfMonth = d,
                    isCurrentMonth = false,
                    isToday = (prevYear == todayYear && prevMonth == todayMonth && d == todayDay),
                    isSelected = (prevYear == selectedYear && prevMonth == selectedMonth && d == selectedDay),
                    workoutCount = workouts
                )
            )
        }

        // Current month days
        for (d in 1..daysInMonth) {
            val key = "$displayedYear-$displayedMonth-$d"
            val workouts = sessionsByDateKey[key]?.size ?: 0
            list.add(
                CalendarDayItem(
                    year = displayedYear,
                    month = displayedMonth,
                    dayOfMonth = d,
                    isCurrentMonth = true,
                    isToday = (displayedYear == todayYear && displayedMonth == todayMonth && d == todayDay),
                    isSelected = (displayedYear == selectedYear && displayedMonth == selectedMonth && d == selectedDay),
                    workoutCount = workouts
                )
            )
        }

        // Next month leading days to complete row grid (multiples of 7)
        val nextMonthCal = (cal.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
        val nextYear = nextMonthCal.get(Calendar.YEAR)
        val nextMonth = nextMonthCal.get(Calendar.MONTH)
        val trailingDaysCount = (7 - (list.size % 7)) % 7
        for (d in 1..trailingDaysCount) {
            val key = "$nextYear-$nextMonth-$d"
            val workouts = sessionsByDateKey[key]?.size ?: 0
            list.add(
                CalendarDayItem(
                    year = nextYear,
                    month = nextMonth,
                    dayOfMonth = d,
                    isCurrentMonth = false,
                    isToday = (nextYear == todayYear && nextMonth == todayMonth && d == todayDay),
                    isSelected = (nextYear == selectedYear && nextMonth == selectedMonth && d == selectedDay),
                    workoutCount = workouts
                )
            )
        }

        list
    }

    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("workout_history_calendar"),
        shape = RoundedCornerShape(22.dp),
        backgroundColor = GlassSurface,
        borderColor = GlassBorderSubtle
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Month Navigation Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Month and Year Display
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = monthTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp
                    )

                    // Quick Jump to Current Month if viewing past/future month
                    if (!isViewingCurrentMonth) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GlassSurfaceElevated)
                                .border(1.dp, ElectricLime.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                                .clickable(onClick = onJumpToToday)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("calendar_jump_today"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Today",
                                style = MaterialTheme.typography.labelSmall,
                                color = ElectricLime,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                // Month Switcher Buttons (< >)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    IconButton(
                        onClick = onPreviousMonth,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GlassSurfaceElevated)
                            .border(1.dp, GlassBorderSubtle, CircleShape)
                            .testTag("calendar_prev_month")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = "Previous Month",
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = onNextMonth,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(GlassSurfaceElevated)
                            .border(1.dp, GlassBorderSubtle, CircleShape)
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

            Spacer(modifier = Modifier.height(12.dp))

            // Monthly Activity Summary Strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x14080A0D))
                    .border(1.dp, Color(0x22A0AAB7), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Workouts count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Today,
                        contentDescription = null,
                        tint = ElectricLime,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "$monthlyWorkoutsCount ${if (monthlyWorkoutsCount == 1) "Workout" else "Workouts"}",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp
                    )
                }

                // Duration
                if (monthlyDurationSeconds > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = formatCalendarDuration(monthlyDurationSeconds),
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }

                // Total Volume
                if (monthlyVolumeDisplay > 0.0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${"%.0f".format(monthlyVolumeDisplay)} ${weightUnit.shortLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Weekday Column Headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                weekdayHeaders.forEach { weekday ->
                    Text(
                        text = weekday,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Calendar Month Days Grid (rows of 7 days)
            val chunkedRows = remember(daysGrid) { daysGrid.chunked(7) }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                chunkedRows.forEach { rowDays ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        rowDays.forEach { day ->
                            CalendarDayCell(
                                day = day,
                                onClick = {
                                    onSelectDate(day.year, day.month, day.dayOfMonth)
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 2.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Individual Calendar Day Cell
 */
@Composable
private fun CalendarDayCell(
    day: CalendarDayItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }

    // Content description for accessibility
    val accessibilityLabel = buildString {
        append("Date ${day.dayOfMonth}")
        if (day.isToday) append(", Today")
        if (day.isSelected) append(", Selected")
        if (day.workoutCount > 0) {
            append(", ${day.workoutCount} completed ${if (day.workoutCount == 1) "workout" else "workouts"}")
        }
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(CircleShape)
            .then(
                when {
                    day.isSelected -> {
                        // High-contrast luminous Liquid Glass selection pill
                        Modifier
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        ElectricLime,
                                        Color(0xFF99E600)
                                    )
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape)
                    }
                    day.isToday -> {
                        // Subtle restrained today halo
                        Modifier
                            .background(ElectricLime.copy(alpha = 0.12f))
                            .border(1.2.dp, ElectricLime.copy(alpha = 0.55f), CircleShape)
                    }
                    day.workoutCount > 0 && day.isCurrentMonth -> {
                        // Days with workouts have subtle ambient border highlight
                        Modifier
                            .background(ElectricLime.copy(alpha = 0.05f))
                            .border(1.dp, ElectricLime.copy(alpha = 0.22f), CircleShape)
                    }
                    else -> Modifier
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .semantics {
                role = Role.Button
                contentDescription = accessibilityLabel
            }
            .testTag("calendar_day_${day.year}_${day.month + 1}_${day.dayOfMonth}"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Day Number Text
            Text(
                text = "${day.dayOfMonth}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (day.isSelected || day.isToday || day.workoutCount > 0) FontWeight.Bold else FontWeight.Normal,
                fontSize = 13.sp,
                color = when {
                    day.isSelected -> Color(0xFF080A0D) // High-contrast black on lime
                    !day.isCurrentMonth -> TextMuted.copy(alpha = 0.32f)
                    day.isToday -> ElectricLime
                    day.workoutCount > 0 -> TextPrimary
                    else -> TextSecondary
                }
            )

            // Completed Workout Indicator
            if (day.workoutCount > 0) {
                Spacer(modifier = Modifier.height(2.dp))
                if (day.workoutCount == 1) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(if (day.isSelected) Color(0xFF080A0D) else ElectricLime)
                    )
                } else {
                    // Twin indicator for multiple workouts on the same day
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (day.isSelected) Color(0xFF080A0D) else ElectricLime)
                        )
                        Box(
                            modifier = Modifier
                                .size(4.dp)
                                .clip(CircleShape)
                                .background(if (day.isSelected) Color(0xFF080A0D) else ElectricLime)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Helper to format total duration in human readable format.
 */
private fun formatCalendarDuration(seconds: Long): String {
    val hours = seconds / 3600
    val mins = (seconds % 3600) / 60
    return if (hours > 0) {
        "${hours}h ${mins}m"
    } else {
        "${mins}m"
    }
}
