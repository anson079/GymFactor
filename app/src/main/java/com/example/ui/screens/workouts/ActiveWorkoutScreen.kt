package com.example.ui.screens.workouts

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.LineHeightStyle
import com.example.data.local.WeightUnit
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.data.local.entity.WorkoutSessionEntity
import com.example.data.local.entity.WorkoutSetEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.AthleticSecondaryButton
import com.example.ui.components.ExerciseThumbnail
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.BrightCyanAccent
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.LocalGymThemeState
import com.example.ui.theme.RestTimerBlue
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveWorkoutScreen(
    repository: GymRepository,
    routineId: String?,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val themeState = LocalGymThemeState.current
    val coroutineScope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val sessionId = remember { "session_" + UUID.randomUUID().toString().take(8) }
    var workoutTitle by remember { mutableStateOf("Quick Workout") }
    var elapsedSeconds by remember { mutableLongStateOf(0L) }
    var isTimerRunning by remember { mutableStateOf(true) }

    // Rest timer state
    var restSecondsRemaining by remember { mutableIntStateOf(0) }
    var isRestTimerActive by remember { mutableStateOf(false) }

    val exerciseGroups = remember { mutableStateListOf<ActiveExerciseGroup>() }
    var showAddExerciseSheet by remember { mutableStateOf(false) }
    var showFinishDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    // Load initial routine if provided
    LaunchedEffect(routineId) {
        if (routineId != null) {
            val routine = repository.getRoutineById(routineId)
            if (routine != null) {
                workoutTitle = routine.name
                val exIds = routine.exerciseIdsJson.split(",").filter { it.isNotBlank() }
                for (id in exIds) {
                    val ex = repository.getExerciseById(id.trim())
                    if (ex != null) {
                        val defaultWeight = if (themeState.weightUnit == WeightUnit.KG) "60.0" else "135.0"
                        val sets = mutableStateListOf<ActiveSetItem>()
                        repeat(3) { setIdx ->
                            sets.add(
                                ActiveSetItem(
                                    setNumber = setIdx + 1,
                                    initialWeight = defaultWeight,
                                    initialReps = "10",
                                    previousTarget = "$defaultWeight × 10"
                                )
                            )
                        }
                        exerciseGroups.add(ActiveExerciseGroup(ex, sets))
                    }
                }
            }
        }
    }

    // Workout duration timer
    LaunchedEffect(isTimerRunning) {
        while (isTimerRunning) {
            delay(1000)
            elapsedSeconds++
        }
    }

    // Rest timer countdown
    LaunchedEffect(isRestTimerActive, restSecondsRemaining) {
        if (isRestTimerActive && restSecondsRemaining > 0) {
            delay(1000)
            restSecondsRemaining--
            if (restSecondsRemaining <= 0) {
                isRestTimerActive = false
            }
        }
    }

    LiquidGlassBackground(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    GlassIconButton(
                        onClick = { showCancelDialog = true },
                        icon = Icons.Default.Close,
                        contentDescription = "Cancel workout",
                        tint = DangerRed
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = workoutTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatDuration(elapsedSeconds),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                AthleticPrimaryButton(
                    text = "Finish",
                    onClick = {
                        focusManager.clearFocus()
                        showFinishDialog = true
                    },
                    modifier = Modifier.testTag("finish_workout_button")
                )
            }

            // Exercise list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (exerciseGroups.isEmpty()) {
                    item {
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 24.dp),
                            backgroundColor = GlassSurface,
                            borderColor = GlassBorderSubtle
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Session is Empty",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Add exercises to start tracking weight, reps, and volume.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                AthleticPrimaryButton(
                                    text = "Add Exercise",
                                    icon = Icons.Default.Add,
                                    onClick = { showAddExerciseSheet = true },
                                    testTag = "empty_add_exercise_button"
                                )
                            }
                        }
                    }
                } else {
                    items(exerciseGroups) { group ->
                        ActiveExerciseCard(
                            group = group,
                            onAddSet = {
                                val lastSet = group.sets.lastOrNull()
                                val nextSetNum = nextSetNumberFor(group.sets)
                                val defaultAddW = if (themeState.weightUnit == WeightUnit.KG) "50.0" else "115.0"
                                group.sets.add(
                                    ActiveSetItem(
                                        setNumber = nextSetNum,
                                        initialWeight = lastSet?.weightText ?: defaultAddW,
                                        initialReps = lastSet?.repsText ?: "10",
                                        previousTarget = lastSet?.let { "${it.weightText} × ${it.repsText}" } ?: "$defaultAddW × 10"
                                    )
                                )
                            },
                            onDeleteSet = { setItem ->
                                group.sets.remove(setItem)
                            },
                            onRemoveExercise = {
                                exerciseGroups.remove(group)
                            },
                            onSetCompletedChanged = { isCompleted ->
                                if (isCompleted) {
                                    restSecondsRemaining = themeState.defaultRestTimerSeconds
                                    isRestTimerActive = true
                                }
                            }
                        )
                    }

                    item {
                        AthleticSecondaryButton(
                            text = "Add Exercise",
                            icon = Icons.Default.Add,
                            onClick = { showAddExerciseSheet = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            testTag = "add_exercise_to_workout_button"
                        )
                    }
                }
            }

            // Rest Timer Bottom Bar (if active)
            AnimatedVisibility(
                visible = isRestTimerActive,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                RestTimerBottomBar(
                    secondsRemaining = restSecondsRemaining,
                    onAdd30 = { restSecondsRemaining += 30 },
                    onSkip = {
                        isRestTimerActive = false
                        restSecondsRemaining = 0
                    }
                )
            }
        }

        // Add Exercise Bottom Sheet
        if (showAddExerciseSheet) {
            AddExerciseBottomSheet(
                repository = repository,
                onDismiss = { showAddExerciseSheet = false },
                onExerciseSelected = { selectedExercise ->
                    val defaultAddW = if (themeState.weightUnit == WeightUnit.KG) "50.0" else "115.0"
                    val sets = mutableStateListOf<ActiveSetItem>()
                    repeat(3) { i ->
                        sets.add(
                            ActiveSetItem(
                                setNumber = i + 1,
                                initialWeight = defaultAddW,
                                initialReps = "10",
                                previousTarget = "$defaultAddW × 10"
                            )
                        )
                    }
                    exerciseGroups.add(ActiveExerciseGroup(selectedExercise, sets))
                    showAddExerciseSheet = false
                }
            )
        }

        // Finish Confirmation Dialog
        if (showFinishDialog) {
            val totalCompletedSets = exerciseGroups.sumOf { group -> group.sets.count { it.isCompleted } }
            val totalVolume = exerciseGroups.sumOf { group ->
                group.sets.filter { it.isCompleted }.sumOf {
                    val w = it.weightText.toDoubleOrNull() ?: 0.0
                    val r = it.repsText.toIntOrNull() ?: 0
                    w * r
                }
            }

            AlertDialog(
                onDismissRequest = { showFinishDialog = false },
                title = { Text("Finish Workout", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text(
                            text = "Ready to log this workout?",
                            color = TextSecondary,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "• Duration: ${formatDuration(elapsedSeconds)}",
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "• Completed Sets: $totalCompletedSets",
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodySmall
                        )
                        Text(
                            text = "• Total Volume: ${"%.1f".format(totalVolume)} ${themeState.weightUnit.shortLabel}",
                            color = TextPrimary,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                },
                confirmButton = {
                    var isSavingWorkout by remember { mutableStateOf(false) }
                    AthleticPrimaryButton(
                        text = if (isSavingWorkout) "Saving..." else "Save & Finish",
                        enabled = !isSavingWorkout,
                        onClick = {
                            if (isSavingWorkout) return@AthleticPrimaryButton
                            isSavingWorkout = true
                            coroutineScope.launch {
                                try {
                                    val nowMillis = System.currentTimeMillis()
                                    val volKg = if (themeState.weightUnit == WeightUnit.KG) totalVolume else WeightUnit.lbsToKg(totalVolume)
                                    val volLbs = if (themeState.weightUnit == WeightUnit.LBS) totalVolume else WeightUnit.kgToLbs(totalVolume)

                                    val session = WorkoutSessionEntity(
                                        id = sessionId,
                                        routineId = routineId,
                                        routineName = workoutTitle,
                                        startTimeMillis = nowMillis - elapsedSeconds * 1000L,
                                        endTimeMillis = nowMillis,
                                        dateEpochMillis = nowMillis,
                                        durationSeconds = elapsedSeconds,
                                        totalVolumeKg = volKg,
                                        totalVolumeLbs = volLbs,
                                        totalSetsCompleted = totalCompletedSets,
                                        completedSetsCount = totalCompletedSets,
                                        notes = "Completed $workoutTitle"
                                    )
                                    repository.saveSession(session)

                                    exerciseGroups.forEach { group ->
                                        group.sets.forEach { setItem ->
                                            val w = setItem.weightText.toDoubleOrNull() ?: 0.0
                                            val r = setItem.repsText.toIntOrNull() ?: 0
                                            val wKg = if (themeState.weightUnit == WeightUnit.KG) w else WeightUnit.lbsToKg(w)
                                            val wLbs = if (themeState.weightUnit == WeightUnit.LBS) w else WeightUnit.kgToLbs(w)

                                            val setEntity = WorkoutSetEntity(
                                                id = setItem.id,
                                                sessionId = sessionId,
                                                exerciseId = group.exercise.id,
                                                exerciseName = group.exercise.name,
                                                setOrder = setItem.setNumber,
                                                setNumber = setItem.setNumber,
                                                weightKg = wKg,
                                                weightLbs = wLbs,
                                                reps = r,
                                                isCompleted = setItem.isCompleted,
                                                isPersonalRecord = setItem.isPr
                                            )
                                            repository.saveSet(setEntity)
                                        }
                                    }

                                    showFinishDialog = false
                                    onNavigateBack()
                                } finally {
                                    isSavingWorkout = false
                                }
                            }
                        },
                        testTag = "confirm_finish_workout_button"
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showFinishDialog = false }) {
                        Text("Keep Editing", color = TextMuted)
                    }
                },
                containerColor = GlassSurfaceElevated
            )
        }

        // Cancel Dialog
        if (showCancelDialog) {
            AlertDialog(
                onDismissRequest = { showCancelDialog = false },
                title = { Text("Discard Workout?", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = { Text("All progress in this session will be discarded.", color = TextSecondary) },
                confirmButton = {
                    AthleticPrimaryButton(
                        text = "Discard",
                        accentColor = DangerRed,
                        onClick = {
                            showCancelDialog = false
                            onNavigateBack()
                        }
                    )
                },
                dismissButton = {
                    TextButton(onClick = { showCancelDialog = false }) {
                        Text("Resume", color = TextMuted)
                    }
                },
                containerColor = GlassSurfaceElevated
            )
        }
    }
}

@Composable
private fun ActiveExerciseCard(
    group: ActiveExerciseGroup,
    onAddSet: () -> Unit,
    onDeleteSet: (ActiveSetItem) -> Unit,
    onRemoveExercise: () -> Unit,
    onSetCompletedChanged: (Boolean) -> Unit
) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        backgroundColor = GlassSurface,
        borderColor = GlassBorderSubtle
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp)) {
            // Exercise Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExerciseThumbnail(
                        muscleGroup = group.exercise.muscleGroup,
                        equipment = group.exercise.equipment,
                        size = 40.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = group.exercise.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${group.exercise.muscleGroup} • ${group.exercise.equipment}",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    }
                }

                IconButton(onClick = onRemoveExercise) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove exercise",
                        tint = TextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Table Header
            val themeState = LocalGymThemeState.current
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SET",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(28.dp),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "PREV",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.weight(0.9f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = themeState.weightUnit.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1.4f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "REPS",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1.05f),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "DONE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.width(34.dp),
                    textAlign = TextAlign.Center
                )
            }

            // Sets list
            group.sets.forEach { setItem ->
                ActiveSetRow(
                    setItem = setItem,
                    onDelete = { onDeleteSet(setItem) },
                    onCompletedToggled = {
                        setItem.isCompleted = !setItem.isCompleted
                        onSetCompletedChanged(setItem.isCompleted)
                    }
                )
                Spacer(modifier = Modifier.height(6.dp))
            }

            // Add Set Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(onClick = onAddSet) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Add Set",
                        color = MaterialTheme.colorScheme.primary,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveSetRow(
    setItem: ActiveSetItem,
    onDelete: () -> Unit,
    onCompletedToggled: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (setItem.isCompleted) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f) else Color.Transparent)
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Set number badge
        Box(
            modifier = Modifier
                .width(28.dp)
                .height(40.dp)
                .background(GlassSurface, RoundedCornerShape(8.dp))
                .border(1.dp, GlassBorderSubtle, RoundedCornerShape(8.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "${setItem.setNumber}",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Previous Target
        Text(
            text = setItem.previousTarget,
            style = MaterialTheme.typography.labelSmall,
            color = TextMuted,
            modifier = Modifier.weight(0.9f),
            textAlign = TextAlign.Center,
            maxLines = 1
        )

        Spacer(modifier = Modifier.width(5.dp))

        // Weight Input (Decimals supported)
        WorkoutNumericInput(
            value = setItem.weightText,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() || it == '.' }
                if (filtered.count { it == '.' } <= 1 && filtered.length <= 6) {
                    setItem.weightText = filtered
                }
            },
            modifier = Modifier.weight(1.4f),
            isDecimal = true,
            testTag = "set_weight_field_${setItem.setNumber}"
        )

        Spacer(modifier = Modifier.width(5.dp))

        // Reps Input (Whole numbers)
        WorkoutNumericInput(
            value = setItem.repsText,
            onValueChange = { input ->
                val filtered = input.filter { it.isDigit() }
                if (filtered.length <= 4) {
                    setItem.repsText = filtered
                }
            },
            modifier = Modifier.weight(1.05f),
            isDecimal = false,
            testTag = "set_reps_field_${setItem.setNumber}"
        )

        Spacer(modifier = Modifier.width(4.dp))

        // Done Checkbox button
        Box(
            modifier = Modifier
                .size(34.dp)
                .background(
                    if (setItem.isCompleted) MaterialTheme.colorScheme.primary else GlassSurface,
                    RoundedCornerShape(10.dp)
                )
                .border(
                    1.dp,
                    if (setItem.isCompleted) MaterialTheme.colorScheme.primary else GlassBorder,
                    RoundedCornerShape(10.dp)
                )
                .clickable(onClick = onCompletedToggled)
                .testTag("set_done_button_${setItem.setNumber}"),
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
fun WorkoutNumericInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isDecimal: Boolean = true,
    testTag: String = "numeric_field"
) {
    val focusManager = LocalFocusManager.current
    var isFocused by remember { mutableStateOf(false) }

    val borderColor = if (isFocused) {
        MaterialTheme.colorScheme.primary
    } else {
        GlassBorderSubtle
    }

    Box(
        modifier = modifier
            .height(40.dp)
            .background(AthleticCardSurface, RoundedCornerShape(10.dp))
            .border(
                width = if (isFocused) 1.5.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            )
            .padding(horizontal = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .onFocusChanged { isFocused = it.isFocused }
                .testTag(testTag),
            singleLine = true,
            textStyle = TextStyle(
                color = TextPrimary,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                platformStyle = PlatformTextStyle(includeFontPadding = false),
                lineHeight = 18.sp,
                lineHeightStyle = LineHeightStyle(
                    alignment = LineHeightStyle.Alignment.Center,
                    trim = LineHeightStyle.Trim.Both
                )
            ),
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isDecimal) KeyboardType.Decimal else KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(
                onDone = { focusManager.clearFocus() }
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (value.isEmpty()) {
                        Text(
                            text = if (isDecimal) "0.0" else "0",
                            style = TextStyle(
                                color = TextMuted.copy(alpha = 0.5f),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Normal,
                                textAlign = TextAlign.Center,
                                platformStyle = PlatformTextStyle(includeFontPadding = false),
                                lineHeight = 18.sp,
                                lineHeightStyle = LineHeightStyle(
                                    alignment = LineHeightStyle.Alignment.Center,
                                    trim = LineHeightStyle.Trim.Both
                                )
                            ),
                            maxLines = 1
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}

@Composable
private fun RestTimerBottomBar(
    secondsRemaining: Int,
    onAdd30: () -> Unit,
    onSkip: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        backgroundColor = GlassSurfaceElevated,
        borderColor = RestTimerBlue.copy(alpha = 0.5f),
        borderWidth = 1.2.dp,
        elevation = 6.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(RestTimerBlue.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = "Rest Timer",
                        tint = RestTimerBlue,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "REST INTERVAL",
                        style = MaterialTheme.typography.labelSmall,
                        color = RestTimerBlue,
                        fontWeight = FontWeight.Black,
                        fontSize = 10.sp
                    )
                    Text(
                        text = formatTimer(secondsRemaining),
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }

            Row {
                AthleticSecondaryButton(
                    text = "+30s",
                    onClick = onAdd30
                )
                Spacer(modifier = Modifier.width(8.dp))
                AthleticPrimaryButton(
                    text = "Skip",
                    accentColor = RestTimerBlue,
                    onClick = onSkip
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExerciseBottomSheet(
    repository: GymRepository,
    onDismiss: () -> Unit,
    onExerciseSelected: (ExerciseEntity) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf("All") }
    val allExercises by repository.allExercises.collectAsState(initial = emptyList())

    val filtered = remember(allExercises, searchQuery, selectedMuscle) {
        val q = searchQuery.trim().lowercase()
        allExercises.filter { ex ->
            val matchesMuscle = selectedMuscle == "All" ||
                ex.muscleGroup.equals(selectedMuscle, ignoreCase = true) ||
                ex.category.equals(selectedMuscle, ignoreCase = true)
            val matchesQuery = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.aliases.lowercase().contains(q) ||
                ex.muscleGroup.lowercase().contains(q) ||
                ex.category.lowercase().contains(q) ||
                ex.primaryMuscle.lowercase().contains(q) ||
                ex.secondaryMuscles.lowercase().contains(q) ||
                ex.equipment.lowercase().contains(q)
            matchesMuscle && matchesQuery
        }
    }


    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AthleticCardSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            Text(
                text = "Add Exercise to Session",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search Bayesian curls, bench, squat...", color = TextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("add_exercise_search_field"),
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = GlassSurface,
                    unfocusedContainerColor = GlassSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = GlassBorderSubtle
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Muscle filter chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(InitialData.muscleGroups) { group ->
                    val isSelected = selectedMuscle == group
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) MaterialTheme.colorScheme.primary else GlassSurface)
                            .clickable { selectedMuscle = group }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = group,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSelected) Color.Black else TextSecondary,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(350.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filtered) { ex ->
                    GlassCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onExerciseSelected(ex) },
                        shape = RoundedCornerShape(14.dp),
                        backgroundColor = GlassSurface,
                        borderColor = GlassBorderSubtle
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
                                size = 38.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ex.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${ex.muscleGroup} • ${ex.equipment}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

internal fun nextSetNumberFor(sets: List<ActiveSetItem>): Int {
    return (sets.maxOfOrNull { it.setNumber } ?: 0) + 1
}

private fun formatDuration(seconds: Long): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
}

private fun formatTimer(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return String.format(java.util.Locale.US, "%02d:%02d", mins, secs)
}
