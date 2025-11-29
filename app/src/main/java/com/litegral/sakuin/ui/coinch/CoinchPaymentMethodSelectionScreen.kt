package com.litegral.sakuin.ui.coinch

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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litegral.sakuin.R
import com.litegral.sakuin.presentation.coinch.CoinchViewModel
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinLightGray
import com.litegral.sakuin.ui.theme.SakuinTheme
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

enum class PaymentMethod {
    REPRESENTATIVE, // Perwakilan anggota
    INDIVIDUAL      // Masing-masing anggota
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinchPaymentMethodSelectionScreen(
    title: String,
    goalAmount: Long,
    durationMonths: Int,
    monthlyContribution: String,
    bankName: String,
    memberUsernames: List<String>,
    onBack: () -> Unit,
    onContinueToSuratKuasa: (String) -> Unit, // When Representative is selected, pass planId
    onContinueToInitialTransfer: (String) -> Unit, // When Individual is selected, pass planId
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    var selectedMethod by remember { mutableStateOf<PaymentMethod?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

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
            text = "Ingin mencairkan tabungan kepada perwakilan atau dicarikan kepada masing-masing anggota?",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = SakuinDarkText,
            modifier = Modifier.padding(horizontal = 21.dp)
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Subtitle
        Text(
            text = "untuk melakukan pencairan dana tabungan kamu harus memilih opsi di bawah ini.",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = SakuinDarkText,
            modifier = Modifier.padding(horizontal = 21.dp)
        )

        Spacer(modifier = Modifier.height(26.dp))

        // Payment method options
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 17.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Representative option
            PaymentMethodOption(
                text = "Perwakilan Anggota",
                isSelected = selectedMethod == PaymentMethod.REPRESENTATIVE,
                onClick = { selectedMethod = PaymentMethod.REPRESENTATIVE }
            )

            // Individual option
            PaymentMethodOption(
                text = "Masing-masing Anggota",
                isSelected = selectedMethod == PaymentMethod.INDIVIDUAL,
                onClick = { selectedMethod = PaymentMethod.INDIVIDUAL }
            )
        }

        // Show notice card based on selected method
        if (selectedMethod == PaymentMethod.REPRESENTATIVE) {
            Spacer(modifier = Modifier.height(38.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 17.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF0FFC6)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Information icon
                    Text(
                        text = "ℹ️",
                        fontSize = 24.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    // Notice text
                    val annotatedText = buildAnnotatedString {
                        withStyle(
                            style = SpanStyle(
                                fontFamily = sfProRoundedFont,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                                color = SakuinDarkText
                            )
                        ) {
                            append("Jika ingin mencairkan tabungan ke perwakilan anggota, maka kamu harus mengisi Surat Kuasa yang telah kamu sediakan pada link di bawah ini.\n")
                        }

                        withStyle(
                            style = SpanStyle(
                                fontFamily = sfProRoundedFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = SakuinBlue
                            )
                        ) {
                            append("Unduh Surat Kuasa Disini")
                        }
                    }

                    Text(
                        text = annotatedText,
                        lineHeight = 18.sp,
                        textAlign = TextAlign.Justify
                    )
                }
            }
        } else if (selectedMethod == PaymentMethod.INDIVIDUAL) {
            Spacer(modifier = Modifier.height(38.dp))

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 17.dp),
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF0FFC6)
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Information icon
                    Text(
                        text = "ℹ️",
                        fontSize = 24.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )

                    // Notice text
                    Text(
                        text = "Jika ingin mencairkan tabungan ke masing-masing anggota, maka dana tabungan akan dicairkan pada masing-masing anggota secara mandiri.",
                        fontFamily = sfProRoundedFont,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        lineHeight = 18.sp,
                        color = SakuinDarkText,
                        textAlign = TextAlign.Justify
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Error message
        if (errorMessage != null) {
            Text(
                text = errorMessage!!,
                color = Color.Red,
                fontSize = 14.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )
        }

        // Continue button
        Button(
            onClick = {
                selectedMethod?.let { method ->
                    isLoading = true
                    errorMessage = null
                    
                    // Save plan to Firebase now
                    viewModel.createPlan(
                        title = title,
                        goalAmount = goalAmount,
                        durationMonths = durationMonths,
                        bankName = bankName,
                        memberUsernames = memberUsernames,
                        onSuccess = { planId ->
                            isLoading = false
                            when (method) {
                                PaymentMethod.REPRESENTATIVE -> {
                                    // Go to Surat Kuasa upload screen
                                    onContinueToSuratKuasa(planId)
                                }
                                PaymentMethod.INDIVIDUAL -> {
                                    // Go directly to Initial Transfer screen
                                    onContinueToInitialTransfer(planId)
                                }
                            }
                        },
                        onError = { error ->
                            isLoading = false
                            errorMessage = error
                        }
                    )
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp)
                .padding(horizontal = 20.dp),
            enabled = selectedMethod != null && !isLoading,
            colors = ButtonDefaults.buttonColors(
                containerColor = if (selectedMethod != null && !isLoading) SakuinBlue else Color(0xFFD9D9D9),
                disabledContainerColor = Color(0xFFD9D9D9)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = SakuinWhite,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = "Lanjutkan",
                    fontFamily = plusJakartaSansFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    lineHeight = 17.sp,
                    color = if (selectedMethod != null) Color(0xFFCAEB78) else Color(0xFF8A8A8A)
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Cancel button
        Button(
            onClick = onBack,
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
}

@Composable
private fun PaymentMethodOption(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) Color(0xFFF2BEE8) else SakuinWhite,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isSelected) Color(0xFFF2BEE8) else Color(0xFFEAEAEA)
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(15.dp)
        ) {
            Text(
                text = text,
                fontFamily = sfProRoundedFont,
                fontWeight = FontWeight.Normal,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = if (isSelected) SakuinBlue else SakuinDarkText
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CoinchPaymentMethodSelectionScreenPreview() {
    SakuinTheme {
        CoinchPaymentMethodSelectionScreen(
            title = "Liburan ke Bali",
            goalAmount = 5000000,
            durationMonths = 12,
            monthlyContribution = "Rp150.000",
            bankName = "BCA",
            memberUsernames = listOf("@user1", "@user2"),
            onBack = {},
            onContinueToSuratKuasa = {},
            onContinueToInitialTransfer = {}
        )
    }
}
