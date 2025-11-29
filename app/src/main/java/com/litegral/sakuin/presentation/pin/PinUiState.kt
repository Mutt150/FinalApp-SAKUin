package com.litegral.sakuin.presentation.pin

data class PinUiState(
    val pin: String = "",
    val confirmPin: String = "",
    val isCreationStep: Boolean = true, // true for creation, false for confirmation
    val pinMismatch: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val isPinComplete: Boolean = pin.length == 6
    val isConfirmPinComplete: Boolean = confirmPin.length == 6
    val canProceed: Boolean = isPinComplete && !isLoading
}
