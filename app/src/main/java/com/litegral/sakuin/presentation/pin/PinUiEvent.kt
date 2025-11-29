package com.litegral.sakuin.presentation.pin

sealed class PinUiEvent {
    data class NumberPressed(val number: String) : PinUiEvent()
    object BackspacePressed : PinUiEvent()
    object NavigateBack : PinUiEvent()
    object ProceedToConfirmation : PinUiEvent()
    object ConfirmPin : PinUiEvent()
    object ForgotPin : PinUiEvent()
    object ClearError : PinUiEvent()
}
