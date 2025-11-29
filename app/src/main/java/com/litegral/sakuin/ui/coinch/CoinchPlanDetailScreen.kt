package com.litegral.sakuin.ui.coinch

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.CoinchPlanStatus
import com.litegral.sakuin.presentation.coinch.CoinchViewModel
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import com.litegral.sakuin.domain.repository.UserRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.tasks.await

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

// Data class to hold member display information
data class MemberDisplayInfo(
    val username: String,
    val fullName: String,
    val profilePictureUrl: String?
)

@Composable
fun CoinchPlanDetailScreen(
    planId: String,
    onBack: () -> Unit,
    onPaySavings: () -> Unit = {},
    onWithdraw: () -> Unit = {},
    onNavigateToMemberDetail: (String, String) -> Unit = { _, _ -> },
    onNavigateToPlanTransactions: (String) -> Unit = {},
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    // Observe uiState to reactively update when plan status changes
    val uiState by viewModel.uiState.collectAsState()
    val plan = uiState.plans.find { it.id == planId }
    val isLoading = uiState.isLoading
    val errorMessage = if (plan == null && !isLoading) "Plan not found" else uiState.error
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Background circles removed for white background
        
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Status bar space
            Spacer(modifier = Modifier.height(47.dp))
            
            // Header
            PlanDetailHeader(
                title = "Isi Tabungan",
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
                PlanDetailContent(
                    plan = plan!!,
                    onPaySavings = onPaySavings,
                    onWithdraw = onWithdraw,
                    onNavigateToMemberDetail = onNavigateToMemberDetail,
                    onNavigateToPlanTransactions = onNavigateToPlanTransactions
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Plan not found",
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun PlanDetailHeader(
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
private fun PlanDetailContent(
    plan: CoinchPlan,
    onPaySavings: () -> Unit,
    onWithdraw: () -> Unit,
    onNavigateToMemberDetail: (String, String) -> Unit,
    onNavigateToPlanTransactions: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        
        // 1. Reuse the same card from CoinchScreen - clickable to view all plan transactions
        FirebaseSavingsGroupCard(
            plan = plan,
            cardIndex = 0,
            onClick = { onNavigateToPlanTransactions(plan.id) }
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 2. Payment Status button - shows different text based on plan status
        val isCompleted = plan.status == CoinchPlanStatus.COMPLETED
        
        Button(
            onClick = onPaySavings,
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCompleted) Color(0xFFE54CCB) else SakuinGreen,
                disabledContainerColor = Color(0xFFE54CCB)
            ),
            shape = RoundedCornerShape(10.dp),
            enabled = !isCompleted  // Disable button when completed
        ) {
            Text(
                text = if (isCompleted) "Masa Menabung Selesai" else "Bayar Tabungan Disini!",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (isCompleted) Color.White else Color.Black
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 3. Cairkan Tabungan button
        // Active style for COMPLETED plans, early withdrawal (with voting) for ACTIVE plans
        // Disable for WITHDRAWN plans
        val isWithdrawn = plan.status == CoinchPlanStatus.WITHDRAWN
        val canWithdraw = (plan.status == CoinchPlanStatus.ACTIVE || plan.status == CoinchPlanStatus.COMPLETED) && !isWithdrawn
        
        Button(
            onClick = onWithdraw,
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isCompleted && !isWithdrawn) SakuinGreen else Color(0x17000000),
                disabledContainerColor = Color(0x0A000000)
            ),
            shape = RoundedCornerShape(10.dp),
            enabled = canWithdraw
        ) {
            Text(
                text = if (isWithdrawn) "Sudah Dicairkan" else "Cairkan Tabungan",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (isCompleted && !isWithdrawn) Color.Black else if (canWithdraw) Color(0xFF8A8A8A) else Color(0xFFBBBBBB)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 4. Divider line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFF95ABFE))
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // 5. Progress Keuangan section
        Text(
            text = "Progress Keuangan",
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color.Black
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Member List with progress
        MemberList(
            plan = plan,
            members = plan.memberUsernames,
            monthlyAmount = plan.monthlyContribution,
            totalMonths = plan.durationMonths,
            onNavigateToMemberDetail = onNavigateToMemberDetail
        )
        
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun MemberList(
    plan: CoinchPlan,
    members: List<String>,
    monthlyAmount: Long,
    totalMonths: Int,
    onNavigateToMemberDetail: (String, String) -> Unit
) {
    // Fetch all member display info
    var memberDisplayInfoList by remember { mutableStateOf<List<MemberDisplayInfo>>(emptyList()) }
    var isLoadingMembers by remember { mutableStateOf(true) }
    
    LaunchedEffect(members) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val userRepository: UserRepository = com.litegral.sakuin.data.repository.UserRepositoryImpl(firestore)
            
            // Fetch all members in parallel
            memberDisplayInfoList = members.map { username ->
                async {
                    try {
                        // Query Firestore by username
                        val snapshot = firestore.collection("users")
                            .whereEqualTo("username", username)
                            .limit(1)
                            .get()
                            .await()
                        
                        if (!snapshot.isEmpty) {
                            val userData = snapshot.documents[0].data
                            MemberDisplayInfo(
                                username = username,
                                fullName = userData?.get("fullName") as? String ?: username,
                                profilePictureUrl = userData?.get("profilePictureUrl") as? String
                            )
                        } else {
                            MemberDisplayInfo(username, username, null)
                        }
                    } catch (e: Exception) {
                        MemberDisplayInfo(username, username, null)
                    }
                }
            }.awaitAll()
            isLoadingMembers = false
        } catch (e: Exception) {
            // If fetching fails, use usernames as fallback
            memberDisplayInfoList = members.map { MemberDisplayInfo(it, it, null) }
            isLoadingMembers = false
        }
    }
    
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (isLoadingMembers) {
            // Show loading skeletons
            members.forEach { username ->
                MemberItemSkeleton(username = username)
            }
        } else {
            memberDisplayInfoList.forEach { memberInfo ->
                MemberItemWithProgress(
                    plan = plan,
                    memberInfo = memberInfo,
                    monthlyAmount = monthlyAmount,
                    totalMonths = totalMonths,
                    onNavigateToMemberDetail = onNavigateToMemberDetail
                )
            }
        }
    }
}

@Composable
private fun MemberItemWithProgress(
    plan: CoinchPlan,
    memberInfo: MemberDisplayInfo,
    monthlyAmount: Long,
    totalMonths: Int,
    onNavigateToMemberDetail: (String, String) -> Unit,
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    var currentAmount by remember { mutableStateOf(0L) }
    var isLoading by remember { mutableStateOf(true) }
    
    // Fetch actual transaction data from Firebase
    LaunchedEffect(plan.id, memberInfo.username) {
        try {
            val transactions = viewModel.getMemberTransactions(plan.id, memberInfo.username)
            // Sum all verified transaction amounts
            currentAmount = transactions.sumOf { it.amount }
            isLoading = false
        } catch (e: Exception) {
            // If fetch fails, default to 0
            currentAmount = 0L
            isLoading = false
        }
    }
    
    // Calculate target amount (total they need to save)
    val targetAmount = monthlyAmount * totalMonths
    
    if (isLoading) {
        // Show loading state
        MemberItemSkeleton(username = memberInfo.fullName)
    } else {
        MemberItem(
            memberInfo = memberInfo,
            targetAmount = targetAmount,
            currentAmount = currentAmount,
            onClick = {
                onNavigateToMemberDetail(plan.id, memberInfo.username)
            }
        )
    }
}

@Composable
private fun MemberItem(
    memberInfo: MemberDisplayInfo,
    targetAmount: Long,
    currentAmount: Long,
    onClick: () -> Unit = {}
) {
    val gradientBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFF1D3DA0),
            Color(0xFFE54CCB)
        )
    )
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(gradientBrush)
                .padding(11.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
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
                        if (!memberInfo.profilePictureUrl.isNullOrEmpty()) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(memberInfo.profilePictureUrl)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Profile Picture",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Text(
                                text = memberInfo.fullName.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                fontFamily = sfProRoundedFont,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color(0xFF1A1A1A)
                            )
                        }
                    }
                    
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Column {
                        Text(
                            text = memberInfo.fullName,
                            fontFamily = sfProRoundedFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = "${memberInfo.username}",
                            fontFamily = sfProRoundedFont,
                            fontWeight = FontWeight.Light,
                            fontSize = 10.sp,
                            color = Color(0xFFEAEAEA)
                        )
                    }
                }
                
                // Progress section
                Column(
                    horizontalAlignment = Alignment.End,
                    modifier = Modifier.weight(1f).padding(start = 8.dp)
                ) {
                    // Progress bar with line
                    Column(
                        horizontalAlignment = Alignment.End
                    ) {
                        // Current amount text
                        Text(
                            text = formatRupiah(currentAmount),
                            fontFamily = sfProRoundedFont,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = SakuinGreen
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        // Line progress bar
                        MemberLineProgressBar(
                            currentAmount = currentAmount,
                            targetAmount = targetAmount
                        )
                        
                        Spacer(modifier = Modifier.height(4.dp))
                        
                        // Target amount text
                        Text(
                            text = formatRupiah(targetAmount),
                            fontFamily = sfProRoundedFont,
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.sp,
                            color = Color(0xFFEAEAEA)
                        )
                    }
                }
                
                Spacer(modifier = Modifier.width(8.dp))
                
                // Arrow icon
                Icon(
                    painter = painterResource(id = R.drawable.ic_chevron_right),
                    contentDescription = "Details",
                    tint = SakuinBlue,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

// Helper functions
private fun formatShortAmount(amount: Long): String {
    return when {
        amount >= 1_000_000 -> String.format("%.0fjt", amount / 1_000_000.0)
        amount >= 1_000 -> String.format("%dk", amount / 1_000)
        else -> amount.toString()
    }
}

@Composable
private fun MemberLineProgressBar(
    currentAmount: Long,
    targetAmount: Long
) {
    // Calculate progress as a ratio
    val progress = if (targetAmount > 0) (currentAmount.toFloat() / targetAmount.toFloat()).coerceIn(0f, 1f) else 0f
    
    // Calculate how many dots should be filled based on 6 total dots
    val filledDots = (progress * 6).toInt().coerceIn(0, 6)
    
    Row(
        modifier = Modifier.width(120.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(6) { index ->
            val isActive = index < filledDots
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .background(
                        if (isActive) SakuinGreen else Color(0xFF1A1A1A),
                        CircleShape
                    )
            )
            
            if (index < 5) {
                Box(
                    modifier = Modifier
                        .width(18.dp)
                        .height(2.dp)
                        .background(
                            if (index < filledDots - 1) SakuinGreen else Color(0xFF1A1A1A)
                        )
                )
            }
        }
    }
}

// Helper function to format rupiah
private fun formatRupiah(amount: Long): String {
    return when {
        amount >= 1_000_000 -> String.format("Rp%.1fJt", amount / 1_000_000.0)
        amount >= 1_000 -> String.format("Rp%dRb", amount / 1_000)
        else -> "Rp$amount"
    }
}

@Composable
private fun MemberItemSkeleton(username: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Profile image placeholder
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(Color(0xFFE8E8E8))
        )
        
        Spacer(modifier = Modifier.width(12.dp))
        
        // Username and progress placeholder
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = username,
                fontSize = 14.sp,
                color = Color.Black,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(6.dp))
            
            // Loading indicator for progress bar
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(8.dp)
                    .background(Color(0xFFE8E8E8), RoundedCornerShape(4.dp))
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Loading text placeholder
            Box(
                modifier = Modifier
                    .width(80.dp)
                    .height(12.dp)
                    .background(Color(0xFFE8E8E8), RoundedCornerShape(2.dp))
            )
        }
    }
}
