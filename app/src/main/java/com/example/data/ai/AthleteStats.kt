package com.example.data.ai

import com.example.data.local.entity.WorkoutSessionEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class AthleteStats(
    val streakDays: Int = 0,
    val weeklySessionsCount: Int = 0,
    val totalSessionsCount: Int = 0,
    val totalVolumeKg: Double = 0.0,
    val latestWorkoutName: String? = null,
    val latestWorkoutDate: String? = null
) {
    fun formatForContext(): String {
        return buildString {
            append("Athlete History: ")
            append("Total Workouts: $totalSessionsCount. ")
            append("Current Streak: $streakDays days. ")
            append("This Week's Workouts: $weeklySessionsCount. ")
            append("Total Volume Lifted: ${String.format(Locale.US, "%.1f", totalVolumeKg)} kg. ")
            if (latestWorkoutName != null) {
                append("Latest Workout: '$latestWorkoutName' on $latestWorkoutDate.")
            } else {
                append("No workouts completed yet (fresh athlete).")
            }
        }
    }

    companion object {
        fun compute(sessions: List<WorkoutSessionEntity>): AthleteStats {
            val completed = sessions.filter { it.isCompleted }.sortedByDescending { it.startTimeMillis }
            if (completed.isEmpty()) {
                return AthleteStats()
            }

            val totalSessions = completed.size
            val totalVol = completed.sumOf { it.totalVolumeKg }

            val now = System.currentTimeMillis()
            val cal = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
            }
            val startOfWeek = cal.timeInMillis

            val weeklyCount = completed.count { it.startTimeMillis >= startOfWeek }

            // Streak calculation: count distinct days
            val distinctDays = completed.map {
                val c = Calendar.getInstance().apply {
                    timeInMillis = it.startTimeMillis
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                c.timeInMillis
            }.distinct()

            var streak = 0
            val todayCal = Calendar.getInstance().apply {
                timeInMillis = now
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            var targetDay = todayCal.timeInMillis
            val oneDayMillis = 86400000L

            val hasToday = distinctDays.contains(targetDay)
            val hasYesterday = distinctDays.contains(targetDay - oneDayMillis)

            if (hasToday || hasYesterday) {
                var checkDay = if (hasToday) targetDay else targetDay - oneDayMillis
                while (distinctDays.contains(checkDay)) {
                    streak++
                    checkDay -= oneDayMillis
                }
            }

            val latest = completed.firstOrNull()
            val dateFormat = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
            val latestDateStr = latest?.let { dateFormat.format(Date(it.startTimeMillis)) }

            return AthleteStats(
                streakDays = streak,
                weeklySessionsCount = weeklyCount,
                totalSessionsCount = totalSessions,
                totalVolumeKg = totalVol,
                latestWorkoutName = latest?.routineName,
                latestWorkoutDate = latestDateStr
            )
        }
    }
}
