package com.example.ui.screens.onboarding

import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.example.R
import com.example.data.local.AccountType
import com.example.data.local.UserProfileManager
import com.example.ui.components.AthleticPrimaryButton
import com.example.ui.components.AthleticSecondaryButton
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassIconButton
import com.example.ui.components.GlassTextField
import com.example.ui.components.LiquidGlassBackground
import com.example.ui.components.NeonBadge
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GlassBorderSubtle
import com.example.ui.theme.GlassSurface
import com.example.ui.theme.GlassSurfaceElevated
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun OnboardingFlow(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userProfileManager = remember { UserProfileManager.getInstance(context) }
    val coroutineScope = rememberCoroutineScope()
    var currentStep by remember { mutableStateOf<OnboardingStep>(OnboardingStep.Welcome) }
    var authErrorDialogMessage by remember { mutableStateOf<String?>(null) }

    LiquidGlassBackground(modifier = modifier.fillMaxSize()) {
        when (val step = currentStep) {
            is OnboardingStep.Welcome -> {
                WelcomeScreen(
                    onContinueWithGoogle = {
                        coroutineScope.launch {
                            val webClientId = try {
                                context.getString(R.string.default_web_client_id)
                            } catch (_: Exception) {
                                ""
                            }

                            if (webClientId.isBlank() || webClientId == "dummy-client-id") {
                                authErrorDialogMessage = "Google Sign-In is not yet configured with an OAuth Web Client ID. You can continue seamlessly as a Guest right now with full local data persistence and workout tracking!"
                                return@launch
                            }

                            try {
                                val credentialManager = CredentialManager.create(context)
                                val googleIdOption = GetSignInWithGoogleOption.Builder(webClientId).build()
                                val request = GetCredentialRequest.Builder()
                                    .addCredentialOption(googleIdOption)
                                    .build()
                                val result = credentialManager.getCredential(context, request)
                                val credential = result.credential
                                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data)

                                val name = googleIdToken.displayName ?: "Athlete"
                                val email = googleIdToken.id
                                currentStep = OnboardingStep.SetupProfile(
                                    isGoogle = true,
                                    defaultName = name,
                                    email = email
                                )
                            } catch (e: Exception) {
                                e.printStackTrace()
                                authErrorDialogMessage = "Google Sign-In could not be completed (${e.localizedMessage ?: "credential unavailable"}). You can enter in Guest Mode to start immediately."
                            }
                        }
                    },
                    onContinueAsGuest = {
                        currentStep = OnboardingStep.SetupProfile(
                            isGoogle = false,
                            defaultName = "Athlete",
                            email = null
                        )
                    }
                )
            }
            is OnboardingStep.SetupProfile -> {
                ProfileSetupScreen(
                    isGoogle = step.isGoogle,
                    defaultName = step.defaultName,
                    email = step.email,
                    onBack = { currentStep = OnboardingStep.Welcome },
                    onComplete = { displayName, avatarPath ->
                        if (step.isGoogle && step.email != null) {
                            userProfileManager.signInWithGoogle(
                                displayName = displayName,
                                email = step.email,
                                googleUserId = "google_user",
                                avatarUrl = avatarPath
                            )
                        } else {
                            userProfileManager.completeOnboarding(
                                displayName = displayName,
                                avatarPath = avatarPath,
                                accountType = AccountType.GUEST,
                                email = null
                            )
                        }
                        onFinished()
                    }
                )
            }
        }

        authErrorDialogMessage?.let { msg ->
            AlertDialog(
                onDismissRequest = { authErrorDialogMessage = null },
                icon = { Icon(Icons.Default.Info, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
                title = { Text("Account Notice", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = { Text(msg, color = TextSecondary, style = MaterialTheme.typography.bodyMedium) },
                confirmButton = {
                    AthleticPrimaryButton(
                        text = "Continue as Guest",
                        onClick = {
                            authErrorDialogMessage = null
                            currentStep = OnboardingStep.SetupProfile(
                                isGoogle = false,
                                defaultName = "Athlete",
                                email = null
                            )
                        }
                    )
                },
                dismissButton = {
                    TextButton(onClick = { authErrorDialogMessage = null }) {
                        Text("Close", color = TextMuted)
                    }
                },
                containerColor = GlassSurfaceElevated
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onContinueWithGoogle: () -> Unit,
    onContinueAsGuest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Center Hero
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f, fill = false)
        ) {
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(GlassSurfaceElevated)
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(46.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            NeonBadge(text = "INTELLIGENT HYPERTROPHY")

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "GYMFACTOR",
                style = MaterialTheme.typography.displayLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.5.sp
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "The elite midnight strength log & Gemini biomechanics coach.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Feature Highlights
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = GlassSurface,
                borderColor = GlassBorderSubtle
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    FeatureBullet(
                        title = "Precision Exercise Library",
                        desc = "Bayesian curls, compound lifts, cable mechanics & custom movements."
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FeatureBullet(
                        title = "Real-Time Workout Tracker",
                        desc = "Decimal weights, set history, integrated rest timer & automatic PR logs."
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    FeatureBullet(
                        title = "Adaptive Liquid Glass",
                        desc = "Instant toggle between Midnight Dark and daylight Clean Light Mode."
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Action Buttons
        Column(modifier = Modifier.fillMaxWidth()) {
            AthleticPrimaryButton(
                text = "Continue with Google",
                onClick = onContinueWithGoogle,
                modifier = Modifier.fillMaxWidth(),
                testTag = "google_signin_button"
            )

            Spacer(modifier = Modifier.height(12.dp))

            AthleticSecondaryButton(
                text = "Continue as Guest",
                onClick = onContinueAsGuest,
                modifier = Modifier.fillMaxWidth(),
                testTag = "guest_mode_button"
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Guest mode stores all data locally. Google sync requires configured credentials.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted,
                textAlign = TextAlign.Center,
                fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun ProfileSetupScreen(
    isGoogle: Boolean,
    defaultName: String,
    email: String?,
    onBack: () -> Unit,
    onComplete: (displayName: String, avatarPath: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val userProfileManager = remember { UserProfileManager.getInstance(context) }
    var displayName by remember { mutableStateOf(defaultName) }
    var currentAvatarPath by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val savedPath = userProfileManager.saveAvatarFromUri(uri)
            if (savedPath != null) {
                currentAvatarPath = savedPath
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                GlassIconButton(
                    onClick = onBack,
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = TextPrimary
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (isGoogle) "Review Google Profile" else "Athlete Profile",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(28.dp))

            // Avatar Picker
            Box(
                modifier = Modifier
                    .size(104.dp)
                    .clip(CircleShape)
                    .background(GlassSurfaceElevated)
                    .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape)
                    .clickable {
                        photoPickerLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                    .testTag("avatar_picker_button"),
                contentAlignment = Alignment.Center
            ) {
                val avatarBitmap = remember(currentAvatarPath) {
                    currentAvatarPath?.let { path ->
                        val file = File(path)
                        if (file.exists()) android.graphics.BitmapFactory.decodeFile(path)?.asImageBitmap() else null
                    }
                }

                if (avatarBitmap != null) {
                    Image(
                        bitmap = avatarBitmap,
                        contentDescription = "Profile Photo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Default avatar",
                        tint = TextMuted,
                        modifier = Modifier.size(52.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Change photo",
                        tint = Color.Black,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Tap to choose profile photo",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )

            Spacer(modifier = Modifier.height(28.dp))

            // Display Name Field
            Text(
                text = "Display Name",
                style = MaterialTheme.typography.labelMedium,
                color = TextSecondary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
            )

            GlassTextField(
                value = displayName,
                onValueChange = { displayName = it },
                placeholder = "Enter athlete name",
                leadingIcon = Icons.Default.Person,
                testTag = "athlete_name_field"
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Account identity badge
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                backgroundColor = GlassSurface,
                borderColor = GlassBorderSubtle
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (isGoogle) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (isGoogle) SuccessGreen else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isGoogle) "Google Account" else "Guest Mode (Local)",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isGoogle) (email ?: "Authenticated Google Account") else "Offline profile. Saved on this device.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        AthleticPrimaryButton(
            text = "Enter GymFactor",
            onClick = {
                val cleaned = displayName.trim().ifEmpty { "Athlete" }
                onComplete(cleaned, currentAvatarPath)
            },
            modifier = Modifier.fillMaxWidth(),
            testTag = "enter_gymfactor_button"
        )
    }
}

@Composable
private fun FeatureBullet(title: String, desc: String) {
    Column {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
    }
}
