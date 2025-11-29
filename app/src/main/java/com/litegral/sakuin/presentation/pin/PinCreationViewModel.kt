package com.litegral.sakuin.presentation.pin

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.User
import com.litegral.sakuin.domain.model.UserPin
import com.litegral.sakuin.domain.repository.AuthRepository
import com.litegral.sakuin.domain.repository.UserRepository
class PinCreationViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PinUiState())
    val uiState: StateFlow<PinUiState> = _uiState.asStateFlow()

    // Store user data for account completion
    private var userData: User? = null
    
    fun setUserData(user: User) {
        userData = user
    }

    fun onEvent(event: PinUiEvent) {
        when (event) {
            is PinUiEvent.NumberPressed -> {
                handleNumberPressed(event.number)
            }
            is PinUiEvent.BackspacePressed -> {
                handleBackspacePressed()
            }
            is PinUiEvent.NavigateBack -> {
                handleNavigateBack()
            }
            is PinUiEvent.ProceedToConfirmation -> {
                proceedToConfirmation()
            }
            is PinUiEvent.ConfirmPin -> {
                confirmPin()
            }
            is PinUiEvent.ForgotPin -> {
                handleForgotPin()
            }
            is PinUiEvent.ClearError -> {
                clearError()
            }
        }
    }

    private fun handleNumberPressed(number: String) {
        val currentState = _uiState.value
        
        if (currentState.isCreationStep) {
            // Handle PIN creation
            if (currentState.pin.length < 6) {
                val newPin = currentState.pin + number
                _uiState.value = currentState.copy(
                    pin = newPin,
                    error = null
                )
                
                // Automatically proceed to confirmation when PIN is complete
                if (newPin.length == 6) {
                    viewModelScope.launch {
                        kotlinx.coroutines.delay(200) // Small delay for better UX
                        proceedToConfirmation()
                    }
                }
            }
        } else {
            // Handle PIN confirmation
            if (currentState.confirmPin.length < 6) {
                val newConfirmPin = currentState.confirmPin + number
                _uiState.value = currentState.copy(
                    confirmPin = newConfirmPin,
                    pinMismatch = false,
                    error = null
                )
                
                // Automatically confirm when PIN is complete
                if (newConfirmPin.length == 6) {
                    viewModelScope.launch {
                        kotlinx.coroutines.delay(200) // Small delay for better UX
                        confirmPin()
                    }
                }
            }
        }
    }

    private fun handleBackspacePressed() {
        val currentState = _uiState.value
        
        if (currentState.isCreationStep) {
            if (currentState.pin.isNotEmpty()) {
                _uiState.value = currentState.copy(
                    pin = currentState.pin.dropLast(1),
                    error = null
                )
            }
        } else {
            if (currentState.confirmPin.isNotEmpty()) {
                _uiState.value = currentState.copy(
                    confirmPin = currentState.confirmPin.dropLast(1),
                    pinMismatch = false,
                    error = null
                )
            }
        }
    }

    private fun handleNavigateBack() {
        val currentState = _uiState.value
        
        if (!currentState.isCreationStep) {
            // Go back to creation step
            _uiState.value = currentState.copy(
                isCreationStep = true,
                confirmPin = "",
                pinMismatch = false,
                error = null
            )
        } else {
            // Navigate back to previous screen (handled by navigation)
        }
    }

    private fun proceedToConfirmation() {
        val currentState = _uiState.value
        
        if (currentState.isPinComplete) {
            _uiState.value = currentState.copy(
                isCreationStep = false,
                confirmPin = "",
                pinMismatch = false,
                error = null
            )
        }
    }

    private fun confirmPin() {
        val currentState = _uiState.value
        
        if (currentState.isConfirmPinComplete) {
            if (currentState.pin == currentState.confirmPin) {
                // PIN confirmed successfully - save to Firebase
                _uiState.value = currentState.copy(
                    isLoading = true,
                    pinMismatch = false,
                    error = null
                )
                
                savePinToFirebase(currentState.pin)
            } else {
                // PIN mismatch
                _uiState.value = currentState.copy(
                    confirmPin = "",
                    pinMismatch = true,
                    error = null
                )
            }
        }
    }
    
    private fun savePinToFirebase(pin: String) {
        viewModelScope.launch {
            try {
                // Get current user ID
                val currentUser = authRepository.getCurrentUser()
                if (currentUser == null) {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "Sesi telah berakhir. Silakan masuk kembali."
                    )
                    return@launch
                }
                
                // Create hashed PIN
                val userPin = UserPin.createHashedPin(pin, currentUser.uid)
                
                // Save PIN to Firestore
                val result = userRepository.createUserPin(userPin)
                
                when (result) {
                    is AuthResult.Success -> {
                        // PIN saved successfully
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = null
                        )
                        
                        // Account setup is now complete
                        // Navigation to main app will be handled by the UI layer
                        
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Gagal menyimpan PIN: ${result.exception.message}"
                        )
                    }
                    else -> {
                        _uiState.value = _uiState.value.copy(
                            isLoading = false,
                            error = "Terjadi kesalahan yang tidak terduga"
                        )
                    }
                }
                
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "Gagal menyimpan PIN: ${e.message}"
                )
            }
        }
    }

    private fun handleForgotPin() {
        // For PIN creation flow, this might navigate to help or contact support
        // Implementation depends on your app's requirements
    }

    private fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }

    fun resetPinFlow() {
        _uiState.value = PinUiState()
    }
    
    fun isPinCreationComplete(): Boolean {
        val currentState = _uiState.value
        return !currentState.isLoading && 
               currentState.error == null && 
               currentState.pin.isNotEmpty() && 
               currentState.confirmPin.isNotEmpty() &&
               currentState.pin == currentState.confirmPin
    }
}