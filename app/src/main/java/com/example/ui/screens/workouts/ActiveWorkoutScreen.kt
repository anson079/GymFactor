package com.example.ui.screens.workouts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InitialData
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutSetEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.AthleticSecondaryButton
import com.example.ui.components.ExerciseThumbnail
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
import com.example.ui.theme.RestTimerBlue
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

data class ActiveSetItem(
    val id: String = UUID.randomUUID().toString(),
    val setNumber: Int,
    var weightText: String,
    var repsText: String,
    var isCompleted: Boolean = false,
    var isPr: Boolean = false,
    val previousTarget: String = "-"
)

data class ActiveExerciseGroup(
    val exercise: ExerciseEntity,
    val sets: MutableList<ActiveSetItem> = mutableListOf()
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    routineId: String?,
    repository: GymRepository,
    onFinishWorkout: () -> Unit,
    onCancelWorkout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val allExercises by repository.allExercises.collectAsState(initial = emptyList())
    var routine by remember { mutableStateOf<WorkoutRoutineEntity?>(null) }

    // Active exercises in workout session
    val activeExercises = remember { mutableStateListOf<ActiveExerciseGroup>() }

    // Elapsed timer
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000L)
            elapsedSeconds++
        }
    }

    // Rest timer state
    var restTimerRemaining by remember { mutableIntStateOf(0) }
    var isRestTimerActive by remember { mutableStateOf(false) }
    LaunchedEffect(isRestTimerActive, restTimerRemaining) {
        if (isRestTimerActive && restTimerRemaining > 0) {
            delay(1000L)
            restTimerRemaining--
            if (restTimerRemaining <= 0) {
                isRestTimerActive = false
            }
        }
    }

    // Load routine and initial exercises
    LaunchedEffect(routineId, allExercises) {
        if (activeExercises.isEmpty() && allExercises.isNotEmpty()) {
            if (routineId != null) {
                val r = repository.getRoutineById(routineId)
                routine = r
                if (r != null) {
                    val ids = r.exerciseIdsJson.split(",").filter { it.isNotBlank() }
                    ids.forEach { id ->
                        val ex = allExercises.find { it.id == id }
                        if (ex != null) {
                            activeExercises.add(
                                ActiveExerciseGroup(
                                    exercise = ex,
                                    sets = mutableListOf(
                                        ActiveSetItem(setNumber = 1, weightText = "60.0", repsText = "10", previousTarget = "60kg × 10"),
                                        ActiveSetItem(setNumber = 2, weightText = "60.0", repsText = "10", previousTarget = "60kg × 10"),
                                        ActiveSetItem(setNumber = 3, weightText = "60.0", repsText = "8", previousTarget = "60kg × 8")
                                    )
                                )
                            )
                        }
                    }
                }
            } else {
                // Free workout, add first 2 exercises
                val defaults = allExercises.take(2)
                defaults.forEach { ex ->
                    activeExercises.add(
                        ActiveExerciseGroup(
                            exercise = ex,
                            sets = mutableListOf(
                                ActiveSetItem(setNumber = 1, weightText = "40.0", repsText = "12", previousTarget = "-"),
                                ActiveSetItem(setNumber = 2, weightText = "40.0", repsText = "10", previousTarget = "-")
                            )
                        )
                    )
                }
            }
        }
    }

    var showAddExerciseSheet by remember { mutableStateOf(false) }
    var showFinishConfirmationDialog by remember { mutableStateOf(false) }
    var showDiscardConfirmationDialog by remember { mutableStateOf(false) }

    val formattedDuration = remember(elapsedSeconds) {
        val minutes = elapsedSeconds / 60
        val seconds = elapsedSeconds % 60
        String.format("%02d:%02d", minutes, seconds)
    }

    val totalCompletedSets = activeExercises.sumOf { it.sets.count { s -> s.isCompleted } }
    val totalVolume = activeExercises.sumOf { group ->
        group.sets.filter { it.isCompleted }.sumOf {
            val w = it.weightText.toDoubleOrNull() ?: 0.0
            val r = it.repsText.toIntOrNull() ?: 0
            w * r
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AthleticBackground,
        topBar = {
            ActiveWorkoutHeader(
                workoutName = routine?.name ?: "Athletic Training Session",
                formattedTime = formattedDuration,
                onDiscard = { showDiscardConfirmationDialog = true },
                onFinish = { showFinishConfirmationDialog = true }
            )
        },
        bottomBar = {
            if (isRestTimerActive && restTimerRemaining > 0) {
                RestTimerBottomBar(
                    secondsRemaining = restTimerRemaining,
                    onAdd30s = { restTimerRemaining += 30 },
                    onSkip = {
                        isRestTimerActive = false
                        restTimerRemaining = 0
                    }
                )
            }
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 12.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Live Stats Bar
            item {
                LiveWorkoutSummaryBar(
                    totalVolumeKg = totalVolume,
                    completedSetsCount = totalCompletedSets,
                    exerciseCount = activeExercises.size
                )
            }

            // Exercise Cards
            itemsIndexed(activeExercises, key = { _, item -> item.exercise.id }) { exIndex, group ->
                ActiveExerciseCard(
                    exerciseGroup = group,
                    exerciseNumber = exIndex + 1,
                    onAddSet = {
                        val lastSet = group.sets.lastOrNull()
                        val newSetNumber = group.sets.size + 1
                        group.sets.add(
                            ActiveSetItem(
                                setNumber = newSetNumber,
                                weightText = lastSet?.weightText ?: "50.0",
                                repsText = lastSet?.repsText ?: "10",
                                previousTarget = lastSet?.previousTarget ?: "-"
                            )
                        )
                    },
                    onRemoveSet = { setIndex ->
                        if (group.sets.size > 1) {
                            group.sets.removeAt(setIndex)
                            // Re-index set numbers
                            group.sets.forEachIndexed { i, s ->
                                group.sets[i] = s.copy(setNumber = i + 1)
                            }
                        }
                    },
                    onToggleSetComplete = { setIndex ->
                        val set = group.sets[setIndex]
                        val newState = !set.isCompleted
                        group.sets[setIndex] = set.copy(isCompleted = newState)
                        if (newState) {
                            // Trigger rest timer
                            restTimerRemaining = 60
                            isRestTimerActive = true
                        }
                    },
                    onRemoveExercise = {
                        activeExercises.removeAt(exIndex)
                    }
                )
            }

            // Add Exercise Action
            item {
                AthleticSecondaryButton(
                    text = "+ ADD EXERCISE",
                    icon = Icons.Default.Add,
                    onClick = { showAddExerciseSheet = true },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "add_exercise_to_workout_button"
                )
            }
        }
    }

    // Add Exercise Bottom Sheet
    if (showAddExerciseSheet) {
        AddExerciseBottomSheet(
            allExercises = allExercises,
            onDismiss = { showAddExerciseSheet = false },
            onExerciseSelected = { selectedExercise ->
                if (activeExercises.none { it.exercise.id == selectedExercise.id }) {
                    activeExercises.add(
                        ActiveExerciseGroup(
                            exercise = selectedExercise,
                            sets = mutableListOf(
                                ActiveSetItem(setNumber = 1, weightText = "40.0", repsText = "10", previousTarget = "-"),
                                ActiveSetItem(setNumber = 2, weightText = "40.0", repsText = "10", previousTarget = "-")
                            )
                        )
                    )
                }
                showAddExerciseSheet = false
            }
        )
    }

    // Finish Workout Confirmation
    if (showFinishConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showFinishConfirmationDialog = false },
            containerColor = AthleticCardSurface,
            title = {
                Text(
                    text = "Finish Workout?",
                    style = MaterialTheme.typography.headlineSmall.copy(color = TextPrimary, fontWeight = FontWeight.Black)
                )
            },
            text = {
                Column {
                    Text(
                        text = "Great session! You completed $totalCompletedSets sets with a total training volume of ${totalVolume.toInt()} kg in $formattedDuration.",
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        coroutineScope.launch {
                            val sessionId = "session_${UUID.randomUUID()}"
                            val session = WorkoutSessionEntity(
                                id = sessionId,
                                routineId = routine?.id,
                                routineName = routine?.name ?: "Athletic Training Session",
                                startTimeMillis = System.currentTimeMillis() - (elapsedSeconds * 1000L),
                                endTimeMillis = System.currentTimeMillis(),
                                durationSeconds = elapsedSeconds,
                                totalVolumeKg = totalVolume,
                                totalSetsCompleted = totalCompletedSets,
                                isCompleted = true
                            )
                            repository.saveSession(session)

                            // Save individual sets
                            val setEntities = mutableListOf<WorkoutSetEntity>()
                            activeExercises.forEach { group ->
                                group.sets.forEach { s ->
                                    if (s.isCompleted) {
                                        setEntities.add(
                                            WorkoutSetEntity(
                                                id = s.id,
                                                sessionId = sessionId,
                                                exerciseId = group.exercise.id,
                                                setNumber = s.setNumber,
                                                weightKg = s.weightText.toDoubleOrNull() ?: 0.0,
                                                reps = s.repsText.toIntOrNull() ?: 0,
                                                isCompleted = true
                                            )
                                        )
                                    }
                                }
                            }
                            if (setEntities.isNotEmpty()) {
                                setEntities.forEach { repository.saveSet(it) }
                            }

                            showFinishConfirmationDialog = false
                            onFinishWorkout()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    modifier = Modifier.testTag("confirm_finish_workout_button")
                ) {
                    Text("COMPLETE", color = Color.Black, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFinishConfirmationDialog = false }) {
                    Text("Resume Workout", color = TextSecondary)
                }
            }
        )
    }

    // Discard Confirmation
    if (showDiscardConfirmationDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardConfirmationDialog = false },
            containerColor = AthleticCardSurface,
            title = {
                Text(
                    text = "Discard Workout?",
                    style = MaterialTheme.typography.titleLarge.copy(color = DangerRed, fontWeight = FontWeight.Bold)
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to discard this workout? Recorded sets will not be saved.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDiscardConfirmationDialog = false
                        onCancelWorkout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                ) {
                    Text("DISCARD", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardConfirmationDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun ActiveWorkoutHeader(
    workoutName: String,
    formattedTime: String,
    onDiscard: () -> Unit,
    onFinish: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(AthleticBackground)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onDiscard,
            modifier = Modifier.testTag("active_workout_discard_button")
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Discard",
                tint = TextSecondary
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = workoutName,
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = formattedTime,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black
                    )
                )
            }
        }

        Button(
            onClick = onFinish,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            modifier = Modifier.height(36.dp).testTag("active_workout_finish_button")
        ) {
            Text(
                text = "FINISH",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = Color.Black,
                    fontWeight = FontWeight.Black
                )
            )
        }
    }
}

@Composable
private fun LiveWorkoutSummaryBar(
    totalVolumeKg: Double,
    completedSetsCount: Int,
    exerciseCount: Int
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(text = "VOLUME", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                Text(
                    text = "${totalVolumeKg.toInt()} kg",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Black
                    )
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = "SETS", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                Text(
                    text = "$completedSetsCount completed",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(text = "EXERCISES", style = MaterialTheme.typography.labelSmall.copy(color = TextMuted))
                Text(
                    text = "$exerciseCount exercises",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextSecondary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun ActiveExerciseCard(
    exerciseGroup: ActiveExerciseGroup,
    exerciseNumber: Int,
    onAddSet: () -> Unit,
    onRemoveSet: (Int) -> Unit,
    onToggleSetComplete: (Int) -> Unit,
    onRemoveExercise: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Exercise Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ExerciseThumbnail(
                        muscleGroup = exerciseGroup.exercise.muscleGroup,
                        equipment = exerciseGroup.exercise.equipment,
                        visualAssetId = exerciseGroup.exercise.visualAssetId,
                        size = 46.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = exerciseGroup.exercise.name,
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Text(
                            text = "${exerciseGroup.exercise.muscleGroup} • ${exerciseGroup.exercise.equipment}",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                    }
                }

                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(imageVector = Icons.Default.MoreVert, contentDescription = "Options", tint = TextMuted)
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false },
                        modifier = Modifier.background(AthleticCardSurfaceElevated)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Remove Exercise", color = DangerRed) },
                            onClick = {
                                showMenu = false
                                onRemoveExercise()
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Set Table Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SET",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold),
                    modifier = Modifier.width(36.dp),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "PREVIOUS",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1.2f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "KG",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "REPS",
                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(44.dp))
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Sets List
            exerciseGroup.sets.forEachIndexed { setIndex, setItem ->
                ActiveSetRow(
                    setItem = setItem,
                    onToggleComplete = { onToggleSetComplete(setIndex) },
                    onDelete = { onRemoveSet(setIndex) }
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // + Add Set Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(AthleticCardSurfaceElevated)
                    .clickable(onClick = onAddSet)
                    .padding(vertical = 10.dp)
                    .testTag("add_set_button_${exerciseGroup.exercise.id}"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Add Set",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    setItem: ActiveSetItem,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val rowBackground = if (setItem.isCompleted) {
        MaterialTheme.colorScheme.primary.copy(alpha = 0.12f)
    } else {
        AthleticCardSurfaceElevated
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(rowBackground)
            .border(
                1.dp,
                if (setItem.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.35f) else GlassBorderSubtle,
                RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Set Number
        Text(
            text = "${setItem.setNumber}",
            style = MaterialTheme.typography.titleSmall.copy(
                color = if (setItem.isCompleted) MaterialTheme.colorScheme.primary else TextPrimary,
                fontWeight = FontWeight.Bold
            ),
            modifier = Modifier.width(36.dp),
            textAlign = TextAlign.Center
        )

        // Previous Target
        Text(
            text = setItem.previousTarget,
            style = MaterialTheme.typography.bodySmall.copy(
                color = TextMuted,
                fontWeight = FontWeight.Medium
            ),
            modifier = Modifier.weight(1.2f),
            textAlign = TextAlign.Center
        )

        // Weight Input
        WorkoutCompactNumericField(
            value = setItem.weightText,
            onValueChange = { setItem.weightText = it },
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(6.dp))

        // Reps Input
        WorkoutCompactNumericField(
            value = setItem.repsText,
            onValueChange = { setItem.repsText = it },
            modifier = Modifier.weight(1f)
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Complete Checkbox Button
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    if (setItem.isCompleted) MaterialTheme.colorScheme.primary else AthleticCardSurface
                )
                .border(
                    1.dp,
                    if (setItem.isCompleted) MaterialTheme.colorScheme.primary else GlassBorder,
                    RoundedCornerShape(10.dp)
                )
                .clickable(onClick = onToggleComplete)
                .testTag("set_check_button_${setItem.setNumber}"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Check,
                contentDescription = "Mark done",
                tint = if (setItem.isCompleted) Color.Black else TextMuted,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun WorkoutCompactNumericField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current

    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            if (input.length <= 6) {
                onValueChange(input)
            }
        },
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Number,
            imeAction = ImeAction.Done
        ),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        textStyle = MaterialTheme.typography.titleSmall.copy(
            color = TextPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        ),
        shape = RoundedCornerShape(10.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = AthleticCardSurface,
            unfocusedContainerColor = AthleticCardSurface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = GlassBorderSubtle
        ),
        modifier = modifier.height(44.dp),
        singleLine = true
    )
}

@Composable
private fun RestTimerBottomBar(
    secondsRemaining: Int,
    onAdd30s: () -> Unit,
    onSkip: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(AthleticCardSurfaceElevated)
            .border(1.dp, RestTimerBlue.copy(alpha = 0.4f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Timer,
                    contentDescription = "Rest Timer",
                    tint = RestTimerBlue,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "REST TIMER",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "${secondsRemaining}s remaining",
                        style = MaterialTheme.typography.titleMedium.copy(color = RestTimerBlue, fontWeight = FontWeight.Black)
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onAdd30s) {
                    Text("+30s", color = TextPrimary, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(6.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(RestTimerBlue.copy(alpha = 0.2f))
                        .clickable(onClick = onSkip)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("SKIP", color = RestTimerBlue, fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExerciseBottomSheet(
    allExercises: List<ExerciseEntity>,
    onDismiss: () -> Unit,
    onExerciseSelected: (ExerciseEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf("All") }

    val filtered = remember(allExercises, searchQuery, selectedMuscle) {
        allExercises.filter { ex ->
            val matchQuery = searchQuery.isBlank() || ex.name.contains(searchQuery, ignoreCase = true)
            val matchMuscle = selectedMuscle == "All" || ex.muscleGroup.equals(selectedMuscle, ignoreCase = true)
            matchQuery && matchMuscle
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(),
        containerColor = AthleticCardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
        ) {
            Text(
                text = "Add Exercise to Session",
                style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search exercise...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                modifier = Modifier.fillMaxWidth().testTag("add_exercise_search_field"),
                shape = RoundedCornerShape(14.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Muscle filter row
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(InitialData.muscleGroups) { m ->
                    val isSel = selectedMuscle == m
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSel) MaterialTheme.colorScheme.primary else AthleticCardSurfaceElevated)
                            .clickable { selectedMuscle = m }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = m,
                            color = if (isSel) Color.Black else TextSecondary,
                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier.height(350.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered, key = { it.id }) { ex ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onExerciseSelected(ex) },
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ExerciseThumbnail(
                                muscleGroup = ex.muscleGroup,
                                equipment = ex.equipment,
                                visualAssetId = ex.visualAssetId,
                                size = 42.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.titleSmall.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                                )
                                Text(
                                    text = "${ex.muscleGroup} • ${ex.equipment}",
                                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
