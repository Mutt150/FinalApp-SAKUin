package com.litegral.sakuin.presentation.auth

sealed interface AuthUiEvent {
    data object NavigateToSignUp : AuthUiEvent
    data object NavigateToSignIn : AuthUiEvent
    data object NavigateBack : AuthUiEvent
    
    // Sign Up form events
    data class UpdateUsername(val username: String) : AuthUiEvent
    data class UpdateFullName(val fullName: String) : AuthUiEvent
    data class UpdateContactNumber(val contactNumber: String) : AuthUiEvent
    data class UpdateEmail(val email: String) : AuthUiEvent
    data class UpdatePassword(val password: String) : AuthUiEvent
    data object TogglePasswordVisibility : AuthUiEvent
    data object ToggleTermsAcceptance : AuthUiEvent
    data object SubmitSignUp : AuthUiEvent
    
    // Sign In form events
    data class UpdateSignInIdentifier(val identifier: String) : AuthUiEvent
    data class UpdateSignInPassword(val password: String) : AuthUiEvent
    data object ToggleSignInPasswordVisibility : AuthUiEvent
    data object SubmitSignIn : AuthUiEvent
    data object ForgotPassword : AuthUiEvent
    data object ClearError : AuthUiEvent
    data object NavigateToPinCreation : AuthUiEvent
    data object ResendVerificationEmail : AuthUiEvent
    
    // ID Verification events
    data object NavigateToIdVerification : AuthUiEvent
    data object NavigateToIdCamera : AuthUiEvent
    data class SubmitIdVerification(val imageUri: String) : AuthUiEvent
    data object CompleteIdVerification : AuthUiEvent
}
