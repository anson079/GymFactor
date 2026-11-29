package com.example.ui.screens.settings

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Timer
import com.example.data.local.WeightUnit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.ColorThemeSelectorCard
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassTextField
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.LocalGymThemeState
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch

@Composable
fun SettingsScreen(
    repository: GymRepository,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val themeState = LocalGymThemeState.current
    val coroutineScope = rememberCoroutineScope()

    var showRestTimerDialog by remember { mutableStateOf(false) }
    var customRestSecondsInput by remember { mutableStateOf("${themeState.defaultRestTimerSeconds}") }

    var showClearDataDialog by remember { mutableStateOf(false) }
    var dataClearedSuccess by remember { mutableStateOf(false) }

    LiquidGlassBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    onClick = onNavigateBack,
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 32.dp)
            ) {
                // Theme & Clean Light Mode Section
                item {
                    Text(
                        text = "APPEARANCE & THEME",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ColorThemeSelectorCard(themeState = themeState)
                }

                // Workout Preferences
                item {
                    Text(
                        text = "WORKOUT PREFERENCES",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    // Weight Unit Selector Card
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weight_unit_preference_card"),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = GlassSurface,
                        borderColor = GlassBorderSubtle
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Weight Unit",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Select preferred unit for lifts, sets & volume",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Segmented unit toggle (KG / LBS)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(GlassSurfaceElevated)
                                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(12.dp))
                                    .padding(4.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                WeightUnit.entries.forEach { unit ->
                                    val isSelected = themeState.weightUnit == unit
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(38.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (isSelected) MaterialTheme.colorScheme.primary
                                                else androidx.compose.ui.graphics.Color.Transparent
                                            )
                                            .clickable { themeState.setWeightUnit(unit) }
                                            .testTag("unit_selector_${unit.name.lowercase()}"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = unit.label,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = if (isSelected) androidx.compose.ui.graphics.Color.Black else TextSecondary,
                                            fontWeight = if (isSelected) FontWeight.Black else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                customRestSecondsInput = "${themeState.defaultRestTimerSeconds}"
                                showRestTimerDialog = true
                            }
                            .testTag("default_rest_timer_row"),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = GlassSurface,
                        borderColor = GlassBorderSubtle
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(22.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Default Rest Timer",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Tap to configure duration and presets",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                            }

                            Text(
                                text = "${themeState.defaultRestTimerSeconds}s",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Data Management (Safe Clear Workout Data)
                item {
                    Text(
                        text = "DATA MANAGEMENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { showClearDataDialog = true }
                            .testTag("clear_workout_data_row"),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = GlassSurface,
                        borderColor = DangerRed.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.DeleteForever,
                                    contentDescription = null,
                                    tint = DangerRed,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Clear Workout Data",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = DangerRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Reset logged sessions, volume, and sets",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }
                }

                // About & Creator Credit
                item {
                    Text(
                        text = "ABOUT & CREATOR",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        backgroundColor = GlassSurface,
                        borderColor = GlassBorderSubtle
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Text(
                                text = "GymFactor",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "This app is created by Anson",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Follow @Anson079 on Instagram to support the work",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .clickable {
                                        try {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/Anson079"))
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            e.printStackTrace()
                                        }
                                    }
                                    .testTag("instagram_creator_link")
                            )
                        }
                    }
                }
            }
        }

        // Rest Timer Duration Dialog
        if (showRestTimerDialog) {
            AlertDialog(
                onDismissRequest = { showRestTimerDialog = false },
                title = { Text("Default Rest Duration", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Select a preset or enter a custom rest interval in seconds:",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(14.dp))

                        // Presets
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(30, 60, 90, 120, 180).forEach { preset ->
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (customRestSecondsInput == "$preset") MaterialTheme.colorScheme.primary else GlassSurface)
                                        .clickable {
                                            customRestSecondsInput = "$preset"
                                            themeState.setDefaultRestTimer(preset)
                                            showRestTimerDialog = false
                                        }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "${preset}s",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (customRestSecondsInput == "$preset") androidx.compose.ui.graphics.Color.Black else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Custom Seconds",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        GlassTextField(
                            value = customRestSecondsInput,
                            onValueChange = { input ->
                                val clean = input.filter { it.isDigit() }
                                if (clean.length <= 4) {
                                    customRestSecondsInput = clean
                                }
                            },
                            placeholder = "e.g. 75",
                            testTag = "custom_rest_timer_input"
                        )
                    }
                },
                confirmButton = {
                    AthleticPrimaryButton(
                        text = "Save",
                        enabled = customRestSecondsInput.isNotBlank() && (customRestSecondsInput.toIntOrNull() ?: 0) > 0,
                        onClick = {
                            val secs = customRestSecondsInput.toIntOrNull() ?: 60
                            themeState.setDefaultRestTimer(secs)
                            showRestTimerDialog = false
                        },
                        testTag = "save_rest_timer_button"
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showRestTimerDialog = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                },
                containerColor = GlassSurfaceElevated
            )
        }

        // Clear Workout Data Confirmation Dialog
        if (showClearDataDialog) {
            AlertDialog(
                onDismissRequest = { showClearDataDialog = false },
                title = {
                    Text(
                        text = "Clear All Workout Data?",
                        color = DangerRed,
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Column {
                        Text(
                            text = "This will permanently remove:",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• All logged workout sessions\n• Set history, weights, and reps\n• Calculated PR stats and total volume",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "What is preserved safely:\n• Custom exercises & full exercise library\n• Workout routines & templates\n• Gym notes & checklists\n• Athlete profile & preferences",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                },
                confirmButton = {
                    AthleticPrimaryButton(
                        text = "Delete Workout Data",
                        accentColor = DangerRed,
                        onClick = {
                            coroutineScope.launch {
                                repository.clearAllWorkoutHistory()
                                showClearDataDialog = false
                                dataClearedSuccess = true
                            }
                        },
                        testTag = "confirm_clear_workout_data_button"
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showClearDataDialog = false }) {
                        Text("Cancel", color = TextMuted)
                    }
                },
                containerColor = GlassSurfaceElevated
            )
        }
    }
}
