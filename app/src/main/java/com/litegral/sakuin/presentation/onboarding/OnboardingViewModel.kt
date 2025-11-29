package com.litegral.sakuin.presentation.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
class OnboardingViewModel : ViewModel() {
    
    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState: StateFlow<OnboardingUiState> = _uiState.asStateFlow()
    
    init {
        startAutoAdvancement()
    }
    
    private fun startAutoAdvancement() {
        viewModelScope.launch {
            // Wait 3 seconds then advance to next page
            delay(3000)
            if (_uiState.value.canGoNext) {
                _uiState.value = _uiState.value.copy(
                    currentPage = _uiState.value.currentPage + 1
                )
                
                // Wait another 3 seconds then advance to final page
                delay(3000)
                if (_uiState.value.canGoNext) {
                    _uiState.value = _uiState.value.copy(
                        currentPage = _uiState.value.currentPage + 1
                    )
                }
            }
        }
    }
    
    fun onEvent(event: OnboardingUiEvent) {
        when (event) {
            is OnboardingUiEvent.NextPage -> {
                if (_uiState.value.canGoNext) {
                    _uiState.value = _uiState.value.copy(
                        currentPage = _uiState.value.currentPage + 1
                    )
                }
            }
            
            is OnboardingUiEvent.PreviousPage -> {
                if (_uiState.value.canGoPrevious) {
                    _uiState.value = _uiState.value.copy(
                        currentPage = _uiState.value.currentPage - 1
                    )
                }
            }
            
            is OnboardingUiEvent.NavigateToPage -> {
                if (event.page in 0 until _uiState.value.totalPages) {
                    _uiState.value = _uiState.value.copy(
                        currentPage = event.page
                    )
                }
            }
            
            is OnboardingUiEvent.CompleteOnboarding -> {
                // TODO: Handle onboarding completion - navigate to main app
            }
            
            is OnboardingUiEvent.NavigateToAuth -> {
                // TODO: Handle navigation to auth landing page
            }
        }
    }
}

