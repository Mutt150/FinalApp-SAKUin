package com.litegral.sakuin.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.*
import com.litegral.sakuin.R
import com.litegral.sakuin.ui.theme.SakuinTheme

// Custom font families
private val dkCoolCrayonFont = FontFamily(
    Font(R.font.dk_cool_crayon, FontWeight.Normal)
)

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun OnboardingScreen(
    modifier: Modifier = Modifier,
    uiState: com.litegral.sakuin.presentation.onboarding.OnboardingUiState = com.litegral.sakuin.presentation.onboarding.OnboardingUiState(),
    onEvent: (com.litegral.sakuin.presentation.onboarding.OnboardingUiEvent) -> Unit = {}
) {
    Box(modifier = modifier.fillMaxSize()) {
        when (uiState.currentPage) {
            0 -> OnboardingPage1(modifier = modifier)
            1 -> OnboardingPage2(modifier = modifier)
            2 -> OnboardingPage3(modifier = modifier, onEvent = onEvent)
            else -> OnboardingPage1(modifier = modifier)
        }
        
        // Auto-advancing - no manual navigation controls or indicators needed
    }
}

@Composable
private fun OnboardingPage1(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Status bar space (47dp based on Figma)
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )
        
        // Decorative elements
        DecorativeElements()
        
        // Main logo
        Image(
            painter = painterResource(id = R.drawable.logo_sakuin_pocket),
            contentDescription = "Sakuin Pocket Logo",
            modifier = Modifier
                .size(331.dp, 351.dp)
                .align(Alignment.Center)
                .offset(y = (-50).dp), // Adjust position based on design
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun DecorativeElements() {
    // Based on Figma design - decorative circles and shapes
    Box(modifier = Modifier.fillMaxSize()) {
        // Star shape (top left)
        Canvas(
            modifier = Modifier
                .offset(x = 44.dp, y = 152.dp)
                .size(119.91.dp)
        ) {
            drawStar(
                center = center,
                radius = size.minDimension / 2f,
                color = Color(0xFFBAF2D5), // Light green from design
                cornerRadius = 5.dp.toPx() // Rounded corners as per Figma
            )
        }
        
        // Blue circle (top right)
        Box(
            modifier = Modifier
                .offset(x = 282.dp, y = 247.dp)
                .size(76.dp)
                .background(
                    color = Color(0xFF95ABFE), // Light blue from design
                    shape = CircleShape
                )
        )
        
        // Pink circle (bottom left)
        Box(
            modifier = Modifier
                .offset(x = 47.dp, y = 539.dp)
                .size(59.dp)
                .background(
                    color = Color(0xFFF197E1), // Light pink from design
                    shape = CircleShape
                )
        )
        
        // Green rectangle (bottom right) - rotated
        Box(
            modifier = Modifier
                .offset(x = 252.dp, y = 598.dp)
                .size(83.dp, 82.04.dp)
                .graphicsLayer {
                    rotationZ = 15f // Rotate 15 degrees
                }
                .background(
                    color = Color(0xFFCAEB78), // Light green from design
                    shape = RoundedCornerShape(10.dp)
                )
        )
    }
}

private fun DrawScope.drawStar(
    center: androidx.compose.ui.geometry.Offset,
    radius: Float,
    color: Color,
    cornerRadius: Float = 0f,
    numPoints: Int = 5
) {
    val path = Path()
    val outerRadius = radius
    val innerRadius = radius * 0.4f // Inner radius is 40% of outer radius for a nice star shape
    
    // Create points for the star
    val points = mutableListOf<androidx.compose.ui.geometry.Offset>()
    for (i in 0 until numPoints * 2) {
        val angle = (i * PI / numPoints).toFloat()
        val currentRadius = if (i % 2 == 0) outerRadius else innerRadius
        
        val x = center.x + currentRadius * cos(angle - PI.toFloat() / 2)
        val y = center.y + currentRadius * sin(angle - PI.toFloat() / 2)
        points.add(androidx.compose.ui.geometry.Offset(x, y))
    }
    
    // Create path with rounded corners
    path.moveTo(points[0].x, points[0].y)
    for (i in 1 until points.size) {
        path.lineTo(points[i].x, points[i].y)
    }
    path.close()
    
    // Draw the filled star with rounded edges by using a stroke with round caps
    drawPath(
        path = path,
        color = color
    )
    
    // Add a thicker stroke with round joints to make edges much more rounded
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = 20f, // Increased from 8f to 20f for more rounding
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

@Composable
private fun OnboardingPage2(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Status bar space (47dp based on Figma)
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )
        
        // Decorative elements for page 2 (slightly different positions)
        DecorativeElementsPage2()
        
        // Main text logo
        Image(
            painter = painterResource(id = R.drawable.logo_sakuin_text),
            contentDescription = "Sakuin Text Logo",
            modifier = Modifier
                .size(393.dp, 182.dp) // Based on Figma dimensions
                .align(Alignment.Center)
                .offset(x = 4.dp, y = (-50).dp), // Based on Figma position
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun OnboardingPage3(
    modifier: Modifier = Modifier,
    onEvent: (com.litegral.sakuin.presentation.onboarding.OnboardingUiEvent) -> Unit = {}
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1D3DA0)) // Dark blue background from Figma
    ) {
        // Status bar space (47dp based on Figma)
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )
        
        // Decorative elements for page 3
        DecorativeElementsPage3()
        
        // Main text content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .offset(y = 93.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // "SAKUin Gajimu," text
            Text(
                text = "SAKUin Gajimu,",
                fontFamily = dkCoolCrayonFont,
                fontSize = 40.sp,
                lineHeight = 44.sp,
                color = Color(0xFFCAEB78), // Green color from Figma
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // "Demi Kamu di" text
            Text(
                text = "Demi Kamu di",
                fontFamily = dkCoolCrayonFont,
                fontSize = 35.sp,
                lineHeight = 39.sp,
                color = Color(0xFFCAEB78), // Green color from Figma
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // "Masa Depan!" text
            Text(
                text = "Masa Depan!",
                fontFamily = dkCoolCrayonFont,
                fontSize = 35.sp,
                lineHeight = 41.sp,
                color = Color(0xFFCAEB78), // Green color from Figma
                modifier = Modifier.fillMaxWidth()
            )
        }
        
        // Start button
        Button(
            onClick = { onEvent(com.litegral.sakuin.presentation.onboarding.OnboardingUiEvent.NavigateToAuth) },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 20.dp)
                .padding(bottom = 72.dp) // Space from bottom of screen
                .fillMaxWidth()
                .height(44.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFCAEB78) // Green color from Figma
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Mulai",
                fontFamily = sfProRoundedFont,
                fontSize = 16.sp,
                lineHeight = 19.sp,
                color = Color(0xFF1A1A1A), // Dark text color from Figma
                textAlign = TextAlign.Center
            )
        }
        
    }
}

@Composable
private fun DecorativeElementsPage2() {
    // Based on Figma design - decorative circles and shapes (adjusted positions for page 2)
    Box(modifier = Modifier.fillMaxSize()) {
        // Star shape (adjusted position - x: 15, y: 227.24)
        Canvas(
            modifier = Modifier
                .offset(x = 15.dp, y = 227.24.dp)
                .size(119.91.dp)
        ) {
            drawStar(
                center = center,
                radius = size.minDimension / 2f,
                color = Color(0xFFBAF2D5), // Light green from design
                cornerRadius = 5.dp.toPx() // Rounded corners as per Figma
            )
        }
        
        // Blue circle (adjusted position - x: 276, y: 158)
        Box(
            modifier = Modifier
                .offset(x = 276.dp, y = 158.dp)
                .size(76.dp)
                .background(
                    color = Color(0xFF95ABFE), // Light blue from design
                    shape = CircleShape
                )
        )
        
        // Pink circle (adjusted position - x: 73, y: 598)
        Box(
            modifier = Modifier
                .offset(x = 73.dp, y = 598.dp)
                .size(59.dp)
                .background(
                    color = Color(0xFFF197E1), // Light pink from design
                    shape = CircleShape
                )
        )
        
        // Green rectangle (adjusted position and size - x: 295, y: 506, size: 78.11 x 76.9)
        Box(
            modifier = Modifier
                .offset(x = 295.dp, y = 506.dp)
                .size(78.11.dp, 76.9.dp)
                .graphicsLayer {
                    rotationZ = 15f // Rotate 15 degrees
                }
                .background(
                    color = Color(0xFFCAEB78), // Light green from design
                    shape = RoundedCornerShape(10.dp)
                )
        )
    }
}

@Composable
private fun DecorativeElementsPage3() {
    // Based on Figma design - decorative circles and shapes for page 3
    Box(modifier = Modifier.fillMaxSize()) {
        // Star shape (smaller and rotated left, moved more to center)
        Canvas(
            modifier = Modifier
                .offset(x = 30.dp, y = 277.89.dp) // Moved from -5dp to 30dp to avoid cutoff
                .size(120.dp) // Smaller size
                .graphicsLayer {
                    rotationZ = -15f // Rotate 15 degrees to the left
                }
        ) {
            drawStar(
                center = center,
                radius = size.minDimension / 2f,
                color = Color(0xFFBAF2D5), // Light green from design
                cornerRadius = 5.dp.toPx() // Rounded corners as per Figma
            )
        }
        
        // Blue circle (positioned based on Figma - x: 280, y: 215)
        Box(
            modifier = Modifier
                .offset(x = 280.dp, y = 215.dp)
                .size(76.dp)
                .background(
                    color = Color(0xFF95ABFE), // Light blue from design
                    shape = CircleShape
                )
        )
        
        // Pink circle (positioned based on Figma - x: 64, y: 580)
        Box(
            modifier = Modifier
                .offset(x = 64.dp, y = 580.dp)
                .size(75.dp)
                .background(
                    color = Color(0xFFF197E1), // Light pink from design
                    shape = CircleShape
                )
        )
        
        // Green rectangle (smaller and rotated left, moved to right side)
        Box(
            modifier = Modifier
                .offset(x = 250.dp, y = 391.83.dp) // Moved from 161.89dp to 250dp to right side
                .size(180.dp, 180.dp) // Smaller size
                .graphicsLayer {
                    rotationZ = -10f // Rotate 10 degrees to the left
                }
                .background(
                    color = Color(0xFFCAEB78), // Light green from design
                    shape = RoundedCornerShape(10.dp)
                )
        )
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingScreenPreview() {
    SakuinTheme {
        OnboardingScreen()
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingPage2Preview() {
    SakuinTheme {
        OnboardingPage2()
    }
}

@Preview(showBackground = true)
@Composable
fun OnboardingPage3Preview() {
    SakuinTheme {
        OnboardingPage3()
    }
}
