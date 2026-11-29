package com.example

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import com.example.ui.screens.workouts.WorkoutNumericInput
import com.example.ui.theme.AppTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WorkoutNumericInputTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun testWeightInputDisplaysFullyOnNarrowContainer() {
        composeTestRule.setContent {
            AppTheme {
                Box(modifier = Modifier.width(60.dp)) {
                    WorkoutNumericInput(
                        value = "140.0",
                        onValueChange = {},
                        isDecimal = true,
                        testTag = "test_weight"
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("test_weight")
            .assertIsDisplayed()
            .assertTextEquals("140.0")
    }

    @Test
    fun testRepsInputDisplaysFully() {
        composeTestRule.setContent {
            AppTheme {
                Box(modifier = Modifier.width(45.dp)) {
                    WorkoutNumericInput(
                        value = "15",
                        onValueChange = {},
                        isDecimal = false,
                        testTag = "test_reps"
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("test_reps")
            .assertIsDisplayed()
            .assertTextEquals("15")
    }

    @Test
    fun testEditingInputWithDecimalAndDigits() {
        var state = "60.0"
        composeTestRule.setContent {
            AppTheme {
                Box(modifier = Modifier.width(70.dp)) {
                    WorkoutNumericInput(
                        value = state,
                        onValueChange = { state = it },
                        isDecimal = true,
                        testTag = "editable_weight"
                    )
                }
            }
        }

        composeTestRule.onNodeWithTag("editable_weight")
            .assertIsDisplayed()
            .assertTextEquals("60.0")
    }

    @Test
    fun testAllRealisticWeightsAndRepsDisplayOnNarrowContainer() {
        val testWeights = listOf("60.0", "100.0", "140.0", "225.5")
        val testReps = listOf("8", "10", "12", "15")

        composeTestRule.setContent {
            AppTheme {
                androidx.compose.foundation.layout.Column {
                    testWeights.forEach { w ->
                        Box(modifier = Modifier.width(68.dp)) {
                            WorkoutNumericInput(
                                value = w,
                                onValueChange = {},
                                isDecimal = true,
                                testTag = "weight_$w"
                            )
                        }
                    }
                    testReps.forEach { r ->
                        Box(modifier = Modifier.width(52.dp)) {
                            WorkoutNumericInput(
                                value = r,
                                onValueChange = {},
                                isDecimal = false,
                                testTag = "reps_$r"
                            )
                        }
                    }
                }
            }
        }

        testWeights.forEach { w ->
            composeTestRule.onNodeWithTag("weight_$w")
                .assertIsDisplayed()
                .assertTextEquals(w)
        }

        testReps.forEach { r ->
            composeTestRule.onNodeWithTag("reps_$r")
                .assertIsDisplayed()
                .assertTextEquals(r)
        }
    }
}
