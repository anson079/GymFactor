package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SportsGymnastics
import androidx.compose.material.icons.filled.VerticalAlignTop
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.AthleticCardSurfaceElevated
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.GlassBorderSubtle

@Composable
fun ExerciseThumbnail(
    muscleGroup: String,
    equipment: String,
    visualAssetId: String = "",
    modifier: Modifier = Modifier,
    size: Dp = 54.dp
) {
    val (icon, accentGradient) = getExerciseVisualInfo(muscleGroup, equipment, visualAssetId)

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        AthleticCardSurfaceElevated,
                        AthleticCardSurface
                    )
                )
            )
            .border(1.dp, GlassBorderSubtle, RoundedCornerShape(14.dp)),
        contentAlignment = Alignment.Center
    ) {
        // Ambient glow badge
        Box(
            modifier = Modifier
                .size(size * 0.7f)
                .clip(RoundedCornerShape(8.dp))
                .background(accentGradient.first.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = "$muscleGroup exercise",
                tint = accentGradient.first,
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

private fun getExerciseVisualInfo(
    muscleGroup: String,
    equipment: String,
    visualAssetId: String
): Pair<ImageVector, Pair<Color, Color>> {
    val icon = when {
        muscleGroup.equals("Chest", ignoreCase = true) -> Icons.Default.FitnessCenter
        muscleGroup.equals("Back", ignoreCase = true) -> Icons.Default.VerticalAlignTop
        muscleGroup.equals("Legs", ignoreCase = true) -> Icons.Default.Speed
        muscleGroup.equals("Shoulders", ignoreCase = true) -> Icons.Default.Shield
        muscleGroup.equals("Arms", ignoreCase = true) -> Icons.Default.Whatshot
        muscleGroup.equals("Core", ignoreCase = true) -> Icons.Default.SportsGymnastics
        else -> Icons.Default.FitnessCenter
    }

    val primaryColor = when (muscleGroup.lowercase()) {
        "chest" -> Color(0xFF38BDF8) // Sky cyan
        "back" -> Color(0xFF818CF8) // Indigo
        "legs" -> Color(0xFFC6F432) // Electric Lime
        "shoulders" -> Color(0xFFFB923C) // Orange
        "arms" -> Color(0xFFA855F7) // Purple
        "core" -> Color(0xFF34D399) // Mint
        else -> ElectricLime
    }

    return Pair(icon, Pair(primaryColor, primaryColor.copy(alpha = 0.4f)))
}
