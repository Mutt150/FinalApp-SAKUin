package com.litegral.sakuin.ui.spense

import androidx.compose.foundation.background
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.auth.FirebaseAuth
import com.litegral.sakuin.R
import com.litegral.sakuin.presentation.spense.SpenseUiEvent
import com.litegral.sakuin.presentation.spense.SpenseViewModel
import com.litegral.sakuin.ui.spense.components.SpensePost
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinLightGray

@Composable
fun SpenseHistoryScreen(
    viewModel: SpenseViewModel,
    onNavigateBack: () -> Unit = {},
    onNavigateToDetail: (com.litegral.sakuin.domain.model.SpensePost) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val currentUser = FirebaseAuth.getInstance().currentUser
    val currentUserId = currentUser?.uid ?: ""
    
    // Load user posts when screen is first displayed
    LaunchedEffect(currentUserId) {
        if (currentUserId.isNotEmpty()) {
            viewModel.onEvent(SpenseUiEvent.LoadUserPosts(currentUserId))
        }
    }
    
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
        SpenseHistoryHeader(
            onNavigateBack = onNavigateBack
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
            if (uiState.isLoadingUserPosts) {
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
            } else if (uiState.userPosts.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SakuinLightGray)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Belum ada postingan",
                                color = SakuinDarkText,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Ayo buat postingan pertamamu di Spense!",
                                color = SakuinDarkText,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
            
            items(uiState.userPosts) { post ->
                SpensePostWithMoveToWallet(
                    post = post,
                    currentUserId = currentUserId,
                    onLike = { viewModel.onEvent(SpenseUiEvent.LikePost(post.id)) },
                    onDislike = { viewModel.onEvent(SpenseUiEvent.DislikePost(post.id)) },
                    onUnlike = { viewModel.onEvent(SpenseUiEvent.UnlikePost(post.id)) },
                    onUndislike = { viewModel.onEvent(SpenseUiEvent.UndislikePost(post.id)) },
                    onComment = { onNavigateToDetail(post) },
                    onPostClick = { onNavigateToDetail(post) },
                    onDelete = { viewModel.onEvent(SpenseUiEvent.DeletePost(post.id)) },
                    onMoveToWallet = { /* TODO: Implement Firebase integration */ },
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun SpenseHistoryHeader(
    onNavigateBack: () -> Unit = {},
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
            // Back button and Title
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                // Back button
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = SakuinBlue,
                        modifier = Modifier.size(24.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Title
                Text(
                    text = "Postingan Kamu",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinBlue
                )
            }
            
            // Logo
            Icon(
                painter = painterResource(id = R.drawable.logo_sakuin_pocket),
                contentDescription = "Sakuin Logo",
                modifier = Modifier.size(40.dp),
                tint = Color.Unspecified
            )
        }
    }
}

@Composable
private fun SpensePostWithMoveToWallet(
    post: com.litegral.sakuin.domain.model.SpensePost,
    currentUserId: String,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onUnlike: () -> Unit,
    onUndislike: () -> Unit,
    onComment: () -> Unit,
    onPostClick: () -> Unit,
    onDelete: () -> Unit,
    onMoveToWallet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth()) {
        // Regular post component
        SpensePost(
            post = post,
            currentUserId = currentUserId,
            onLike = onLike,
            onDislike = onDislike,
            onUnlike = onUnlike,
            onUndislike = onUndislike,
            onComment = onComment,
            onPostClick = onPostClick,
            onDelete = onDelete
        )
        
        // Check if post is active (not approved and not rejected)
        val isApproved = post.interactions.likes >= post.minParticipants
        val isRejected = post.interactions.dislikes >= post.minParticipants
        val isActive = !isApproved && !isRejected
        
        // Show "Move to Wallet" section for active posts
        if (isActive) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SakuinWhite)
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Suggestion text
                Text(
                    text = "Apakah kamu yakin tidak ingin mengalihkan saldo kamu ke tabungan saja?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = SakuinDarkText,
                    textAlign = TextAlign.Center,
                    lineHeight = 17.sp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                // Move to Wallet button
                Button(
                    onClick = onMoveToWallet,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(35.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SakuinBlue
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "Alihkan ke Tabungan",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinWhite
                    )
                }
            }
        }
    }
}
