package com.litegral.sakuin.ui.coinch

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litegral.sakuin.R
import com.litegral.sakuin.ui.theme.SakuinGreen

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun CoinchWithdrawSuccessScreen(
    onBackToHome: () -> Unit,
    onDownloadReceipt: () -> Unit = {},
    onShare: () -> Unit = {},
    onClose: () -> Unit
) {
    var showConfetti by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        // Auto stop confetti after 15 seconds
        kotlinx.coroutines.delay(15000)
        showConfetti = false
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        if (showConfetti) {
            WithdrawConfetti(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Status bar space
            Spacer(modifier = Modifier.height(47.dp))

            // Header
            WithdrawSuccessHeader(
                onClose = onClose
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Success icon
            SuccessCheckmarkCircle(size = 123.dp)

            Spacer(modifier = Modifier.height(16.dp))

            // Main title
            Text(
                text = "Dana Tabungan Berhasil Dicairkan",
                fontFamily = sfProRoundedFont,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Subtitle
            Text(
                text = "Terima kasih telah menggunakan SAKUin.\nKami sangat menghargai Anda!",
                fontFamily = sfProRoundedFont,
                fontSize = 16.sp,
                color = Color(0xFF656565),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Action buttons row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(34.dp, Alignment.CenterHorizontally)
            ) {
                ActionButton(
                    label = "Bukti\nTransaksi",
                    icon = Icons.Filled.FileDownload,
                    onClick = onDownloadReceipt
                )

                ActionButton(
                    label = "Bagikan",
                    icon = Icons.Filled.Share,
                    onClick = onShare
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            // Back to home button
            Button(
                onClick = onBackToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Kembali ke Beranda",
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    color = Color(0xFF1A1A1A),
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(34.dp))
        }
    }
}

@Composable
private fun WithdrawSuccessHeader(onClose: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Close button on the left
        IconButton(
            onClick = onClose,
            modifier = Modifier
                .size(48.dp)
                .align(Alignment.CenterStart)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = Color(0xFF141B34),
                modifier = Modifier.size(24.dp)
            )
        }

        // Title centered
        Text(
            text = "Bukti Pencairan Dana Tabungan",
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFF1D3DA0),
            textAlign = TextAlign.Center,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 48.dp)
        )
    }
}

@Composable
private fun WithdrawConfetti(modifier: Modifier = Modifier) {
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
        val confettiPieces = 90
        val colors = listOf(
            Color(0xFFECB43C),  // Yellow
            Color(0xFFFDA5A5),  // Pink
            Color(0xFF56B8A5),  // Teal
            Color(0xFF3DBD96),  // Green
            Color(0xFFCAEB78)   // Light green
        )

        for (i in 0 until confettiPieces) {
            val progress = (animationProgress + i * 0.02f) % 1f
            val x = size.width * (0.1f + 0.8f * kotlin.math.abs(kotlin.math.sin(i * 0.3f)))
            val y = size.height * progress
            val pieceSize = 8.dp.toPx() * (0.5f + 0.5f * kotlin.math.sin(i * 0.3f))
            val color = colors[i % colors.size]
            val rotation = progress * 360f + i * 7f
            val isCircle = i % 3 == 0 // Mix of circles and rectangles

            if (isCircle) {
                drawConfettiCircle(
                    centerX = x,
                    centerY = y,
                    size = pieceSize,
                    color = color
                )
            } else {
                drawConfettiRectangle(
                    centerX = x,
                    centerY = y,
                    size = pieceSize,
                    color = color,
                    rotation = rotation
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawConfettiRectangle(
    centerX: Float,
    centerY: Float,
    size: Float,
    color: Color,
    rotation: Float
) {
    val half = size / 2f
    val path = Path()
    path.moveTo(centerX - half, centerY - half)
    path.lineTo(centerX + half, centerY - half)
    path.lineTo(centerX + half, centerY + half)
    path.lineTo(centerX - half, centerY + half)
    path.close()

    drawPath(
        path = path,
        color = color,
        alpha = 0.9f
    )
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawConfettiCircle(
    centerX: Float,
    centerY: Float,
    size: Float,
    color: Color
) {
    drawCircle(
        color = color,
        radius = size / 2f,
        center = androidx.compose.ui.geometry.Offset(centerX, centerY),
        alpha = 0.9f
    )
}

@Composable
private fun SuccessCheckmarkCircle(size: androidx.compose.ui.unit.Dp) {
    val strokeWidth = 7.dp
    Canvas(modifier = Modifier.size(size)) {
        // Draw circle
        val greenColor = Color(0xFF00A91B)
        drawCircle(
            color = greenColor,
            radius = size.toPx() / 2f,
            style = Stroke(width = strokeWidth.toPx())
        )

        // Draw checkmark
        val startX = size.toPx() * 0.32f
        val startY = size.toPx() * 0.55f
        val midX = size.toPx() * 0.46f
        val midY = size.toPx() * 0.70f
        val endX = size.toPx() * 0.72f
        val endY = size.toPx() * 0.40f

        drawLine(
            color = greenColor,
            start = androidx.compose.ui.geometry.Offset(startX, startY),
            end = androidx.compose.ui.geometry.Offset(midX, midY),
            strokeWidth = strokeWidth.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = greenColor,
            start = androidx.compose.ui.geometry.Offset(midX, midY),
            end = androidx.compose.ui.geometry.Offset(endX, endY),
            strokeWidth = strokeWidth.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ActionButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1D3DA0)
            ),
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(66.dp)
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = Color(0xFFF197E1),
                    modifier = Modifier.size(32.dp)
                )
            }
        }

        Text(
            text = label,
            fontFamily = sfProRoundedFont,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = Color.Black,
            textAlign = TextAlign.Center,
            lineHeight = 15.sp
        )
    }
}
