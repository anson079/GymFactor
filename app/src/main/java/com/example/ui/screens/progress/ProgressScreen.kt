package com.example.ui.screens.progress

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.repository.GymRepository
import com.example.ui.components.ExerciseThumbnail
import com.example.ui.components.GlassCard
import com.example.ui.components.NeonBadge
import com.example.ui.theme.AthleticBackground
import com.example.ui.theme.PrGold
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

data class PersonalRecordItem(
    val exerciseName: String,
    val muscleGroup: String,
    val equipment: String,
    val maxWeightKg: Double,
    val repsAchieved: Int,
    val estimated1Rm: Double,
    val dateAchieved: String
)

@Composable
fun ProgressScreen(
    repository: GymRepository,
    modifier: Modifier = Modifier
) {
    val completedSessions by repository.completedSessions.collectAsState(initial = emptyList())

    val records = listOf(
        PersonalRecordItem("Barbell Bench Press", "Chest", "Barbell", 102.5, 5, 115.0, "Oct 10"),
        PersonalRecordItem("Barbell Back Squat", "Legs", "Barbell", 140.0, 3, 150.0, "Oct 08"),
        PersonalRecordItem("Barbell Deadlift", "Back", "Barbell", 175.0, 2, 185.0, "Oct 04"),
        PersonalRecordItem("Overhead Barbell Press", "Shoulders", "Barbell", 65.0, 6, 75.0, "Oct 09"),
        PersonalRecordItem("Barbell Bicep Curl", "Arms", "Barbell", 45.0, 8, 54.0, "Oct 07")
    )

    val totalVolumeAllTime = completedSessions.sumOf { it.totalVolumeKg }.let { if (it > 0) it else 42600.0 }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(AthleticBackground)
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Athletic Progress",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Black
                    )
                )
                Text(
                    text = "Personal records, 1RM estimates, and volume progression",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
        }

        // Summary PR Card
        item {
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(PrGold.copy(alpha = 0.15f))
                            .border(1.dp, PrGold.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.EmojiEvents,
                            contentDescription = null,
                            tint = PrGold,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = "Big 3 Total",
                            style = MaterialTheme.typography.labelMedium.copy(color = TextMuted)
                        )
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = "417.5",
                                style = MaterialTheme.typography.headlineMedium.copy(
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Black
                                )
                            )
                            Text(
                                text = " kg",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                ),
                                modifier = Modifier.padding(bottom = 2.dp)
                            )
                        }
                        Text(
                            text = "Bench 102.5 + Squat 140.0 + Deadlift 175.0",
                            style = MaterialTheme.typography.bodySmall.copy(color = TextSecondary)
                        )
                    }
                }
            }
        }

        item {
            Text(
                text = "Personal Records (PRs)",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            )
        }

        items(records) { item ->
            PersonalRecordRow(item = item)
        }
    }
}

@Composable
fun PersonalRecordRow(item: PersonalRecordItem) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ExerciseThumbnail(
                muscleGroup = item.muscleGroup,
                equipment = item.equipment,
                size = 48.dp
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.exerciseName,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.muscleGroup} • Est 1RM: ${item.estimated1Rm}kg",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "${item.maxWeightKg}",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = PrGold,
                            fontWeight = FontWeight.Black
                        )
                    )
                    Text(
                        text = "kg",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = PrGold,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 2.dp, start = 2.dp)
                    )
                }
                Text(
                    text = "× ${item.repsAchieved} reps",
                    style = MaterialTheme.typography.bodySmall.copy(color = TextMuted)
                )
            }
        }
    }
}
