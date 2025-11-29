package com.litegral.sakuin.ui.coinch

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.litegral.sakuin.R
import kotlinx.coroutines.tasks.await
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.CoinchTransaction
import com.litegral.sakuin.domain.model.CoinchTransactionStatus
import com.litegral.sakuin.domain.model.CoinchTransactionType
import com.litegral.sakuin.presentation.coinch.CoinchViewModel
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun CoinchMemberDetailScreen(
    planId: String,
    username: String,
    onBack: () -> Unit,
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    // Observe uiState to reactively update when plan status changes
    val uiState by viewModel.uiState.collectAsState()
    val plan = uiState.plans.find { it.id == planId }
    
    var transactions by remember { mutableStateOf<List<CoinchTransaction>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var bankName by remember { mutableStateOf("") }
    
    LaunchedEffect(planId, username) {
        try {
            // Update bank name when plan changes
            bankName = plan?.bankName ?: ""
            
            if (plan == null) {
                errorMessage = "Plan not found"
                isLoading = false
                return@LaunchedEffect
            }
            
            // Fetch member transactions
            transactions = viewModel.getMemberTransactions(planId, username)
                .filter { it.status == CoinchTransactionStatus.VERIFIED }
                .sortedByDescending { it.createdAt.seconds }
            
            isLoading = false
        } catch (e: Exception) {
            errorMessage = e.message ?: "Failed to load member details"
            isLoading = false
        }
    }
    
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
            MemberDetailHeader(
                title = "Detail Transaksi",
                onBack = onBack
            )
            
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SakuinGreen)
                }
            } else if (plan != null) {
                MemberDetailContent(
                    plan = plan!!,
                    username = username,
                    transactions = transactions
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Data not found",
                        color = Color.Gray
                    )
                }
            }
        }
    }
}

@Composable
private fun MemberDetailHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(40.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFF1D3DA0),
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(8.dp))
        
        Text(
            text = title,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFF1D3DA0),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MemberDetailContent(
    plan: CoinchPlan,
    username: String,
    transactions: List<CoinchTransaction>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        
        // Member card with progress
        MemberProfileCard(
            plan = plan,
            username = username,
            transactions = transactions
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Transaction history section
        if (transactions.isNotEmpty()) {
            TransactionHistorySection(
                plan = plan,
                transactions = transactions
            )
        } else {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Belum ada transaksi",
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun MemberProfileCard(
    plan: CoinchPlan,
    username: String,
    transactions: List<CoinchTransaction>
) {
    // Fetch user profile data
    var fullName by remember { mutableStateOf(username) }
    var profilePictureUrl by remember { mutableStateOf<String?>(null) }
    var isLoadingUser by remember { mutableStateOf(true) }
    
    LaunchedEffect(username) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val snapshot = firestore.collection("users")
                .whereEqualTo("username", username)
                .limit(1)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                val userData = snapshot.documents[0].data
                fullName = userData?.get("fullName") as? String ?: username
                profilePictureUrl = userData?.get("profilePictureUrl") as? String
            }
            isLoadingUser = false
        } catch (e: Exception) {
            isLoadingUser = false
        }
    }
    
    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1D3DA0),
            Color(0xFFE54CCB)
        )
    )
    
    // Calculate current amount
    val currentAmount = transactions.sumOf { it.amount }
    val targetAmount = plan.monthlyContribution * plan.durationMonths
    val progress = if (targetAmount > 0) (currentAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f) else 0f
    
    // Calculate which month they're on based on completed payments
    val monthlyAmount = plan.monthlyContribution
    val completedMonths = if (monthlyAmount > 0) (currentAmount / monthlyAmount).toInt().coerceIn(0, plan.durationMonths) else 0
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
                .padding(horizontal = 11.dp, vertical = 14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar with profile picture
                Box(
                    modifier = Modifier
                        .size(41.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEDF0F4)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!profilePictureUrl.isNullOrEmpty()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(profilePictureUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            fontFamily = sfProRoundedFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Color(0xFF1A1A1A)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Name and username
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = fullName,
                        fontFamily = sfProRoundedFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                    Text(
                        text = username,
                        fontFamily = sfProRoundedFont,
                        fontWeight = FontWeight.Light,
                        fontSize = 10.sp,
                        color = Color(0xFFEAEAEA)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Monthly amount badge
                Box(
                    modifier = Modifier
                        .background(SakuinGreen, RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = formatMonthlyAmount(plan.monthlyContribution),
                        fontFamily = sfProRoundedFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.Black
                    )
                }
            }
            
            // Progress indicator at bottom
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomStart)
            ) {
                // Progress dots and lines
                Row(
                    modifier = Modifier.width((plan.durationMonths * 24 - 4).dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    repeat(plan.durationMonths) { index ->
                        val isActive = index < completedMonths
                        
                        // Dot
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .background(
                                    if (isActive) SakuinGreen else Color(0xFF1A1A1A),
                                    CircleShape
                                )
                        )
                        
                        // Line between dots (except after last dot)
                        if (index < plan.durationMonths - 1) {
                            Box(
                                modifier = Modifier
                                    .width(17.dp)
                                    .height(2.5.dp)
                                    .background(
                                        if (index < completedMonths - 1) SakuinGreen else Color(0xFF1A1A1A),
                                        RoundedCornerShape(1.dp)
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransactionHistorySection(
    plan: CoinchPlan,
    transactions: List<CoinchTransaction>
) {
    // White card container
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Title
            Text(
                text = "Detail Transaksi Tabungan",
                fontFamily = sfProRoundedFont,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.Black,
                modifier = Modifier.fillMaxWidth()
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFFEAEAEA))
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Transaction items
            transactions.forEach { transaction ->
                TransactionItem(
                    transaction = transaction,
                    bankName = plan.bankName
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun TransactionItem(
    transaction: CoinchTransaction,
    bankName: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Icon circle
        val iconColor = when (transaction.type) {
            CoinchTransactionType.DEPOSIT -> Color(0xFFE54CCB)
            CoinchTransactionType.INITIAL_TRANSFER -> Color(0xFFDD8100)
            CoinchTransactionType.WITHDRAWAL -> Color(0xFF1D3DA0)
        }
        
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(Color(0xFFEAEAEA), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            // Icon placeholder - you can add actual icons here
            Icon(
                painter = when (transaction.type) {
                    CoinchTransactionType.DEPOSIT -> androidx.compose.ui.res.painterResource(R.drawable.ic_add)
                    CoinchTransactionType.INITIAL_TRANSFER -> androidx.compose.ui.res.painterResource(R.drawable.ic_send)
                    CoinchTransactionType.WITHDRAWAL -> androidx.compose.ui.res.painterResource(R.drawable.ic_withdraw)
                },
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(24.dp)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Transaction details
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = getTransactionTitle(transaction),
                fontFamily = sfProRoundedFont,
                fontWeight = FontWeight.Medium,
                fontSize = 12.sp,
                color = Color(0xFF1D3DA0)
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = "${bankName.ifEmpty { "Bank" }} - ${transaction.username}",
                fontFamily = sfProRoundedFont,
                fontWeight = FontWeight.Normal,
                fontSize = 12.sp,
                color = Color(0xFFA2A2A2)
            )
        }
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Amount
        Text(
            text = formatAmount(transaction.amount),
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = SakuinGreen
        )
    }
}

private fun getTransactionTitle(transaction: CoinchTransaction): String {
    return when (transaction.type) {
        CoinchTransactionType.INITIAL_TRANSFER -> "Buka Tabungan"
        CoinchTransactionType.DEPOSIT -> {
            val monthNumber = transaction.description.filter { it.isDigit() }.toIntOrNull()
            if (monthNumber != null && monthNumber > 0) {
                "Bayar Tabungan Bulan $monthNumber"
            } else {
                "Bayar Tabungan"
            }
        }
        CoinchTransactionType.WITHDRAWAL -> "Pencairan Dana"
    }
}

private fun formatAmount(amount: Long): String {
    return when {
        amount >= 1_000_000 -> {
            val millions = amount / 1_000_000
            val hundreds = (amount % 1_000_000) / 100_000
            if (hundreds > 0) {
                "+Rp$millions.${hundreds}jt"
            } else {
                "+Rp${millions}jt"
            }
        }
        amount >= 1_000 -> {
            val thousands = amount / 1_000
            "+Rp${thousands}.000"
        }
        else -> "+Rp$amount"
    }
}

private fun formatMonthlyAmount(amount: Long): String {
    return when {
        amount >= 1_000_000 -> "${amount / 1_000_000}jt/bulan"
        amount >= 1_000 -> "${amount / 1_000}k/bulan"
        else -> "${amount}/bulan"
    }
}
