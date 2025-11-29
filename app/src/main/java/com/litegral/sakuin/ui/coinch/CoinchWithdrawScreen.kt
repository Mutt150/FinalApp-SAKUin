package com.litegral.sakuin.ui.coinch

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.presentation.coinch.CoinchViewModel
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun CoinchWithdrawScreen(
    planId: String,
    onBack: () -> Unit,
    onWithdrawComplete: () -> Unit = {},
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    // Observe uiState to reactively update when plan status changes
    val uiState by viewModel.uiState.collectAsState()
    val plan = uiState.plans.find { it.id == planId }
    val isLoading = uiState.isLoading
    
    var selectedBank by remember { mutableStateOf("") }
    var accountNumber by remember { mutableStateOf("") }
    var isTermsAccepted by remember { mutableStateOf(false) }
    var bankDropdownExpanded by remember { mutableStateOf(false) }
    
    val isFormValid = selectedBank.isNotBlank() && 
                     accountNumber.isNotBlank() && 
                     isTermsAccepted
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Status bar space
            Spacer(modifier = Modifier.height(47.dp))
            
            // Header
            WithdrawHeader(onBack = onBack)
            
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SakuinGreen)
                }
            } else if (plan != null) {
                WithdrawContent(
                    plan = plan!!,
                    selectedBank = selectedBank,
                    accountNumber = accountNumber,
                    isTermsAccepted = isTermsAccepted,
                    bankDropdownExpanded = bankDropdownExpanded,
                    onBankDropdownExpandedChange = { bankDropdownExpanded = it },
                    onSelectedBankChange = { 
                        selectedBank = it
                        bankDropdownExpanded = false
                    },
                    onAccountNumberChange = { accountNumber = it },
                    onTermsAcceptedChange = { isTermsAccepted = it },
                    isFormValid = isFormValid,
                    onWithdraw = {
                        // Mark plan as withdrawn and navigate on success
                        viewModel.markPlanAsWithdrawn(
                            planId = planId,
                            onSuccess = { onWithdrawComplete() },
                            onError = { error ->
                                // TODO: Show error to user
                                // For now, still complete the withdrawal
                                onWithdrawComplete()
                            }
                        )
                    },
                    onCancel = onBack
                )
            }
        }
    }
}

@Composable
private fun WithdrawHeader(onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Close,
                contentDescription = "Close",
                tint = Color(0xFF141B34),
                modifier = Modifier.size(24.dp)
            )
        }
        
        Text(
            text = "Cairkan Tabungan",
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFF1D3DA0),
            modifier = Modifier.weight(1f).padding(end = 48.dp)
        )
    }
}

@Composable
private fun WithdrawContent(
    plan: CoinchPlan,
    selectedBank: String,
    accountNumber: String,
    isTermsAccepted: Boolean,
    bankDropdownExpanded: Boolean,
    onBankDropdownExpandedChange: (Boolean) -> Unit,
    onSelectedBankChange: (String) -> Unit,
    onAccountNumberChange: (String) -> Unit,
    onTermsAcceptedChange: (Boolean) -> Unit,
    isFormValid: Boolean,
    onWithdraw: () -> Unit,
    onCancel: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        
        // Title and subtitle
        Text(
            text = "Masukkan Nomor Rekening Kamu",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = Color.Black
        )
        
        Spacer(modifier = Modifier.height(4.dp))
        
        Text(
            text = "untuk melakukan pencairan dana tabungan",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            color = Color.Black
        )
        
        Spacer(modifier = Modifier.height(23.dp))
        
        // Plan card (reuse from other screens)
        FirebaseSavingsGroupCard(
            plan = plan,
            cardIndex = 0,
            onClick = {}
        )
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Transfer Ke (Bank Selection)
        Text(
            text = "Transfer ke",
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        BankDropdownField(
            value = selectedBank,
            expanded = bankDropdownExpanded,
            onExpandedChange = onBankDropdownExpandedChange,
            onSelected = onSelectedBankChange
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Nomor Rekening
        Text(
            text = "Nomor Rekening",
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        OutlinedTextField(
            value = accountNumber,
            onValueChange = onAccountNumberChange,
            placeholder = {
                Text(
                    text = "Tulis No. Rekening Kamu",
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    color = Color(0xFFEAEAEA)
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFEAEAEA),
                unfocusedBorderColor = Color(0xFFEAEAEA),
                cursorColor = SakuinBlue,
                focusedTextColor = Color(0xFF1A1A1A),
                unfocusedTextColor = Color(0xFF1A1A1A)
            ),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Terms and conditions checkbox
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            Checkbox(
                checked = isTermsAccepted,
                onCheckedChange = onTermsAcceptedChange,
                modifier = Modifier.size(22.dp),
                colors = CheckboxDefaults.colors(
                    uncheckedColor = Color(0xFFD1D1DD),
                    checkedColor = SakuinBlue
                )
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = "Data yang telah saya ajukan adalah benar dan saya setuju dengan ketentuan serta kebijakan yang berlaku",
                fontFamily = sfProRoundedFont,
                fontSize = 12.sp,
                lineHeight = 16.sp,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // Cairkan Dana Tabungan button
        Button(
            onClick = onWithdraw,
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isFormValid) SakuinBlue else Color(0xFFD9D9D9),
                disabledContainerColor = Color(0xFFD9D9D9)
            ),
            shape = RoundedCornerShape(10.dp),
            enabled = isFormValid
        ) {
            Text(
                text = "Cairkan Dana Tabungan",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (isFormValid) Color.White else Color(0xFF8A8A8A)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Batalkan button
        Button(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xE6DC1D1D) // rgba(220, 29, 29, 0.9)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Batalkan",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = Color(0xFFEAEAEA)
            )
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun BankDropdownField(
    value: String,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelected: (String) -> Unit
) {
    val banks = listOf(
        "BRI",
        "BCA",
        "Mandiri",
        "BNI",
        "BSI",
        "Permata",
        "Danamon",
        "Mega",
        "CIMB Niaga"
    )
    
    Box {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(
                    width = 1.dp,
                    color = Color(0xFFEAEAEA),
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable { onExpandedChange(true) }
                .padding(horizontal = 15.dp, vertical = 15.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = value.ifEmpty { "Cari Bank" },
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    color = if (value.isEmpty()) Color(0xFFEAEAEA) else Color(0xFF1A1A1A)
                )
                
                // Custom dropdown icon (circle with arrow)
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .border(
                            width = 1.dp,
                            color = Color(0xFF656565),
                            shape = androidx.compose.foundation.shape.CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.ArrowDropDown,
                        contentDescription = null,
                        tint = Color(0xFF656565),
                        modifier = Modifier
                            .size(20.dp)
                            .rotate(if (expanded) 180f else 0f)
                    )
                }
            }
        }
        
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { onExpandedChange(false) },
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            banks.forEach { bank ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = bank,
                            fontFamily = sfProRoundedFont,
                            fontSize = 16.sp,
                            color = Color(0xFF1A1A1A)
                        )
                    },
                    onClick = { onSelected(bank) }
                )
            }
        }
    }
}
