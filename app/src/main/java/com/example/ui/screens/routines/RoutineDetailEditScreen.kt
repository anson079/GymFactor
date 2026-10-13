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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InitialData
import com.example.data.local.entity.ExerciseEntity
import com.example.data.local.entity.WorkoutRoutineEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.AthleticSecondaryButton
import com.example.ui.components.ExerciseThumbnail
import com.example.ui.components.GlassCard
import com.example.ui.theme.AthleticBackground
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.AthleticCardSurfaceElevated
import com.example.ui.theme.DangerRed
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoutineDetailEditScreen(
    routineId: String?,
    repository: GymRepository,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val allExercises by repository.allExercises.collectAsState(initial = emptyList())

    var routineName by remember { mutableStateOf("") }
    var routineDescription by remember { mutableStateOf("") }
    var targetMuscles by remember { mutableStateOf("Chest, Shoulders") }
    var estimatedMinutes by remember { mutableIntStateOf(45) }
    val selectedExercises = remember { mutableStateListOf<ExerciseEntity>() }
    var showExercisePicker by remember { mutableStateOf(false) }

    // Load routine if editing
    LaunchedEffect(routineId, allExercises) {
        if (routineId != null && selectedExercises.isEmpty() && allExercises.isNotEmpty()) {
            val r = repository.getRoutineById(routineId)
            if (r != null) {
                routineName = r.name
                routineDescription = r.description
                targetMuscles = r.targetMuscles
                estimatedMinutes = r.estimatedMinutes

                val ids = r.exerciseIdsJson.split(",").filter { it.isNotBlank() }
                ids.forEach { id ->
                    val ex = allExercises.find { it.id == id }
                    if (ex != null && !selectedExercises.contains(ex)) {
                        selectedExercises.add(ex)
                    }
                }
            }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = AthleticBackground,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (routineId != null) "Edit Routine" else "Create Routine",
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = TextPrimary)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = AthleticBackground)
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = routineName,
                    onValueChange = { routineName = it },
                    label = { Text("Routine Name") },
                    placeholder = { Text("e.g. Upper Body Strength") },
                    modifier = Modifier.fillMaxWidth().testTag("routine_name_input"),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AthleticCardSurface,
                        unfocusedContainerColor = AthleticCardSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = GlassBorderSubtle
                    )
                )
            }

            item {
                OutlinedTextField(
                    value = routineDescription,
                    onValueChange = { routineDescription = it },
                    label = { Text("Description") },
                    placeholder = { Text("Purpose or focus of this routine") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = AthleticCardSurface,
                        unfocusedContainerColor = AthleticCardSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = GlassBorderSubtle
                    )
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
                        style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                    )
                    Text(
                        text = "+ Add Exercise",
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier
                            .clickable { showExercisePicker = true }
                            .testTag("routine_add_exercise_picker")
                    )
                }
            }

            itemsIndexed(selectedExercises, key = { _, it -> it.id }) { index, ex ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp)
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
                            size = 46.dp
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
                        IconButton(onClick = { selectedExercises.removeAt(index) }) {
                            Icon(imageVector = Icons.Default.DeleteOutline, contentDescription = "Remove", tint = DangerRed)
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
                AthleticPrimaryButton(
                    text = "SAVE ROUTINE",
                    onClick = {
                        if (routineName.isNotBlank()) {
                            coroutineScope.launch {
                                val id = routineId ?: "routine_${UUID.randomUUID()}"
                                val entity = WorkoutRoutineEntity(
                                    id = id,
                                    name = routineName.trim(),
                                    description = routineDescription.trim(),
                                    targetMuscles = targetMuscles,
                                    exerciseIdsJson = selectedExercises.joinToString(",") { it.id },
                                    estimatedMinutes = estimatedMinutes,
                                    isCustom = true
                                )
                                repository.saveRoutine(entity)
                                onNavigateBack()
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "save_routine_button"
                )
            }
        }
    }

    // Exercise Picker Sheet
    if (showExercisePicker) {
        var query by remember { mutableStateOf("") }
        var filterMuscle by remember { mutableStateOf("All") }

        val filtered = remember(allExercises, query, filterMuscle) {
            allExercises.filter { ex ->
                val mQuery = query.isBlank() || ex.name.contains(query, ignoreCase = true)
                val mMuscle = filterMuscle == "All" || ex.muscleGroup.equals(filterMuscle, ignoreCase = true)
                mQuery && mMuscle
            }
        }

        ModalBottomSheet(
            onDismissRequest = { showExercisePicker = false },
            sheetState = rememberModalBottomSheetState(),
            containerColor = AthleticCardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .padding(bottom = 24.dp)
            ) {
                Text(
                    text = "Select Exercises",
                    style = MaterialTheme.typography.titleLarge.copy(color = TextPrimary, fontWeight = FontWeight.Bold)
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search...", color = TextMuted) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextMuted) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(InitialData.muscleGroups) { m ->
                        val isSel = filterMuscle == m
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) MaterialTheme.colorScheme.primary else AthleticCardSurfaceElevated)
                                .clickable { filterMuscle = m }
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

                Spacer(modifier = Modifier.height(12.dp))

                LazyColumn(modifier = Modifier.height(350.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filtered, key = { it.id }) { ex ->
                        val isAdded = selectedExercises.any { it.id == ex.id }
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (isAdded) {
                                        selectedExercises.removeAll { it.id == ex.id }
                                    } else {
                                        selectedExercises.add(ex)
                                    }
                                },
                            highlight = isAdded,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseThumbnail(
                                    muscleGroup = ex.muscleGroup,
                                    equipment = ex.equipment,
                                    visualAssetId = ex.visualAssetId,
                                    size = 40.dp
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
                                if (isAdded) {
                                    Text("Added", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                                } else {
                                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add", tint = TextMuted)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
