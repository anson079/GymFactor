package com.example.ui.screens.exercises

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.InitialData
import com.example.data.exercises.ExerciseCatalog
import com.example.data.local.entity.ExerciseEntity
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.AthleticSecondaryButton
import com.example.ui.components.ExerciseThumbnail
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassTextField
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseLibraryScreen(
    repository: GymRepository,
    onSelectExercise: ((ExerciseEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val allExercises by repository.allExercises.collectAsState(initial = emptyList())

    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscle by remember { mutableStateOf("All") }
    var selectedEquipment by remember { mutableStateOf("All Equipment") }
    var showOnlyFavorites by remember { mutableStateOf(false) }
    var showOnlyCustom by remember { mutableStateOf(false) }

    var selectedExerciseForDetail by remember { mutableStateOf<ExerciseEntity?>(null) }
    var showAddCustomDialog by remember { mutableStateOf(false) }

    // Custom exercise dialog fields
    var customName by remember { mutableStateOf("") }
    var customMuscle by remember { mutableStateOf("Chest") }
    var customEquipment by remember { mutableStateOf("Barbell") }
    var customInstructions by remember { mutableStateOf("") }

    val filtered = remember(allExercises, searchQuery, selectedMuscle, selectedEquipment, showOnlyFavorites, showOnlyCustom) {
        val q = searchQuery.trim().lowercase()
        allExercises.filter { ex ->
            val matchesMuscle = selectedMuscle == "All" ||
                ex.muscleGroup.equals(selectedMuscle, ignoreCase = true) ||
                ex.category.equals(selectedMuscle, ignoreCase = true)

            val matchesEquipment = selectedEquipment == "All Equipment" || selectedEquipment == "All" ||
                ex.equipment.equals(selectedEquipment, ignoreCase = true)

            val matchesFavorites = !showOnlyFavorites || ex.isFavorite
            val matchesCustom = !showOnlyCustom || ex.isCustom

            val matchesQuery = q.isEmpty() ||
                ex.name.lowercase().contains(q) ||
                ex.aliases.lowercase().contains(q) ||
                ex.muscleGroup.lowercase().contains(q) ||
                ex.category.lowercase().contains(q) ||
                ex.primaryMuscle.lowercase().contains(q) ||
                ex.secondaryMuscles.lowercase().contains(q) ||
                ex.equipment.lowercase().contains(q) ||
                ex.instructions.lowercase().contains(q) ||
                ex.executionCues.lowercase().contains(q)

            matchesMuscle && matchesEquipment && matchesFavorites && matchesCustom && matchesQuery
        }
    }


    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .imePadding()
    ) {
        // Top Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Exercise Library",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${filtered.size} movements catalogued",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            }

            AthleticPrimaryButton(
                text = "New",
                icon = Icons.Default.Add,
                onClick = { showAddCustomDialog = true },
                testTag = "create_custom_exercise_button"
            )
        }

        // Search Bar
        Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
            GlassTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = "Search Bayesian curls, bench, deadlift, RDL...",
                leadingIcon = Icons.Default.Search,
                testTag = "exercise_search_input"
            )
        }

        // Quick Toggle Chips: Favorites & Custom
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (showOnlyFavorites) MaterialTheme.colorScheme.primary else GlassSurface)
                    .clickable { showOnlyFavorites = !showOnlyFavorites }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (showOnlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = null,
                        tint = if (showOnlyFavorites) Color.Black else TextSecondary,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Favorites",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (showOnlyFavorites) Color.Black else TextSecondary,
                        fontWeight = if (showOnlyFavorites) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (showOnlyCustom) MaterialTheme.colorScheme.primary else GlassSurface)
                    .clickable { showOnlyCustom = !showOnlyCustom }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
            ) {
                Text(
                    text = "Custom Movements",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (showOnlyCustom) Color.Black else TextSecondary,
                    fontWeight = if (showOnlyCustom) FontWeight.Bold else FontWeight.Normal
                )
            }
        }

        // Category Filter Chips (All 15 Families)
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(InitialData.muscleGroups) { group ->
                val isSelected = selectedMuscle == group
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary else GlassSurface)
                        .clickable { selectedMuscle = group }
                        .padding(horizontal = 14.dp, vertical = 7.dp)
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

        // Equipment Filter Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(InitialData.equipments) { equip ->
                val isSelected = selectedEquipment == equip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else GlassSurface)
                        .clickable { selectedEquipment = equip }
                        .padding(horizontal = 12.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = equip,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else TextMuted,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Exercises List
        if (filtered.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(44.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No Exercises Found",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Try adjusting your filters or search keywords.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    AthleticPrimaryButton(
                        text = "Create Custom Exercise",
                        icon = Icons.Default.Add,
                        onClick = {
                            customName = searchQuery
                            showAddCustomDialog = true
                        }
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(filtered) { exercise ->
                    ExerciseRowItem(
                        exercise = exercise,
                        onFavoriteToggle = {
                            coroutineScope.launch {
                                repository.toggleFavorite(exercise.id, !exercise.isFavorite)
                            }
                        },
                        onClick = {
                            if (onSelectExercise != null) {
                                onSelectExercise(exercise)
                            } else {
                                selectedExerciseForDetail = exercise
                            }
                        }
                    )
                }
            }
        }
    }

    // Comprehensive MacroFactor-Grade Exercise Detail Bottom Sheet
    selectedExerciseForDetail?.let { ex ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedExerciseForDetail = null },
            sheetState = sheetState,
            containerColor = AthleticCardSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 12.dp)
            ) {
                // Header with Image, Titles, and Favorite Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ExerciseThumbnail(
                        muscleGroup = ex.muscleGroup,
                        equipment = ex.equipment,
                        size = 56.dp
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ex.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            NeonBadge(text = if (ex.category.isNotBlank()) ex.category.uppercase() else ex.muscleGroup.uppercase())
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "• ${ex.equipment}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    IconButton(
                        onClick = {
                            coroutineScope.launch {
                                val nextFav = !ex.isFavorite
                                repository.toggleFavorite(ex.id, nextFav)
                                selectedExerciseForDetail = ex.copy(isFavorite = nextFav)
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (ex.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite",
                            tint = if (ex.isFavorite) Color(0xFFFF4081) else TextMuted,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Meta Pill Tags (Movement Type, Mechanics, Tracking)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (ex.movementType.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GlassSurface)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = ex.movementType,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    if (ex.forceType.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GlassSurface)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = ex.forceType,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    if (ex.trackingType.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(GlassSurface)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = ex.trackingType.replace("_", " "),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Primary & Secondary Muscles
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(GlassSurface)
                        .padding(14.dp)
                ) {
                    Text(
                        text = "PRIMARY TARGET",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (ex.primaryMuscle.isNotBlank()) ex.primaryMuscle else ex.muscleGroup,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium
                    )

                    if (ex.secondaryMuscles.isNotBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "SYNERGISTS & STABILIZERS",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = ex.secondaryMuscles,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }

                // Setup & Starting Position
                if (ex.startingPosition.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Setup & Starting Position",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ex.startingPosition,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 22.sp
                    )
                }

                // Step-by-Step Instructions
                if (ex.instructions.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Step-by-Step Execution",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ex.instructions,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary,
                        lineHeight = 22.sp
                    )
                }

                // Form Cues / Coaching Tips
                if (ex.executionCues.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Form Cues & Mind-Muscle Focus",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ex.executionCues,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        lineHeight = 22.sp
                    )
                }

                // Common Mistakes to Avoid
                if (ex.commonMistakes.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFFF5252).copy(alpha = 0.08f))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = "COMMON MISTAKES TO AVOID",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFFF8A80),
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = ex.commonMistakes,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            lineHeight = 20.sp
                        )
                    }
                }

                // Variations & Alternatives
                if (ex.variations.isNotBlank() || ex.alternatives.isNotBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Variations & Equipment Alternatives",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val chips = (ex.variations.split(",") + ex.alternatives.split(","))
                        .map { it.trim() }
                        .filter { it.isNotBlank() }
                        .distinct()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        chips.take(4).forEach { variation ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GlassSurface)
                                    .clickable {
                                        searchQuery = variation
                                        selectedExerciseForDetail = null
                                    }
                                    .padding(horizontal = 10.dp, vertical = 5.dp)
                            ) {
                                Text(
                                    text = variation,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }

                if (ex.aliases.isNotBlank()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Aliases: ${ex.aliases}",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (onSelectExercise != null) {
                        AthleticPrimaryButton(
                            text = "Add to Workout",
                            onClick = {
                                onSelectExercise(ex)
                                selectedExerciseForDetail = null
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    AthleticSecondaryButton(
                        text = "Close",
                        onClick = { selectedExerciseForDetail = null },
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }


    // Add Custom Exercise Dialog
    if (showAddCustomDialog) {
        AlertDialog(
            onDismissRequest = { showAddCustomDialog = false },
            title = {
                Text(
                    text = "Create Custom Exercise",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Exercise Name",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    GlassTextField(
                        value = customName,
                        onValueChange = { customName = it },
                        placeholder = "e.g., Incline Bayesian Curl",
                        testTag = "custom_exercise_name_field"
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Target Muscle Group",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(InitialData.muscleGroups.filter { it != "All" }) { group ->
                            val isSel = customMuscle == group
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else GlassSurface)
                                    .clickable { customMuscle = group }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = group,
                                    fontSize = 11.sp,
                                    color = if (isSel) Color.Black else TextSecondary,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Equipment",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(InitialData.equipments.filter { it != "All" && it != "All Equipment" }) { eq ->
                            val isSel = customEquipment == eq
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) MaterialTheme.colorScheme.primary else GlassSurface)
                                    .clickable { customEquipment = eq }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = eq,
                                    fontSize = 11.sp,
                                    color = if (isSel) Color.Black else TextSecondary,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Form Instructions (Optional)",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    GlassTextField(
                        value = customInstructions,
                        onValueChange = { customInstructions = it },
                        placeholder = "Key cues and range of motion notes",
                        singleLine = false,
                        testTag = "custom_exercise_instructions_field"
                    )
                }
            },
            confirmButton = {
                AthleticPrimaryButton(
                    text = "Save Exercise",
                    enabled = customName.isNotBlank(),
                    onClick = {
                        val newEx = ExerciseEntity(
                            id = "custom_" + UUID.randomUUID().toString().take(8),
                            name = customName.trim(),
                            muscleGroup = customMuscle,
                            equipment = customEquipment,
                            secondaryMuscles = "",
                            instructions = customInstructions.trim(),
                            isCustom = true,
                            visualAssetId = "",
                            aliases = customName.trim()
                        )
                        coroutineScope.launch {
                            repository.insertCustomExercise(newEx)
                            showAddCustomDialog = false
                            customName = ""
                            customInstructions = ""
                        }
                    },
                    testTag = "save_custom_exercise_button"
                )
            },
            dismissButton = {
                TextButton(onClick = { showAddCustomDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
            containerColor = GlassSurfaceElevated
        )
    }
}

@Composable
fun ExerciseRowItem(
    exercise: ExerciseEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    onFavoriteToggle: (() -> Unit)? = null
) {
    GlassCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("exercise_item_${exercise.id}"),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = GlassSurface,
        borderColor = GlassBorderSubtle
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseThumbnail(
                muscleGroup = exercise.muscleGroup,
                equipment = exercise.equipment,
                size = 46.dp
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = exercise.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (exercise.isCustom) {
                        Spacer(modifier = Modifier.width(6.dp))
                        NeonBadge(text = "CUSTOM")
                    }
                }
                Spacer(modifier = Modifier.height(3.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val displayCat = if (exercise.category.isNotBlank()) exercise.category else exercise.muscleGroup
                    Text(
                        text = "$displayCat • ${exercise.equipment}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    if (exercise.movementType.isNotBlank()) {
                        Text(
                            text = " • ${exercise.movementType}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            if (onFavoriteToggle != null) {
                IconButton(
                    onClick = onFavoriteToggle,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (exercise.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (exercise.isFavorite) Color(0xFFFF4081) else TextMuted.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            } else {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Details",
                    tint = TextMuted,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

