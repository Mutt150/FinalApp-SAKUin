package com.litegral.sakuin.presentation.onboarding

sealed interface OnboardingUiEvent {
    data object NextPage : OnboardingUiEvent
    data object PreviousPage : OnboardingUiEvent
    data class NavigateToPage(val page: Int) : OnboardingUiEvent
    data object CompleteOnboarding : OnboardingUiEvent
    data object NavigateToAuth : OnboardingUiEvent
}

