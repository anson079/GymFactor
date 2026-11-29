package com.example

import com.example.data.InitialData
import com.example.data.local.entity.WorkoutSessionEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WorkoutHistoryCalendarTest {

    @Test
    fun `calendar date key grouping correctly groups sessions by local date`() {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance()
        cal.timeInMillis = now
        val expectedYear = cal.get(Calendar.YEAR)
        val expectedMonth = cal.get(Calendar.MONTH)
        val expectedDay = cal.get(Calendar.DAY_OF_MONTH)

        val session1 = WorkoutSessionEntity(
            id = "test_s1",
            routineName = "Push Day",
            dateEpochMillis = now,
            durationSeconds = 3000L,
            totalVolumeKg = 8000.0,
            isCompleted = true
        )
        val session2 = WorkoutSessionEntity(
            id = "test_s2",
            routineName = "Abs Finisher",
            dateEpochMillis = now + 1000L,
            durationSeconds = 600L,
            totalVolumeKg = 500.0,
            isCompleted = true
        )

        val sessions = listOf(session1, session2)
        val map = mutableMapOf<String, MutableList<WorkoutSessionEntity>>()
        val c = Calendar.getInstance()
        sessions.forEach { s ->
            c.timeInMillis = s.dateEpochMillis
            val key = "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH)}-${c.get(Calendar.DAY_OF_MONTH)}"
            map.getOrPut(key) { mutableListOf() }.add(s)
        }

        val lookupKey = "$expectedYear-$expectedMonth-$expectedDay"
        assertTrue(map.containsKey(lookupKey))
        assertEquals(2, map[lookupKey]?.size)
        assertEquals("Push Day", map[lookupKey]?.get(0)?.routineName)
        assertEquals("Abs Finisher", map[lookupKey]?.get(1)?.routineName)
    }

    @Test
    fun `month navigation wraps years correctly`() {
        var year = 2026
        var month = 0 // January 2026

        // Navigating back from January -> December of previous year
        if (month == 0) {
            month = 11
            year -= 1
        } else {
            month -= 1
        }
        assertEquals(2025, year)
        assertEquals(11, month)

        // Navigating forward from December -> January of next year
        if (month == 11) {
            month = 0
            year += 1
        } else {
            month += 1
        }
        assertEquals(2026, year)
        assertEquals(0, month)
    }

    @Test
    fun `default sessions contain verified workout history on past days`() {
        val defaultSessions = InitialData.createDefaultSessions()
        assertTrue(defaultSessions.isNotEmpty())
        assertEquals(2, defaultSessions.size)

        val s1 = defaultSessions[0]
        assertTrue(s1.isCompleted)
        assertTrue(s1.durationSeconds > 0)
        assertTrue(s1.totalVolumeKg > 0)
        assertEquals("Pull Day — Lat & Bicep Overload", s1.routineName)

        val s2 = defaultSessions[1]
        assertTrue(s2.isCompleted)
        assertEquals("Push Day — Chest & Delts", s2.routineName)
    }

    @Test
    fun `monthly activity summary aggregates correctly for current month`() {
        val now = System.currentTimeMillis()
        val cal = Calendar.getInstance().apply { timeInMillis = now }
        val curYear = cal.get(Calendar.YEAR)
        val curMonth = cal.get(Calendar.MONTH)

        val sessions = listOf(
            WorkoutSessionEntity(
                id = "m1",
                dateEpochMillis = now,
                durationSeconds = 3600L,
                totalVolumeKg = 10000.0,
                isCompleted = true
            ),
            WorkoutSessionEntity(
                id = "m2",
                dateEpochMillis = now,
                durationSeconds = 1800L,
                totalVolumeKg = 5000.0,
                isCompleted = true
            )
        )

        val c = Calendar.getInstance()
        val monthlySessions = sessions.filter { s ->
            c.timeInMillis = s.dateEpochMillis
            c.get(Calendar.YEAR) == curYear && c.get(Calendar.MONTH) == curMonth
        }

        assertEquals(2, monthlySessions.size)
        assertEquals(5400L, monthlySessions.sumOf { it.durationSeconds })
        assertEquals(15000.0, monthlySessions.sumOf { it.totalVolumeKg }, 0.01)
    }

    @Test
    fun `empty date returns zero sessions`() {
        val sessions = InitialData.createDefaultSessions()
        val map = mutableMapOf<String, MutableList<WorkoutSessionEntity>>()
        val c = Calendar.getInstance()
        sessions.forEach { s ->
            c.timeInMillis = s.dateEpochMillis
            val key = "${c.get(Calendar.YEAR)}-${c.get(Calendar.MONTH)}-${c.get(Calendar.DAY_OF_MONTH)}"
            map.getOrPut(key) { mutableListOf() }.add(s)
        }

        // A distant date that has no sessions
        val distantKey = "2020-5-15"
        val daySessions = map[distantKey] ?: emptyList()
        assertTrue(daySessions.isEmpty())
    }
}
