package com.example

import com.example.data.ai.AthleteStats
import com.example.data.ai.GeminiClient
import com.example.ui.components.CoachMessage
import com.example.ui.components.MarkdownBlock
import com.example.ui.components.getContextualSuggestions
import com.example.ui.components.parseMarkdownBlocks
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GeminiCoachVisualTest {

    private val testStats = AthleteStats(
        streakDays = 5,
        weeklySessionsCount = 3,
        totalSessionsCount = 14,
        totalVolumeKg = 28500.0
    )

    @Test
    fun `coach message supports text and multi-image attachments`() {
        val uris = listOf("content://media/1", "content://media/2", "content://media/3", "content://media/4")
        val msg = CoachMessage(
            sender = "user",
            text = "Check my Bayesian curl setup",
            imageUris = uris
        )
        assertEquals("user", msg.sender)
        assertEquals("Check my Bayesian curl setup", msg.text)
        assertEquals(4, msg.imageUris.size)
        assertEquals("content://media/1", msg.imageUris[0])
    }

    @Test
    fun `image limit caps at four images`() {
        val existing = mutableListOf("img1", "img2")
        val incoming = listOf("img3", "img4", "img5", "img6")

        val remaining = 4 - existing.size
        assertEquals(2, remaining)

        val toAdd = incoming.take(remaining)
        existing.addAll(toAdd)

        assertEquals(4, existing.size)
        assertEquals(listOf("img1", "img2", "img3", "img4"), existing)
    }

    @Test
    fun `visual coach provides structured candid feedback on exercise mechanics`() {
        val response = GeminiClient.generateLocalCoachVisualResponse(
            query = "Check my Bayesian curl setup",
            imageCount = 1,
            stats = testStats
        )

        assertTrue(response.contains("What I observe"))
        assertTrue(response.contains("What needs work"))
        assertTrue(response.contains("Why it matters"))
        assertTrue(response.contains("What to change"))
        assertTrue(response.contains("What I cannot determine"))
        assertTrue(response.contains("Bayesian") || response.contains("elbow") || response.contains("curl"))
        assertFalse(response.contains("Flawless!"))
        assertFalse(response.contains("10/10"))
    }

    @Test
    fun `visual coach handles physique photos without forced exercise templates or arbitrary scores`() {
        val response = GeminiClient.generateLocalCoachVisualResponse(
            query = "How does my physique look?",
            imageCount = 1,
            stats = testStats
        )

        // Must NOT assign arbitrary body-fat percentage or numerical physique scores
        assertFalse(response.contains("% body fat"))
        assertFalse(response.contains("Rating:"))
        assertFalse(response.contains("Score: 10"))

        // Must NOT force irrelevant exercise technique mechanics onto a physique photograph
        assertFalse(response.contains("concentric acceleration"))
        assertFalse(response.contains("line of resistance directly opposes"))

        // Must offer goal-oriented fitness guidance tied to training goals
        assertTrue(response.contains("hypertrophy") || response.contains("goal") || response.contains("caloric"))
        assertTrue(response.contains("telemetry") || response.contains("sessions") || response.contains("streak"))
    }

    @Test
    fun `visual coach handles gym equipment setup without exercise technique template`() {
        val response = GeminiClient.generateLocalCoachVisualResponse(
            query = "How do I set up this cable machine?",
            imageCount = 1,
            stats = testStats
        )

        // Must address equipment setup, safety pins, and alignment
        assertTrue(response.contains("Equipment") || response.contains("Station"))
        assertTrue(response.contains("pin") || response.contains("stack") || response.contains("cable") || response.contains("seat"))

        // Must not force generic concentric acceleration or RIR boilerplate
        assertFalse(response.contains("concentric acceleration"))
    }

    @Test
    fun `visual coach handles multi-image comparison across submitted images`() {
        val response = GeminiClient.generateLocalCoachVisualResponse(
            query = "Compare these two photos",
            imageCount = 2,
            stats = testStats
        )

        assertTrue(response.contains("Comparison") || response.contains("2 images"))
        assertTrue(response.contains("camera") || response.contains("lighting") || response.contains("perspective"))
    }

    @Test
    fun `visual coach asks concise follow-up question when image query is ambiguous`() {
        val response = GeminiClient.generateLocalCoachVisualResponse(
            query = "",
            imageCount = 1,
            stats = testStats
        )

        // Must ask clear follow-up questions rather than inventing context
        assertTrue(response.contains("what would you like me to focus on"))
        assertTrue(response.contains("setup") || response.contains("equipment") || response.contains("guidance"))
    }

    @Test
    fun `contextual suggestion chips adapt to attached images and conversation history`() {
        // 1. When multiple images are attached
        val multiImgSuggestions = getContextualSuggestions(attachedImageCount = 2, messages = emptyList())
        assertTrue(multiImgSuggestions.any { it.contains("Compare") })

        // 2. When single image is attached
        val singleImgSuggestions = getContextualSuggestions(attachedImageCount = 1, messages = emptyList())
        assertTrue(singleImgSuggestions.any { it.contains("exercise setup") || it.contains("equipment") })

        // 3. When discussing physique / goals without images
        val physiqueHistory = listOf(
            CoachMessage(sender = "user", text = "How does my physique look?"),
            CoachMessage(sender = "coach", text = "What specific training goal are you currently prioritizing?")
        )
        val physiqueSuggestions = getContextualSuggestions(attachedImageCount = 0, messages = physiqueHistory)
        assertTrue(physiqueSuggestions.any { it.contains("hypertrophy") || it.contains("goal") })

        // 4. When discussing bench press
        val benchHistory = listOf(
            CoachMessage(sender = "user", text = "Analyze my bench press form"),
            CoachMessage(sender = "coach", text = "Retract your scapulae on the bench.")
        )
        val benchSuggestions = getContextualSuggestions(attachedImageCount = 0, messages = benchHistory)
        assertTrue(benchSuggestions.any { it.contains("elbow") || it.contains("leg drive") || it.contains("pressing") })
    }

    @Test
    fun `markdown parser extracts headings, bullet lists, and paragraphs cleanly`() {
        val raw = """
            ### Pressing Mechanics
            • **What I observe:** Vertical forearms under the bar.
            • **What to change:** Tuck elbows to 45 degrees.
            
            Keep up the consistent progressive overload.
        """.trimIndent()

        val blocks = parseMarkdownBlocks(raw)
        assertTrue(blocks.any { it is MarkdownBlock.Heading && it.text == "Pressing Mechanics" })
        assertTrue(blocks.any { it is MarkdownBlock.ListItem && it.text.contains("Vertical forearms") })
        assertTrue(blocks.any { it is MarkdownBlock.Paragraph && it.text.contains("progressive overload") })
    }

    @Test
    fun `existing text-only coaching queries continue to function`() {
        val textResponse = GeminiClient.generateLocalCoachResponse(
            query = "How many workouts did I complete this week?",
            stats = testStats
        )
        assertTrue(textResponse.contains("3"))
        assertTrue(textResponse.contains("week"))
    }
}
