package com.litegral.sakuin.ui.coinch

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.CoinchPlan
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
fun CoinchWithdrawVoteScreen(
    planId: String,
    onBack: () -> Unit,
    onWithdrawNow: () -> Unit = {},
    onCancel: () -> Unit = {},
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    var plan by remember { mutableStateOf<CoinchPlan?>(null) }
    var voteSession by remember { mutableStateOf<com.litegral.sakuin.domain.model.VoteSession?>(null) }
    var voteStats by remember { mutableStateOf<com.litegral.sakuin.domain.model.VoteStats?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var hasVoted by remember { mutableStateOf(false) }
    var userVote by remember { mutableStateOf<Boolean?>(null) }
    var timeRemaining by remember { mutableStateOf<Triple<Int, Int, Int>>(Triple(0, 0, 0)) }
    
    // Load plan and vote session
    LaunchedEffect(planId) {
        try {
            plan = viewModel.getPlanById(planId)
            
            if (plan == null) {
                errorMessage = "Plan not found"
                isLoading = false
                return@LaunchedEffect
            }
            
            // Get or create vote session
            voteSession = viewModel.getOrCreateVoteSession(planId)
            
            if (voteSession == null) {
                errorMessage = "Failed to create vote session"
                isLoading = false
                return@LaunchedEffect
            }
            
            // Check if user has voted
            hasVoted = viewModel.hasCurrentUserVoted(voteSession!!.id)
            if (hasVoted) {
                userVote = viewModel.getCurrentUserVote(voteSession!!.id)
            }
            
            isLoading = false
        } catch (e: Exception) {
            errorMessage = e.message ?: "An error occurred"
            isLoading = false
        }
    }
    
    // Listen to vote stats in real-time
    LaunchedEffect(voteSession) {
        if (voteSession != null && plan != null) {
            viewModel.coinchRepository.getVoteStats(
                voteSession!!.id,
                plan!!.memberUsernames.size
            ).collect { stats ->
                voteStats = stats
            }
        }
    }
    
    // Countdown timer
    LaunchedEffect(voteSession) {
        if (voteSession == null) return@LaunchedEffect
        
        while (true) {
            val now = System.currentTimeMillis()
            val endTime = voteSession!!.endTime.toDate().time
            val diff = endTime - now
            
            if (diff <= 0) {
                timeRemaining = Triple(0, 0, 0)
                break
            }
            
            val hours = (diff / (1000 * 60 * 60)).toInt()
            val minutes = ((diff % (1000 * 60 * 60)) / (1000 * 60)).toInt()
            val seconds = ((diff % (1000 * 60)) / 1000).toInt()
            
            timeRemaining = Triple(hours, minutes, seconds)
            kotlinx.coroutines.delay(1000)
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
            WithdrawVoteHeader(
                title = "Cairkan Tabungan",
                onBack = onBack
            )
            
            if (isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SakuinGreen)
                }
            } else if (plan != null && voteSession != null) {
                WithdrawVoteContent(
                    plan = plan!!,
                    voteSession = voteSession!!,
                    voteStats = voteStats,
                    hasVoted = hasVoted,
                    userVote = userVote,
                    timeRemaining = timeRemaining,
                    onVote = { vote ->
                        viewModel.submitVote(
                            voteSessionId = voteSession!!.id,
                            planId = planId,
                            vote = vote,
                            onSuccess = {
                                hasVoted = true
                                userVote = vote
                            },
                            onError = { error ->
                                errorMessage = error
                            }
                        )
                    },
                    onWithdrawNow = {
                        // Mark plan as withdrawn before navigating to withdraw screen
                        viewModel.markPlanAsWithdrawn(
                            planId = planId,
                            onSuccess = { onWithdrawNow() },
                            onError = { error ->
                                // TODO: Show error to user
                                // For now, still navigate to withdraw
                                onWithdrawNow()
                            }
                        )
                    },
                    onCancel = {
                        viewModel.cancelVoteSession(
                            voteSessionId = voteSession!!.id,
                            onSuccess = onCancel,
                            onError = { error ->
                                errorMessage = error
                                onCancel()
                            }
                        )
                    }
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = errorMessage ?: "Failed to load voting screen",
                            color = Color(0xFF1A1A1A)
                        )
                        Button(onClick = onBack) {
                            Text("Go Back")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WithdrawVoteHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFF141B34),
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
private fun WithdrawVoteContent(
    plan: CoinchPlan,
    voteSession: com.litegral.sakuin.domain.model.VoteSession,
    voteStats: com.litegral.sakuin.domain.model.VoteStats?,
    hasVoted: Boolean,
    userVote: Boolean?,
    timeRemaining: Triple<Int, Int, Int>,
    onVote: (Boolean) -> Unit,
    onWithdrawNow: () -> Unit,
    onCancel: () -> Unit
) {
    val stats = voteStats ?: com.litegral.sakuin.domain.model.VoteStats()
    val canWithdraw = stats.allMembersVoted && stats.majorityAgrees
    
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        
        // 1. Countdown timer
        VoteCountdown(
            hoursLeft = timeRemaining.first,
            minutesLeft = timeRemaining.second,
            secondsLeft = timeRemaining.third
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 2. Question text (confirmation text)
        Text(
            text = "Apakah kamu setuju ingin cairkan tabungan sebelum waktunya?",
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFFE54CCB),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 3. Plan card (reuse from CoinchScreen)
        FirebaseSavingsGroupCard(
            plan = plan,
            cardIndex = 0,
            onClick = {}
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 4. Vote buttons (Setuju/Tolak)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VoteButton(
                text = "Setuju",
                isSelected = userVote == true,
                enabled = !hasVoted,
                onClick = { onVote(true) },
                modifier = Modifier.weight(1f)
            )
            
            VoteButton(
                text = "Tolak",
                isSelected = userVote == false,
                enabled = !hasVoted,
                onClick = { onVote(false) },
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // 5. Vote results section
        Text(
            text = "Hasil Voting",
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = Color(0xFF1A1A1A)
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // Vote progress bars - Use real stats
        VoteProgressBar(
            label = "Setuju",
            percentage = stats.agreePercentage,
            color = SakuinGreen,
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(12.dp))
        
        VoteProgressBar(
            label = "Tolak",
            percentage = stats.disagreePercentage,
            color = Color(0xFFFDA5A5).copy(alpha = 0.65f),
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Vote count - Use real data
        Text(
            text = "${stats.votedCount}/${stats.totalMembers} telah voting",
            fontFamily = sfProRoundedFont,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            color = Color(0xFF8A8A8A)
        )
        
        Spacer(modifier = Modifier.height(32.dp))
        
        // 6. Cairkan Sekarang button - Enable when all voted and majority agrees
        Button(
            onClick = onWithdrawNow,
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (canWithdraw) SakuinGreen else Color(0xFFD9D9D9),
                disabledContainerColor = Color(0xFFD9D9D9)
            ),
            shape = RoundedCornerShape(10.dp),
            enabled = canWithdraw
        ) {
            Text(
                text = "Cairkan Sekarang",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (canWithdraw) Color(0xFF1A1A1A) else Color(0xFF8A8A8A)
            )
        }
        
        Spacer(modifier = Modifier.height(12.dp))
        
        // 7. Batalkan button
        Button(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(39.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFDC1D1D).copy(alpha = 0.9f)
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
private fun VoteCountdown(
    hoursLeft: Int,
    minutesLeft: Int,
    secondsLeft: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .background(
                    Color(0xFFCAEB78),
                    RoundedCornerShape(10.dp)
                )
                .padding(horizontal = 9.dp, vertical = 3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "VOTE HINGGA",
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color(0xFFDC1D1D).copy(alpha = 0.9f)
                )
                Text(
                    text = String.format("%02d : %02d : %02d", hoursLeft, minutesLeft, secondsLeft),
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    color = Color(0xFF1D3DA0)
                )
            }
        }
    }
}

@Composable
private fun VoteButton(
    text: String,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(43.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isSelected) SakuinGreen else Color(0xFFD9D9D9),
            disabledContainerColor = if (isSelected) SakuinGreen else Color(0xFFD9D9D9)
        ),
        shape = RoundedCornerShape(10.dp),
        enabled = enabled
    ) {
        Text(
            text = text,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            color = if (isSelected) Color(0xFF1A1A1A) else Color(0xFF1E1E1E)
        )
    }
}

@Composable
private fun VoteProgressBar(
    label: String,
    percentage: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        // Progress bar container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
                .border(
                    width = 1.dp,
                    color = Color(0xFFEAEAEA),
                    shape = RoundedCornerShape(10.dp)
                )
        ) {
            // Filled progress
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(percentage / 100f)
                    .background(
                        color,
                        RoundedCornerShape(10.dp)
                    )
            )
            
            // Label and percentage text
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 13.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = label,
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.Medium,
                    fontSize = 20.sp,
                    color = Color(0xFF1D3DA0)
                )
                Text(
                    text = "$percentage%",
                    fontFamily = sfProRoundedFont,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = Color(0xFF1D3DA0)
                )
            }
        }
    }
}
