package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.AmbientGlowCyan
import com.example.ui.theme.AmbientGlowLime
import com.example.ui.theme.AmbientGlowSapphire
import com.example.ui.theme.AmbientGlowViolet
import com.example.ui.theme.AthleticBackground
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.FloatingGlassBorder
import com.example.ui.theme.FloatingGlassSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderHighlight
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassInnerGlow
import com.example.ui.theme.GlassSpecularBottom
import com.example.ui.theme.GlassSpecularEdge
import com.example.ui.theme.GlassSpecularTop
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.IridescentCyan
import com.example.ui.theme.IridescentLime
import com.example.ui.theme.IridescentViolet
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Level 1: Ambient Background
 * Deep obsidian canvas with subtle radial violet, sapphire, and lime illumination,
 * and elegant caustic reflections inspired by Apple Liquid Glass.
 */
@Composable
fun LiquidGlassBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val bg = AthleticBackground
    val topSpecular = GlassSpecularTop

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(bg)
            .drawBehind {
                val w = size.width
                val h = size.height

                // Radial ambient light plumes
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AmbientGlowLime, Color.Transparent),
                        center = Offset(w * 0.92f, h * 0.04f),
                        radius = w * 0.75f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AmbientGlowViolet, Color.Transparent),
                        center = Offset(w * 0.05f, h * 0.28f),
                        radius = w * 0.85f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AmbientGlowSapphire, Color.Transparent),
                        center = Offset(w * 0.2f, h * 0.55f),
                        radius = w * 0.9f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(AmbientGlowCyan, Color.Transparent),
                        center = Offset(w * 0.88f, h * 0.85f),
                        radius = w * 0.7f
                    )
                )

                // Subtle caustic reflection curves (inspired by iPhone glass lockscreen)
                val causticPath1 = Path().apply {
                    moveTo(-w * 0.2f, h * 0.15f)
                    cubicTo(w * 0.3f, h * 0.12f, w * 0.6f, h * 0.35f, w * 1.1f, h * 0.25f)
                }
                drawPath(
                    path = causticPath1,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            AmbientGlowSapphire.copy(alpha = 0.22f),
                            AmbientGlowViolet.copy(alpha = 0.18f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 28.dp.toPx(), cap = StrokeCap.Round)
                )

                val causticPath2 = Path().apply {
                    moveTo(w * 0.1f, h * 0.65f)
                    cubicTo(w * 0.4f, h * 0.75f, w * 0.8f, h * 0.68f, w * 1.2f, h * 0.82f)
                }
                drawPath(
                    path = causticPath2,
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            AmbientGlowCyan.copy(alpha = 0.16f),
                            Color.Transparent
                        )
                    ),
                    style = Stroke(width = 24.dp.toPx(), cap = StrokeCap.Round)
                )
            }
    ) {
        content()
    }
}

/**
 * Level 2: Elevated Glass Card
 * Translucent surface with controlled depth, dual-layer specular highlight rim,
 * and subtle inner light reflection.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
    backgroundColor: Color = GlassSurface,
    borderColor: Color = GlassBorder,
    borderWidth: Dp = 1.dp,
    highlight: Boolean = true,
    elevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "glass_card_scale"
    )

    val clickableModifier = if (onClick != null) {
        Modifier.clickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = onClick
        )
    } else Modifier

    val topSpecular = GlassSpecularTop
    val edgeHighlight = GlassBorderHighlight
    val subtleBorder = GlassBorderSubtle

    val borderBrush = if (highlight) {
        Brush.verticalGradient(
            colors = listOf(
                topSpecular,
                edgeHighlight,
                borderColor,
                subtleBorder
            )
        )
    } else {
        Brush.verticalGradient(listOf(borderColor, borderColor))
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(if (elevation > 0.dp) Modifier.shadow(elevation, shape, ambientColor = Color(0x66000000), spotColor = Color(0x66000000)) else Modifier)
            .clip(shape)
            .background(backgroundColor)
            .border(borderWidth, borderBrush, shape)
            .drawBehind {
                // Subtle top specular edge catcher
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            topSpecular.copy(alpha = 0.55f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.15f, 0f),
                    end = Offset(size.width * 0.85f, 0f),
                    strokeWidth = 1.5.dp.toPx()
                )
            }
            .then(clickableModifier)
    ) {
        content()
    }
}

/**
 * Featured Today's Workout Hero Card
 * The primary visual anchor with iridescent subtle sheen and luminous edge treatment.
 */
@Composable
fun HeroGlassCard(
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "hero_card_scale"
    )

    val shape = RoundedCornerShape(24.dp)
    val topSpecular = GlassSpecularTop
    val subtleBorder = GlassBorderSubtle

    val borderBrush = Brush.verticalGradient(
        colors = listOf(
            topSpecular,
            accentColor.copy(alpha = 0.55f),
            GlassBorder,
            subtleBorder
        )
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(14.dp, shape, ambientColor = Color(0x66000000), spotColor = accentColor.copy(alpha = 0.22f))
            .clip(shape)
            .background(GlassSurfaceElevated)
            .border(1.2.dp, borderBrush, shape)
            .drawBehind {
                // Subtle top specular highlight with restrained spectral refraction
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            topSpecular,
                            accentColor.copy(alpha = 0.5f),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.1f, 0f),
                    end = Offset(size.width * 0.9f, 0f),
                    strokeWidth = 2.dp.toPx()
                )
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        content()
    }
}

/**
 * Level 3: Floating Crystal Glass
 * Reserved for bottom navigation, selected controls, floating AI orb, and important overlays.
 * Features pronounced specular reflections and luminous edge treatments.
 */
@Composable
fun FloatingCrystalGlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(28.dp),
    backgroundColor: Color = FloatingGlassSurface,
    borderColor: Color = FloatingGlassBorder,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && onClick != null) 0.985f else 1f,
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "floating_card_scale"
    )

    val topSpecular = GlassSpecularTop
    val rimBrush = Brush.verticalGradient(
        colors = listOf(
            topSpecular,
            borderColor,
            Color(0x33A0AAB7),
            Color(0x11080A0D)
        )
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(16.dp, shape, ambientColor = Color(0x80000000), spotColor = Color(0x60000000))
            .clip(shape)
            .background(backgroundColor)
            .border(1.2.dp, rimBrush, shape)
            .drawBehind {
                // Crystal top specular light reflection with cool silver and blue refraction
                drawLine(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            topSpecular,
                            Color(0x3860A5FA),
                            Color.Transparent
                        )
                    ),
                    start = Offset(size.width * 0.1f, 0.5f),
                    end = Offset(size.width * 0.9f, 0.5f),
                    strokeWidth = 1.8.dp.toPx()
                )
            }
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
    ) {
        content()
    }
}

/**
 * Prominent Start Workout Action Button
 * Rendered in luminous electric lime with dark high-contrast text and restrained ambient halo.
 */
@Composable
fun AthleticPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    testTag: String = "primary_button"
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(120, easing = FastOutSlowInEasing),
        label = "btn_scale"
    )

    val shape = RoundedCornerShape(20.dp)
    val buttonColor = if (enabled) accentColor else accentColor.copy(alpha = 0.4f)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            // Restrained ambient halo around the primary action
            .drawBehind {
                if (enabled) {
                    drawRoundRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                accentColor.copy(alpha = 0.28f),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = size.width * 0.55f
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx())
                    )
                }
            }
            .clip(shape)
            .background(buttonColor)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 15.dp)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = Color.Black,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Black,
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun AthleticSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    testTag: String = "secondary_button"
) {
    GlassCard(
        modifier = modifier.testTag(testTag),
        shape = RoundedCornerShape(16.dp),
        backgroundColor = GlassSurface,
        borderColor = GlassBorder,
        onClick = if (enabled) onClick else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                color = TextPrimary,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.primary,
    containerColor: Color = GlassSurface,
    testTag: String = "icon_button"
) {
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(containerColor)
            .border(1.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun NeonBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    textColor: Color = Color.Black
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = textColor,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Black,
            letterSpacing = 0.5.sp
        )
    }
}

@Composable
fun GlassPillBadge(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.16f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp
        )
    }
}

/**
 * Signature Holographic Gemini Coach Orb
 * Renders the iridescent multi-ring atomic gyroscope with specular reflections and fluid orbit.
 */
@Composable
fun HolographicCoachOrb(
    modifier: Modifier = Modifier,
    size: Dp = 52.dp,
    state: CoachVisualizerState = CoachVisualizerState.IDLE
) {
    val context = LocalContext.current
    val isReducedMotion = remember(context) {
        try {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.TRANSITION_ANIMATION_SCALE,
                1.0f
            ) == 0f || Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1.0f
            ) == 0f
        } catch (_: Exception) {
            false
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "coach_orb_rotation")

    // Slow, continuous rotation of Ring 1 (14 seconds loop)
    val ring1Angle by if (isReducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 14000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orb_ring1_rot"
        )
    }

    // Slow, continuous counter-rotation of Ring 2 (20 seconds loop)
    val ring2Angle by if (isReducedMotion) {
        remember { mutableFloatStateOf(0f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 360f,
            targetValue = 0f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 20000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orb_ring2_rot"
        )
    }

    // Gentle breathing pulse of the nucleus glow (3.4 seconds loop)
    val nucleusPulse by if (isReducedMotion) {
        remember { mutableFloatStateOf(1f) }
    } else {
        infiniteTransition.animateFloat(
            initialValue = 0.92f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orb_nucleus_pulse"
        )
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(FloatingGlassSurface)
            .border(1.2.dp, FloatingGlassBorder, CircleShape)
            .drawBehind {
                // Ambient core glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            IridescentViolet.copy(alpha = 0.32f),
                            IridescentCyan.copy(alpha = 0.22f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = (this.size.width / 2f) * nucleusPulse
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val w = this.size.width
            val h = this.size.height
            val center = Offset(w / 2f, h / 2f)

            // Orbital Ring 1: Violet/Cyan/Lime rotating slowly
            rotate(degrees = ring1Angle, pivot = center) {
                drawOval(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            IridescentViolet,
                            IridescentCyan,
                            IridescentLime,
                            IridescentViolet
                        )
                    ),
                    topLeft = Offset(w * 0.1f, h * 0.25f),
                    size = androidx.compose.ui.geometry.Size(w * 0.8f, h * 0.5f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Orbital Ring 2: Tilted at angle and slowly counter-rotating
            rotate(degrees = ring2Angle, pivot = center) {
                val ring2Brush = Brush.linearGradient(
                    colors = listOf(IridescentCyan, IridescentViolet.copy(alpha = 0.6f), Color.White)
                )
                drawOval(
                    brush = ring2Brush,
                    topLeft = Offset(w * 0.25f, h * 0.1f),
                    size = androidx.compose.ui.geometry.Size(w * 0.5f, h * 0.8f),
                    style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round)
                )
            }

            // Central nucleus glow with subtle breathing rhythm
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Color.White, IridescentCyan, Color.Transparent),
                    center = center,
                    radius = w * 0.18f * nucleusPulse
                )
            )
        }
    }
}

@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    singleLine: Boolean = true,
    testTag: String = "glass_text_field"
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder, color = TextMuted) },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = TextMuted
                )
            }
        } else null,
        singleLine = singleLine,
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = TextPrimary,
            unfocusedTextColor = TextPrimary,
            focusedContainerColor = GlassSurfaceElevated,
            unfocusedContainerColor = GlassSurface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = GlassBorderSubtle
        )
    )
}

@Composable
fun WorkoutNumericInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    isDecimal: Boolean = false,
    testTag: String = "numeric_input"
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
            .background(GlassSurfaceElevated, RoundedCornerShape(10.dp))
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
