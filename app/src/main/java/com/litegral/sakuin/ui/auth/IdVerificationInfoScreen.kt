package com.litegral.sakuin.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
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

// Custom font families
private val sfProDisplayFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Bold)
)

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun IdVerificationInfoScreen(
    modifier: Modifier = Modifier,
    uiState: AuthUiState = AuthUiState(),
    onEvent: (AuthUiEvent) -> Unit = {}
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        // Status bar space
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )
        
        // Header with back button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Back button
            Box(
                modifier = Modifier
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
        }
        
        // Content
        Column(
            modifier = Modifier
                .padding(horizontal = 22.dp)
                .padding(top = 32.dp)
        ) {
            // Title
            Text(
                text = "Verifikasi Kartu Tanda Penduduk",
                fontFamily = sfProDisplayFont,
                fontWeight = FontWeight.Bold,
                fontSize = 32.sp,
                lineHeight = 38.sp,
                color = SakuinDarkText,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            // Description
            Text(
                text = "Kami diharuskan memverifikasi identitas Anda sebelum Anda dapat menggunakan aplikasi. Informasi Anda akan dienkripsi dan disimpan dengan aman.",
                fontFamily = sfProRoundedFont,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = SakuinDarkText,
                modifier = Modifier.padding(bottom = 32.dp)
            )
            
            // ID Card illustration placeholder
            // Since we don't have the exact image, we'll use a placeholder
            Box(
                modifier = Modifier
                    .size(166.dp)
                    .background(
                        color = SakuinLightGray,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .align(Alignment.CenterHorizontally),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "🪪",
                    fontSize = 80.sp,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(180.dp))
            
            // Verify Identity button
            Button(
                onClick = { onEvent(AuthUiEvent.NavigateToIdCamera) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen,
                    disabledContainerColor = SakuinLightGray
                ),
                shape = RoundedCornerShape(10.dp),
                enabled = !uiState.isLoading
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = SakuinWhite,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Verifikasi Identitas",
                        fontFamily = sfProDisplayFont,
                        fontSize = 15.sp,
                        lineHeight = 18.sp,
                        color = SakuinDarkText,
                        textAlign = TextAlign.Center
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun IdVerificationInfoScreenPreview() {
    SakuinTheme {
        IdVerificationInfoScreen(
            uiState = AuthUiState()
        )
    }
}
