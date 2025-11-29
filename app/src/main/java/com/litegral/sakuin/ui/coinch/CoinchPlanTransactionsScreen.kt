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
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.CoinchTransaction
import com.litegral.sakuin.domain.model.CoinchTransactionStatus
import com.litegral.sakuin.domain.model.CoinchTransactionType
import com.litegral.sakuin.presentation.coinch.CoinchViewModel
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun CoinchPlanTransactionsScreen(
    planId: String,
    onBack: () -> Unit,
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    // Observe uiState to reactively update when plan status changes
    val uiState by viewModel.uiState.collectAsState()
    val plan = uiState.plans.find { it.id == planId }
    
    var transactions by remember { mutableStateOf<List<CoinchTransaction>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    
    LaunchedEffect(planId) {
        try {
            if (plan == null) {
                errorMessage = "Plan not found"
                isLoading = false
                return@LaunchedEffect
            }
            
            // Fetch all transactions for this plan
            viewModel.getPlanTransactions(planId).collect { allTransactions ->
                transactions = allTransactions
                    .filter { it.status == CoinchTransactionStatus.VERIFIED }
                    .sortedByDescending { it.createdAt.seconds }
                isLoading = false
            }
        } catch (e: Exception) {
            errorMessage = e.message ?: "Failed to load transactions"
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
            PlanTransactionsHeader(
                title = "Semua Transaksi",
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
                PlanTransactionsContent(
                    plan = plan!!,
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
private fun PlanTransactionsHeader(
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
private fun PlanTransactionsContent(
    plan: CoinchPlan,
    transactions: List<CoinchTransaction>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        
        // Plan card (same as in CoinchPlanDetailScreen)
        FirebaseSavingsGroupCard(
            plan = plan,
            cardIndex = 0,
            onClick = {} // Non-clickable in this screen
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Transaction count indicator
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Total ${transactions.size} transaksi",
                fontFamily = sfProRoundedFont,
                fontWeight = FontWeight.Medium,
                fontSize = 14.sp,
                color = Color(0xFF6B7280)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Transactions section
        if (transactions.isNotEmpty()) {
            TransactionsList(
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
private fun TransactionsList(
    plan: CoinchPlan,
    transactions: List<CoinchTransaction>
) {
    // Section title
    Text(
        text = "Riwayat Transaksi",
        fontFamily = plusJakartaSansFont,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp,
        color = Color.Black
    )
    
    Spacer(modifier = Modifier.height(12.dp))
    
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
            transactions.forEachIndexed { index, transaction ->
                TransactionItemWithUser(
                    transaction = transaction,
                    bankName = plan.bankName
                )
                
                if (index < transactions.size - 1) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0xFFEAEAEA))
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun TransactionItemWithUser(
    transaction: CoinchTransaction,
    bankName: String
) {
    var userFullName by remember { mutableStateOf<String?>(null) }
    var userProfilePicture by remember { mutableStateOf<String?>(null) }
    var isLoadingUser by remember { mutableStateOf(true) }
    
    // Fetch user details
    LaunchedEffect(transaction.username) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val snapshot = firestore.collection("users")
                .whereEqualTo("username", transaction.username)
                .limit(1)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                val userData = snapshot.documents[0].data
                userFullName = userData?.get("fullName") as? String
                userProfilePicture = userData?.get("profilePictureUrl") as? String
            }
            isLoadingUser = false
        } catch (e: Exception) {
            isLoadingUser = false
        }
    }
    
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
        
        // Transaction details with user info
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
            
            // User info row
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User avatar (small)
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFEDF0F4)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!userProfilePicture.isNullOrEmpty()) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(userProfilePicture)
                                .crossfade(true)
                                .build(),
                            contentDescription = "Profile Picture",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = (userFullName ?: transaction.username).firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            fontFamily = sfProRoundedFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = Color(0xFF1A1A1A)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(6.dp))
                
                Text(
                    text = "${userFullName ?: transaction.username} • ${bankName.ifEmpty { "Bank" }}",
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.sp,
                    color = Color(0xFFA2A2A2)
                )
            }
            
            Spacer(modifier = Modifier.height(2.dp))
            
            // Transaction date
            Text(
                text = formatTransactionDate(transaction.createdAt.seconds),
                fontFamily = sfProRoundedFont,
                fontWeight = FontWeight.Normal,
                fontSize = 10.sp,
                color = Color(0xFFBBBBBB)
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
            "+Rp${thousands}rb"
        }
        else -> "+Rp$amount"
    }
}

private fun formatTransactionDate(seconds: Long): String {
    val date = java.util.Date(seconds * 1000)
    val now = java.util.Date()
    val diffInMillis = now.time - date.time
    val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)
    
    return when {
        diffInDays == 0L -> {
            val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale("id", "ID"))
            "Hari ini, ${sdf.format(date)}"
        }
        diffInDays == 1L -> {
            val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale("id", "ID"))
            "Kemarin, ${sdf.format(date)}"
        }
        diffInDays < 7 -> {
            val sdf = java.text.SimpleDateFormat("EEEE, HH:mm", java.util.Locale("id", "ID"))
            sdf.format(date)
        }
        else -> {
            val sdf = java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale("id", "ID"))
            sdf.format(date)
        }
    }
}
