package com.litegral.sakuin.ui.cuancademy

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.domain.model.QuizResult
import com.litegral.sakuin.presentation.cuancademy.QuizResultsViewModel
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import com.litegral.sakuin.R
import kotlin.math.*
import kotlin.random.Random
import androidx.compose.ui.geometry.Offset

// Custom font family
private val dkCoolCrayonFont = FontFamily(
    Font(R.font.dk_cool_crayon, FontWeight.Normal)
)

// Function to get congratulatory message based on score
private fun getCongratulatoryMessage(score: Int, totalPossible: Int): String {
    if (totalPossible == 0) return "Keren Banget!"
    
    val percentage = (score.toFloat() / totalPossible.toFloat()) * 100f
    
    return when {
        score == 0 -> "Tetap Semangat!"
        percentage < 25 -> "Lumayan!"
        percentage < 50 -> "Bagus!"
        percentage < 80 -> "Hebat!"
        else -> "Keren Banget!"
    }
}

@Composable
fun QuizResultsScreen(
    quizResult: QuizResult,
    quiz: Quiz,
    quizType: com.litegral.sakuin.ui.main.QuizType,
    onBackToHome: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizResultsViewModel = viewModel(factory = ViewModelFactory.createQuizResultsViewModel())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showConfetti by remember { mutableStateOf(false) }
    
    LaunchedEffect(quizResult) {
        viewModel.calculateResults(quizResult, quiz)
        
        // Trigger confetti animation
        showConfetti = true
        
        // Hide confetti after 8 seconds
        kotlinx.coroutines.delay(8000)
        showConfetti = false
    }
    
    val buttonText = when (quizType) {
        com.litegral.sakuin.ui.main.QuizType.PRE_TEST -> "Lanjutkan Membaca Artikel"
        com.litegral.sakuin.ui.main.QuizType.POST_TEST -> "Kembali ke Beranda"
    }
    
    val congratsMessage = when (quizType) {
        com.litegral.sakuin.ui.main.QuizType.PRE_TEST -> getCongratulatoryMessage(uiState.totalScore, uiState.totalPossibleScore)
        com.litegral.sakuin.ui.main.QuizType.POST_TEST -> "Selamat!"
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1D3DA0))
    ) {
        // Custom confetti animation
        if (showConfetti) {
            CustomConfettiAnimation(
                modifier = Modifier.fillMaxSize()
            )
        }
        
        // Main content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status bar space
            Spacer(modifier = Modifier.height(47.dp))
            
            // Stars decoration
            StarsDecoration()
            
            // Congratulations text
            Text(
                text = congratsMessage,
                fontFamily = dkCoolCrayonFont,
                fontSize = 40.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFFCAEB78),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
            
            // Score display
            ScoreDisplay(
                score = uiState.totalScore,
                totalPossible = uiState.totalPossibleScore,
                modifier = Modifier.padding(top = 24.dp)
            )
            
            // Points earned
            Text(
                text = "+${uiState.totalScore} poin",
                fontFamily = dkCoolCrayonFont,
                fontSize = 40.sp,
                fontWeight = FontWeight.Normal,
                color = Color(0xFFCAEB78),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 16.dp)
            )
            
            // Save status indicator
            if (uiState.isSaving) {
                Text(
                    text = "Menyimpan hasil...",
                    fontFamily = dkCoolCrayonFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.White.copy(alpha = 0.8f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else if (uiState.isSaved) {
                Text(
                    text = "Hasil tersimpan!",
                    fontFamily = dkCoolCrayonFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFCAEB78),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else if (uiState.saveError != null) {
                Text(
                    text = "Gagal menyimpan: ${uiState.saveError}",
                    fontFamily = dkCoolCrayonFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFFFF6B6B),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
            
            Spacer(modifier = Modifier.weight(1f))
            
            // Ad banner
            AdBanner(
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            // Back to home button
            Button(
                onClick = onBackToHome,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(80.dp)
                    .padding(bottom = 34.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFD4E6A3)
                ),
                shape = RoundedCornerShape(40.dp)
            ) {
                Text(
                    text = buttonText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color(0xFF2D2D2D),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


@Composable
private fun StarsDecoration() {
    Row(
        modifier = Modifier.padding(top = 40.dp),
        horizontalArrangement = Arrangement.spacedBy((-12).dp)
    ) {
        // Star 1
        AnimatedStar(
            modifier = Modifier
                .size(80.dp)
                .offset(y = 20.dp)
        )
        
        // Star 2
        AnimatedStar(
            modifier = Modifier
                .size(100.dp)
        )
        
        // Star 3
        AnimatedStar(
            modifier = Modifier
                .size(80.dp)
                .offset(y = 20.dp)
        )
    }
}

@Composable
private fun AnimatedStar(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "star")
    
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "star_rotation"
    )
    
    val scale by infiniteTransition.animateFloat(
        initialValue = 0.9f,
        targetValue = 1.1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_scale"
    )
    
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_alpha"
    )
    
    Canvas(
        modifier = modifier
            .rotate(rotation)
            .scale(scale)
            .alpha(alpha)
    ) {
        drawStar(
            center = center,
            radius = size.minDimension / 2f,
            color = Color(0xFFFFCE5C),
            cornerRadius = 5.dp.toPx()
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
private fun ScoreDisplay(
    score: Int,
    totalPossible: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "$score",
            fontSize = 48.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        
        Text(
            text = "dari $totalPossible",
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = Color.White.copy(alpha = 0.8f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
private fun CustomConfettiAnimation(
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "confetti")
    
    val animationProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "confetti_progress"
    )
    
    Canvas(modifier = modifier) {
        val confettiPieces = 50
        val colors = listOf(
            Color(0xFFfce18a),
            Color(0xFFff726d),
            Color(0xFFf4306d),
            Color(0xFFb48def)
        )
        
        for (i in 0 until confettiPieces) {
            val progress = (animationProgress + i * 0.02f) % 1f
            val x = size.width * (0.3f + 0.4f * sin(i * 0.5f))
            val y = size.height * progress
            val size = 8.dp.toPx() * (0.5f + 0.5f * sin(i * 0.3f))
            val color = colors[i % colors.size]
            val rotation = progress * 360f + i * 10f
            
            drawConfettiPiece(
                center = Offset(x, y),
                size = size,
                color = color,
                rotation = rotation
            )
        }
    }
}

private fun DrawScope.drawConfettiPiece(
    center: Offset,
    size: Float,
    color: Color,
    rotation: Float
) {
    val path = androidx.compose.ui.graphics.Path()
    val halfSize = size / 2f
    
    // Create a simple square confetti piece
    path.moveTo(center.x - halfSize, center.y - halfSize)
    path.lineTo(center.x + halfSize, center.y - halfSize)
    path.lineTo(center.x + halfSize, center.y + halfSize)
    path.lineTo(center.x - halfSize, center.y + halfSize)
    path.close()
    
    drawPath(
        path = path,
        color = color,
        alpha = 0.8f
    )
}

@Composable
private fun AdBanner(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    Box(
        modifier = modifier
            .width(353.dp)
            .height(97.dp)
            .background(
                Color(0xFF1D3DA0),
                RoundedCornerShape(10.dp)
            )
            .border(
                1.dp,
                Color(0xFF95ABFE),
                RoundedCornerShape(10.dp)
            )
            .clickable {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(
                    "https://www.bri.co.id/web/promo/detail-promo?p_p_id=BriPromoDetailPortlet&p_p_lifecycle=0&_BriPromoDetailPortlet_contentRef=7781450"
                ))
                context.startActivity(intent)
            }
            .padding(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = "Semua Bisa Beli Emas di BRImo!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    lineHeight = 21.5.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                Text(
                    text = "Mulai dari Rp10.000\nUntuk Kamu di Masa Depan!",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    lineHeight = 21.5.sp
                )
            }
            
            // Image
            Image(
                painter = painterResource(id = R.drawable.heap_of_coins),
                contentDescription = null,
                modifier = Modifier
                    .size(79.dp, 82.dp)
                    .padding(start = 8.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}
