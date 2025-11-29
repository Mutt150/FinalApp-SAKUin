package com.litegral.sakuin.ui.coinch

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.litegral.sakuin.R
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.theme.SakuinLightGray
import com.litegral.sakuin.ui.theme.SakuinTheme
import com.litegral.sakuin.ui.theme.SakuinWhite
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.delay

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinchSuratKuasaUploadScreen(
    planId: String, // Now this will be the actual planId since plan is already saved
    onBack: () -> Unit,
    onUploadComplete: () -> Unit, // Called after successful upload
    onCancel: () -> Unit,
    onOpenCamera: () -> Unit
) {
    val context = LocalContext.current
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }
    var isTermsAccepted by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf(false) }

    // Auto-navigate after showing success dialog
    LaunchedEffect(showSuccessDialog) {
        if (showSuccessDialog) {
            delay(3000) // Show dialog for 3 seconds
            onUploadComplete()
        }
    }

    // File picker launcher
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // Copy the file from URI to a temporary file
            val file = copyUriToFile(context, it, "surat_kuasa_${System.currentTimeMillis()}.pdf")
            if (file != null) {
                selectedFile = file
                selectedFileName = file.name
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SakuinWhite)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
        )

        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onBack() },
                contentAlignment = Alignment.CenterStart
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = SakuinBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "Buka Tabungan",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                color = SakuinBlue,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 48.dp)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Title
        Text(
            text = "Unggah Surat Kuasa",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            color = SakuinDarkText,
            modifier = Modifier.padding(horizontal = 21.dp)
        )

        Spacer(modifier = Modifier.height(7.dp))

        // Subtitle
        Text(
            text = "Pastikan seluruh data yang kamu input sudah benar ya!",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 18.sp,
            color = SakuinDarkText,
            modifier = Modifier.padding(horizontal = 21.dp)
        )

        Spacer(modifier = Modifier.height(17.dp))

        // File upload area
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 21.dp)
                .clickable { if (selectedFileName == null) filePickerLauncher.launch("*/*") },
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFFAFAFA),
            border = androidx.compose.foundation.BorderStroke(
                width = 3.dp,
                color = SakuinBlue
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp, 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = "File icon",
                    tint = SakuinBlue,
                    modifier = Modifier.size(28.dp)
                )

                Text(
                    text = selectedFileName ?: "Pilih File",
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 16.sp,
                    lineHeight = 22.4.sp,
                    letterSpacing = 0.2.sp,
                    color = SakuinBlue,
                    textAlign = TextAlign.Center
                )
            }
        }

        // Only show camera option if no file is selected yet
        if (selectedFileName == null) {
            Spacer(modifier = Modifier.height(40.dp))

            // Divider with "atau" text
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 21.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = Color(0xFFEEEEEE)
                )

                Text(
                    text = "atau",
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 18.sp,
                    lineHeight = 25.2.sp,
                    letterSpacing = 0.2.sp,
                    color = Color(0xFF616161),
                    textAlign = TextAlign.Center
                )

                HorizontalDivider(
                    modifier = Modifier.weight(1f),
                    thickness = 1.dp,
                    color = Color(0xFFEEEEEE)
                )
            }

            Spacer(modifier = Modifier.height(35.dp))

            // Camera button
            OutlinedButton(
                onClick = { onOpenCamera() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(58.dp)
                    .padding(horizontal = 21.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color(0x4D95ABFE),
                    contentColor = SakuinBlue
                ),
                border = androidx.compose.foundation.BorderStroke(1.dp, SakuinBlue),
                shape = RoundedCornerShape(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera",
                        tint = SakuinBlue,
                        modifier = Modifier.size(20.dp)
                    )

                    Text(
                        text = "Buka Kamera dan Ambil Gambar",
                        fontFamily = sfProRoundedFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        lineHeight = 22.4.sp,
                        letterSpacing = 0.2.sp,
                        color = SakuinBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(84.dp))
        } else {
            // Show checkbox when file is selected
            Spacer(modifier = Modifier.height(113.dp))
        }

        // Terms and conditions checkbox
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = isTermsAccepted,
                onCheckedChange = { isTermsAccepted = it },
                colors = CheckboxDefaults.colors(
                    checkedColor = SakuinBlue,
                    uncheckedColor = Color(0xFFD1D1DD)
                ),
                modifier = Modifier.padding(top = 1.dp)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "Data yang telah saya ajukan adalah benar dan saya setuju dengan ketentuan serta kebijakan yang berlaku",
                fontFamily = sfProRoundedFont,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Color(0xFF1A1A1A),
                modifier = Modifier
                    .weight(1f)
                    .padding(top = 12.dp)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        // Upload button
        Button(
            onClick = { 
                selectedFile?.let { 
                    showSuccessDialog = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp)
                .padding(horizontal = 20.dp),
            enabled = selectedFile != null && isTermsAccepted,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedFile != null && isTermsAccepted) 
                    SakuinBlue else Color(0xFFD9D9D9),
                disabledContainerColor = Color(0xFFD9D9D9)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Unggah Surat Kuasa",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 17.sp,
                color = if (selectedFile != null && isTermsAccepted) 
                    Color(0xFFCAEB78) else Color(0xFF8A8A8A)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Cancel button
        Button(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp)
                .padding(horizontal = 20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xDCDC1D1D)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Batalkan",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 17.sp,
                color = Color(0xFFEAEAEA)
            )
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Success Dialog
    if (showSuccessDialog) {
        UploadSuccessDialog()
    }
}

/**
 * Helper function to copy a file from URI to a temporary file
 */
private fun copyUriToFile(context: Context, uri: Uri, fileName: String): File? {
    return try {
        val inputStream = context.contentResolver.openInputStream(uri) ?: return null
        val outputFile = File(context.cacheDir, fileName)
        
        FileOutputStream(outputFile).use { outputStream ->
            inputStream.copyTo(outputStream)
        }
        
        inputStream.close()
        outputFile
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

@Composable
private fun UploadSuccessDialog() {
    Dialog(
        onDismissRequest = { /* Prevent dismissal */ },
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false
        )
    ) {
        Box(
            modifier = Modifier
                .width(326.dp)
                .height(280.dp)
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
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(horizontal = 23.dp)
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
                        color = SakuinWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                
                Spacer(modifier = Modifier.height(11.dp))
                
                // Success text
                Text(
                    text = "Surat Kuasa Berhasil Diunggah",
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 46.sp,
                    color = SakuinDarkText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // Waiting message
                Text(
                    text = "Tunggu sebentar...",
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    lineHeight = 46.sp,
                    color = SakuinDarkText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CoinchSuratKuasaUploadScreenPreview() {
    SakuinTheme {
        CoinchSuratKuasaUploadScreen(
            planId = "test_plan",
            onBack = {},
            onUploadComplete = {},
            onCancel = {},
            onOpenCamera = {}
        )
    }
}
