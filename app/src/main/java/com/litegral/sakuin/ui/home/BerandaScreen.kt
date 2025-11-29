package com.litegral.sakuin.ui.home

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.presentation.home.HomeUiEvent
import com.litegral.sakuin.presentation.home.HomeViewModel
import com.litegral.sakuin.ui.theme.*
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.*

@Composable
fun BerandaScreen(
    modifier: Modifier = Modifier,
    onArticleClick: (String) -> Unit = {},
    onPlanClick: (String) -> Unit = {},
    onNotificationClick: () -> Unit = {},
    onBuyQuotaClick: () -> Unit = {},
    viewModel: HomeViewModel = viewModel(factory = ViewModelFactory.createHomeViewModel())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.onEvent(HomeUiEvent.LoadData)
    }
    
    if (uiState.isLoading && uiState.user == null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SakuinBlue)
        }
        return
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Status bar space
            item {
                Spacer(modifier = Modifier.height(47.dp))
            }
            
            // Profile Header
            item {
                HomeHeader(
                    userName = uiState.user?.fullName ?: "User",
                    profilePictureUrl = uiState.user?.profilePictureUrl,
                    points = uiState.points,
                    unreadNotificationCount = uiState.unreadNotificationCount,
                    onNotificationClick = onNotificationClick
                )
            }
            
            // Calendar Bar
            item {
                CalendarBar(
                    selectedDate = uiState.selectedDate,
                    onDateSelected = { date ->
                        viewModel.onEvent(HomeUiEvent.SelectDate(date))
                    }
                )
            }
            
            // Active Coinch Plans Section
            item {
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = "Tabungan Aktif",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
            
            if (uiState.activePlans.isNotEmpty()) {
                items(uiState.activePlans.size) { index ->
                    val plan = uiState.activePlans[index]
                    CoinchPlanCard(
                        plan = plan,
                        cardIndex = index,
                        onClick = { onPlanClick(plan.id) },
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                    )
                }
            } else {
                // Empty state when no active plans
                item {
                    EmptyCoinchPlansCard(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 9.dp)
                    )
                }
            }
            
            // Buy Spense Quota Button
            item {
                Spacer(modifier = Modifier.height(20.dp))
                BuySpenseQuotaButton(
                    onClick = onBuyQuotaClick,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
            
            // Rewards Section
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "Hadiah untukmu!",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            item {
                LazyRow(
                    modifier = Modifier.padding(start = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(end = 20.dp)
                ) {
                    items(uiState.rewards.size) { index ->
                        val reward = uiState.rewards[index]
                        RewardCard(
                            title = reward.title,
                            discount = reward.discount
                        )
                    }
                }
            }
            
            // Articles Section
            item {
                Spacer(modifier = Modifier.height(32.dp))
                Text(
                    text = "Berita Terkini",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            // Articles Grid
            item {
                val articles = uiState.articles
                if (articles.isNotEmpty()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        articles.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowItems.forEachIndexed { index, article ->
                                    val backgroundColor = when (index % 4) {
                                        0 -> Color(0xFF4A90E2)
                                        1 -> Color(0xFF7ED321)
                                        2 -> Color(0xFFF5A623)
                                        3 -> Color(0xFFE74C3C)
                                        else -> Color(0xFF4A90E2)
                                    }
                                    
                                    ArticleCard(
                                        article = article,
                                        backgroundColor = backgroundColor,
                                        onClick = { onArticleClick(article.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Tidak ada artikel tersedia",
                        color = Color.Gray,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }
            }
            
            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
private fun HomeHeader(
    userName: String,
    profilePictureUrl: String?,
    points: Int,
    unreadNotificationCount: Int,
    onNotificationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Profile Picture
            Box(
                modifier = Modifier
                    .size(47.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEDF0F4))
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
                        text = "👤",
                        fontSize = 24.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
            
            // User name and points
            Column {
                Text(
                    text = userName,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText
                )
                
                // Points section
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            Color(0xFFCAEB78),
                            RoundedCornerShape(10.dp)
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    // Star icon
                    Canvas(
                        modifier = Modifier.size(17.dp)
                    ) {
                        drawStar(
                            center = center,
                            radius = size.minDimension / 2f,
                            color = Color(0xFFF197E1)
                        )
                    }
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = points.toString(),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D3DA0)
                    )
                    
                    Spacer(modifier = Modifier.width(4.dp))
                    
                    Text(
                        text = "Poin",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF95ABFE)
                    )
                }
            }
        }
        
        // Notification Icon with Badge
        Box(
            modifier = Modifier
                .size(24.dp)
                .clickable { onNotificationClick() }
        ) {
            Icon(
                painter = painterResource(id = R.drawable.notif),
                contentDescription = "Notifications",
                tint = SakuinBlue,
                modifier = Modifier.fillMaxSize()
            )
            
            // Notification badge
            if (unreadNotificationCount > 0) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .align(Alignment.TopEnd)
                        .offset(x = 6.dp, y = (-6).dp)
                        .background(Color.Red, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (unreadNotificationCount > 9) "9+" else unreadNotificationCount.toString(),
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarBar(
    selectedDate: Int,
    onDateSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Get current date and generate 7-day window (3 days before, today, 3 days after)
    val today = remember { LocalDate.now() }
    val indonesianLocale = remember { Locale.forLanguageTag("id-ID") }
    val dates = remember(today) {
        (-3..3).map { offset ->
            val date = today.plusDays(offset.toLong())
            CalendarDate(
                day = date.dayOfMonth,
                dayName = date.format(DateTimeFormatter.ofPattern("EEE", indonesianLocale)),
                fullDate = date
            )
        }
    }
    
    LazyRow(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        contentPadding = PaddingValues(horizontal = 12.dp)
    ) {
        items(dates.size) { index ->
            val date = dates[index]
            CalendarDateItem(
                date = date.day,
                dayName = date.dayName,
                isSelected = date.day == selectedDate,
                isToday = date.fullDate == today,
                isFutureDate = date.fullDate.isAfter(today),
                onClick = { onDateSelected(date.day) },
                modifier = Modifier.widthIn(min = 40.dp, max = 60.dp)
            )
        }
    }
}

@Composable
private fun CalendarDateItem(
    date: Int,
    dayName: String,
    isSelected: Boolean,
    isToday: Boolean,
    isFutureDate: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = when {
        isSelected -> SakuinDarkText
        isFutureDate -> Color(0xFFEAEAEA) // Gray for future dates
        else -> SakuinGreen
    }
    val textColor = when {
        isSelected -> Color.White
        isFutureDate -> Color(0xFF8A8A8A) // Lighter gray text for future dates
        else -> SakuinDarkText
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 60.dp, max = 80.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(backgroundColor)
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = date.toString(),
            fontSize = 14.sp,
            fontWeight = if (isToday) FontWeight.ExtraBold else FontWeight.Bold,
            color = textColor
        )
        Text(
            text = dayName,
            fontSize = 12.sp,
            fontWeight = FontWeight.Normal,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        // Add a small dot indicator for today
        if (isToday && !isSelected) {
            Spacer(modifier = Modifier.height(2.dp))
            Box(
                modifier = Modifier
                    .size(4.dp)
                    .background(SakuinDarkText, CircleShape)
            )
        }
    }
}

@Composable
private fun CoinchPlanCard(
    plan: CoinchPlan,
    cardIndex: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Alternate between blue and green theme based on card index
    val isBlueTheme = cardIndex % 2 == 0
    val cardColor = if (isBlueTheme) Color(0xFF1D3DA0) else Color(0xFFCAEB78)
    val borderColor = if (isBlueTheme) Color(0xFF95ABFE) else Color(0xFF1D3DA0)
    val textColor = if (isBlueTheme) Color.White else SakuinDarkText
    val badgeColor = if (isBlueTheme) Color(0xFFCAEB78) else Color(0xFFE54CCB)
    val badgeTextColor = if (isBlueTheme) SakuinDarkText else Color.White
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = cardColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                        color = textColor
                    )
                    Text(
                        text = "No. Rekening: ${plan.accountNumber}",
                        fontSize = 10.sp,
                        color = if (isBlueTheme) Color(0xFFEAEAEA) else SakuinDarkText,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Box(
                    modifier = Modifier
                        .background(badgeColor, RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "AKTIF",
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
                    .padding(vertical = 8.dp)
                    .height(1.dp)
                    .background(borderColor)
            )
            
            // Content: Total saldo on the left, Masa Menabung on the right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Left: Total Saldo
                Column {
                    Text(
                        text = "Total Saldo",
                        fontSize = 10.sp,
                        color = textColor
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatRupiah(plan.currentBalance),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isBlueTheme) Color(0xFFCAEB78) else SakuinDarkText
                        )
                        Text(
                            text = " / ${formatRupiah(plan.goalAmount)}",
                            fontSize = 12.sp,
                            color = if (isBlueTheme) Color(0xFFEAEAEA) else SakuinDarkText,
                            modifier = Modifier.padding(bottom = 1.dp)
                        )
                    }
                }
                // Right: Masa Menabung
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Masa Menabung",
                        fontSize = 10.sp,
                        color = textColor
                    )
                    Text(
                        text = "${plan.durationMonths} Bulan",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isBlueTheme) Color(0xFFCAEB78) else SakuinDarkText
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
                    isBlueTheme = isBlueTheme,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Row {
                    plan.memberUsernames.take(5).forEachIndexed { index, username ->
                        MemberAvatarText(
                            name = username,
                            profilePictureUrl = plan.memberProfilePictures[username],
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

@Composable
private fun ProgressBar(
    progress: Float,
    isBlueTheme: Boolean,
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

@Composable
private fun MemberAvatarText(
    name: String,
    profilePictureUrl: String? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(15.dp)
            .clip(CircleShape)
            .background(
                Color(0xFFD9D9D9),
                CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        if (!profilePictureUrl.isNullOrEmpty()) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(profilePictureUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = "Profile Picture of $name",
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
private fun EmptyCoinchPlansCard(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon or illustration
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color(0xFFE8E8E8), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "💰",
                    fontSize = 40.sp
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Belum Ada Tabungan",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = SakuinDarkText,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Text(
                text = "Mulai nabung bareng teman dan keluarga dengan Coinch!",
                fontSize = 14.sp,
                color = Color(0xFF8A8A8A),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Call to action hint
            Box(
                modifier = Modifier
                    .background(
                        Color(0xFFCAEB78).copy(alpha = 0.3f),
                        RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "💡",
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Kunjungi halaman Coinch untuk membuat rencana tabungan pertamamu",
                        fontSize = 12.sp,
                        color = SakuinDarkText,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun BuySpenseQuotaButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(55.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF197E1))
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Beli Kuota Spense Disini!",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = SakuinDarkText,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun RewardCard(
    title: String,
    discount: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(140.dp)
            .height(110.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SakuinBlue)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinLightGray,
                    textAlign = TextAlign.Center,
                    lineHeight = 16.sp
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = discount,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinLightGray,
                    textAlign = TextAlign.Center
                )
            }
            
            // Claim button
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE54CCB))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Claim",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFF0FFC6),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
private fun ArticleCard(
    article: Article,
    backgroundColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(Color.White, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(16.dp)
            .height(280.dp)
    ) {
        // Thumbnail image or colored placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(backgroundColor)
        ) {
            if (!article.thumbnailUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = article.thumbnailUrl,
                    contentDescription = article.title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Content
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = article.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = SakuinDarkText,
                lineHeight = 24.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = article.content.take(80) + if (article.content.length > 80) "..." else "",
                fontSize = 14.sp,
                color = Color(0xFF8A8A8A),
                lineHeight = 21.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun formatRupiah(amount: Long): String {
    val formatter = java.text.NumberFormat.getNumberInstance(java.util.Locale.forLanguageTag("id-ID"))
    return "Rp${formatter.format(amount)}"
}

private fun DrawScope.drawStar(
    center: androidx.compose.ui.geometry.Offset,
    radius: Float,
    color: Color,
    numPoints: Int = 5
) {
    val path = Path()
    val outerRadius = radius
    val innerRadius = radius * 0.4f
    
    val points = mutableListOf<androidx.compose.ui.geometry.Offset>()
    for (i in 0 until numPoints * 2) {
        val angle = (i * PI / numPoints).toFloat()
        val currentRadius = if (i % 2 == 0) outerRadius else innerRadius
        
        val x = center.x + currentRadius * cos(angle - PI.toFloat() / 2)
        val y = center.y + currentRadius * sin(angle - PI.toFloat() / 2)
        points.add(androidx.compose.ui.geometry.Offset(x, y))
    }
    
    path.moveTo(points[0].x, points[0].y)
    for (i in 1 until points.size) {
        path.lineTo(points[i].x, points[i].y)
    }
    path.close()
    
    drawPath(path = path, color = color)
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = 4f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

data class CalendarDate(
    val day: Int,
    val dayName: String,
    val fullDate: LocalDate
)
