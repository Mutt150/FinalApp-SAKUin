package com.litegral.sakuin.presentation.onboarding

data class OnboardingUiState(
    val currentPage: Int = 0,
    val totalPages: Int = 3,
    val isLoading: Boolean = false
) {
    val isFirstPage: Boolean = currentPage == 0
    val isLastPage: Boolean = currentPage == totalPages - 1
    val canGoNext: Boolean = currentPage < totalPages - 1
    val canGoPrevious: Boolean = currentPage > 0
}

