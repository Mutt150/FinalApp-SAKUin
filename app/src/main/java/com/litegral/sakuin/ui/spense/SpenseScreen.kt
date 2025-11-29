package com.litegral.sakuin.ui.spense

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.litegral.sakuin.R
import com.litegral.sakuin.presentation.spense.SpenseUiEvent
import com.litegral.sakuin.presentation.spense.SpenseViewModel
import com.litegral.sakuin.ui.spense.components.SpensePost
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinLightGray

@Composable
fun SpenseScreen(
    viewModel: SpenseViewModel,
    onNavigateToPostCreation: () -> Unit = {},
    onNavigateToDetail: (com.litegral.sakuin.domain.model.SpensePost) -> Unit = {},
    onNavigateToHistory: () -> Unit = {},
    onNavigateToQuotaPurchase: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    
    Box(
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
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
            SpenseHeader(
                userQuota = uiState.userQuota,
                onNavigateToHistory = onNavigateToHistory,
                onNavigateToQuotaPurchase = onNavigateToQuotaPurchase,
                onNavigateToNotifications = onNavigateToNotifications
            )
            
            // Error message
            if (uiState.error != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8D7DA))
                ) {
                    Text(
                        text = "Error: ${uiState.error}",
                        color = Color(0xFF721C24),
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
            
            // Posts list
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp)
            ) {
                if (uiState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = SakuinBlue,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }
                } else if (uiState.posts.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SakuinLightGray)
                        ) {
                            Text(
                                text = "No posts found. Pull down to refresh or create a new post.",
                                color = SakuinDarkText,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
                
                items(uiState.posts) { post ->
                    SpensePost(
                        post = post,
                        currentUserId = currentUserId,
                        onLike = { viewModel.onEvent(SpenseUiEvent.LikePost(post.id)) },
                        onDislike = { viewModel.onEvent(SpenseUiEvent.DislikePost(post.id)) },
                        onUnlike = { viewModel.onEvent(SpenseUiEvent.UnlikePost(post.id)) },
                        onUndislike = { viewModel.onEvent(SpenseUiEvent.UndislikePost(post.id)) },
                        onComment = { onNavigateToDetail(post) },
                        onPostClick = { onNavigateToDetail(post) },
                        onDelete = { viewModel.onEvent(SpenseUiEvent.DeletePost(post.id)) },
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
        
        // Floating Action Button
        FloatingActionButton(
            onClick = { onNavigateToPostCreation() },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .size(73.dp),
            containerColor = SakuinGreen,
            contentColor = SakuinDarkText
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add new post",
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
private fun SpenseHeader(
    userQuota: com.litegral.sakuin.domain.model.SpenseQuota? = null,
    onNavigateToHistory: () -> Unit = {},
    onNavigateToQuotaPurchase: () -> Unit = {},
    onNavigateToNotifications: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(63.dp),
        colors = CardDefaults.cardColors(containerColor = SakuinWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo, Title, and Quota grouped together
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                // Logo
                Icon(
                    painter = painterResource(id = R.drawable.logo_sakuin_pocket),
                    contentDescription = "Sakuin Logo",
                    modifier = Modifier.size(56.dp),
                    tint = Color.Unspecified
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Title
                Text(
                    text = "Spense",
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinBlue
                )
                
                // Quota indicator - simple black card with number
                if (userQuota != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                    
                    Box(
                        modifier = Modifier
                            .background(
                                color = Color.Black,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { onNavigateToQuotaPurchase() }
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${userQuota.remainingQuota}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = SakuinWhite
                        )
                    }
                }
            }
            
            // Right side icons
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // History icon
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = "Post History",
                    tint = SakuinBlue,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onNavigateToHistory() }
                )
                
                // Notification icon
                Icon(
                    painter = painterResource(id = R.drawable.notif),
                    contentDescription = "Notifications",
                    tint = SakuinBlue,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onNavigateToNotifications() }
                )
            }
        }
    }
}
