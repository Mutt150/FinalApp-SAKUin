package com.litegral.sakuin.presentation.auth

data class AuthUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSignUpSuccessful: Boolean = false,
    val isSignInSuccessful: Boolean = false,
    val needsEmailVerification: Boolean = false,
    val verificationEmailSent: Boolean = false,
    
    // Sign Up form fields
    val username: String = "",
    val fullName: String = "",
    val contactNumber: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val isTermsAccepted: Boolean = false,
    
    // Sign In form fields
    val signInIdentifier: String = "", // Email/Username
    val signInPassword: String = "",
    val isSignInPasswordVisible: Boolean = false,
    
    // ID Verification
    val idVerificationCompleted: Boolean = false,
    val idImageUri: String? = null,
    val isProcessingIdVerification: Boolean = false,
    
    // Form validation
    val usernameError: String? = null,
    val fullNameError: String? = null,
    val contactNumberError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val signInIdentifierError: String? = null,
    val signInPasswordError: String? = null,
    val isFormValid: Boolean = false,
    val isSignInFormValid: Boolean = false
) {
    // Computed property for sign-in form validation
    val computedSignInFormValid: Boolean
        get() = signInIdentifier.isNotBlank() && 
                signInPassword.isNotBlank() && 
                signInIdentifierError == null && 
                signInPasswordError == null
}
