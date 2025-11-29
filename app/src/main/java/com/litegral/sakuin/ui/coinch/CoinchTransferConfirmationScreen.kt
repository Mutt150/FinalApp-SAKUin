package com.litegral.sakuin.ui.coinch

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Share
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litegral.sakuin.R
import com.litegral.sakuin.ui.theme.SakuinTheme
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.theme.SakuinDarkText

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun CoinchTransferConfirmationScreen(
    onBackToHome: () -> Unit,
    onDownloadReceipt: () -> Unit = {},
    onShare: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showConfetti by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        // Auto stop confetti after 15 seconds (longer celebration)
        kotlinx.coroutines.delay(15000)
        showConfetti = false
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        if (showConfetti) {
            CoinchConfetti(modifier = Modifier.fillMaxSize())
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 20.dp, end = 20.dp, bottom = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(47.dp))

            Spacer(modifier = Modifier.height(24.dp))

            CheckmarkCircle(size = 160.dp)

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Transaksi Berhasil",
                fontFamily = sfProRoundedFont,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = SakuinDarkText,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Terima kasih telah menggunakan SAKUin\nKami sangat menghargai Anda!",
                fontFamily = sfProRoundedFont,
                fontSize = 14.sp,
                color = Color(0xFF5A5A5A),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Action buttons row: Bukti Transaksi & Bagikan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ActionSquare(
                    label = "Bukti\nTransaksi",
                    iconTint = Color(0xFFFF7DD3),
                    containerColor = Color(0xFF2449C6),
                    onClick = onDownloadReceipt,
                    icon = { Icon(imageVector = Icons.Filled.FileDownload, contentDescription = null, tint = Color(0xFFFF7DD3)) }
                )

                ActionSquare(
                    label = "Bagikan",
                    iconTint = Color(0xFFFF7DD3),
                    containerColor = Color(0xFF2449C6),
                    onClick = onShare,
                    icon = { Icon(imageVector = Icons.Filled.Share, contentDescription = null, tint = Color(0xFFFF7DD3)) }
                )
            }

            Spacer(modifier = Modifier.weight(1f))

            Button(
                onClick = onBackToHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Kembali ke Beranda",
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    color = Color(0xFF2D2D2D),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun CoinchConfetti(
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
        val confettiPieces = 90
        val colors = listOf(
            Color(0xFFfce18a),
            Color(0xFFff726d),
            Color(0xFFf4306d),
            Color(0xFFb48def)
        )

        for (i in 0 until confettiPieces) {
            val progress = (animationProgress + i * 0.02f) % 1f
            val x = size.width * (0.1f + 0.8f * kotlin.math.abs(kotlin.math.sin(i * 0.3f)))
            val y = size.height * progress
            val pieceSize = 8.dp.toPx() * (0.5f + 0.5f * kotlin.math.sin(i * 0.3f))
            val color = colors[i % colors.size]
            val rotation = progress * 360f + i * 7f

            drawConfettiPiece(
                centerX = x,
                centerY = y,
                size = pieceSize,
                color = color,
                rotation = rotation
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawConfettiPiece(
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

    drawPath(
        path = path,
        color = color.copy(alpha = 0.9f),
        style = Stroke(width = 2f)
    )
}

@Composable
private fun CheckmarkCircle(size: androidx.compose.ui.unit.Dp) {
    val strokeWidth = 8.dp
    Canvas(modifier = Modifier.size(size)) {
        val darkerGreen = Color(0xFF1B8A3B)
        drawCircle(
            color = darkerGreen,
            style = Stroke(width = strokeWidth.toPx())
        )

        val startX = size.toPx() * 0.32f
        val startY = size.toPx() * 0.55f
        val midX = size.toPx() * 0.46f
        val midY = size.toPx() * 0.70f
        val endX = size.toPx() * 0.72f
        val endY = size.toPx() * 0.40f
        drawLine(
            color = darkerGreen,
            start = androidx.compose.ui.geometry.Offset(startX, startY),
            end = androidx.compose.ui.geometry.Offset(midX, midY),
            strokeWidth = strokeWidth.toPx(),
            cap = StrokeCap.Round
        )
        drawLine(
            color = darkerGreen,
            start = androidx.compose.ui.geometry.Offset(midX, midY),
            end = androidx.compose.ui.geometry.Offset(endX, endY),
            strokeWidth = strokeWidth.toPx(),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ActionSquare(
    label: String,
    iconTint: Color,
    containerColor: Color,
    onClick: () -> Unit,
    icon: @Composable () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(containerColor = containerColor),
            shape = RoundedCornerShape(18.dp),
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.size(84.dp)
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                icon()
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(modifier = Modifier.height(32.dp), contentAlignment = Alignment.Center) {
            Text(
                text = label,
                fontFamily = sfProRoundedFont,
                fontSize = 12.sp,
                color = SakuinDarkText,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CoinchTransferConfirmationScreenPreview() {
    SakuinTheme {
        CoinchTransferConfirmationScreen(onBackToHome = {})
    }
}


