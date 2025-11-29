package com.litegral.sakuin.ui.coinch

import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.CoinchPlanStatus
import com.litegral.sakuin.presentation.coinch.CoinchUiEvent
import com.litegral.sakuin.presentation.coinch.CoinchViewModel
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

data class SavingsGroup(
    val id: String,
    val name: String,
    val accountNumber: String,
    val totalBalance: String,
    val savingsPeriod: String,
    val status: String,
    val members: List<Member>,
    val progress: Float,
    val isActive: Boolean
)

data class Member(
    val id: String,
    val name: String,
    val avatar: String? = null
)

@Composable
fun CoinchScreen(
    modifier: Modifier = Modifier,
    onNavigateToPlanCreation: () -> Unit = {},
    onNavigateToPlanDetail: (String) -> Unit = {},
    viewModel: CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
) {
    val uiState by viewModel.uiState.collectAsState()
    
    // Filter plans based on selected tab
    val displayedPlans = when (uiState.selectedTab) {
        0 -> viewModel.getActivePlans() // Active plans only
        1 -> viewModel.getCompletedPlans() // History (completed plans)
        else -> viewModel.getActivePlans()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1D3DA0))
    ) {
        // Purple circles with radial effects
        PurpleBackgroundCircles()
        
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Status bar space (match SpenseScreen)
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(47.dp)
            )
            // Header
            CoinchHeader(onAddClicked = onNavigateToPlanCreation)
            
            // Tab Navigation
            TabNavigation(
                selectedTab = uiState.selectedTab,
                onTabSelected = { viewModel.onEvent(CoinchUiEvent.SelectTab(it)) }
            )
            
            // Content
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color(0xFFCAEB78))
                }
            } else if (uiState.error != null) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = uiState.error ?: "An error occurred",
                            color = Color.White,
                            modifier = Modifier.padding(16.dp)
                        )
                        Button(
                            onClick = { viewModel.onEvent(CoinchUiEvent.RefreshPlans) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCAEB78))
                        ) {
                            Text("Retry", color = Color(0xFF1A1A1A))
                        }
                    }
                }
            } else if (displayedPlans.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (uiState.selectedTab == 1) "Belum ada riwayat" else "Belum ada tabungan",
                        color = Color.White,
                        fontSize = 16.sp
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(vertical = 20.dp)
                ) {
                    items(displayedPlans.size) { index ->
                        val plan = displayedPlans[index]
                        FirebaseSavingsGroupCard(
                            plan = plan,
                            cardIndex = index,
                            onClick = { onNavigateToPlanDetail(plan.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PurpleBackgroundCircles() {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Image 1 - Top left area (replaces first circle)
        Image(
            painter = painterResource(id = R.drawable.ellipse),
            contentDescription = null,
            modifier = Modifier
                .offset(x = (-200).dp, y = 202.dp)
                .size(380.dp)
                .blur(100.dp)
                .rotate(90f),
            contentScale = ContentScale.Crop
        )
        
        // Image 2 - Bottom left area (replaces second circle)
        Image(
            painter = painterResource(id = R.drawable.ellipse),
            contentDescription = null,
            modifier = Modifier
                .offset(x = (-150).dp, y = 764.dp)
                .size(380.dp)
                .blur(100.dp)
                .rotate(90f),
            contentScale = ContentScale.Crop
        )
        
        // Image 3 - Right side area (replaces third circle)
        Image(
            painter = painterResource(id = R.drawable.ellipse),
            contentDescription = null,
            modifier = Modifier
                .offset(x = 260.dp, y = 378.dp)
                .size(380.dp)
                .blur(100.dp)
                .rotate(-90f),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun CoinchHeader(
    onAddClicked: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo
            Icon(
                painter = painterResource(id = R.drawable.logo_sakuin_pocket),
                contentDescription = "Sakuin Logo",
                modifier = Modifier.size(65.dp, 69.dp),
                tint = Color.Unspecified
            )
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Text(
                text = "Coinch",
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
        
        FloatingActionButton(
            onClick = { onAddClicked() },
            containerColor = Color(0xFFCAEB78),
            contentColor = Color(0xFF1A1A1A),
            modifier = Modifier.size(33.dp),
            shape = CircleShape
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
fun TabNavigation(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
        TabButton(
            text = "Semua",
            isSelected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            modifier = Modifier.weight(1f)
        )
        
        TabButton(
            text = "Riwayat",
            isSelected = selectedTab == 1,
            onClick = { onTabSelected(1) },
            modifier = Modifier.weight(1f)
        )
        }
        
        // Connected underline: base inactive line with active segment overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color(0xFF898989))
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(3.dp)
                    .background(Color(0xFFCAEB78))
                    .align(if (selectedTab == 0) Alignment.CenterStart else Alignment.CenterEnd)
            )
        }
    }
}

@Composable
fun TabButton(
    text: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clickable { onClick() }
    ) {
        Text(
            text = text,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = if (isSelected) Color(0xFFCAEB78) else Color(0xFF898989),
            modifier = Modifier.padding(vertical = 15.dp)
        )
        
        Spacer(modifier = Modifier.height(3.dp))
    }
}

@Composable
fun FirebaseSavingsGroupCard(
    plan: CoinchPlan,
    cardIndex: Int,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {}
) {
    // Determine if using blue or green theme based on index (for active plans)
    val isBlueTheme = cardIndex % 2 == 0
    
    // Card background color based on status, with alternating colors for active plans
    val cardColor = when (plan.status) {
        CoinchPlanStatus.COMPLETED -> Color(0xFFE54CCB)
        CoinchPlanStatus.ACTIVE -> if (isBlueTheme) Color(0xFF1D3DA0) else Color(0xFFCAEB78)
        CoinchPlanStatus.CANCELLED -> Color(0xFF898989)
        CoinchPlanStatus.WITHDRAWN -> Color(0xFF9C27B0)
    }
    
    val borderColor = when (plan.status) {
        CoinchPlanStatus.COMPLETED -> Color(0xFFF197E1)
        CoinchPlanStatus.ACTIVE -> if (isBlueTheme) Color(0xFF95ABFE) else Color(0xFF1D3DA0)
        CoinchPlanStatus.CANCELLED -> Color(0xFF898989)
        CoinchPlanStatus.WITHDRAWN -> Color(0xFFCE93D8)
    }
    
    val statusText = when (plan.status) {
        CoinchPlanStatus.COMPLETED -> "Selesai"
        CoinchPlanStatus.ACTIVE -> "AKTIF"
        CoinchPlanStatus.CANCELLED -> "Dibatalkan"
        CoinchPlanStatus.WITHDRAWN -> "Dicairkan"
    }
    
    // Badge color and text color for active plans
    val badgeColor = when (plan.status) {
        CoinchPlanStatus.ACTIVE -> if (isBlueTheme) Color(0xFFCAEB78) else Color(0xFFE54CCB)
        else -> cardColor
    }
    
    val badgeTextColor = when (plan.status) {
        CoinchPlanStatus.ACTIVE -> if (isBlueTheme) Color(0xFF1A1A1A) else Color.White
        CoinchPlanStatus.COMPLETED -> Color.White
        else -> Color(0xFF1A1A1A)
    }
    
    // Text colors for active plans
    val primaryTextColor = when (plan.status) {
        CoinchPlanStatus.ACTIVE -> if (isBlueTheme) Color.White else Color(0xFF1A1A1A)
        else -> Color.White
    }
    
    val secondaryTextColor = when (plan.status) {
        CoinchPlanStatus.ACTIVE -> if (isBlueTheme) Color(0xFFEAEAEA) else Color(0xFF1A1A1A)
        else -> Color(0xFFEAEAEA)
    }
    
    val accentTextColor = when (plan.status) {
        CoinchPlanStatus.ACTIVE -> if (isBlueTheme) Color(0xFFCAEB78) else Color(0xFF1A1A1A)
        else -> Color(0xFFCAEB78)
    }
    
    val dividerColor = when (plan.status) {
        CoinchPlanStatus.ACTIVE -> if (isBlueTheme) Color(0xFF95ABFE) else Color(0xFF1D3DA0)
        else -> Color(0xFF95ABFE)
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            ),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor)
    ) {
        Column(
            modifier = Modifier.padding(17.dp)
        ) {
            // Header: Plan name on the left, status badge on the right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = plan.title,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = primaryTextColor
                    )
                    Text(
                        text = "No. Rekening: ${plan.accountNumber}",
                        fontSize = 10.sp,
                        color = secondaryTextColor,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(
                            badgeColor,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = statusText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeTextColor
                    )
                }
            }
            
            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
                    .padding(vertical = 8.dp)
            )
            
            // Content: Total saldo on the left, Masa Menabung on the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Total Saldo label + eye icon, amount below
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Saldo",
                            fontSize = 10.sp,
                            color = primaryTextColor
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier.size(12.dp)
                        ) {
                            // Eye icon placeholder
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatRupiah(plan.currentBalance),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentTextColor
                        )
                        Text(
                            text = " / ${formatRupiah(plan.goalAmount)}",
                            fontSize = 12.sp,
                            color = secondaryTextColor,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                }
                // Right: Masa Menabung
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Masa Menabung",
                        fontSize = 10.sp,
                        color = primaryTextColor
                    )
                    Text(
                        text = "${plan.durationMonths} Bulan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = accentTextColor
                    )
                }
            }
            
            // Progress bar with member avatars on the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProgressBar(
                    progress = plan.progress,
                    isBlueTheme = if (plan.status == CoinchPlanStatus.ACTIVE) isBlueTheme else true,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row {
                    plan.memberUsernames.take(5).forEachIndexed { index, username ->
                        MemberAvatarText(
                            name = username,
                            modifier = Modifier.offset(x = (-4 * index).dp)
                        )
                    }
                    if (plan.memberUsernames.size > 5) {
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .offset(x = (-4 * 5).dp)
                                .background(Color(0xFF1A1A1A), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "+${plan.memberUsernames.size - 5}",
                                fontSize = 6.sp,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

// Helper function to format Rupiah
private fun formatRupiah(amount: Long): String {
    val formatter = java.text.NumberFormat.getNumberInstance(java.util.Locale("id", "ID"))
    return "Rp${formatter.format(amount)}"
}

@Composable
fun MemberAvatarText(
    name: String,
    modifier: Modifier = Modifier
) {
    var profilePictureUrl by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    
    // Fetch profile picture for the member
    LaunchedEffect(name) {
        try {
            val firestore = FirebaseFirestore.getInstance()
            val snapshot = firestore.collection("users")
                .whereEqualTo("username", name)
                .limit(1)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                val userData = snapshot.documents[0].data
                profilePictureUrl = userData?.get("profilePictureUrl") as? String
            }
            isLoading = false
        } catch (e: Exception) {
            isLoading = false
        }
    }
    
    Box(
        modifier = modifier
            .size(15.dp)
            .clip(CircleShape)
            .background(Color(0xFFD9D9D9)),
        contentAlignment = Alignment.Center
    ) {
        if (!isLoading && !profilePictureUrl.isNullOrEmpty()) {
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
                text = name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                fontSize = 8.sp,
                color = Color(0xFF1A1A1A)
            )
        }
    }
}

@Composable
fun SavingsGroupCard(
    group: SavingsGroup,
    modifier: Modifier = Modifier
) {
    val cardColor = when {
        group.status == "Selesai" -> Color(0xFFE54CCB)
        group.isActive -> Color(0xFFCAEB78)
        else -> Color(0xFFCAEB78)
    }
    
    val borderColor = when {
        group.status == "Selesai" -> Color(0xFFF197E1)
        group.isActive -> Color(0xFF95ABFE)
        else -> Color(0xFFF0FFC6)
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(10.dp)
            ),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1D3DA0))
    ) {
        Column(
            modifier = Modifier.padding(17.dp)
        ) {
            // Header: Plan name on the left, status badge on the right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = group.name,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "No. Rekening: ${group.accountNumber}",
                        fontSize = 10.sp,
                        color = Color(0xFFEAEAEA),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(
                            cardColor,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = group.status,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (group.status == "Selesai") Color.White else Color(0xFF1A1A1A)
                    )
                }
            }
            
            // Divider
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF95ABFE))
                    .padding(vertical = 8.dp)
            )
            
            // Content: Total saldo on the left, Masa Menabung on the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Total Saldo label + eye icon, amount below
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Saldo",
                            fontSize = 12.sp,
                            color = Color(0xFFEAEAEA)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .background(Color(0xFFEAEAEA), CircleShape)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = "Rp",
                            fontSize = 14.sp,
                            color = Color.White
                        )
                        Text(
                            text = group.totalBalance,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                }
                // Right: Masa Menabung
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Masa Menabung",
                        fontSize = 10.sp,
                        color = Color.White
                    )
                    Text(
                        text = group.savingsPeriod,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFCAEB78)
                    )
                }
            }
            
            // Progress bar with member avatars on the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ProgressBar(
                    progress = group.progress,
                    modifier = Modifier
                        .weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row {
                    group.members.take(5).forEach { member ->
                        MemberAvatar(
                            member = member,
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }
                    if (group.members.size > 5) {
                        Box(
                            modifier = Modifier
                                .size(15.dp)
                                .background(
                                    Color(0xFF1D3DA0),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${group.members.size - 5}+",
                                fontSize = 7.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemberAvatar(
    member: Member,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(15.dp)
            .background(
                Color(0xFFD9D9D9),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        // Avatar placeholder - in real app, you'd load actual images
        Text(
            text = member.name.first().toString(),
            fontSize = 8.sp,
            color = Color(0xFF1A1A1A)
        )
    }
}

@Composable
fun ProgressBar(
    progress: Float,
    isBlueTheme: Boolean = true,
    modifier: Modifier = Modifier
) {
    val activeColor = if (isBlueTheme) Color(0xFFCAEB78) else Color(0xFF1D3DA0)
    val inactiveColor = if (isBlueTheme) Color(0xFF1A1A1A) else Color(0xFF95ABFE)
    
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Progress dots
        repeat(6) { index ->
            val isActive = (index / 5f) <= progress
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(
                        if (isActive) activeColor else inactiveColor,
                        CircleShape
                    )
            )
            
            if (index < 5) {
                Box(
                    modifier = Modifier
                        .width(32.dp)
                        .height(3.dp)
                        .background(
                            if ((index + 1) / 5f <= progress) activeColor else inactiveColor
                        )
                )
            }
        }
    }
}
