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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litegral.sakuin.R
import com.litegral.sakuin.presentation.coinch.CoinchViewModel
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.theme.SakuinLightGray
import com.litegral.sakuin.ui.theme.SakuinMediumGray
import com.litegral.sakuin.ui.theme.SakuinTheme
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CoinchInitialTransferScreen(
    title: String = "",
    amountFormatted: String,
    duration: String = "",
    members: List<String>,
    bank: String = "Bank Central Asia",
    planId: String = "",
    onBack: () -> Unit,
    onConfirmTransferred: () -> Unit,
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    val clipboard = LocalClipboardManager.current
    val localeId = java.util.Locale("id", "ID")
    val deadlineMillis = remember { System.currentTimeMillis() + 6L * 60L * 60L * 1000L }
    var remainingSeconds by remember { mutableStateOf(((deadlineMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0)) }
    var showDetailModal by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var transferAmount by remember { mutableStateOf(TextFieldValue("Rp0", TextRange(3))) }
    var actualMembers by remember { mutableStateOf(members) }
    var planAccountNumber by remember { mutableStateOf("") }
    var planBankName by remember { mutableStateOf(bank) }
    
    // Fetch complete plan data to get all members including creator
    LaunchedEffect(planId) {
        if (planId.isNotEmpty()) {
            try {
                val plan = viewModel.getPlanById(planId)
                if (plan != null) {
                    actualMembers = plan.memberUsernames
                    planAccountNumber = plan.accountNumber
                    planBankName = plan.bankName
                }
            } catch (e: Exception) {
                // Fall back to passed members if fetch fails
                actualMembers = members
                planBankName = bank
            }
        }
    }
    
    // amountFormatted is the monthly contribution per member
    // For first payment: Add admin fee per member (5000 / memberCount)
    val monthlyContribution = remember(amountFormatted) {
        parseCurrencyToNumber(amountFormatted).toLongOrNull() ?: 0L
    }
    
    // Calculate admin fee per member for first payment only
    val adminFeePerMember = remember(actualMembers) {
        if (actualMembers.isNotEmpty()) 5000L / actualMembers.size else 5000L
    }
    
    val firstPaymentAmount = remember(monthlyContribution, adminFeePerMember) {
        monthlyContribution + adminFeePerMember
    }
    
    // Generate random 3-digit unique code (100-999) for verification
    val uniqueCodeRandom = remember { (100..999).random() }
    val uniqueCode = remember(firstPaymentAmount, uniqueCodeRandom) {
        // The unique code is: (monthly contribution + admin fee share) + random 3 digits
        firstPaymentAmount + uniqueCodeRandom
    }
    
    // Format unique code as the transfer amount
    val perMemberAmountFormatted = remember(uniqueCode) {
        formatToIndonesianCurrency(uniqueCode.toString())
    }

    LaunchedEffect(deadlineMillis) {
        while (remainingSeconds > 0) {
            kotlinx.coroutines.delay(1000)
            remainingSeconds = ((deadlineMillis - System.currentTimeMillis()) / 1000L).coerceAtLeast(0)
        }
    }

    val deadlineText = remember(deadlineMillis) {
        val sdf = java.text.SimpleDateFormat("dd MMMM yyyy, HH:mm 'WIB'", localeId)
        sdf.format(java.util.Date(deadlineMillis))
    }

    val countdownText = formatHms(remainingSeconds)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SakuinWhite)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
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
                text = "Transfer Awal",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                color = SakuinBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 64.dp)
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 24.dp, bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Main Payment Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color.White,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = ButtonDefaults.outlinedButtonBorder
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Header with deadline and countdown badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Transfer sebelum",
                                fontFamily = sfProRoundedFont,
                                fontSize = 12.sp,
                                color = Color(0xFF5A5A5A)
                            )
                            Text(
                                text = deadlineText,
                                fontFamily = sfProRoundedFont,
                                fontSize = 12.sp,
                                color = Color(0xFF5A5A5A)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color(0xFFEEDBFF)
                        ) {
                            Text(
                                text = countdownText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                fontFamily = sfProRoundedFont,
                                fontSize = 12.sp,
                                color = Color(0xFF5A00A0)
                            )
                        }
                    }

                    // Bank row (static)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Bank Mitra",
                            fontFamily = plusJakartaSansFont,
                            fontWeight = FontWeight.Medium,
                            fontSize = 16.sp,
                            color = Color(0xFF1A1A1A)
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF5F5F5)
                        ) {
                            Text(
                                text = planBankName,
                                fontFamily = sfProRoundedFont,
                                fontSize = 16.sp,
                                color = SakuinDarkText,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                    }

                    // Account number with copy
                    FieldWithCopy(
                        label = "Nomor Rekening",
                        value = planAccountNumber.ifEmpty { "Loading..." },
                        onCopy = { clipboard.setText(AnnotatedString(it)) }
                    )

                    // Amount with copy (first month contribution)
                    FieldWithCopy(
                        label = "Nominal Transfer Bulan Pertama",
                        value = perMemberAmountFormatted,
                        onCopy = { clipboard.setText(AnnotatedString(it)) }
                    )

                    // Info banner inside card
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFEEF9CF)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "Transfer sesuai nominal yang ditampilkan (sudah ditambah kode unik)",
                                fontFamily = plusJakartaSansFont,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = SakuinDarkText
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Nominal di atas sudah ditambahkan 3 digit unik (${uniqueCodeRandom}) sebagai kode verifikasi. Pastikan transfer sesuai nominal agar sistem dapat memverifikasi pembayaran kamu!",
                                fontFamily = sfProRoundedFont,
                                fontSize = 12.sp,
                                color = Color(0xFF2B2B2B)
                            )
                        }
                    }
                }
            }

            // Detail Transaksi row
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White,
                tonalElevation = 0.dp,
                shadowElevation = 0.dp,
                border = ButtonDefaults.outlinedButtonBorder,
                modifier = Modifier.clickable { showDetailModal = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Detail Transaksi",
                        fontFamily = plusJakartaSansFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 16.sp,
                        color = Color(0xFF1A1A1A)
                    )
                    Text(
                        text = ">",
                        fontFamily = sfProRoundedFont,
                        fontSize = 16.sp,
                        color = Color(0xFF9AA0A6)
                    )
                }
            }

            // Transfer Amount Input
            Text(
                text = "Jumlah yang Ditransfer",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            OutlinedTextField(
                value = transferAmount,
                onValueChange = { newValue ->
                    val clean = parseCurrencyToNumber(newValue.text)
                    val inputAmount = clean.toLongOrNull() ?: 0L
                    
                    // Limit input to maximum nominal transfer
                    val validAmount = if (inputAmount > uniqueCode) {
                        uniqueCode
                    } else {
                        inputAmount
                    }
                    
                    val formatted = if (clean.isEmpty()) "Rp0" else formatToIndonesianCurrency(validAmount.toString())
                    val cursorPosition = formatted.length
                    transferAmount = TextFieldValue(formatted, TextRange(cursorPosition))
                },
                placeholder = {
                    Text(
                        text = "Rp0",
                        fontFamily = sfProRoundedFont,
                        fontSize = 16.sp,
                        color = SakuinMediumGray
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuinLightGray,
                    unfocusedBorderColor = SakuinLightGray,
                    cursorColor = SakuinBlue,
                    focusedTextColor = SakuinDarkText,
                    unfocusedTextColor = SakuinDarkText
                ),
                shape = RoundedCornerShape(12.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                supportingText = {
                    Text(
                        text = "Maksimal: $perMemberAmountFormatted",
                        fontFamily = sfProRoundedFont,
                        fontSize = 12.sp,
                        color = Color(0xFF5A5A5A)
                    )
                }
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Caption text
            Text(
                text = "Jika sudah melakukan transaksi, silahkan klik tombol di bawah ini agar kami dapat mengirimkan uang kamu ke dalam tabungan.",
                fontFamily = sfProRoundedFont,
                fontSize = 13.sp,
                color = Color(0xFF2B2B2B)
            )
            
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage ?: "",
                    fontFamily = sfProRoundedFont,
                    fontSize = 13.sp,
                    color = Color.Red,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    if (planId.isNotEmpty() && !isProcessing) {
                        val transferredAmount = parseCurrencyToNumber(transferAmount.text).toLongOrNull() ?: 0L
                        if (transferredAmount <= 0) {
                            errorMessage = "Masukkan jumlah transfer yang valid"
                            return@Button
                        }
                        if (transferredAmount > uniqueCode) {
                            errorMessage = "Jumlah transfer melebihi maksimal nominal yang diperbolehkan"
                            return@Button
                        }
                        
                        isProcessing = true
                        errorMessage = null
                        
                        // Calculate base amount (transferred amount minus the random 3 digits)
                        // The random 3 digits will be added to user's achievements as bonus points
                        val baseAmount = transferredAmount - uniqueCodeRandom
                        
                        // Note: The ViewModel should:
                        // 1. Store baseAmount in the transaction
                        // 2. Add uniqueCodeRandom to user's achievements/points in Firebase
                        viewModel.createInitialTransfer(
                            planId = planId,
                            amount = baseAmount,  // Store only base amount, not including random 3 digits
                            uniqueCode = uniqueCodeRandom,  // Pass random 3 digits to be added to achievements
                            onSuccess = {
                                isProcessing = false
                                onConfirmTransferred()
                            },
                            onError = { error ->
                                isProcessing = false
                                errorMessage = error
                            }
                        )
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen,
                    disabledContainerColor = SakuinLightGray
                ),
                shape = RoundedCornerShape(10.dp),
                enabled = !isProcessing && planId.isNotEmpty() && (parseCurrencyToNumber(transferAmount.text).toLongOrNull() ?: 0L) > 0
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = SakuinBlue,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(
                        text = "Saya Sudah Transfer",
                        fontFamily = sfProRoundedFont,
                        fontSize = 16.sp,
                        lineHeight = 19.sp,
                        color = SakuinDarkText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        
        // Detail Modal
        if (showDetailModal) {
            ModalBottomSheet(
                onDismissRequest = { showDetailModal = false },
                sheetState = sheetState,
                containerColor = SakuinWhite,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                TransactionDetailContent(
                    title = title,
                    monthlyContribution = amountFormatted,
                    duration = duration,
                    monthlyPayment = perMemberAmountFormatted,
                    bank = bank,
                    members = actualMembers,
                    onDismiss = { showDetailModal = false }
                )
            }
        }
    }
}

@Composable
private fun FieldWithCopy(
    label: String,
    value: String,
    onCopy: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF5F5F5)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = value,
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    color = SakuinDarkText
                )
                TextButton(onClick = { onCopy(value) }) {
                    Text(
                        text = "Salin",
                        fontFamily = sfProRoundedFont,
                        fontSize = 14.sp,
                        color = SakuinBlue
                    )
                }
            }
        }
    }
}

private fun formatHms(totalSeconds: Long): String {
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return String.format(java.util.Locale.US, "%02d:%02d:%02d", hours, minutes, seconds)
}

// Currency formatting helpers (IDR)
private fun formatToIndonesianCurrency(value: String): String {
    return try {
        val cleanValue = value.replace(Regex("[^0-9]"), "")
        if (cleanValue.isEmpty()) return "Rp0"
        val number = cleanValue.toLong()
        val formatter = java.text.NumberFormat.getNumberInstance(java.util.Locale.forLanguageTag("id-ID"))
        "Rp${formatter.format(number)}"
    } catch (_: Exception) {
        "Rp0"
    }
}

private fun parseCurrencyToNumber(value: String): String {
    return value.replace(Regex("[^0-9]"), "")
}

private fun calculateDateRange(duration: String): String {
    // Extract number of months from duration string (e.g., "3 Bulan" -> 3)
    val months = duration.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
    
    if (months == 0) return duration
    
    val locale = java.util.Locale("id", "ID")
    val dateFormat = java.text.SimpleDateFormat("d MMMM yyyy", locale)
    
    val calendar = java.util.Calendar.getInstance()
    val startDate = calendar.time
    
    calendar.add(java.util.Calendar.MONTH, months)
    calendar.add(java.util.Calendar.DAY_OF_MONTH, -1) // End on the day before the start of next period
    val endDate = calendar.time
    
    val startDateStr = dateFormat.format(startDate)
    val endDateStr = dateFormat.format(endDate)
    
    return "$months Bulan ($startDateStr - $endDateStr)"
}

@Composable
private fun TransactionDetailContent(
    title: String,
    monthlyContribution: String,
    duration: String,
    monthlyPayment: String,
    bank: String,
    members: List<String>,
    onDismiss: () -> Unit
) {
    // Calculate date range based on duration
    val dateRangeText = remember(duration) {
        calculateDateRange(duration)
    }
    
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(bottom = 32.dp)
    ) {
        // Header
        Text(
            text = "Detail Tabungan",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            lineHeight = 24.sp,
            color = SakuinBlue,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // Divider
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFEAEAEA))
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Judul Tabungan
        DetailRow(label = "Judul Tabungan", value = title)

        Spacer(modifier = Modifier.height(12.dp))

        // Masa Menabung with date range
        DetailRow(label = "Masa Menabung", value = dateRangeText)

        Spacer(modifier = Modifier.height(12.dp))

        // Iuran per Bulan
        DetailRow(label = "Iuran per Bulan Tiap Anggota", value = monthlyPayment)

        Spacer(modifier = Modifier.height(12.dp))

        // Bank
        DetailRow(label = "Bank", value = bank)

        Spacer(modifier = Modifier.height(12.dp))

        // Anggota
        Text(
            text = "Anggota",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = SakuinBlue,
            modifier = Modifier.padding(bottom = 4.dp)
        )

        // Members chips
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            members.forEach { member ->
                MemberChip(name = member)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Close button
        Button(
            onClick = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = SakuinGreen
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Data Sudah Benar",
                fontFamily = sfProRoundedFont,
                fontSize = 14.sp,
                lineHeight = 16.7.sp,
                color = SakuinBlue,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = SakuinBlue
        )
        Text(
            text = value,
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = 24.sp,
            color = Color.Black
        )
    }
}

@Composable
private fun MemberChip(name: String) {
    Surface(
        shape = RoundedCornerShape(5.dp),
        color = SakuinGreen
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = name,
                fontFamily = sfProRoundedFont,
                fontSize = 12.sp,
                lineHeight = 24.sp,
                color = SakuinBlue
            )
        }
    }
}

@Composable
private fun TransferRow(
    label: String,
    value: String,
    canCopy: Boolean,
    onCopy: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF5F5F5)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = value,
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    color = SakuinDarkText
                )
                if (canCopy) {
                    TextButton(onClick = { onCopy(value) }) {
                        Text(
                            text = "Salin",
                            fontFamily = sfProRoundedFont,
                            fontSize = 14.sp,
                            color = SakuinBlue
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CoinchInitialTransferScreenPreview() {
    SakuinTheme {
        CoinchInitialTransferScreen(
            title = "KeluargaKu",
            amountFormatted = "Rp150.000",
            duration = "3 Bulan (1 Agustus 2025 - 31 Oktober 2025)",
            members = listOf("@bungabintang", "@martinusdelvin", "@Elisabethcrist"),
            bank = "Bank Central Asia",
            onBack = {},
            onConfirmTransferred = {}
        )
    }
}


