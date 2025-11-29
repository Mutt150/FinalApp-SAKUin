package com.litegral.sakuin.ui.pin

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litegral.sakuin.R
import com.litegral.sakuin.presentation.pin.PinUiEvent
import com.litegral.sakuin.presentation.pin.PinUiState
import com.litegral.sakuin.ui.theme.*

// Custom font families
private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal) // Using SF Pro Rounded as fallback
)

@Composable
fun PinConfirmationScreen(
    modifier: Modifier = Modifier,
    uiState: PinUiState = PinUiState(),
    onEvent: (PinUiEvent) -> Unit = {}
) {
    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp
    
    // Responsive dimensions based on screen height
    val isSmallScreen = screenHeight < 700.dp
    val statusBarHeight = if (isSmallScreen) 24.dp else 47.dp
    val topSpacing = if (isSmallScreen) 24.dp else 48.dp
    val instructionTopSpacing = if (isSmallScreen) 32.dp else 58.dp
    val numberPadHorizontalPadding = if (isSmallScreen) 48.dp else 62.dp
    
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(SakuinWhite)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            // Status bar space
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(statusBarHeight)
            )
            
            // Header with back button and title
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
                        .clickable { onEvent(PinUiEvent.NavigateBack) },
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
                    text = "PIN Transaksi",
                    fontFamily = plusJakartaSansFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 23.sp,
                    color = SakuinBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 48.dp)
                )
            }
            
            Spacer(modifier = Modifier.height(topSpacing))
            
            // Instruction text
            Text(
                text = "Konfirmasi 6 digit PIN Transaksi",
                fontFamily = sfProRoundedFont,
                fontSize = 14.sp,
                lineHeight = 23.sp,
                color = SakuinDarkText,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isSmallScreen) 48.dp else 104.dp)
            )
            
            Spacer(modifier = Modifier.height(instructionTopSpacing))
            
            // PIN dots display
            Row(
                modifier = Modifier.align(Alignment.CenterHorizontally),
                horizontalArrangement = Arrangement.spacedBy(11.dp)
            ) {
                repeat(6) { index ->
                    PinDot(
                        isFilled = index < uiState.confirmPin.length,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
            
            // Error message for PIN mismatch
            if (uiState.pinMismatch) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "PIN tidak cocok. Silakan coba lagi.",
                    fontFamily = sfProRoundedFont,
                    fontSize = 14.sp,
                    color = Color.Red,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            Spacer(modifier = Modifier.weight(1f).heightIn(min = if (isSmallScreen) 32.dp else 89.dp))
            
            // Number pad
            NumberPad(
                onNumberClick = { number -> onEvent(PinUiEvent.NumberPressed(number)) },
                onBackspaceClick = { onEvent(PinUiEvent.BackspacePressed) },
                onForgotPinClick = { onEvent(PinUiEvent.ForgotPin) },
                isSmallScreen = isSmallScreen,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = numberPadHorizontalPadding)
            )
            
            Spacer(modifier = Modifier.height(if (isSmallScreen) 16.dp else 32.dp))
        }
    }
}

@Composable
private fun PinDot(
    isFilled: Boolean,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                color = if (isFilled) SakuinGreen else Color.Transparent,
                shape = CircleShape
            )
            .border(
                width = 1.dp,
                color = SakuinDarkText,
                shape = CircleShape
            )
    )
}

@Composable
private fun NumberPad(
    onNumberClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onForgotPinClick: () -> Unit,
    isSmallScreen: Boolean = false,
    modifier: Modifier = Modifier
) {
    val buttonSize = if (isSmallScreen) 60.dp else 69.dp
    val verticalSpacing = if (isSmallScreen) 24.dp else 43.25.dp
    val horizontalSpacing = if (isSmallScreen) 16.dp else 29.33.dp
    
    // Calculate the exact width needed for 3 buttons and 2 gaps
    val rowWidth = (buttonSize * 3) + (horizontalSpacing * 2)
    
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(verticalSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Row 1: 1, 2, 3
        Row(
            modifier = Modifier.width(rowWidth),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NumberButton("1", onNumberClick, buttonSize)
            NumberButton("2", onNumberClick, buttonSize)
            NumberButton("3", onNumberClick, buttonSize)
        }
        
        // Row 2: 4, 5, 6
        Row(
            modifier = Modifier.width(rowWidth),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NumberButton("4", onNumberClick, buttonSize)
            NumberButton("5", onNumberClick, buttonSize)
            NumberButton("6", onNumberClick, buttonSize)
        }
        
        // Row 3: 7, 8, 9
        Row(
            modifier = Modifier.width(rowWidth),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            NumberButton("7", onNumberClick, buttonSize)
            NumberButton("8", onNumberClick, buttonSize)
            NumberButton("9", onNumberClick, buttonSize)
        }
        
        // Row 4: Lupa PIN, 0, Backspace
        Row(
            modifier = Modifier.width(rowWidth),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Forgot PIN text
            Box(
                modifier = Modifier.size(buttonSize),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Lupa PIN",
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (isSmallScreen) 14.sp else 16.sp,
                    lineHeight = if (isSmallScreen) 17.sp else 19.sp,
                    color = SakuinBlue,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .clickable { onForgotPinClick() }
                        .padding(4.dp)
                )
            }
            
            // 0 button
            NumberButton("0", onNumberClick, buttonSize)
            
            // Backspace button
            BackspaceButton(onBackspaceClick, buttonSize)
        }
    }
}

@Composable
private fun NumberButton(
    number: String,
    onClick: (String) -> Unit,
    buttonSize: Dp = 69.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(buttonSize)
            .background(
                color = SakuinLightGray,
                shape = CircleShape
            )
            .clickable { onClick(number) },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = number,
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Bold,
            fontSize = (buttonSize.value * 0.435).sp, // Proportional to button size
            lineHeight = (buttonSize.value * 0.52).sp,
            color = SakuinDarkText,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BackspaceButton(
    onClick: () -> Unit,
    buttonSize: Dp = 69.dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(buttonSize)
            .background(
                color = SakuinLightGray,
                shape = CircleShape
            )
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        BackspaceIcon(
            modifier = Modifier.size(buttonSize * 0.35f),
            color = SakuinDarkText
        )
    }
}

@Composable
private fun BackspaceIcon(
    modifier: Modifier = Modifier,
    color: Color = Color.Black
) {
    Box(
        modifier = modifier.drawBehind {
            drawBackspaceIcon(
                color = color,
                size = size
            )
        }
    )
}

private fun DrawScope.drawBackspaceIcon(
    color: Color,
    size: androidx.compose.ui.geometry.Size
) {
    val strokeWidth = 2f
    val padding = size.width * 0.1f
    
    // Draw backspace outline
    val path = Path().apply {
        // Start from middle left
        moveTo(padding, size.height / 2)
        // Line to top-left corner (slightly rounded)
        lineTo(padding + size.width * 0.15f, padding)
        // Line to top-right
        lineTo(size.width - padding, padding)
        // Line to bottom-right
        lineTo(size.width - padding, size.height - padding)
        // Line to bottom-left corner (slightly rounded)
        lineTo(padding + size.width * 0.15f, size.height - padding)
        // Close path back to start
        lineTo(padding, size.height / 2)
    }
    
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidth)
    )
    
    // Draw X inside
    val xPadding = size.width * 0.35f
    val xSize = size.width * 0.3f
    
    // First line of X
    drawLine(
        color = color,
        start = Offset(xPadding, size.height / 2 - xSize / 2),
        end = Offset(xPadding + xSize, size.height / 2 + xSize / 2),
        strokeWidth = strokeWidth
    )
    
    // Second line of X
    drawLine(
        color = color,
        start = Offset(xPadding, size.height / 2 + xSize / 2),
        end = Offset(xPadding + xSize, size.height / 2 - xSize / 2),
        strokeWidth = strokeWidth
    )
}

@Preview(showBackground = true)
@Composable
fun PinConfirmationScreenPreview() {
    SakuinTheme {
        PinConfirmationScreen(
            uiState = PinUiState(
                pin = "123456",
                confirmPin = "123",
                isCreationStep = false,
                pinMismatch = false
            )
        )
    }
}
