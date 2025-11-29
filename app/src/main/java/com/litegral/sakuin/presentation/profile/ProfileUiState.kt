package com.litegral.sakuin.presentation.profile

import android.net.Uri
import com.litegral.sakuin.domain.model.User

data class ProfileUiState(
    val isLoading: Boolean = false,
    val user: User? = null,
    val errorMessage: String? = null,
    val points: Int = 1234, // Default points, would be fetched from user data or separate collection
    val isRefreshing: Boolean = false,
    val isLoggedOut: Boolean = false,
    // Edit profile fields
    val isEditMode: Boolean = false, // Controls whether fields are editable
    val editFullName: String = "",
    val editUsername: String = "",
    val editEmail: String = "",
    val editContactNumber: String = "",
    val editBankName: String = "",
    val editAccountNumber: String = "",
    val tempProfilePictureUri: Uri? = null, // Temporary storage for selected profile picture
    val isSaving: Boolean = false,
    val isSaveSuccessful: Boolean = false,
    val fullNameError: String? = null,
    val usernameError: String? = null,
    val emailError: String? = null,
    val contactNumberError: String? = null,
    val bankNameError: String? = null,
    val accountNumberError: String? = null
)
