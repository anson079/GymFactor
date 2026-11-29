package com.example.ui.screens.onboarding

sealed interface OnboardingStep {
    object Welcome : OnboardingStep
    data class SetupProfile(
        val isGoogle: Boolean = false,
        val defaultName: String = "Athlete",
        val email: String? = null
    ) : OnboardingStep
}
