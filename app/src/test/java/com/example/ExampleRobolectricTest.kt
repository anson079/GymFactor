package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("GymFactor", appName)
  }

  @Test
  fun `gemini coach answers general question about Light Yagami age without gym advice`() {
    val stats = com.example.data.ai.AthleteStats(
        streakDays = 5,
        weeklySessionsCount = 3,
        totalSessionsCount = 12,
        totalVolumeKg = 24500.0
    )
    val response = com.example.data.ai.GeminiClient.generateLocalCoachResponse(
        "What is Light Yagami's age?",
        stats
    )
    // Must answer the age correctly
    assert(response.contains("17") || response.contains("18") || response.contains("23"))
    // Must NOT contain unprompted workout advice or stats
    assert(!response.lowercase().contains("barbell"))
    assert(!response.lowercase().contains("bench press"))
    assert(!response.lowercase().contains("volume logged"))
    assert(!response.lowercase().contains("sessions this week"))
  }

  @Test
  fun `gemini coach answers workout count with verified data when asked`() {
    val stats = com.example.data.ai.AthleteStats(
        streakDays = 4,
        weeklySessionsCount = 2,
        totalSessionsCount = 8,
        totalVolumeKg = 15000.0
    )
    val response = com.example.data.ai.GeminiClient.generateLocalCoachResponse(
        "How many workouts did I complete this week?",
        stats
    )
    assert(response.contains("2"))
    assert(response.contains("week"))
  }

  @Test
  fun `gemini coach handles hybrid query with both character info and workout plan`() {
    val stats = com.example.data.ai.AthleteStats()
    val response = com.example.data.ai.GeminiClient.generateLocalCoachResponse(
        "Who is Light Yagami and can you give me a workout plan?",
        stats
    )
    assert(response.lowercase().contains("death note"))
    assert(response.lowercase().contains("squat") || response.lowercase().contains("press") || response.lowercase().contains("plan"))
  }

  @Test
  fun `coach visualizer states are defined correctly`() {
    val states = com.example.ui.components.CoachVisualizerState.values()
    assert(states.contains(com.example.ui.components.CoachVisualizerState.IDLE))
    assert(states.contains(com.example.ui.components.CoachVisualizerState.THINKING))
    assert(states.contains(com.example.ui.components.CoachVisualizerState.GENERATING))
    assert(states.contains(com.example.ui.components.CoachVisualizerState.ERROR))
  }

  @Test
  fun `main navigation has exact five tabs preserved in correct order`() {
    val tabs = com.example.ui.navigation.mainTabs
    assertEquals(5, tabs.size)
    assertEquals("Home", tabs[0].title)
    assertEquals("Workouts", tabs[1].title)
    assertEquals("Routines", tabs[2].title)
    assertEquals("Progress", tabs[3].title)
    assertEquals("History", tabs[4].title)
  }

  @Test
  fun `gemini coach destination is defined in GymScreen and preserves mainTabs`() {
    val coachScreen = com.example.ui.navigation.GymScreen.COACH
    assertEquals("Gemini Coach", coachScreen.title)
    // Must NOT be in mainTabs (which is strictly 5 bottom bar items)
    assert(!com.example.ui.navigation.mainTabs.contains(coachScreen))
  }

  @Test
  fun `athlete stats compute accurately aggregates session metrics`() {
    val sessions = com.example.data.InitialData.createDefaultSessions()
    val stats = com.example.data.ai.AthleteStats.compute(sessions)
    assert(stats.totalSessionsCount == sessions.size)
    assert(stats.totalVolumeKg > 0.0)
    assert(stats.latestWorkoutName != null)
  }

  @Test
  fun `athlete stats compute returns zero metrics for empty sessions list`() {
    val stats = com.example.data.ai.AthleteStats.compute(emptyList())
    assertEquals(0, stats.totalSessionsCount)
    assertEquals(0, stats.weeklySessionsCount)
    assertEquals(0, stats.streakDays)
    assertEquals(0.0, stats.totalVolumeKg, 0.001)
    assertEquals(null, stats.latestWorkoutName)
  }

  @Test
  fun `user profile manager initializes guest profile and marks onboarding completed`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val manager = com.example.data.local.UserProfileManager.getInstance(context)
    val initial = manager.userProfile.value
    assertEquals("Athlete", initial.displayName)

    manager.completeOnboarding(
        displayName = "IronAthlete",
        avatarPath = null,
        accountType = com.example.data.local.AccountType.GUEST
    )

    val updated = manager.userProfile.value
    assertEquals("IronAthlete", updated.displayName)
    assertEquals(true, updated.isOnboardingCompleted)
    assertEquals(com.example.data.local.AccountType.GUEST, updated.accountType)
  }
}
