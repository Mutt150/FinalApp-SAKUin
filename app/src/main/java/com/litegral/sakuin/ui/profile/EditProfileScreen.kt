package com.litegral.sakuin.ui.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.litegral.sakuin.presentation.profile.ProfileUiEvent
import com.litegral.sakuin.presentation.profile.ProfileViewModel
import com.litegral.sakuin.ui.theme.*
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.delay

@Composable
fun EditProfileScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ViewModelFactory.createProfileViewModel())
) {
    val uiState by viewModel.uiState.collectAsState()
    var showBankDropdown by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    
    val bankList = listOf(
        "BRI",
        "BCA",
        "Mandiri",
        "BNI",
        "BSI",
        "Permata",
        "Danamon",
        "Mega"
    )
    
    // Image picker launcher for profile picture
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.onEvent(ProfileUiEvent.SelectTempProfilePicture(it))
        }
    }
    
    // Initialize edit fields when screen is first displayed
    LaunchedEffect(Unit) {
        viewModel.onEvent(ProfileUiEvent.NavigateToEditProfile)
    }
    
    // Reset state when leaving the screen
    DisposableEffect(Unit) {
        onDispose {
            viewModel.onEvent(ProfileUiEvent.NavigateBackFromEdit)
        }
    }
    
    // Show success dialog when save is successful
    LaunchedEffect(uiState.isSaveSuccessful) {
        if (uiState.isSaveSuccessful) {
            showSuccessDialog = true
            delay(2000) // Show success for 2 seconds
            showSuccessDialog = false
            delay(300) // Small delay for dialog to close
            onNavigateBack()
        }
    }
    
    // Success Dialog
    if (showSuccessDialog) {
        SuccessDialog()
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SakuinWhite)
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                })
            }
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            item {
                // Status bar space
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(47.dp)
                        .background(SakuinWhite)
                )
            }
            
            item {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Back button
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = SakuinBlue,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    
                    // Title
                    Text(
                        text = "Edit Profil",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinBlue,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    
                    // Spacer to balance the back button
                    Spacer(modifier = Modifier.size(48.dp))
                }
                
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            item {
                // Profile Picture Section
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier.size(120.dp)
                    ) {
                        // Profile Picture
                        Box(
                            modifier = Modifier
                                .size(120.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFEDF0F4))
                                .clickable { imagePickerLauncher.launch("image/*") }
                        ) {
                            // Show temp profile picture if selected, otherwise show current profile picture
                            val imageToShow = uiState.tempProfilePictureUri?.toString() 
                                ?: uiState.user?.profilePictureUrl
                            
                            if (!imageToShow.isNullOrEmpty()) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(imageToShow)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Profile Picture",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                // Placeholder for user avatar
                                Text(
                                    text = "👤",
                                    fontSize = 56.sp,
                                    modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                        
                        // Camera icon button overlay
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(SakuinBlue)
                                .align(Alignment.BottomEnd)
                                .clickable { imagePickerLauncher.launch("image/*") },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Change Profile Picture",
                                tint = SakuinGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Text(
                        text = "Tap untuk mengubah foto profil",
                        fontSize = 12.sp,
                        color = Color(0xFF8A8A8A),
                        textAlign = TextAlign.Center
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
            }
            
            item {
                // Nama Lengkap
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Nama Lengkap",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SakuinDarkText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    OutlinedTextField(
                        value = uiState.editFullName,
                        onValueChange = { 
                            viewModel.onEvent(ProfileUiEvent.UpdateEditFullName(it))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SakuinLightGray,
                            unfocusedBorderColor = SakuinLightGray,
                            focusedContainerColor = SakuinWhite,
                            unfocusedContainerColor = SakuinWhite,
                            disabledBorderColor = SakuinLightGray,
                            disabledContainerColor = SakuinWhite,
                            disabledTextColor = SakuinDarkText
                        ),
                        enabled = uiState.isEditMode,
                        isError = uiState.fullNameError != null,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        singleLine = true
                    )
                    
                    if (uiState.fullNameError != null) {
                        Text(
                            text = uiState.fullNameError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                }
            }
            
            item {
                // Email
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Email",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SakuinDarkText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    OutlinedTextField(
                        value = uiState.editEmail,
                        onValueChange = { },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SakuinLightGray,
                            unfocusedBorderColor = SakuinLightGray,
                            focusedContainerColor = Color(0xFFF5F5F5),
                            unfocusedContainerColor = Color(0xFFF5F5F5),
                            disabledBorderColor = SakuinLightGray,
                            disabledContainerColor = Color(0xFFF5F5F5),
                            disabledTextColor = Color(0xFF9E9E9E)
                        ),
                        enabled = false, // Email is always disabled
                        singleLine = true
                    )
                    
                    if (uiState.emailError != null) {
                        Text(
                            text = uiState.emailError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                }
            }
            
            item {
                // Username
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Username",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SakuinDarkText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    OutlinedTextField(
                        value = uiState.editUsername,
                        onValueChange = { 
                            viewModel.onEvent(ProfileUiEvent.UpdateEditUsername(it))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SakuinLightGray,
                            unfocusedBorderColor = SakuinLightGray,
                            focusedContainerColor = SakuinWhite,
                            unfocusedContainerColor = SakuinWhite,
                            disabledBorderColor = SakuinLightGray,
                            disabledContainerColor = SakuinWhite,
                            disabledTextColor = SakuinDarkText
                        ),
                        prefix = { Text("@") },
                        enabled = uiState.isEditMode,
                        isError = uiState.usernameError != null,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        singleLine = true
                    )
                    
                    if (uiState.usernameError != null) {
                        Text(
                            text = uiState.usernameError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                }
            }
            
            item {
                // Nomor Kontak
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Nomor Kontak",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SakuinDarkText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    OutlinedTextField(
                        value = uiState.editContactNumber,
                        onValueChange = { 
                            viewModel.onEvent(ProfileUiEvent.UpdateEditContactNumber(it))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SakuinLightGray,
                            unfocusedBorderColor = SakuinLightGray,
                            focusedContainerColor = SakuinWhite,
                            unfocusedContainerColor = SakuinWhite,
                            disabledBorderColor = SakuinLightGray,
                            disabledContainerColor = SakuinWhite,
                            disabledTextColor = SakuinDarkText
                        ),
                        enabled = uiState.isEditMode,
                        isError = uiState.contactNumberError != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { focusManager.moveFocus(FocusDirection.Down) }
                        ),
                        singleLine = true
                    )
                    
                    if (uiState.contactNumberError != null) {
                        Text(
                            text = uiState.contactNumberError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                }
            }
            
            item {
                // Info card about Coinch feature
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFF0FFC6)
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Info icon
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Info",
                            tint = Color(0xFFE54CCB),
                            modifier = Modifier.size(24.dp)
                        )
                        
                        Text(
                            text = "Untuk bisa menikmati fitur Coinch, mohon isi bank pilihan dan nomor rekening kamu terlebih dahulu. Hal ini untuk mengetahui kemana dana akan di kirim setelah pencairan dana pada fitur Coinch.",
                            fontSize = 13.sp,
                            color = SakuinDarkText,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
            
            item {
                // Bank Pilihan
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "Bank Pilihan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SakuinDarkText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    Box {
                        OutlinedTextField(
                            value = uiState.editBankName.ifEmpty { "Tentukan Bank Kamu" },
                            onValueChange = { },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = uiState.isEditMode) { 
                                    showBankDropdown = true 
                                },
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SakuinLightGray,
                                unfocusedBorderColor = SakuinLightGray,
                                focusedContainerColor = SakuinWhite,
                                unfocusedContainerColor = SakuinWhite,
                                disabledBorderColor = SakuinLightGray,
                                disabledContainerColor = SakuinWhite,
                                disabledTextColor = if (uiState.editBankName.isEmpty()) SakuinLightGray else SakuinDarkText
                            ),
                            enabled = false,
                            trailingIcon = {
                                Icon(
                                    imageVector = Icons.Default.KeyboardArrowDown,
                                    contentDescription = "Select Bank",
                                    tint = Color(0xFF656565)
                                )
                            },
                            singleLine = true
                        )
                        
                        DropdownMenu(
                            expanded = showBankDropdown,
                            onDismissRequest = { showBankDropdown = false },
                            modifier = Modifier.fillMaxWidth(0.9f)
                        ) {
                            bankList.forEach { bank ->
                                DropdownMenuItem(
                                    text = { Text(bank) },
                                    onClick = {
                                        viewModel.onEvent(ProfileUiEvent.UpdateEditBankName(bank))
                                        showBankDropdown = false
                                    }
                                )
                            }
                        }
                    }
                    
                    if (uiState.bankNameError != null) {
                        Text(
                            text = uiState.bankNameError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                }
            }
            
            item {
                // No. Rekening
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Text(
                        text = "No. Rekening Sesuai Bank Pilihan Kamu",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SakuinDarkText,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    
                    OutlinedTextField(
                        value = uiState.editAccountNumber,
                        onValueChange = { 
                            viewModel.onEvent(ProfileUiEvent.UpdateEditAccountNumber(it))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SakuinLightGray,
                            unfocusedBorderColor = SakuinLightGray,
                            focusedContainerColor = SakuinWhite,
                            unfocusedContainerColor = SakuinWhite,
                            disabledBorderColor = SakuinLightGray,
                            disabledContainerColor = SakuinWhite,
                            disabledTextColor = SakuinDarkText
                        ),
                        placeholder = {
                            Text(
                                text = "Isi Nomor Rekening Kamu",
                                color = SakuinLightGray
                            )
                        },
                        enabled = uiState.isEditMode,
                        isError = uiState.accountNumberError != null,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        ),
                        singleLine = true
                    )
                    
                    if (uiState.accountNumberError != null) {
                        Text(
                            text = uiState.accountNumberError!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                        )
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
            
            item {
                // Error message
                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 14.sp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            item {
                // Action button (Edit Profil in read mode, Simpan Perubahan in edit mode)
                Button(
                    onClick = { 
                        if (uiState.isEditMode) {
                            // Save changes
                            focusManager.clearFocus() // Hide keyboard before saving
                            viewModel.onEvent(ProfileUiEvent.SaveProfileChanges)
                        } else {
                            // Enable edit mode
                            viewModel.onEvent(ProfileUiEvent.EnableEditMode)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (uiState.isEditMode) SakuinGreen else SakuinBlue
                    ),
                    enabled = !uiState.isSaving
                ) {
                    if (uiState.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = if (uiState.isEditMode) SakuinBlue else SakuinWhite
                        )
                    } else {
                        Text(
                            text = if (uiState.isEditMode) "Simpan Perubahan" else "Edit Profil",
                            fontSize = 16.sp,
                            color = if (uiState.isEditMode) SakuinDarkText else SakuinGreen
                        )
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun SuccessDialog() {
    Dialog(onDismissRequest = { }) {
        Box(
            modifier = Modifier
                .width(326.dp)
                .height(292.dp)
                .background(
                    color = SakuinWhite,
                    shape = RoundedCornerShape(10.dp)
                )
                .border(
                    width = 1.dp,
                    color = Color(0xFFD9D9D9),
                    shape = RoundedCornerShape(10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 34.dp)
            ) {
                // Success icon (green circle with checkmark)
                Box(
                    modifier = Modifier
                        .size(123.dp)
                        .clip(CircleShape)
                        .background(SakuinGreen),
                    contentAlignment = Alignment.Center
                ) {
                    // Checkmark
                    Text(
                        text = "✓",
                        fontSize = 80.sp,
                        color = SakuinDarkText,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(11.dp))
                
                // Success text
                Text(
                    text = "Berhasil Tersimpan",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 46.23.sp,
                    color = SakuinDarkText,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height((-13).dp))
                
                // Waiting message
                Text(
                    text = "Tunggu sebentar...",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 46.23.sp,
                    color = SakuinDarkText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
