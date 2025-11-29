package com.litegral.sakuin.ui.spense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.litegral.sakuin.presentation.spense.SpenseUiEvent
import com.litegral.sakuin.presentation.spense.SpenseViewModel
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinLightGray
import java.text.NumberFormat
import java.util.*

@Composable
fun SpenseQuotaPurchaseScreen(
    viewModel: SpenseViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    var showConfirmDialog by remember { mutableStateOf(false) }
    var selectedQuotaPackage by remember { mutableStateOf<QuotaPackage?>(null) }
    
    val quotaPackages = listOf(
        QuotaPackage(
            quota = 5,
            price = 100,
            title = "Paket Hemat",
            description = "5 posting tambahan"
        ),
        QuotaPackage(
            quota = 10,
            price = 180,
            title = "Paket Populer",
            description = "10 posting tambahan",
            discount = "10% OFF"
        ),
        QuotaPackage(
            quota = 25,
            price = 400,
            title = "Paket Pro",
            description = "25 posting tambahan",
            discount = "20% OFF"
        ),
        QuotaPackage(
            quota = 50,
            price = 700,
            title = "Paket Bisnis",
            description = "50 posting tambahan",
            discount = "30% OFF"
        )
    )
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SakuinWhite)
    ) {
        // Status bar space
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )
        
        // Header
        QuotaPurchaseHeader(onNavigateBack = onNavigateBack)
        
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Current Quota Card
            item {
                CurrentQuotaCard(
                    remainingQuota = uiState.userQuota?.remainingQuota ?: 0,
                    totalQuota = uiState.userQuota?.totalQuota ?: 10,
                    userPoints = uiState.userPoints
                )
            }
            
            // Section Title
            item {
                Text(
                    text = "Beli Kuota Posting",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }
            
            // Quota Packages
            items(quotaPackages) { quotaPackage ->
                QuotaPackageCard(
                    quotaPackage = quotaPackage,
                    userPoints = uiState.userPoints,
                    onClick = {
                        selectedQuotaPackage = quotaPackage
                        showConfirmDialog = true
                    }
                )
            }
        }
    }
    
    // Confirmation Dialog
    if (showConfirmDialog && selectedQuotaPackage != null) {
        PurchaseConfirmationDialog(
            quotaPackage = selectedQuotaPackage!!,
            onConfirm = {
                viewModel.onEvent(
                    SpenseUiEvent.PurchaseQuota(
                        quotaAmount = selectedQuotaPackage!!.quota,
                        price = selectedQuotaPackage!!.price
                    )
                )
                showConfirmDialog = false
                selectedQuotaPackage = null
            },
            onDismiss = {
                showConfirmDialog = false
                selectedQuotaPackage = null
            }
        )
    }
}

@Composable
private fun QuotaPurchaseHeader(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        Box(
            modifier = Modifier
                .size(48.dp)
                .clickable { onNavigateBack() },
            contentAlignment = Alignment.Center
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
            text = "Beli Kuota",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SakuinBlue,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(end = 48.dp)
        )
    }
}

@Composable
private fun CurrentQuotaCard(
    remainingQuota: Int,
    totalQuota: Int,
    userPoints: Int,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = SakuinBlue),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Kuota Posting Saat Ini",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = SakuinWhite
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Text(
                text = "$remainingQuota",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = SakuinGreen
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "dari $totalQuota total kuota",
                fontSize = 14.sp,
                fontWeight = FontWeight.Normal,
                color = SakuinWhite.copy(alpha = 0.8f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            HorizontalDivider(color = SakuinWhite.copy(alpha = 0.3f))
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Saldo Poin Anda:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = SakuinWhite
                )
                
                Text(
                    text = "$userPoints Points",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinGreen
                )
            }
        }
    }
}

@Composable
private fun QuotaPackageCard(
    quotaPackage: QuotaPackage,
    userPoints: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasEnoughPoints = userPoints >= quotaPackage.price
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = hasEnoughPoints) { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (hasEnoughPoints) SakuinWhite else SakuinLightGray
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = quotaPackage.title,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinDarkText
                    )
                    
                    if (quotaPackage.discount != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .background(
                                    color = Color(0xFFFF6B6B),
                                    shape = RoundedCornerShape(4.dp)
                                )
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = quotaPackage.discount,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = SakuinWhite
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(4.dp))
                
                Text(
                    text = quotaPackage.description,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = formatCurrency(quotaPackage.price),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinBlue
                )
            }
            
            Button(
                onClick = onClick,
                enabled = hasEnoughPoints,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen,
                    disabledContainerColor = Color.Gray
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = if (hasEnoughPoints) "Beli" else "Poin Kurang",
                    color = if (hasEnoughPoints) SakuinDarkText else SakuinWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun PurchaseConfirmationDialog(
    quotaPackage: QuotaPackage,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = "Konfirmasi Pembelian",
                fontWeight = FontWeight.Bold,
                color = SakuinDarkText
            )
        },
        text = {
            Column {
                Text(
                    text = "Anda akan membeli:",
                    fontSize = 14.sp,
                    color = SakuinDarkText
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Text(
                    text = quotaPackage.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinBlue
                )
                
                Text(
                    text = "${quotaPackage.quota} posting tambahan",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
                
                Spacer(modifier = Modifier.height(12.dp))
                
                Text(
                    text = "Harga: ${formatCurrency(quotaPackage.price)}",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen
                )
            ) {
                Text(
                    text = "Konfirmasi",
                    color = SakuinDarkText,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Batal",
                    color = Color.Gray
                )
            }
        },
        containerColor = SakuinWhite
    )
}

data class QuotaPackage(
    val quota: Int,
    val price: Long,
    val title: String,
    val description: String,
    val discount: String? = null
)

private fun formatCurrency(value: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
    return "${formatter.format(value)} Points"
}
