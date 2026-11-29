package com.example.data.local

data class UserProfile(
    val userId: String = "guest_local",
    val displayName: String = "Athlete",
    val avatarPath: String? = null,
    val accountType: AccountType = AccountType.GUEST,
    val email: String? = null,
    val isOnboardingCompleted: Boolean = false
) {
    val isGoogleUser: Boolean
        get() = accountType == AccountType.GOOGLE
}
