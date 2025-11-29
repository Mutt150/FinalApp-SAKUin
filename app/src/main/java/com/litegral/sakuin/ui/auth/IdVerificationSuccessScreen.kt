package com.litegral.sakuin.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litegral.sakuin.R
import com.litegral.sakuin.presentation.auth.AuthUiEvent
import com.litegral.sakuin.presentation.auth.AuthUiState
import com.litegral.sakuin.ui.theme.*
import kotlinx.coroutines.delay

// Custom font families
private val sfProDisplayFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Bold)
)

@Composable
fun IdVerificationSuccessScreen(
    modifier: Modifier = Modifier,
    uiState: AuthUiState = AuthUiState(),
    onEvent: (AuthUiEvent) -> Unit = {}
) {
    // Auto-navigate to SignInScreen after 3 seconds
    LaunchedEffect(Unit) {
        delay(3000) // 3 seconds delay
        onEvent(AuthUiEvent.NavigateToSignIn)
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Main content
        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Success card
            Box(
                modifier = Modifier
                    .width(326.dp)
                    .height(359.dp)
                    .background(
                        color = SakuinWhite,
                        shape = RoundedCornerShape(10.dp)
                    )
                    .border(
                        width = 1.dp,
                        color = SakuinLightGray,
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Success icon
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
                    
                    Spacer(modifier = Modifier.height(32.dp))
                    
                    // Success text
                    Text(
                        text = "Berhasil terverifikasi",
                        fontFamily = sfProDisplayFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 30.sp,
                        lineHeight = 46.sp,
                        color = SakuinDarkText,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    // Waiting message
                    Text(
                        text = "Tunggu sebentar...",
                        fontFamily = sfProDisplayFont,
                        fontSize = 20.sp,
                        lineHeight = 46.sp,
                        color = SakuinDarkText,
                        textAlign = TextAlign.Center
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    // Loading indicator
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),
                        color = SakuinGreen,
                        strokeWidth = 4.dp
                    )
                }
            }
        }
        
        // Bottom indicator (home indicator)
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp)
                .width(134.dp)
                .height(5.dp)
                .background(
                    color = SakuinDarkText,
                    shape = RoundedCornerShape(100.dp)
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun IdVerificationSuccessScreenPreview() {
    SakuinTheme {
        IdVerificationSuccessScreen(
            uiState = AuthUiState(idVerificationCompleted = true)
        )
    }
}
