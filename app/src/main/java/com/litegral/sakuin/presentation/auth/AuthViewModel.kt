package com.litegral.sakuin.presentation.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import android.util.Patterns
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.User
import com.litegral.sakuin.domain.repository.AuthRepository
import com.litegral.sakuin.domain.repository.UserRepository
import com.litegral.sakuin.domain.repository.SpenseRepository
import com.google.firebase.Timestamp
class AuthViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val spenseRepository: SpenseRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()
    
    // Store user data temporarily for PIN creation flow
    private var pendingUserData: User? = null
    
    fun onEvent(event: AuthUiEvent) {
        when (event) {
            is AuthUiEvent.NavigateToSignUp -> {
                // Navigation handled by the UI layer
            }
            
            is AuthUiEvent.NavigateToSignIn -> {
                // Navigation handled by the UI layer
            }
            
            is AuthUiEvent.NavigateBack -> {
                // Navigation handled by the UI layer
            }
            
            is AuthUiEvent.NavigateToPinCreation -> {
                // Navigation handled by the UI layer
            }
            
            is AuthUiEvent.UpdateUsername -> {
                _uiState.value = _uiState.value.copy(
                    username = event.username,
                    usernameError = validateUsername(event.username)
                )
                updateFormValidation()
            }
            
            is AuthUiEvent.UpdateFullName -> {
                _uiState.value = _uiState.value.copy(
                    fullName = event.fullName,
                    fullNameError = validateFullName(event.fullName)
                )
                updateFormValidation()
            }
            
            is AuthUiEvent.UpdateContactNumber -> {
                _uiState.value = _uiState.value.copy(
                    contactNumber = event.contactNumber,
                    contactNumberError = validateContactNumber(event.contactNumber)
                )
                updateFormValidation()
            }
            
            is AuthUiEvent.UpdateEmail -> {
                _uiState.value = _uiState.value.copy(
                    email = event.email,
                    emailError = validateEmail(event.email)
                )
                updateFormValidation()
            }
            
            is AuthUiEvent.UpdatePassword -> {
                _uiState.value = _uiState.value.copy(
                    password = event.password,
                    passwordError = validatePassword(event.password)
                )
                updateFormValidation()
            }
            
            is AuthUiEvent.TogglePasswordVisibility -> {
                _uiState.value = _uiState.value.copy(
                    isPasswordVisible = !_uiState.value.isPasswordVisible
                )
            }
            
            is AuthUiEvent.ToggleTermsAcceptance -> {
                _uiState.value = _uiState.value.copy(
                    isTermsAccepted = !_uiState.value.isTermsAccepted
                )
                updateFormValidation()
            }
            
            is AuthUiEvent.SubmitSignUp -> {
                if (_uiState.value.isFormValid && _uiState.value.isTermsAccepted) {
                    handleSignUp()
                }
            }
            
            // Sign In form events
            is AuthUiEvent.UpdateSignInIdentifier -> {
                _uiState.value = _uiState.value.copy(
                    signInIdentifier = event.identifier,
                    signInIdentifierError = validateSignInIdentifier(event.identifier)
                )
                updateSignInFormValidation()
            }
            
            is AuthUiEvent.UpdateSignInPassword -> {
                _uiState.value = _uiState.value.copy(
                    signInPassword = event.password,
                    signInPasswordError = validateSignInPassword(event.password)
                )
                updateSignInFormValidation()
            }
            
            is AuthUiEvent.ToggleSignInPasswordVisibility -> {
                _uiState.value = _uiState.value.copy(
                    isSignInPasswordVisible = !_uiState.value.isSignInPasswordVisible
                )
            }
            
            is AuthUiEvent.SubmitSignIn -> {
                if (_uiState.value.computedSignInFormValid) {
                    handleSignIn()
                }
            }
            
            is AuthUiEvent.ForgotPassword -> {
                handleForgotPassword()
            }
            
            is AuthUiEvent.ClearError -> {
                _uiState.value = _uiState.value.copy(errorMessage = null)
            }
            
            is AuthUiEvent.ResendVerificationEmail -> {
                handleResendVerificationEmail()
            }
            
            // ID Verification events
            is AuthUiEvent.NavigateToIdVerification -> {
                // Navigation handled by the UI layer
            }
            
            is AuthUiEvent.NavigateToIdCamera -> {
                // Navigation handled by the UI layer
            }
            
            is AuthUiEvent.SubmitIdVerification -> {
                handleIdVerificationSubmit(event.imageUri)
            }
            
            is AuthUiEvent.CompleteIdVerification -> {
                handleIdVerificationComplete()
            }
        }
    }
    
    private fun validateUsername(username: String): String? {
        return when {
            username.isBlank() -> "Username tidak boleh kosong"
            username.length < 3 -> "Username minimal 3 karakter"
            !username.startsWith("@") -> "Username harus dimulai dengan @"
            username.length < 4 -> "Username minimal 4 karakter (termasuk @)"
            !username.substring(1).matches(Regex("^[a-zA-Z0-9_]+$")) -> "Username hanya boleh mengandung huruf, angka, dan underscore"
            else -> null
        }
    }
    
    private fun validateFullName(fullName: String): String? {
        return when {
            fullName.isBlank() -> "Nama lengkap tidak boleh kosong"
            fullName.length < 2 -> "Nama lengkap minimal 2 karakter"
            !fullName.matches(Regex("^[a-zA-Z\\s]+$")) -> "Nama lengkap hanya boleh mengandung huruf dan spasi"
            else -> null
        }
    }
    
    private fun validateContactNumber(contactNumber: String): String? {
        return when {
            contactNumber.isBlank() -> "Nomor kontak tidak boleh kosong"
            !contactNumber.matches(Regex("^[0-9+\\-\\s()]+$")) -> "Format nomor kontak tidak valid"
            contactNumber.replace(Regex("[^0-9]"), "").length < 10 -> "Nomor kontak minimal 10 digit"
            else -> null
        }
    }
    
    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> "Email tidak boleh kosong"
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Format email tidak valid"
            else -> null
        }
    }
    
    private fun validatePassword(password: String): String? {
        return when {
            password.isBlank() -> "Kata sandi tidak boleh kosong"
            password.length < 8 -> "Kata sandi minimal 8 karakter"
            !password.any { it.isUpperCase() } -> "Kata sandi harus mengandung huruf besar"
            !password.any { it.isLowerCase() } -> "Kata sandi harus mengandung huruf kecil"
            !password.any { it.isDigit() } -> "Kata sandi harus mengandung angka"
            else -> null
        }
    }
    
    private fun updateFormValidation() {
        val currentState = _uiState.value
        val isValid = currentState.usernameError == null &&
                currentState.fullNameError == null &&
                currentState.contactNumberError == null &&
                currentState.emailError == null &&
                currentState.passwordError == null &&
                currentState.username.isNotBlank() &&
                currentState.fullName.isNotBlank() &&
                currentState.contactNumber.isNotBlank() &&
                currentState.email.isNotBlank() &&
                currentState.password.isNotBlank()
        
        _uiState.value = currentState.copy(isFormValid = isValid)
    }
    
    private fun validateSignInIdentifier(identifier: String): String? {
        return when {
            identifier.isBlank() -> "Email/Username tidak boleh kosong"
            identifier.contains("@") && !Patterns.EMAIL_ADDRESS.matcher(identifier).matches() -> "Format email tidak valid"
            identifier.startsWith("@") && identifier.length < 4 -> "Username minimal 4 karakter (termasuk @)"
            else -> null
        }
    }
    
    private fun validateSignInPassword(password: String): String? {
        return when {
            password.isBlank() -> "Kata sandi tidak boleh kosong"
            else -> null
        }
    }
    
    private fun updateSignInFormValidation() {
        val currentState = _uiState.value
        val isValid = currentState.signInIdentifierError == null &&
                currentState.signInPasswordError == null &&
                currentState.signInIdentifier.isNotBlank() &&
                currentState.signInPassword.isNotBlank()
        
        _uiState.value = currentState.copy(isSignInFormValid = isValid)
    }
    
    private fun handleSignUp() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            try {
                // First check if username is available
                val usernameCheckResult = userRepository.isUsernameAvailable(currentState.username)
                
                when (usernameCheckResult) {
                    is AuthResult.Success -> {
                        if (!usernameCheckResult.data) {
                            _uiState.value = currentState.copy(
                                isLoading = false,
                                usernameError = "Username sudah digunakan"
                            )
                            return@launch
                        }
                        
                        // Create Firebase Auth account
                        val authResult = authRepository.signUp(
                            email = currentState.email,
                            password = currentState.password,
                            username = currentState.username,
                            fullName = currentState.fullName,
                            contactNumber = currentState.contactNumber
                        )
                        
                        when (authResult) {
                            is AuthResult.Success -> {
                                val firebaseUser = authResult.data
                                
                                // Create user profile data
                                val user = User(
                                    uid = firebaseUser.uid,
                                    username = currentState.username,
                                    fullName = currentState.fullName,
                                    email = currentState.email,
                                    contactNumber = currentState.contactNumber,
                                    isVerified = firebaseUser.isEmailVerified,
                                    createdAt = Timestamp.now(),
                                    updatedAt = Timestamp.now()
                                )
                                
                                // Save user profile to Firestore
                                val profileResult = userRepository.createUserProfile(user)
                                
                                when (profileResult) {
                                    is AuthResult.Success -> {
                                        // Initialize Spense quota for new user (10 free posts)
                                        spenseRepository.initializeUserQuota(firebaseUser.uid)
                                        
                                        // Send email verification
                                        val verificationResult = authRepository.sendEmailVerification()
                                        
                                        when (verificationResult) {
                                            is AuthResult.Success -> {
                                                _uiState.value = currentState.copy(
                                                    isLoading = false,
                                                    isSignUpSuccessful = true,
                                                    verificationEmailSent = true,
                                                    errorMessage = null
                                                )
                                            }
                                            is AuthResult.Error -> {
                                                // Account created but verification email failed
                                                _uiState.value = currentState.copy(
                                                    isLoading = false,
                                                    isSignUpSuccessful = true,
                                                    errorMessage = "Akun berhasil dibuat, namun gagal mengirim email verifikasi. Silakan coba kirim ulang."
                                                )
                                            }
                                            else -> {
                                                _uiState.value = currentState.copy(
                                                    isLoading = false,
                                                    errorMessage = "Terjadi kesalahan yang tidak terduga"
                                                )
                                            }
                                        }
                                    }
                                    is AuthResult.Error -> {
                                        // If profile creation fails, delete the auth account
                                        authRepository.deleteAccount()
                                        
                                        _uiState.value = currentState.copy(
                                            isLoading = false,
                                            errorMessage = "Gagal membuat profil: ${profileResult.exception.message}"
                                        )
                                    }
                                    else -> {
                                        _uiState.value = currentState.copy(
                                            isLoading = false,
                                            errorMessage = "Terjadi kesalahan yang tidak terduga"
                                        )
                                    }
                                }
                            }
                            is AuthResult.Error -> {
                                _uiState.value = currentState.copy(
                                    isLoading = false,
                                    errorMessage = getFirebaseErrorMessage(authResult.exception)
                                )
                            }
                            else -> {
                                _uiState.value = currentState.copy(
                                    isLoading = false,
                                    errorMessage = "Terjadi kesalahan yang tidak terduga"
                                )
                            }
                        }
                    }
                    is AuthResult.Error -> {
                        _uiState.value = currentState.copy(
                            isLoading = false,
                            errorMessage = "Gagal memeriksa ketersediaan username: ${usernameCheckResult.exception.message}"
                        )
                    }
                    else -> {
                        _uiState.value = currentState.copy(
                            isLoading = false,
                            errorMessage = "Terjadi kesalahan yang tidak terduga"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = currentState.copy(
                    isLoading = false,
                    errorMessage = "Terjadi kesalahan: ${e.message}"
                )
            }
        }
    }
    
    private fun handleSignIn() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            try {
                val email = if (currentState.signInIdentifier.startsWith("@")) {
                    // Convert username to email by looking up user profile
                    // For now, we'll show an error as we need email for Firebase Auth
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = "Silakan gunakan email untuk masuk"
                    )
                    return@launch
                } else {
                    currentState.signInIdentifier
                }
                
                val result = authRepository.signIn(email, currentState.signInPassword)
                
                when (result) {
                    is AuthResult.Success -> {
                        // Reload user to get latest email verification status
                        val reloadResult = authRepository.reloadUser()
                        
                        when (reloadResult) {
                            is AuthResult.Success -> {
                                if (authRepository.isEmailVerified()) {
                                    _uiState.value = currentState.copy(
                                        isLoading = false,
                                        isSignInSuccessful = true,
                                        errorMessage = null
                                    )
                                } else {
                                    // Sign out the user if email is not verified
                                    authRepository.signOut()
                                    _uiState.value = currentState.copy(
                                        isLoading = false,
                                        needsEmailVerification = true,
                                        errorMessage = "Email belum diverifikasi. Silakan periksa email Anda dan klik tautan verifikasi."
                                    )
                                }
                            }
                            is AuthResult.Error -> {
                                _uiState.value = currentState.copy(
                                    isLoading = false,
                                    errorMessage = "Gagal memverifikasi status akun: ${reloadResult.exception.message}"
                                )
                            }
                            else -> {
                                _uiState.value = currentState.copy(
                                    isLoading = false,
                                    errorMessage = "Terjadi kesalahan yang tidak terduga"
                                )
                            }
                        }
                    }
                    is AuthResult.Error -> {
                        _uiState.value = currentState.copy(
                            isLoading = false,
                            errorMessage = getFirebaseErrorMessage(result.exception)
                        )
                    }
                    else -> {
                        _uiState.value = currentState.copy(
                            isLoading = false,
                            errorMessage = "Terjadi kesalahan yang tidak terduga"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.value = currentState.copy(
                    isLoading = false,
                    errorMessage = "Terjadi kesalahan: ${e.message}"
                )
            }
        }
    }
    
    private fun handleForgotPassword() {
        val currentState = _uiState.value
        val email = currentState.signInIdentifier.takeIf { 
            it.contains("@") && Patterns.EMAIL_ADDRESS.matcher(it).matches() 
        }
        
        if (email == null) {
            _uiState.value = currentState.copy(
                errorMessage = "Silakan masukkan email yang valid terlebih dahulu"
            )
            return
        }
        
        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            val result = authRepository.sendPasswordReset(email)
            
            when (result) {
                is AuthResult.Success -> {
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = "Email reset password telah dikirim ke $email"
                    )
                }
                is AuthResult.Error -> {
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = getFirebaseErrorMessage(result.exception)
                    )
                }
                else -> {
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = "Terjadi kesalahan yang tidak terduga"
                    )
                }
            }
        }
    }
    
    private fun handleResendVerificationEmail() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(isLoading = true, errorMessage = null)
        
        viewModelScope.launch {
            val result = authRepository.sendEmailVerification()
            
            when (result) {
                is AuthResult.Success -> {
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        verificationEmailSent = true,
                        errorMessage = "Email verifikasi telah dikirim ulang. Silakan periksa email Anda."
                    )
                }
                is AuthResult.Error -> {
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = "Gagal mengirim email verifikasi: ${result.exception.message}"
                    )
                }
                else -> {
                    _uiState.value = currentState.copy(
                        isLoading = false,
                        errorMessage = "Terjadi kesalahan yang tidak terduga"
                    )
                }
            }
        }
    }
    
    private fun handleIdVerificationSubmit(imageUri: String) {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            isProcessingIdVerification = true,
            idImageUri = imageUri,
            errorMessage = null
        )
        
        viewModelScope.launch {
            // Simulate processing
            delay(1000)
            
            // TODO: Implement actual ID verification logic
            // This would typically involve:
            // 1. Uploading the image to Firebase Storage
            // 2. Running OCR/ML model to verify the ID
            // 3. Saving verification status to Firestore
            
            _uiState.value = currentState.copy(
                isProcessingIdVerification = false,
                idVerificationCompleted = true
            )
        }
    }
    
    private fun handleIdVerificationComplete() {
        val currentState = _uiState.value
        _uiState.value = currentState.copy(
            idVerificationCompleted = true,
            isProcessingIdVerification = false
        )
    }
    
    private fun getFirebaseErrorMessage(exception: Exception): String {
        return when {
            exception.message?.contains("email address is already in use") == true -> 
                "Email sudah terdaftar. Gunakan email lain atau masuk dengan akun yang ada."
            exception.message?.contains("password is invalid") == true -> 
                "Kata sandi salah. Silakan coba lagi."
            exception.message?.contains("user not found") == true -> 
                "Akun tidak ditemukan. Silakan daftar terlebih dahulu."
            exception.message?.contains("invalid email") == true -> 
                "Format email tidak valid."
            exception.message?.contains("weak password") == true -> 
                "Kata sandi terlalu lemah. Minimal 6 karakter."
            exception.message?.contains("network error") == true -> 
                "Tidak ada koneksi internet. Silakan coba lagi."
            else -> exception.message ?: "Terjadi kesalahan yang tidak diketahui"
        }
    }
    
    fun getPendingUserData(): User? = pendingUserData
    
    fun clearPendingUserData() {
        pendingUserData = null
    }
    
    fun resetSignUpState() {
        _uiState.value = _uiState.value.copy(
            isSignUpSuccessful = false,
            isSignInSuccessful = false,
            needsEmailVerification = false,
            verificationEmailSent = false,
            errorMessage = null
        )
    }
    
    suspend fun isUserAuthenticated(): Boolean {
        return try {
            val isSignedIn = authRepository.isUserSignedIn()
            if (isSignedIn) {
                // Reload user to get latest verification status
                authRepository.reloadUser()
                authRepository.isEmailVerified()
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
    
    suspend fun hasUserPin(): Boolean {
        return try {
            val currentUser = authRepository.getCurrentUser()
            if (currentUser != null) {
                val pinResult = userRepository.getUserPin(currentUser.uid)
                pinResult is AuthResult.Success
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }
}