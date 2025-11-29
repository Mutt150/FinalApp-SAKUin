package com.litegral.sakuin.ui.notification

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.Notification
import com.litegral.sakuin.domain.model.NotificationType
import com.litegral.sakuin.presentation.notification.NotificationUiEvent
import com.litegral.sakuin.presentation.notification.NotificationViewModel
import com.litegral.sakuin.ui.theme.*
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun NotificationScreen(
    onBack: () -> Unit,
    onNavigateToSpensePost: (String) -> Unit = {},
    onNavigateToCoinchPlan: (String) -> Unit = {},
    viewModel: NotificationViewModel = viewModel(factory = ViewModelFactory.createNotificationViewModel())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(Unit) {
        viewModel.onEvent(NotificationUiEvent.LoadNotifications)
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
            NotificationHeader(
                onBack = onBack,
                onFilterClick = { /* TODO: Implement filter */ }
            )
            
            // Notifications List
            if (uiState.isLoading && uiState.notifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SakuinBlue)
                }
            } else if (uiState.notifications.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Tidak ada notifikasi",
                        fontSize = 16.sp,
                        color = Color.Gray
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.notifications) { notification ->
                        NotificationItem(
                            notification = notification,
                            onAccept = {
                                viewModel.onEvent(
                                    NotificationUiEvent.AcceptCoinchInvitation(
                                        notification.id,
                                        notification.relatedId ?: ""
                                    )
                                )
                                // Navigate to the plan
                                notification.relatedId?.let { onNavigateToCoinchPlan(it) }
                            },
                            onReject = {
                                viewModel.onEvent(
                                    NotificationUiEvent.RejectCoinchInvitation(
                                        notification.id,
                                        notification.relatedId ?: ""
                                    )
                                )
                            },
                            onClick = {
                                if (!notification.isRead) {
                                    viewModel.onEvent(NotificationUiEvent.MarkAsRead(notification.id))
                                }
                                
                                // Navigate based on notification type
                                when (notification.type) {
                                    NotificationType.SPENSE_COMMENT -> {
                                        notification.relatedId?.let { onNavigateToSpensePost(it) }
                                    }
                                    NotificationType.COINCH_INVITATION -> {
                                        // Don't navigate on click for invitations (only through buttons)
                                    }
                                    else -> {}
                                }
                            },
                            onDelete = {
                                viewModel.onEvent(NotificationUiEvent.DeleteNotification(notification.id))
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationHeader(
    onBack: () -> Unit,
    onFilterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_back),
                contentDescription = "Back",
                tint = SakuinBlue,
                modifier = Modifier
                    .size(48.dp)
                    .clickable { onBack() }
                    .padding(12.dp)
            )
        }
        
        // Title
        Text(
            text = "Notifikasi",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SakuinBlue
        )
        
        // Filter button (right side)
        Row(
            horizontalArrangement = Arrangement.End,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_filter),
                contentDescription = "Filter",
                tint = SakuinBlue,
                modifier = Modifier
                    .size(20.dp)
                    .clickable { onFilterClick() }
            )
        }
    }
    
    // Divider
    Divider(
        color = Color(0xFFE2E8F0),
        thickness = 1.dp,
        modifier = Modifier.padding(start = 16.dp)
    )
}

@Composable
private fun NotificationItem(
    notification: Notification,
    onAccept: () -> Unit = {},
    onReject: () -> Unit = {},
    onClick: () -> Unit = {},
    onDelete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (!notification.isRead) {
        Color(0xFFEDF3FF) // Light blue for unread
    } else {
        Color.White
    }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Avatar or Logo
            AvatarSection(notification)
            
            // Content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Title (if exists)
                if (notification.title.isNotEmpty()) {
                    Text(
                        text = notification.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = SakuinDarkText
                    )
                }
                
                // Message
                Text(
                    text = notification.message,
                    fontSize = 14.sp,
                    fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.SemiBold,
                    color = Color(0xFF334155)
                )
                
                // Quote (for comments)
                if (notification.quoteText != null) {
                    QuoteBox(notification.quoteText)
                }
                
                // Action buttons (for invitations)
                if (notification.actionable && notification.primaryActionLabel != null) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        // Primary button (Accept)
                        Button(
                            onClick = onAccept,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SakuinBlue
                            ),
                            shape = RoundedCornerShape(4.dp),
                            modifier = Modifier.height(32.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = notification.primaryActionLabel,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = Color.White
                            )
                        }
                        
                        // Secondary button (Reject)
                        if (notification.secondaryActionLabel != null) {
                            OutlinedButton(
                                onClick = onReject,
                                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFD0D5DD)),
                                shape = RoundedCornerShape(4.dp),
                                modifier = Modifier.height(32.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Color(0xFF475569)
                                )
                            ) {
                                Text(
                                    text = notification.secondaryActionLabel,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
            
            // Right side: Time and ellipsis
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = formatTimestamp(notification.createdAt.toDate()),
                    fontSize = 12.sp,
                    color = Color(0xFF475569)
                )
                
                Icon(
                    painter = painterResource(id = R.drawable.ic_more),
                    contentDescription = "More",
                    tint = SakuinBlue,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onDelete() }
                )
            }
        }
        
        // Unread indicator dot
        if (!notification.isRead) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .offset(x = 10.dp, y = (-34).dp)
                    .background(SakuinBlue, CircleShape)
            )
        }
        
        // Divider
        Divider(
            color = Color(0xFFE2E8F0),
            thickness = 1.dp,
            modifier = Modifier.padding(start = 84.dp)
        )
    }
}

@Composable
private fun AvatarSection(notification: Notification) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(Color(0xFFE2E8F0)),
        contentAlignment = Alignment.Center
    ) {
        when (notification.type) {
            NotificationType.COINCH_INVITATION, NotificationType.SPENSE_COMMENT -> {
                // User avatar
                if (!notification.senderAvatarUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(notification.senderAvatarUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Avatar",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Initials
                    val initials = notification.senderUsername?.take(2)?.uppercase() ?: "?"
                    Text(
                        text = initials,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF73839B)
                    )
                }
            }
            NotificationType.ARTICLE_NEW, NotificationType.VOUCHER_PROMOTION, NotificationType.GENERAL -> {
                // App logo
                Image(
                    painter = painterResource(id = R.drawable.logo_sakuin),
                    contentDescription = "Sakuin Logo",
                    modifier = Modifier.size(43.dp)
                )
            }
        }
    }
}

@Composable
private fun QuoteBox(quoteText: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Transparent),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Vertical line
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(40.dp)
                .background(Color(0xFFE2E8F0), RoundedCornerShape(1.dp))
        )
        
        // Quote text
        Text(
            text = quoteText,
            fontSize = 14.sp,
            color = Color(0xFF475569),
            modifier = Modifier
                .weight(1f)
                .height(40.dp)
                .wrapContentHeight()
        )
    }
}

private fun formatTimestamp(date: Date): String {
    val now = Date()
    val diffInMillis = now.time - date.time
    val diffInMinutes = diffInMillis / (1000 * 60)
    val diffInHours = diffInMillis / (1000 * 60 * 60)
    val diffInDays = diffInMillis / (1000 * 60 * 60 * 24)
    
    return when {
        diffInMinutes < 1 -> "Baru saja"
        diffInMinutes < 60 -> "${diffInMinutes}m"
        diffInHours < 24 -> "${diffInHours}h"
        diffInDays < 7 -> "${diffInDays}d"
        else -> SimpleDateFormat("dd/MM", Locale.getDefault()).format(date)
    }
}
