package com.litegral.sakuin.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litegral.sakuin.R
import com.litegral.sakuin.presentation.auth.AuthUiEvent
import com.litegral.sakuin.presentation.auth.AuthUiState
import com.litegral.sakuin.ui.theme.*

// Custom font families
private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal) // Using SF Pro Rounded as fallback
)

@Composable
fun SignUpScreen(
    modifier: Modifier = Modifier,
    uiState: AuthUiState = AuthUiState(),
    onEvent: (AuthUiEvent) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SakuinWhite)
            .verticalScroll(rememberScrollState())
    ) {
        // Status bar space
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )
        
        // Header with back button and title
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button - aligned with form fields (no extra padding)
            Box(
                modifier = Modifier
                    .padding(start = 16.dp) // Only 16dp from screen edge
                    .size(48.dp)
                    .clickable { onEvent(AuthUiEvent.NavigateBack) },
                contentAlignment = Alignment.CenterStart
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
                text = "Daftar",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                color = SakuinBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 64.dp) // Balance the back button + padding
            )
        }
        
        // Form fields container
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 32.dp)
        ) {
            // Username field
            FormField(
                label = "Username",
                value = uiState.username,
                placeholder = "@username",
                onValueChange = { onEvent(AuthUiEvent.UpdateUsername(it)) },
                error = uiState.usernameError
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Full Name field
            FormField(
                label = "Nama Lengkap",
                value = uiState.fullName,
                placeholder = "Nama Lengkap",
                onValueChange = { onEvent(AuthUiEvent.UpdateFullName(it)) },
                error = uiState.fullNameError
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Contact Number field
            FormField(
                label = "Nomor Kontak",
                value = uiState.contactNumber,
                placeholder = "Nomor Kontak",
                onValueChange = { onEvent(AuthUiEvent.UpdateContactNumber(it)) },
                error = uiState.contactNumberError,
                keyboardType = KeyboardType.Phone
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Email field
            FormField(
                label = "Email",
                value = uiState.email,
                placeholder = "Email",
                onValueChange = { onEvent(AuthUiEvent.UpdateEmail(it)) },
                error = uiState.emailError,
                keyboardType = KeyboardType.Email
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Password field
            PasswordField(
                label = "Kata Sandi",
                value = uiState.password,
                placeholder = "Kata Sandi",
                isPasswordVisible = uiState.isPasswordVisible,
                onValueChange = { onEvent(AuthUiEvent.UpdatePassword(it)) },
                onTogglePasswordVisibility = { onEvent(AuthUiEvent.TogglePasswordVisibility) },
                error = uiState.passwordError
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Terms and conditions checkbox
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = uiState.isTermsAccepted,
                    onCheckedChange = { onEvent(AuthUiEvent.ToggleTermsAcceptance) },
                    modifier = Modifier.size(20.dp),
                    colors = CheckboxDefaults.colors(
                        uncheckedColor = SakuinLightGray,
                        checkedColor = SakuinBlue
                    )
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                Text(
                    text = "Saya menyetujui Ketentuan dan Layanan",
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = SakuinDarkText
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Register button
            Button(
                onClick = { onEvent(AuthUiEvent.SubmitSignUp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen,
                    disabledContainerColor = SakuinLightGray
                ),
                shape = RoundedCornerShape(10.dp),
                enabled = uiState.isFormValid && uiState.isTermsAccepted && !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = SakuinDarkText,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Daftar",
                        fontFamily = sfProRoundedFont,
                        fontSize = 16.sp,
                        lineHeight = 19.sp,
                        color = SakuinDarkText,
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Error message
            if (uiState.errorMessage != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8D7DA)),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = uiState.errorMessage,
                        fontFamily = sfProRoundedFont,
                        fontSize = 13.sp,
                        color = Color(0xFF721C24),
                        modifier = Modifier.padding(16.dp)
                    )
                }
                
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Success popup dialog when account is created
            if (uiState.isSignUpSuccessful) {
                AlertDialog(
                    onDismissRequest = { /* Don't allow dismissing by clicking outside */ },
                    title = {
                        Text(
                            text = "Akun Berhasil Dibuat!",
                            fontFamily = plusJakartaSansFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color(0xFF155724)
                        )
                    },
                    text = {
                        Text(
                            text = "Email verifikasi telah dikirim ke ${uiState.email}. Silakan lanjutkan dengan verifikasi identitas Anda.",
                            fontFamily = sfProRoundedFont,
                            fontSize = 14.sp,
                            color = SakuinDarkText
                        )
                    },
                    confirmButton = {
                        TextButton(
                            onClick = { onEvent(AuthUiEvent.NavigateToIdVerification) }
                        ) {
                            Text(
                                text = "Lanjutkan",
                                fontFamily = plusJakartaSansFont,
                                fontWeight = FontWeight.Medium,
                                fontSize = 16.sp,
                                color = SakuinBlue
                            )
                        }
                    },
                    containerColor = SakuinWhite,
                    shape = RoundedCornerShape(12.dp)
                )
            }
            
            // Already have account text
            Text(
                text = "Sudah punya akun? Masuk",
                fontFamily = plusJakartaSansFont,
                fontSize = 14.sp,
                lineHeight = 21.sp,
                color = Color(0xFF1A1A1A),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onEvent(AuthUiEvent.NavigateToSignIn) }
            )
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    error: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        // Label
        Text(
            text = label,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Input field
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = SakuinLightGray
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SakuinLightGray,
                unfocusedBorderColor = SakuinLightGray,
                cursorColor = SakuinBlue,
                focusedTextColor = SakuinDarkText,
                unfocusedTextColor = SakuinDarkText
            ),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true
        )
        
        // Error message
        if (error != null) {
            Text(
                text = error,
                fontFamily = sfProRoundedFont,
                fontSize = 12.sp,
                color = Color.Red,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun PasswordField(
    label: String,
    value: String,
    placeholder: String,
    isPasswordVisible: Boolean,
    onValueChange: (String) -> Unit,
    onTogglePasswordVisibility: () -> Unit,
    error: String? = null
) {
    Column {
        // Label
        Text(
            text = label,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Password input field with visibility toggle
        Row(
            modifier = Modifier.fillMaxWidth()
        ) {
            // Password input
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                placeholder = {
                    Text(
                        text = placeholder,
                        fontFamily = sfProRoundedFont,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        color = SakuinLightGray
                    )
                },
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuinLightGray,
                    unfocusedBorderColor = SakuinLightGray,
                    cursorColor = SakuinBlue,
                    focusedTextColor = SakuinDarkText,
                    unfocusedTextColor = SakuinDarkText
                ),
                shape = RoundedCornerShape(12.dp, 0.dp, 0.dp, 12.dp),
                visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true
            )
            
            // Visibility toggle button
            Box(
                modifier = Modifier
                    .height(56.dp)
                    .width(56.dp)
                    .background(
                        color = SakuinWhite,
                        shape = RoundedCornerShape(0.dp, 12.dp, 12.dp, 0.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = SakuinLightGray,
                        shape = RoundedCornerShape(0.dp, 12.dp, 12.dp, 0.dp)
                    )
                    .clickable { onTogglePasswordVisibility() },
                contentAlignment = Alignment.Center
            ) {
                EyeIcon(
                    isVisible = isPasswordVisible,
                    modifier = Modifier.size(24.dp),
                    color = SakuinMediumGray
                )
            }
        }
        
        // Error message
        if (error != null) {
            Text(
                text = error,
                fontFamily = sfProRoundedFont,
                fontSize = 12.sp,
                color = Color.Red,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
private fun EyeIcon(
    isVisible: Boolean,
    modifier: Modifier = Modifier,
    color: Color = Color.Black
) {
    Box(
        modifier = modifier.drawBehind {
            drawEyeIcon(
                isVisible = isVisible,
                color = color,
                size = size
            )
        }
    )
}

private fun DrawScope.drawEyeIcon(
    isVisible: Boolean,
    color: Color,
    size: androidx.compose.ui.geometry.Size
) {
    val center = Offset(size.width / 2, size.height / 2)
    val eyeWidth = size.width * 0.8f
    val eyeHeight = size.height * 0.5f
    
    // Draw eye outline (ellipse)
    val eyePath = Path().apply {
        addOval(
            androidx.compose.ui.geometry.Rect(
                left = center.x - eyeWidth / 2,
                top = center.y - eyeHeight / 2,
                right = center.x + eyeWidth / 2,
                bottom = center.y + eyeHeight / 2
            )
        )
    }
    
    drawPath(
        path = eyePath,
        color = color,
        style = Stroke(width = 1.5f, cap = StrokeCap.Round)
    )
    
    if (isVisible) {
        // Draw pupil (circle)
        drawCircle(
            color = color,
            radius = size.width * 0.15f,
            center = center,
            style = Stroke(width = 1.5f)
        )
        
        // Draw inner pupil (filled circle)
        drawCircle(
            color = color,
            radius = size.width * 0.08f,
            center = center
        )
    } else {
        // Draw slash line for hidden state
        val slashStart = Offset(center.x - eyeWidth * 0.4f, center.y - eyeHeight * 0.6f)
        val slashEnd = Offset(center.x + eyeWidth * 0.4f, center.y + eyeHeight * 0.6f)
        
        drawLine(
            color = color,
            start = slashStart,
            end = slashEnd,
            strokeWidth = 1.5f,
            cap = StrokeCap.Round
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SignUpScreenPreview() {
    SakuinTheme {
        SignUpScreen(
            uiState = AuthUiState(
                username = "",
                fullName = "",
                contactNumber = "",
                email = "",
                password = "",
                isTermsAccepted = false
            )
        )
    }
}
