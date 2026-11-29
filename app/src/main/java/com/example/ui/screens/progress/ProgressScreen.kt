package com.example.ui.screens.progress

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.WeightUnit
import com.example.data.repository.GymRepository
import com.example.ui.components.AthleticSecondaryButton
import com.example.ui.components.GlassCard
import com.example.ui.components.HeroGlassCard
import com.example.ui.components.NeonBadge
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.LocalGymThemeState
import com.example.ui.theme.PrGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProgressScreen(
    repository: GymRepository,
    onOpenCoach: () -> Unit,
    modifier: Modifier = Modifier
) {
    val completedSessions by repository.completedSessions.collectAsState(initial = emptyList())
    val completedSets by repository.allCompletedSets.collectAsState(initial = emptyList())

    val themeState = LocalGymThemeState.current

    val totalVolume = remember(completedSessions, themeState.weightUnit) {
        completedSessions.fold(0.0) { acc, s ->
            val vol = if (themeState.weightUnit == WeightUnit.KG) {
                if (s.totalVolumeKg > 0.0) s.totalVolumeKg else WeightUnit.lbsToKg(s.totalVolumeLbs)
            } else {
                if (s.totalVolumeLbs > 0.0) s.totalVolumeLbs else WeightUnit.kgToLbs(s.totalVolumeKg)
            }
            acc + vol
        }
    }

    // Compute genuine PRs per exercise from actual completed sets in current weight unit
    val personalRecords = remember(completedSets, themeState.weightUnit) {
        completedSets
            .filter { it.isCompleted && (it.weightLbs > 0 || it.weightKg > 0) && it.exerciseName.isNotBlank() }
            .groupBy { it.exerciseName }
            .map { (name, sets) ->
                val maxSet = sets.maxByOrNull {
                    if (themeState.weightUnit == WeightUnit.KG) {
                        if (it.weightKg > 0.0) it.weightKg else WeightUnit.lbsToKg(it.weightLbs)
                    } else {
                        if (it.weightLbs > 0.0) it.weightLbs else WeightUnit.kgToLbs(it.weightKg)
                    }
                } ?: sets.first()
                val bestWeight = if (themeState.weightUnit == WeightUnit.KG) {
                    if (maxSet.weightKg > 0.0) maxSet.weightKg else WeightUnit.lbsToKg(maxSet.weightLbs)
                } else {
                    if (maxSet.weightLbs > 0.0) maxSet.weightLbs else WeightUnit.kgToLbs(maxSet.weightKg)
                }
                // Epley formula for estimated 1RM: w * (1 + r / 30)
                val e1rm = if (maxSet.reps > 1) {
                    bestWeight * (1.0 + maxSet.reps / 30.0)
                } else {
                    bestWeight
                }
                PersonalRecordItem(
                    exerciseName = name,
                    muscleGroup = "Strength",
                    equipment = "Lift",
                    maxWeightKg = bestWeight,
                    repsAchieved = maxSet.reps,
                    estimated1Rm = e1rm,
                    dateAchieved = "Recent Session"
                )
            }
            .sortedByDescending { it.maxWeightKg }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        item {
            Text(
                text = "Progress & Records",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Genuine lifetime volume and personal records",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }

        // Summary Hero
        item {
            HeroGlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    NeonBadge(text = "VOLUME & INTENSITY")
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "${"%.1f".format(totalVolume)} ${themeState.weightUnit.shortLabel}",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black
                    )
                    Text(
                        text = "Total tonnage lifted across ${completedSessions.size} workouts",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }
        }

        // Coach Integration Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = GlassSurface,
                borderColor = GlassBorderSubtle,
                onClick = onOpenCoach
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Need Overload Recommendations?",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Ask Gemini Coach to calculate your next weight increment.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = "Coach",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = PrGold,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Personal Records (${personalRecords.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (personalRecords.isEmpty()) {
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    backgroundColor = GlassSurface,
                    borderColor = GlassBorderSubtle
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = TextMuted,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No PRs Recorded Yet",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Complete your first workout sets to establish genuine personal records.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(personalRecords) { pr ->
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pr_item_${pr.exerciseName}"),
                    shape = RoundedCornerShape(16.dp),
                    backgroundColor = GlassSurface,
                    borderColor = GlassBorderSubtle
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = pr.exerciseName,
                                style = MaterialTheme.typography.titleSmall,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            val prWeightFormatted = WeightUnit.formatWeight(pr.maxWeightKg)
                            Text(
                                text = "Best set: $prWeightFormatted ${themeState.weightUnit.shortLabel} × ${pr.repsAchieved} reps",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            val e1rmFormatted = WeightUnit.formatWeight(pr.estimated1Rm)
                            Text(
                                text = "$e1rmFormatted ${themeState.weightUnit.shortLabel}",
                                style = MaterialTheme.typography.titleMedium,
                                color = PrGold,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "Est. 1RM",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
