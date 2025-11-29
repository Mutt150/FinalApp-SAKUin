package com.litegral.sakuin.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.repository.AuthRepository
import com.litegral.sakuin.domain.repository.UserRepository
import com.litegral.sakuin.data.repository.ArticleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val articleRepository: ArticleRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
        loadUserPoints()
    }

    fun onEvent(event: ProfileUiEvent) {
        when (event) {
            is ProfileUiEvent.LoadProfile -> loadProfile()
            is ProfileUiEvent.RefreshProfile -> refreshProfile()
            is ProfileUiEvent.OnSettingsClicked -> {
                // TODO: Handle settings navigation
            }
            is ProfileUiEvent.OnLogoutClicked -> logout()
            is ProfileUiEvent.UpdateProfilePicture -> updateProfilePicture(event.imageUri)
            is ProfileUiEvent.SelectTempProfilePicture -> selectTempProfilePicture(event.imageUri)
            
            // Edit profile events
            is ProfileUiEvent.NavigateToEditProfile -> initializeEditFields()
            is ProfileUiEvent.NavigateBackFromEdit -> resetEditState()
            is ProfileUiEvent.EnableEditMode -> enableEditMode()
            is ProfileUiEvent.UpdateEditFullName -> updateEditFullName(event.fullName)
            is ProfileUiEvent.UpdateEditUsername -> updateEditUsername(event.username)
            is ProfileUiEvent.UpdateEditEmail -> updateEditEmail(event.email)
            is ProfileUiEvent.UpdateEditContactNumber -> updateEditContactNumber(event.contactNumber)
            is ProfileUiEvent.UpdateEditBankName -> updateEditBankName(event.bankName)
            is ProfileUiEvent.UpdateEditAccountNumber -> updateEditAccountNumber(event.accountNumber)
            is ProfileUiEvent.SaveProfileChanges -> saveProfileChanges()
        }
    }

    private fun loadProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser != null) {
                    // Get user profile from Firestore
                    when (val result = userRepository.getUserProfile(currentUser.uid)) {
                        is AuthResult.Success -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                user = result.data,
                                errorMessage = null
                            )
                        }
                        is AuthResult.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = result.exception.message ?: "Failed to load profile"
                            )
                        }
                        is AuthResult.Loading -> {
                            // Keep loading state
                        }
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "User not signed in"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "An error occurred"
                )
            }
        }
    }

    private fun loadUserPoints() {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser != null) {
                    articleRepository.getUserTotalPoints(currentUser.uid).collect { totalPoints ->
                        _uiState.value = _uiState.value.copy(points = totalPoints)
                    }
                } else {
                    _uiState.value = _uiState.value.copy(points = 0)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(points = 0)
            }
        }
    }

    private fun refreshProfile() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isRefreshing = true)
            loadProfile()
            loadUserPoints()
            _uiState.value = _uiState.value.copy(isRefreshing = false)
        }
    }

    private fun logout() {
        viewModelScope.launch {
            try {
                when (val result = authRepository.signOut()) {
                    is AuthResult.Success -> {
                        _uiState.value = _uiState.value.copy(
                            isLoggedOut = true,
                            errorMessage = null
                        )
                    }
                    is AuthResult.Error -> {
                        _uiState.value = _uiState.value.copy(
                            errorMessage = result.exception.message ?: "Failed to logout"
                        )
                    }
                    is AuthResult.Loading -> {
                        // Keep current state
                    }
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    errorMessage = e.message ?: "Failed to logout"
                )
            }
        }
    }
    
    private fun updateProfilePicture(imageUri: android.net.Uri) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser != null) {
                    when (val result = userRepository.uploadProfilePicture(currentUser.uid, imageUri)) {
                        is AuthResult.Success -> {
                            // Refresh profile to get updated picture URL
                            loadProfile()
                        }
                        is AuthResult.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                errorMessage = result.exception.message ?: "Failed to upload profile picture"
                            )
                        }
                        is AuthResult.Loading -> {
                            // Keep loading state
                        }
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = "User not signed in"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = e.message ?: "Failed to upload profile picture"
                )
            }
        }
    }
    
    private fun selectTempProfilePicture(imageUri: android.net.Uri) {
        // Just store the URI temporarily, don't upload yet
        _uiState.value = _uiState.value.copy(tempProfilePictureUri = imageUri)
    }
    
    // Edit profile methods
    private fun initializeEditFields() {
        // Remove @ if it exists in the username stored in database
        val cleanUsername = _uiState.value.user?.username?.removePrefix("@") ?: ""
        
        _uiState.value = _uiState.value.copy(
            isEditMode = false, // Start in read mode
            editFullName = _uiState.value.user?.fullName ?: "",
            editUsername = cleanUsername,
            editEmail = _uiState.value.user?.email ?: "",
            editContactNumber = _uiState.value.user?.contactNumber ?: "",
            editBankName = _uiState.value.user?.bankName ?: "",
            editAccountNumber = _uiState.value.user?.accountNumber ?: "",
            tempProfilePictureUri = null, // Clear temp profile picture
            isSaveSuccessful = false,
            fullNameError = null,
            usernameError = null,
            emailError = null,
            contactNumberError = null,
            bankNameError = null,
            accountNumberError = null
        )
    }
    
    private fun enableEditMode() {
        _uiState.value = _uiState.value.copy(isEditMode = true)
    }
    
    private fun resetEditState() {
        _uiState.value = _uiState.value.copy(
            isEditMode = false,
            editFullName = "",
            editUsername = "",
            editEmail = "",
            editContactNumber = "",
            editBankName = "",
            editAccountNumber = "",
            tempProfilePictureUri = null, // Clear temp profile picture
            isSaveSuccessful = false,
            fullNameError = null,
            usernameError = null,
            emailError = null,
            contactNumberError = null,
            bankNameError = null,
            accountNumberError = null
        )
    }
    
    private fun updateEditFullName(fullName: String) {
        _uiState.value = _uiState.value.copy(
            editFullName = fullName,
            fullNameError = validateFullName(fullName)
        )
    }
    
    private fun updateEditUsername(username: String) {
        _uiState.value = _uiState.value.copy(
            editUsername = username,
            usernameError = validateUsername(username)
        )
    }
    
    private fun updateEditEmail(email: String) {
        _uiState.value = _uiState.value.copy(
            editEmail = email,
            emailError = validateEmail(email)
        )
    }
    
    private fun updateEditContactNumber(contactNumber: String) {
        _uiState.value = _uiState.value.copy(
            editContactNumber = contactNumber,
            contactNumberError = validateContactNumber(contactNumber)
        )
    }
    
    private fun updateEditBankName(bankName: String) {
        _uiState.value = _uiState.value.copy(
            editBankName = bankName,
            bankNameError = null // Bank name is optional
        )
    }
    
    private fun updateEditAccountNumber(accountNumber: String) {
        _uiState.value = _uiState.value.copy(
            editAccountNumber = accountNumber,
            accountNumberError = null // Account number is optional
        )
    }
    
    private fun saveProfileChanges() {
        // Validate all fields
        val fullNameError = validateFullName(_uiState.value.editFullName)
        val usernameError = validateUsername(_uiState.value.editUsername)
        val emailError = validateEmail(_uiState.value.editEmail)
        val contactNumberError = validateContactNumber(_uiState.value.editContactNumber)
        
        _uiState.value = _uiState.value.copy(
            fullNameError = fullNameError,
            usernameError = usernameError,
            emailError = emailError,
            contactNumberError = contactNumberError
        )
        
        if (fullNameError != null || usernameError != null || emailError != null || contactNumberError != null) {
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, errorMessage = null)
            
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser != null) {
                    // First, upload profile picture if one was selected
                    if (_uiState.value.tempProfilePictureUri != null) {
                        when (val uploadResult = userRepository.uploadProfilePicture(
                            currentUser.uid,
                            _uiState.value.tempProfilePictureUri!!
                        )) {
                            is AuthResult.Error -> {
                                _uiState.value = _uiState.value.copy(
                                    isSaving = false,
                                    errorMessage = uploadResult.exception.message ?: "Failed to upload profile picture"
                                )
                                return@launch
                            }
                            else -> {
                                // Picture uploaded successfully, continue with profile update
                            }
                        }
                    }
                    
                    // Update user profile
                    val updatedUser = _uiState.value.user?.copy(
                        fullName = _uiState.value.editFullName,
                        username = _uiState.value.editUsername,
                        email = _uiState.value.editEmail,
                        contactNumber = _uiState.value.editContactNumber,
                        bankName = _uiState.value.editBankName,
                        accountNumber = _uiState.value.editAccountNumber
                    )
                    
                    if (updatedUser != null) {
                        // Ensure username starts with @ when saving to database
                        val userWithAt = updatedUser.copy(
                            username = if (updatedUser.username.startsWith("@")) {
                                updatedUser.username
                            } else {
                                "@${updatedUser.username}"
                            }
                        )
                        
                        when (val result = userRepository.updateUserProfile(userWithAt)) {
                            is AuthResult.Success -> {
                                _uiState.value = _uiState.value.copy(
                                    isSaving = false,
                                    isSaveSuccessful = true,
                                    user = userWithAt
                                )
                                // Reload profile to get latest data
                                loadProfile()
                            }
                            is AuthResult.Error -> {
                                _uiState.value = _uiState.value.copy(
                                    isSaving = false,
                                    errorMessage = result.exception.message ?: "Failed to update profile"
                                )
                            }
                            is AuthResult.Loading -> {
                                // Keep loading state
                            }
                        }
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        errorMessage = "User not signed in"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    errorMessage = e.message ?: "Failed to update profile"
                )
            }
        }
    }
    
    // Validation methods
    private fun validateFullName(fullName: String): String? {
        return when {
            fullName.isBlank() -> "Full name is required"
            fullName.length < 3 -> "Full name must be at least 3 characters"
            else -> null
        }
    }
    
    private fun validateUsername(username: String): String? {
        return when {
            username.isBlank() -> "Username is required"
            username.length < 3 -> "Username must be at least 3 characters"
            !username.matches(Regex("^[a-zA-Z0-9_]+$")) -> "Username can only contain letters, numbers, and underscores"
            else -> null
        }
    }
    
    private fun validateEmail(email: String): String? {
        return when {
            email.isBlank() -> "Email is required"
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> "Invalid email format"
            else -> null
        }
    }
    
    private fun validateContactNumber(contactNumber: String): String? {
        return when {
            contactNumber.isBlank() -> "Contact number is required"
            !contactNumber.matches(Regex("^[0-9]+$")) -> "Contact number must contain only digits"
            contactNumber.length < 10 -> "Contact number must be at least 10 digits"
            else -> null
        }
    }
}
