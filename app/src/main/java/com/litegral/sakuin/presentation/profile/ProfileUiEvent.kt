package com.litegral.sakuin.presentation.profile

import android.net.Uri

sealed class ProfileUiEvent {
    object LoadProfile : ProfileUiEvent()
    object RefreshProfile : ProfileUiEvent()
    object OnSettingsClicked : ProfileUiEvent()
    object OnLogoutClicked : ProfileUiEvent()
    data class UpdateProfilePicture(val imageUri: Uri) : ProfileUiEvent()
    data class SelectTempProfilePicture(val imageUri: Uri) : ProfileUiEvent() // For edit screen
    
    // Edit profile events
    object NavigateToEditProfile : ProfileUiEvent()
    object NavigateBackFromEdit : ProfileUiEvent()
    object EnableEditMode : ProfileUiEvent() // Switch from read to edit mode
    data class UpdateEditFullName(val fullName: String) : ProfileUiEvent()
    data class UpdateEditUsername(val username: String) : ProfileUiEvent()
    data class UpdateEditEmail(val email: String) : ProfileUiEvent()
    data class UpdateEditContactNumber(val contactNumber: String) : ProfileUiEvent()
    data class UpdateEditBankName(val bankName: String) : ProfileUiEvent()
    data class UpdateEditAccountNumber(val accountNumber: String) : ProfileUiEvent()
    object SaveProfileChanges : ProfileUiEvent()
}
