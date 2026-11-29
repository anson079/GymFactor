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
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElectricLime

@Composable
fun ExerciseThumbnail(
    muscleGroup: String,
    equipment: String,
    visualAssetId: String? = null,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    val (icon, colorPair) = getExerciseVisualInfo(muscleGroup, equipment, visualAssetId)
    val (primaryColor, containerColor) = colorPair

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.28f))
            .background(containerColor)
            .border(1.dp, primaryColor.copy(alpha = 0.35f), RoundedCornerShape(size * 0.28f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "$muscleGroup exercise",
            tint = primaryColor,
            modifier = Modifier.size(size * 0.5f)
        )
    }
}

private fun getExerciseVisualInfo(
    muscleGroup: String,
    equipment: String,
    visualAssetId: String?
): Pair<ImageVector, Pair<Color, Color>> {
    val icon = when (muscleGroup.lowercase()) {
        "chest" -> Icons.Default.FitnessCenter
        "back" -> Icons.Default.VerticalAlignTop
        "legs" -> Icons.Default.Speed
        "shoulders" -> Icons.Default.Shield
        "arms" -> Icons.Default.Whatshot
        "core" -> Icons.Default.SportsGymnastics
        else -> Icons.Default.FitnessCenter
    }

    val primaryColor = when (muscleGroup.lowercase()) {
        "chest" -> Color(0xFF38BDF8)
        "back" -> Color(0xFF34D399)
        "legs" -> Color(0xFFA78BFA)
        "shoulders" -> Color(0xFFFB923C)
        "arms" -> Color(0xFFF43F5E)
        "core" -> Color(0xFFFACC15)
        else -> ElectricLime
    }

    val containerColor = primaryColor.copy(alpha = 0.16f)
    return Pair(icon, Pair(primaryColor, containerColor))
}
