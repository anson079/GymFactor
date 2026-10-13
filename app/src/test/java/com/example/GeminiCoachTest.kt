package com.example

import com.example.data.ai.AthleteStats
import com.example.data.ai.GeminiClient
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GeminiCoachTest {

    private val sampleStats = AthleteStats(
        streakDays = 5,
        weeklySessionsCount = 3,
        totalSessionsCount = 14,
        totalVolumeKg = 24500.0,
        latestWorkoutName = "Push Hypertrophy",
        latestWorkoutDate = "Oct 12, 2026"
    )

    private val emptyStats = AthleteStats(
        streakDays = 0,
        weeklySessionsCount = 0,
        totalSessionsCount = 0,
        totalVolumeKg = 0.0,
        latestWorkoutName = null,
        latestWorkoutDate = null
    )

    @Test
    fun testLightYagamiAge_answersDirectlyWithoutGymStats() {
        val query = "What is Light Yagami's age?"
        val response = GeminiClient.generateLocalCoachResponse(query, sampleStats)

        // Must answer age (17 at beginning, turns 18)
        assertTrue("Response should mention age 17", response.contains("17"))
        assertTrue("Response should mention age 18 or Death Note", response.contains("18") || response.contains("Death Note"))

        // Must NOT include unrelated gym statistics or unsolicited workout advice
        assertFalse("Response should not mention volume", response.lowercase().contains("volume"))
        assertFalse("Response should not mention kg", response.lowercase().contains("kg"))
        assertFalse("Response should not mention streak", response.lowercase().contains("streak"))
        assertFalse("Response should not mention progressive overload", response.lowercase().contains("progressive overload"))
        assertFalse("Response should not mention sets or reps", response.lowercase().contains("sets") || response.lowercase().contains("reps"))
    }

    @Test
    fun testImproveBenchPress_givesRelevantBenchPressGuidance() {
        val query = "How can I improve my bench press?"
        val response = GeminiClient.generateLocalCoachResponse(query, sampleStats)

        assertTrue("Response should provide bench press advice", response.lowercase().contains("bench"))
        assertTrue(
            "Response should mention form, bar path, or progressive overload",
            response.lowercase().contains("scapul") ||
                response.lowercase().contains("leg drive") ||
                response.lowercase().contains("bar path") ||
                response.lowercase().contains("overload")
        )
    }

    @Test
    fun testWeeklyWorkoutsQuery_withCompletedSessions() {
        val query = "How many workouts did I complete this week?"
        val response = GeminiClient.generateLocalCoachResponse(query, sampleStats)

        assertTrue("Response should mention the exact weekly count of 3", response.contains("3"))
        assertTrue("Response should mention workouts or sessions", response.lowercase().contains("workout"))
    }

    @Test
    fun testWeeklyWorkoutsQuery_withZeroSessions() {
        val query = "How many workouts did I complete this week?"
        val response = GeminiClient.generateLocalCoachResponse(query, emptyStats)

        assertTrue(
            "Response should truthfully indicate no workouts recorded this week",
            response.lowercase().contains("haven't") ||
                response.lowercase().contains("no workouts") ||
                response.lowercase().contains("0") ||
                response.lowercase().contains("not completed")
        )
    }

    @Test
    fun testHybridQuery_answersCharacterAndWorkoutPlan() {
        val query = "Who is Light Yagami, and can you help me plan today's workout?"
        val response = GeminiClient.generateLocalCoachResponse(query, sampleStats)

        // Must answer character part
        assertTrue("Response should identify Light Yagami / Death Note", response.lowercase().contains("death note"))

        // Must answer workout plan part
        assertTrue("Response should include workout guidance", response.lowercase().contains("workout plan") || response.lowercase().contains("sets"))
        assertTrue("Response should include exercises", response.lowercase().contains("squat") || response.lowercase().contains("press"))
    }

    @Test
    fun testTellMeAJoke_answersWithJokeWithoutWorkoutPlan() {
        val query = "Tell me a joke."
        val response = GeminiClient.generateLocalCoachResponse(query, sampleStats)

        assertTrue("Response should contain a joke punchline", response.contains("?") && response.contains("!"))
        assertFalse("Response should not mention workout plan", response.lowercase().contains("workout plan"))
        assertFalse("Response should not mention volume or kg", response.lowercase().contains("volume") || response.lowercase().contains("kg"))
    }
}
