package com.example.data.local

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import com.example.data.ai.ImageHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

class UserProfileManager private constructor(context: Context) {
    private val appContext = context.applicationContext
    private val prefs: SharedPreferences = appContext.getSharedPreferences("gymfactor_user_profile", Context.MODE_PRIVATE)

    private val _userProfile = MutableStateFlow(loadProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    private fun loadProfile(): UserProfile {
        val userId = prefs.getString("user_id", null) ?: run {
            val newId = "user_" + UUID.randomUUID().toString().take(8)
            prefs.edit().putString("user_id", newId).apply()
            newId
        }
        val displayName = prefs.getString("display_name", "Athlete") ?: "Athlete"
        val avatarPath = prefs.getString("avatar_path", null)
        val accountTypeStr = prefs.getString("account_type", "GUEST") ?: "GUEST"
        val accountType = try {
            AccountType.valueOf(accountTypeStr)
        } catch (_: Exception) {
            AccountType.GUEST
        }
        val email = prefs.getString("email", null)
        val isOnboardingCompleted = prefs.getBoolean("onboarding_completed", false)

        return UserProfile(
            userId = userId,
            displayName = displayName,
            avatarPath = avatarPath,
            accountType = accountType,
            email = email,
            isOnboardingCompleted = isOnboardingCompleted
        )
    }

    fun completeOnboarding(
        displayName: String,
        avatarPath: String? = null,
        accountType: AccountType = AccountType.GUEST,
        email: String? = null,
        authenticatedUserId: String? = null
    ) {
        val cleanedName = displayName.trim().ifEmpty { "Athlete" }
        val finalUserId = authenticatedUserId ?: _userProfile.value.userId
        prefs.edit()
            .putString("user_id", finalUserId)
            .putString("display_name", cleanedName)
            .putString("avatar_path", avatarPath)
            .putString("account_type", accountType.name)
            .putString("email", email)
            .putBoolean("onboarding_completed", true)
            .apply()

        _userProfile.value = UserProfile(
            userId = finalUserId,
            displayName = cleanedName,
            avatarPath = avatarPath,
            accountType = accountType,
            email = email,
            isOnboardingCompleted = true
        )
    }

    fun updateProfile(displayName: String, avatarPath: String?) {
        val current = _userProfile.value
        val cleanedName = displayName.trim().ifEmpty { "Athlete" }
        prefs.edit()
            .putString("display_name", cleanedName)
            .putString("avatar_path", avatarPath)
            .apply()

        _userProfile.value = current.copy(
            displayName = cleanedName,
            avatarPath = avatarPath
        )
    }

    fun signInWithGoogle(displayName: String, email: String, googleUserId: String, avatarUrl: String? = null) {
        val current = _userProfile.value
        val nameToUse = displayName.trim().ifEmpty { current.displayName }
        val stableId = if (googleUserId.isNotBlank()) "google_$googleUserId" else current.userId
        prefs.edit()
            .putString("user_id", stableId)
            .putString("display_name", nameToUse)
            .putString("account_type", AccountType.GOOGLE.name)
            .putString("email", email)
            .putBoolean("onboarding_completed", true)
            .apply()

        _userProfile.value = current.copy(
            userId = stableId,
            displayName = nameToUse,
            accountType = AccountType.GOOGLE,
            email = email,
            isOnboardingCompleted = true
        )
    }

    fun signOut() {
        val current = _userProfile.value
        prefs.edit()
            .putString("account_type", AccountType.GUEST.name)
            .putString("email", null)
            .apply()

        _userProfile.value = current.copy(
            accountType = AccountType.GUEST,
            email = null
        )
    }

    fun saveAvatarFromUri(uri: Uri): String? {
        return try {
            val tempFile = File(appContext.cacheDir, "temp_avatar_${System.currentTimeMillis()}.tmp")
            appContext.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            val orientation = tempFile.inputStream().use { input ->
                ImageHelper.getExifOrientation(input)
            }

            val decodedBitmap = BitmapFactory.decodeFile(tempFile.absolutePath)
            tempFile.delete()
            if (decodedBitmap == null) return null

            val rotatedBitmap = ImageHelper.orientBitmap(decodedBitmap, orientation, recycleOriginal = true)

            val avatarFile = File(appContext.filesDir, "avatar_${System.currentTimeMillis()}.jpg")
            FileOutputStream(avatarFile).use { out ->
                rotatedBitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
                out.flush()
            }
            if (!rotatedBitmap.isRecycled) {
                rotatedBitmap.recycle()
            }

            _userProfile.value.avatarPath?.let { oldPath ->
                val oldFile = File(oldPath)
                if (oldFile.exists() && oldFile.absolutePath != avatarFile.absolutePath) {
                    oldFile.delete()
                }
            }

            // Immediately update current profile with new avatar path
            updateProfile(_userProfile.value.displayName, avatarFile.absolutePath)

            avatarFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun removeAvatar() {
        val current = _userProfile.value
        current.avatarPath?.let { path ->
            val file = File(path)
            if (file.exists()) {
                file.delete()
            }
        }
        updateProfile(current.displayName, null)
    }

    companion object {
        @Volatile
        private var INSTANCE: UserProfileManager? = null

        fun getInstance(context: Context): UserProfileManager {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: UserProfileManager(context).also { INSTANCE = it }
            }
        }
    }
}
