package com.example.ui.screens.routines

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.AthleticSecondaryButton
import com.example.ui.components.ExerciseThumbnail
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassTextField
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.screens.exercises.ExerciseLibraryScreen
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineDetailEditScreen(
    repository: GymRepository,
    routineId: String?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var targetMuscles by remember { mutableStateOf("Full Body") }
    val selectedExercises = remember { mutableStateListOf<ExerciseEntity>() }
    var showExercisePicker by remember { mutableStateOf(false) }

    LaunchedEffect(routineId) {
        if (routineId != null) {
            val existing = repository.getRoutineById(routineId)
            if (existing != null) {
                name = existing.name
                description = existing.description
                targetMuscles = existing.targetMuscles
                val ids = existing.exerciseIdsJson.split(",").filter { it.isNotBlank() }
                for (id in ids) {
                    val ex = repository.getExerciseById(id.trim())
                    if (ex != null) {
                        selectedExercises.add(ex)
                    }
                }
            }
        }
    }

    LiquidGlassBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassIconButton(
                        onClick = onNavigateBack,
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = if (routineId == null) "Create Routine" else "Edit Routine",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                if (routineId != null) {
                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                repository.deleteRoutine(routineId)
                                onNavigateBack()
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete routine",
                            tint = DangerRed
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item {
                    Text(text = "Routine Name", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    GlassTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = "e.g., Push Hypertrophy A",
                        testTag = "routine_name_input"
                    )
                }

                item {
                    Text(text = "Description", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    GlassTextField(
                        value = description,
                        onValueChange = { description = it },
                        placeholder = "e.g., Heavy compound pressing and Bayesian curls",
                        singleLine = false,
                        testTag = "routine_desc_input"
                    )
                }

                item {
                    Text(text = "Target Muscles", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(4.dp))
                    GlassTextField(
                        value = targetMuscles,
                        onValueChange = { targetMuscles = it },
                        placeholder = "e.g., Chest, Shoulders, Arms",
                        testTag = "routine_muscles_input"
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Exercises (${selectedExercises.size})",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        AthleticSecondaryButton(
                            text = "Add Exercise",
                            icon = Icons.Default.Add,
                            onClick = { showExercisePicker = true }
                        )
                    }
                }

                items(selectedExercises) { ex ->
                    GlassCard(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        backgroundColor = GlassSurface,
                        borderColor = GlassBorderSubtle
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ExerciseThumbnail(muscleGroup = ex.muscleGroup, equipment = ex.equipment, size = 38.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(text = ex.name, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    Text(text = "${ex.muscleGroup} • ${ex.equipment}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                                }
                            }
                            IconButton(onClick = { selectedExercises.remove(ex) }) {
                                Icon(imageVector = Icons.Default.Delete, contentDescription = "Remove", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            AthleticPrimaryButton(
                text = "Save Routine",
                enabled = name.isNotBlank() && selectedExercises.isNotEmpty(),
                onClick = {
                    coroutineScope.launch {
                        val newId = routineId ?: ("routine_" + UUID.randomUUID().toString().take(8))
                        val entity = WorkoutRoutineEntity(
                            id = newId,
                            name = name.trim(),
                            description = description.trim(),
                            targetMuscles = targetMuscles.trim(),
                            exerciseIdsJson = selectedExercises.joinToString(",") { it.id },
                            estimatedMinutes = 15 + selectedExercises.size * 8,
                            isFavorite = true,
                            isCustom = true
                        )
                        repository.saveRoutine(entity)
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                testTag = "save_routine_button"
            )
        }

        if (showExercisePicker) {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(
                onDismissRequest = { showExercisePicker = false },
                sheetState = sheetState,
                containerColor = AthleticCardSurface
            ) {
                ExerciseLibraryScreen(
                    repository = repository,
                    onSelectExercise = { ex ->
                        if (!selectedExercises.any { it.id == ex.id }) {
                            selectedExercises.add(ex)
                        }
                        showExercisePicker = false
                    }
                )
            }
        }
    }
}
