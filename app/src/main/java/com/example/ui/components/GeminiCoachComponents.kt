package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PhotoLibrary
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.data.ai.AthleteStats
import com.example.data.ai.GeminiClient
import com.example.data.ai.ImageHelper
import com.example.ui.theme.AthleticCardSurface
import com.example.ui.theme.BrightCyanAccent
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElectricLime
import com.example.ui.theme.FloatingGlassSurface
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.IridescentCyan
import com.example.ui.theme.IridescentViolet
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun GeminiCoachBanner(
    athleteStats: AthleteStats,
    onOpenCoach: () -> Unit,
    modifier: Modifier = Modifier
) {
    HeroGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("gemini_coach_banner"),
        onClick = onOpenCoach
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Holographic atomic crystal orb on the left
            HolographicCoachOrb(
                size = 54.dp,
                state = CoachVisualizerState.IDLE
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "GEMINI AI COACH",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.18f))
                            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "• AI 2.0",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "Futuristic AI Fitness & Life Assistant",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "Tap to open intelligent Siri-inspired liquid glass coach",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 2,
                    fontSize = 12.sp,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun FloatingCoachOrbButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isCoachOpen: Boolean = false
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

    val isAnimating = !isReducedMotion && !isCoachOpen
    val infiniteTransition = rememberInfiniteTransition(label = "floating_orb_idle")

    // Very subtle breathing scale (approx 1.0 to 1.035) with a slow, calming rhythm (3600ms)
    val breathingScale by if (isAnimating) {
        infiniteTransition.animateFloat(
            initialValue = 1.0f,
            targetValue = 1.035f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orb_scale"
        )
    } else {
        remember { mutableFloatStateOf(1.0f) }
    }

    // Gentle breathing glow intensity with restrained blue, violet, and electric-lime highlights
    val glowPhase by if (isAnimating) {
        infiniteTransition.animateFloat(
            initialValue = 0.45f,
            targetValue = 0.95f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "orb_glow"
        )
    } else {
        remember { mutableFloatStateOf(0.6f) }
    }

    // Slow moving rim highlight rotation (16s cycle)
    val rimRotationAngle by if (isAnimating) {
        infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 360f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 16000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "orb_rim_rot"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    // Immediate tactile press feedback
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
        label = "orb_press"
    )

    val combinedScale = breathingScale * pressScale

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = combinedScale
                scaleY = combinedScale
            }
            .drawBehind {
                // Multi-spectral ambient breathing glow around the orb:
                // Restrained blue, violet, and electric-lime highlights
                val baseRadius = size.minDimension / 2f
                val glowRadius = baseRadius * (1.20f + 0.16f * glowPhase)
                drawCircle(
                    brush = Brush.radialGradient(
                        colorStops = arrayOf(
                            0.0f to ElectricLime.copy(alpha = 0.22f * glowPhase),
                            0.38f to IridescentViolet.copy(alpha = 0.18f * glowPhase),
                            0.70f to IridescentCyan.copy(alpha = 0.12f * glowPhase),
                            1.0f to Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    )
                )
            }
            .size(58.dp)
            .shadow(
                elevation = 12.dp,
                shape = CircleShape,
                ambientColor = ElectricLime.copy(alpha = 0.22f),
                spotColor = IridescentCyan.copy(alpha = 0.30f)
            )
            .clip(CircleShape)
            .background(FloatingGlassSurface)
            .drawWithContent {
                drawContent()
                // Shifting specular rim reflections around the glass perimeter
                rotate(degrees = rimRotationAngle, pivot = center) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                ElectricLime.copy(alpha = 0.9f),
                                IridescentViolet.copy(alpha = 0.75f),
                                IridescentCyan.copy(alpha = 0.85f),
                                Color.White.copy(alpha = 0.92f),
                                ElectricLime.copy(alpha = 0.9f)
                            )
                        ),
                        style = Stroke(width = 1.5.dp.toPx())
                    )
                }
                // Soft stationary upper crescent highlight for Liquid Glass depth
                drawArc(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.42f),
                            Color.Transparent
                        ),
                        start = Offset(size.width * 0.5f, 0f),
                        end = Offset(size.width * 0.5f, size.height * 0.45f)
                    ),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(1.8.dp.toPx(), 1.8.dp.toPx()),
                    size = androidx.compose.ui.geometry.Size(
                        size.width - 3.6.dp.toPx(),
                        size.height - 3.6.dp.toPx()
                    ),
                    style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round)
                )
            }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClickLabel = "Open Gemini AI Coach",
                onClick = onClick
            )
            .testTag("floating_coach_orb"),
        contentAlignment = Alignment.Center
    ) {
        HolographicCoachOrb(
            size = 52.dp,
            state = CoachVisualizerState.IDLE
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiCoachScreen(
    athleteStats: AthleteStats,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var visualizerState by remember { mutableStateOf(CoachVisualizerState.IDLE) }
    var isExpandedVisualizer by remember { mutableStateOf(true) }
    var inputText by remember { mutableStateOf("") }
    val attachedImages = remember { mutableStateListOf<Uri>() }
    var showAttachmentSheet by remember { mutableStateOf(false) }
    var showPermissionDeniedDialog by remember { mutableStateOf(false) }
    var statusNoticeMessage by remember { mutableStateOf<String?>(null) }
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    var previewImageUri by remember { mutableStateOf<String?>(null) }

    val messages = remember { mutableStateListOf<CoachMessage>() }
    val listState = rememberLazyListState()

    // Camera capture launcher
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            tempCameraUri?.let { uri ->
                if (attachedImages.size < 4) {
                    attachedImages.add(uri)
                    statusNoticeMessage = null
                } else {
                    statusNoticeMessage = "Maximum 4 images allowed per message."
                }
            }
        }
    }

    // Camera permission launcher
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            try {
                val photoFile = File.createTempFile("gymfactor_cam_", ".jpg", context.cacheDir)
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    photoFile
                )
                tempCameraUri = uri
                cameraLauncher.launch(uri)
            } catch (e: Exception) {
                e.printStackTrace()
                statusNoticeMessage = "Unable to initialize camera storage."
            }
        } else {
            showPermissionDeniedDialog = true
        }
    }

    // Photo gallery picker launcher (up to 4 scoped items)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val remaining = 4 - attachedImages.size
            if (remaining > 0) {
                val toAdd = uris.take(remaining)
                attachedImages.addAll(toAdd)
                if (uris.size > remaining) {
                    statusNoticeMessage = "Added ${toAdd.size} images (maximum 4 reached)."
                } else {
                    statusNoticeMessage = null
                }
            } else {
                statusNoticeMessage = "Maximum 4 images already selected."
            }
        }
    }

    val onTakePhotoClick: () -> Unit = {
        showAttachmentSheet = false
        if (attachedImages.size >= 4) {
            statusNoticeMessage = "Maximum 4 images reached. Remove an image to take a new one."
        } else {
            val permissionStatus = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
            if (permissionStatus == PackageManager.PERMISSION_GRANTED) {
                try {
                    val photoFile = File.createTempFile("gymfactor_cam_", ".jpg", context.cacheDir)
                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        photoFile
                    )
                    tempCameraUri = uri
                    cameraLauncher.launch(uri)
                } catch (e: Exception) {
                    e.printStackTrace()
                    statusNoticeMessage = "Unable to launch camera."
                }
            } else {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            }
        }
    }

    val onChooseGalleryClick: () -> Unit = {
        showAttachmentSheet = false
        if (attachedImages.size >= 4) {
            statusNoticeMessage = "Maximum 4 images reached. Remove an image to select more."
        } else {
            try {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            } catch (e: Exception) {
                e.printStackTrace()
                statusNoticeMessage = "Unable to open photo picker."
            }
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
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
                        onClick = onNavigateBack,
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Gemini Visual Coach",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StatusStateIndicator(state = visualizerState)
                        }
                    }
                }

                IconButton(onClick = { isExpandedVisualizer = !isExpandedVisualizer }) {
                    Icon(
                        imageVector = if (isExpandedVisualizer) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = "Toggle Visualizer",
                        tint = TextMuted
                    )
                }
            }

            // Visualizer section
            if (isExpandedVisualizer) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp),
                    contentAlignment = Alignment.Center
                ) {
                    SiriFluidVisualizer(
                        state = visualizerState,
                        size = 120.dp
                    )
                }
            }

            // Context-aware suggestion chips
            val suggestions = remember(attachedImages.size, messages.size) {
                getContextualSuggestions(attachedImages.size, messages)
            }

            if (suggestions.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(suggestions) { prompt ->
                        SuggestionGlassPill(
                            prompt = prompt,
                            enabled = visualizerState != CoachVisualizerState.GENERATING,
                            onClick = {
                                inputText = prompt
                            }
                        )
                    }
                }
            }

            // Messages chat list
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(top = 8.dp, bottom = 12.dp)
            ) {
                if (messages.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 48.dp, horizontal = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                HolographicCoachOrb(
                                    size = 56.dp,
                                    state = visualizerState
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Gemini Visual Coach",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Ask me anything about your training, or attach an image.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted,
                                    fontSize = 13.sp,
                                    lineHeight = 18.sp
                                )
                            }
                        }
                    }
                } else {
                    items(messages) { msg ->
                        AnimatedMessageBubble(
                            msg = msg,
                            onImageClick = { previewImageUri = it }
                        )
                    }
                }
            }

            // Discreet status notification banner (e.g. limit warnings, errors)
            AnimatedVisibility(visible = statusNoticeMessage != null) {
                statusNoticeMessage?.let { notice ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(GlassSurfaceElevated)
                            .border(1.dp, ElectricLime.copy(alpha = 0.45f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = notice,
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricLime,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { statusNoticeMessage = null },
                            modifier = Modifier.size(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Dismiss notice",
                                tint = TextMuted,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
            }

            // Input composer with image preview strip and attachment controls
            LiquidGlassComposer(
                text = inputText,
                onTextChange = { inputText = it },
                attachedImages = attachedImages,
                onRemoveImage = { index ->
                    if (index in 0 until attachedImages.size) {
                        attachedImages.removeAt(index)
                    }
                },
                onPreviewImage = { uri ->
                    previewImageUri = uri.toString()
                },
                onAddImageClick = {
                    if (attachedImages.size >= 4) {
                        statusNoticeMessage = "Maximum 4 images reached."
                    } else {
                        showAttachmentSheet = true
                    }
                },
                isBusy = visualizerState == CoachVisualizerState.GENERATING,
                onSend = {
                    if (inputText.isNotBlank() || attachedImages.isNotEmpty()) {
                        val textToSend = inputText.trim()
                        val imagesToSend = attachedImages.toList()
                        inputText = ""
                        attachedImages.clear()
                        statusNoticeMessage = null
                        sendMessage(
                            text = textToSend,
                            imageUris = imagesToSend,
                            context = context,
                            messages = messages,
                            athleteStats = athleteStats,
                            coroutineScope = coroutineScope,
                            onVisualizerChange = { visualizerState = it }
                        )
                    }
                }
            )
        }
    }

    // Refined Liquid Glass Attachment Action Sheet
    if (showAttachmentSheet) {
        ModalBottomSheet(
            onDismissRequest = { showAttachmentSheet = false },
            containerColor = GlassSurfaceElevated,
            scrimColor = Color.Black.copy(alpha = 0.65f)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                Text(
                    text = "Add Visual Coach Photo",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Attach up to 4 images for candid biomechanics, setup, and form analysis.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    fontSize = 12.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Option 1: Take a Photo
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attachment_option_camera"),
                    shape = RoundedCornerShape(14.dp),
                    backgroundColor = GlassSurface,
                    borderColor = GlassBorderSubtle,
                    onClick = onTakePhotoClick
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(ElectricLime.copy(alpha = 0.16f))
                                .border(1.dp, ElectricLime.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = null,
                                tint = ElectricLime,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "Take a Photo",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Capture your current barbell setup or exercise form",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Option 2: Choose from Gallery
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("attachment_option_gallery"),
                    shape = RoundedCornerShape(14.dp),
                    backgroundColor = GlassSurface,
                    borderColor = GlassBorderSubtle,
                    onClick = onChooseGalleryClick
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(IridescentCyan.copy(alpha = 0.16f))
                                .border(1.dp, IridescentCyan.copy(alpha = 0.45f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = IridescentCyan,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Text(
                                text = "Choose from Gallery",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = "Select photos from your device (multi-selection supported)",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // Permission Denied Dialog with instructions to system settings
    if (showPermissionDeniedDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDeniedDialog = false },
            title = {
                Text(
                    text = "Camera Permission Needed",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "GymFactor requires camera access so you can photograph your exercise setup and biomechanics for the Visual Coach. You can enable camera permission in App Settings.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showPermissionDeniedDialog = false
                        try {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            e.printStackTrace()
                        }
                    }
                ) {
                    Text("Open Settings", color = ElectricLime, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPermissionDeniedDialog = false }) {
                    Text("Cancel", color = TextMuted)
                }
            },
        )
    }

    // Full Photo Preview Dialog
    if (previewImageUri != null) {
        AlertDialog(
            onDismissRequest = { previewImageUri = null },
            modifier = Modifier.testTag("full_image_preview_dialog"),
            containerColor = GlassSurfaceElevated,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Photo Preview",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = { previewImageUri = null },
                        modifier = Modifier
                            .size(28.dp)
                            .testTag("close_full_preview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close preview",
                            tint = TextMuted,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            },
            text = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0x33000000))
                        .border(1.dp, GlassBorderSubtle, RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = previewImageUri,
                        contentDescription = "Full photo preview",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {}
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeminiCoachBottomSheet(
    athleteStats: AthleteStats,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = AthleticCardSurface,
        scrimColor = Color.Black.copy(alpha = 0.6f)
    ) {
        GeminiCoachScreen(
            athleteStats = athleteStats,
            onNavigateBack = onDismiss
        )
    }
}

private fun sendMessage(
    text: String,
    imageUris: List<Uri>,
    context: Context,
    messages: MutableList<CoachMessage>,
    athleteStats: AthleteStats,
    coroutineScope: CoroutineScope,
    onVisualizerChange: (CoachVisualizerState) -> Unit
) {
    val imageUriStrings = imageUris.map { it.toString() }
    messages.add(
        CoachMessage(
            sender = "user",
            text = text,
            imageUris = imageUriStrings
        )
    )
    onVisualizerChange(CoachVisualizerState.THINKING)

    coroutineScope.launch {
        try {
            onVisualizerChange(CoachVisualizerState.GENERATING)

            // Prepare multimodal payloads using ImageHelper in IO dispatcher
            val imageParts = withContext(Dispatchers.IO) {
                imageUris.mapNotNull { uri ->
                    ImageHelper.prepareGeminiImagePart(context, uri)
                }
            }

            val result = GeminiClient.askCoach(
                conversationHistory = messages.dropLast(1).map { it.sender to it.text },
                userMessage = text,
                athleteStats = athleteStats,
                imageParts = imageParts
            )

            val response = result.getOrNull() ?: if (imageParts.isNotEmpty()) {
                GeminiClient.generateLocalCoachVisualResponse(text, imageParts.size, athleteStats)
            } else {
                GeminiClient.generateLocalCoachResponse(text, athleteStats)
            }

            messages.add(CoachMessage(sender = "coach", text = response))
            onVisualizerChange(CoachVisualizerState.IDLE)
        } catch (e: Exception) {
            e.printStackTrace()
            val fallback = if (imageUris.isNotEmpty()) {
                GeminiClient.generateLocalCoachVisualResponse(text, imageUris.size, athleteStats)
            } else {
                GeminiClient.generateLocalCoachResponse(text, athleteStats)
            }
            messages.add(CoachMessage(sender = "coach", text = fallback))
            onVisualizerChange(CoachVisualizerState.IDLE)
        }
    }
}

@Composable
private fun StatusStateIndicator(state: CoachVisualizerState) {
    val (label, color) = when (state) {
        CoachVisualizerState.IDLE -> "Ready • Gemini 2.5 Flash" to SuccessGreen
        CoachVisualizerState.THINKING -> "Analyzing Biomechanics..." to BrightCyanAccent
        CoachVisualizerState.GENERATING -> "Coaching Output..." to BrightCyanAccent
        CoachVisualizerState.ERROR -> "Offline Mode" to DangerRed
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = TextMuted,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun AnimatedMessageBubble(
    msg: CoachMessage,
    onImageClick: ((String) -> Unit)? = null
) {
    val isUser = msg.sender == "user"
    AnimatedVisibility(
        visible = true,
        enter = fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 2 }
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 320.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        )
                    )
                    .background(
                        if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                        else GlassSurfaceElevated
                    )
                    .border(
                        1.dp,
                        if (isUser) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        else GlassBorder,
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (isUser) 18.dp else 4.dp,
                            bottomEnd = if (isUser) 4.dp else 18.dp
                        )
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Column {
                    // Display image attachments in the message bubble
                    if (msg.imageUris.isNotEmpty()) {
                        MessageImagesGrid(
                            imageUris = msg.imageUris,
                            onImageClick = onImageClick
                        )
                        if (msg.text.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }

                    if (msg.text.isNotBlank()) {
                        MarkdownMessageText(
                            markdown = msg.text,
                            textColor = TextPrimary,
                            isUser = isUser
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MessageImagesGrid(
    imageUris: List<String>,
    onImageClick: ((String) -> Unit)? = null
) {
    when (imageUris.size) {
        1 -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x33000000))
                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(12.dp))
                    .clickable(enabled = onImageClick != null) { onImageClick?.invoke(imageUris[0]) }
            ) {
                AsyncImage(
                    model = imageUris[0],
                    contentDescription = "Workout photo attachment",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        else -> {
            val chunked = imageUris.chunked(2)
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                chunked.forEach { rowUris ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        rowUris.forEach { uriStr ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(100.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0x33000000))
                                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(10.dp))
                                    .clickable(enabled = onImageClick != null) { onImageClick?.invoke(uriStr) }
                            ) {
                                AsyncImage(
                                    model = uriStr,
                                    contentDescription = "Workout photo attachment",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                        if (rowUris.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestionGlassPill(
    prompt: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    GlassCard(
        shape = RoundedCornerShape(12.dp),
        backgroundColor = GlassSurface,
        borderColor = GlassBorderSubtle,
        onClick = if (enabled) onClick else null
    ) {
        Text(
            text = prompt,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary,
            fontSize = 11.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun LiquidGlassComposer(
    text: String,
    onTextChange: (String) -> Unit,
    attachedImages: List<Uri>,
    onRemoveImage: (Int) -> Unit,
    onPreviewImage: ((Uri) -> Unit)? = null,
    onAddImageClick: () -> Unit,
    isBusy: Boolean,
    onSend: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        // Attachment preview strip (appears when 1..4 images are selected)
        AnimatedVisibility(visible = attachedImages.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(GlassSurface)
                    .border(1.dp, GlassBorderSubtle, RoundedCornerShape(16.dp))
                    .padding(10.dp)
                    .testTag("attachment_preview_strip")
            ) {
                // Header row with count
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddPhotoAlternate,
                            contentDescription = null,
                            tint = ElectricLime,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "ATTACHED IMAGES",
                            style = MaterialTheme.typography.labelSmall,
                            color = ElectricLime,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Text(
                        text = "${attachedImages.size} of 4 images",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        fontSize = 11.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Thumbnails row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    attachedImages.forEachIndexed { index, uri ->
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0x33000000))
                                .border(1.dp, GlassBorderSubtle, RoundedCornerShape(12.dp))
                                .clickable(enabled = onPreviewImage != null) { onPreviewImage?.invoke(uri) }
                                .testTag("attached_image_thumb_$index")
                        ) {
                            AsyncImage(
                                model = uri,
                                contentDescription = "Attached thumbnail ${index + 1}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )

                            // Clear remove button on top-right
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(3.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xCC080A0D))
                                    .clickable { onRemoveImage(index) }
                                    .semantics { contentDescription = "Remove image ${index + 1}" }
                                    .testTag("remove_image_$index"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }

                    // Add more image slot if < 4
                    if (attachedImages.size < 4) {
                        Box(
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(GlassSurfaceElevated)
                                .border(1.dp, ElectricLime.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                .clickable(onClick = onAddImageClick)
                                .semantics { contentDescription = "Add another image" }
                                .testTag("add_more_image_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = ElectricLime,
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = "Add",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ElectricLime,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Compact image attachment button
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (attachedImages.isNotEmpty()) ElectricLime.copy(alpha = 0.18f) else GlassSurfaceElevated)
                    .border(
                        1.dp,
                        if (attachedImages.isNotEmpty()) ElectricLime.copy(alpha = 0.5f) else GlassBorderSubtle,
                        CircleShape
                    )
                    .clickable(
                        enabled = !isBusy,
                        onClick = onAddImageClick
                    )
                    .semantics { contentDescription = "Attach image or photo" }
                    .testTag("coach_attach_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AddPhotoAlternate,
                    contentDescription = null,
                    tint = if (attachedImages.isNotEmpty()) ElectricLime else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Text input
            OutlinedTextField(
                value = text,
                onValueChange = onTextChange,
                placeholder = {
                    Text(
                        if (attachedImages.isNotEmpty()) "Ask about your photos..." else "Ask Gemini Coach...",
                        color = TextMuted,
                        fontSize = 14.sp
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .testTag("coach_input_field"),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedContainerColor = AthleticCardSurface,
                    unfocusedContainerColor = AthleticCardSurface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = GlassBorderSubtle
                )
            )

            Spacer(modifier = Modifier.width(8.dp))

            // Send button
            val canSend = (text.isNotBlank() || attachedImages.isNotEmpty()) && !isBusy
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (canSend) MaterialTheme.colorScheme.primary else GlassSurface)
                    .clickable(enabled = canSend, onClick = onSend)
                    .semantics { contentDescription = "Send message" }
                    .testTag("coach_send_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = null,
                    tint = if (canSend) Color.Black else TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PulsingLiveBadge() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse_badge")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha_anim"
    )

    Box(
        modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = alpha))
    )
}

/**
 * Dynamically computes relevant prompt suggestions based on attached images and conversation history.
 */
fun getContextualSuggestions(attachedImageCount: Int, messages: List<CoachMessage>): List<String> {
    if (attachedImageCount > 1) {
        return listOf(
            "Compare these photos",
            "Which setup looks better?"
        )
    } else if (attachedImageCount == 1) {
        return listOf(
            "Check my exercise setup",
            "How does this equipment look?",
            "Any adjustments for my form?"
        )
    }

    // Fresh empty conversation state: show lightweight optional prompts
    if (messages.isEmpty()) {
        return listOf(
            "How's my training volume this week?",
            "Check my workout streak",
            "How do I break a strength plateau?"
        )
    }

    // Active conversation: only offer follow-up chips if explicitly relevant, otherwise keep chat uncluttered
    val lastCoachMsg = messages.lastOrNull { it.sender == "coach" }?.text?.lowercase(Locale.ROOT) ?: ""
    return when {
        lastCoachMsg.contains("goal") || lastCoachMsg.contains("prioritizing") -> {
            listOf(
                "My goal is hypertrophy",
                "My goal is strength",
                "My goal is fat loss"
            )
        }
        lastCoachMsg.contains("bench") || lastCoachMsg.contains("press") || lastCoachMsg.contains("scapulae") -> {
            listOf(
                "How should my elbows be positioned?",
                "How do I optimize leg drive?",
                "Tips for pressing cadence?"
            )
        }
        else -> emptyList()
    }
}

