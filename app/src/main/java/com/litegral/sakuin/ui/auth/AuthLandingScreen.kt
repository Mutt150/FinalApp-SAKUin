package com.litegral.sakuin.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun AuthLandingScreen(
    modifier: Modifier = Modifier,
    uiState: AuthUiState = AuthUiState(),
    onEvent: (AuthUiEvent) -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(SakuinWhite)
    ) {
        // Status bar space (47dp based on Figma)
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )
        
        // Blue top section with rounded bottom corners
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(598.dp)
                .background(
                    color = SakuinBlue,
                    shape = RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp)
                )
        )
        
        // White Sakuin logo
        Image(
            painter = painterResource(id = R.drawable.logo_sakuin_white),
            contentDescription = "Sakuin Logo",
            modifier = Modifier
                .offset(x = 10.dp, y = 212.dp)
                .size(377.dp, 174.dp), // Based on Figma dimensions
            contentScale = ContentScale.Fit
        )
        
        // Page indicator dots
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = 108.dp), // Moved up to be within blue background
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .background(
                            color = SakuinPageIndicator,
                            shape = CircleShape
                        )
                )
            }
        }
        
        // Bottom section with buttons
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 70.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Divider line
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 1.dp),
                color = SakuinLightGray,
                thickness = 1.dp
            )
            
            Spacer(modifier = Modifier.height(34.dp))
            
            // Sign Up button (Daftar)
            Button(
                onClick = { onEvent(AuthUiEvent.NavigateToSignUp) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Daftar",
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    color = SakuinDarkText,
                    textAlign = TextAlign.Center
                )
            }
            
            Spacer(modifier = Modifier.height(14.dp))
            
            // Sign In button (Masuk)
            Button(
                onClick = { onEvent(AuthUiEvent.NavigateToSignIn) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinLightGray
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Masuk",
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    color = SakuinDarkText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AuthLandingScreenPreview() {
    SakuinTheme {
        AuthLandingScreen()
    }
}
