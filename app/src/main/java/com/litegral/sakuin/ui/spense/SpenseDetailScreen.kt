package com.litegral.sakuin.ui.spense

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.google.firebase.auth.FirebaseAuth
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.SpensePost
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinLightGray
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.theme.SakuinGreen

@Composable
fun SpenseDetailScreen(
    post: SpensePost,
    currentUserId: String,
    viewModel: com.litegral.sakuin.presentation.spense.SpenseViewModel,
    onNavigateBack: () -> Unit,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onUnlike: () -> Unit,
    onUndislike: () -> Unit,
    onComment: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    // Load comments when the screen is first displayed
    LaunchedEffect(post.id) {
        viewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.LoadComments(post.id))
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
        SpenseDetailHeader(
            onNavigateBack = onNavigateBack
        )
        
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            // Post content
            item {
                PostContentSection(
                    post = post
                )
            }
            
            // Interaction buttons
            item {
                InteractionButtonsSection(
                    interactions = post.interactions,
                    currentUserId = currentUserId,
                    onLike = onLike,
                    onDislike = onDislike,
                    onUnlike = onUnlike,
                    onUndislike = onUndislike,
                    onComment = onComment
                )
            }
            
            // Comments section
            item {
                CommentsSection(
                    comments = uiState.comments.map { comment ->
                        Comment(
                            authorName = comment.authorName,
                            authorProfilePictureUrl = comment.authorProfilePictureUrl,
                            timestamp = formatTimestamp(comment.createdAt),
                            text = comment.text
                        )
                    }
                )
            }
            
            // Comment input section
            item {
                CommentInputSection(
                    postId = post.id,
                    currentUserId = currentUserId,
                    onCreateComment = { commentText ->
                        val currentUser = FirebaseAuth.getInstance().currentUser
                        if (currentUser != null && commentText.isNotBlank()) {
                            val comment = com.litegral.sakuin.domain.model.SpenseComment(
                                id = "", // Will be set by Firestore
                                postId = post.id,
                                authorId = currentUser.uid,
                                authorName = currentUser.displayName ?: "Anonymous",
                                text = commentText,
                                createdAt = System.currentTimeMillis()
                            )
                            viewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.CreateComment(comment))
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun SpenseDetailHeader(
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
            text = "Postingan",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SakuinBlue,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(end = 48.dp) // Balance the back button
        )
    }
}

@Composable
private fun PostContentSection(
    post: SpensePost,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 16.dp)
    ) {
        // Title and Balance row
        val isApproved = post.interactions.likes >= post.minParticipants
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = post.title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText
                )
                
                // Approval indicator
                if (isApproved) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                color = SakuinGreen,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Approved",
                            tint = SakuinWhite,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Approved",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = SakuinWhite
                        )
                    }
                }
            }
            
            Text(
                text = post.balance,
                fontSize = 14.sp,
                color = SakuinDarkText,
                fontWeight = FontWeight.Normal
            )
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Price
        Text(
            text = post.price,
            fontSize = 14.sp,
            color = Color(0xFFAAAAAA),
            fontWeight = FontWeight.Normal
        )
        
        Spacer(modifier = Modifier.height(10.dp))
        
        // Description
        Text(
            text = post.description,
            fontSize = 14.sp,
            color = SakuinDarkText,
            fontWeight = FontWeight.Normal,
            lineHeight = 17.sp
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        // Min participants
        Text(
            text = "Minimal: ${post.minParticipants} Orang",
            fontSize = 12.sp,
            color = Color(0x40000000),
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun InteractionButtonsSection(
    interactions: com.litegral.sakuin.domain.model.SpenseInteractions,
    currentUserId: String,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onUnlike: () -> Unit,
    onUndislike: () -> Unit,
    onComment: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp)
            .background(SakuinWhite)
            .border(
                width = 1.dp,
                color = Color(0xFFEAEAEA)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Like/Unlike button
            val hasLiked = interactions.likedBy.contains(currentUserId)
            InteractionButton(
                icon = R.drawable.ic_like,
                count = interactions.likes,
                onClick = if (hasLiked) onUnlike else onLike,
                iconColor = if (hasLiked) Color(0xFFE54CCB) else Color(0xFFE54CCB),
                modifier = Modifier.weight(1f)
            )
            
            // Dislike/Undislike button
            val hasDisliked = interactions.dislikedBy.contains(currentUserId)
            InteractionButton(
                icon = R.drawable.ic_dislike,
                count = interactions.dislikes,
                onClick = if (hasDisliked) onUndislike else onDislike,
                iconColor = if (hasDisliked) Color(0xFFDC1D1D) else Color(0xFFDC1D1D),
                modifier = Modifier.weight(1f)
            )
            
            // Comment button
            InteractionButton(
                icon = R.drawable.ic_comment,
                count = interactions.comments,
                onClick = onComment,
                iconColor = Color(0xFF1D3DA0),
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun InteractionButton(
    icon: Int,
    count: Int,
    onClick: () -> Unit,
    iconColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        
        Spacer(modifier = Modifier.width(4.dp))
        
        Text(
            text = count.toString(),
            fontSize = 14.sp,
            color = Color(0xFF637387),
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
private fun CommentsSection(
    comments: List<Comment>,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        comments.forEach { comment ->
            CommentItem(
                comment = comment,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun CommentItem(
    comment: Comment,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        // Avatar - display profile picture or fallback to default
        Box(
            modifier = Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(SakuinLightGray),
            contentAlignment = Alignment.Center
        ) {
            if (!comment.authorProfilePictureUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(comment.authorProfilePictureUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Profile picture",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(CircleShape),
                    error = painterResource(id = R.drawable.logo_sakuin_pocket),
                    placeholder = painterResource(id = R.drawable.logo_sakuin_pocket)
                )
            } else {
                Icon(
                    painter = painterResource(id = R.drawable.logo_sakuin_pocket),
                    contentDescription = "Default avatar",
                    modifier = Modifier.size(30.dp),
                    tint = SakuinBlue
                )
            }
        }
        
        Spacer(modifier = Modifier.width(16.dp))
        
        // Comment content
        Column(
            modifier = Modifier.weight(1f)
        ) {
            // Name and timestamp
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = comment.authorName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText
                )
                
                Spacer(modifier = Modifier.width(8.dp))
                
                Text(
                    text = comment.timestamp,
                    fontSize = 14.sp,
                    color = Color(0xFF637387),
                    fontWeight = FontWeight.Normal
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Comment text
            Text(
                text = comment.text,
                fontSize = 14.sp,
                color = SakuinDarkText,
                fontWeight = FontWeight.Normal,
                lineHeight = 21.sp
            )
        }
    }
}

// Helper function to format timestamp
private fun formatTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = now - timestamp
    
    val seconds = diff / 1000
    val minutes = seconds / 60
    val hours = minutes / 60
    val days = hours / 24
    
    return when {
        days > 0 -> "${days}d"
        hours > 0 -> "${hours}h"
        minutes > 0 -> "${minutes}m"
        else -> "now"
    }
}

@Composable
private fun CommentInputSection(
    postId: String,
    currentUserId: String,
    onCreateComment: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var commentText by remember { mutableStateOf("") }
    
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Bottom
        ) {
            OutlinedTextField(
                value = commentText,
                onValueChange = { commentText = it },
                placeholder = {
                    Text(
                        text = "Tulis komentar...",
                        color = Color.Gray
                    )
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp),
                shape = RoundedCornerShape(20.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = SakuinBlue,
                    unfocusedBorderColor = Color(0xFFEAEAEA),
                    focusedTextColor = SakuinDarkText,
                    unfocusedTextColor = SakuinDarkText
                ),
                maxLines = 3
            )
            
            IconButton(
                onClick = {
                    if (commentText.isNotBlank()) {
                        onCreateComment(commentText)
                        commentText = ""
                    }
                },
                modifier = Modifier
                    .size(40.dp)
                    .background(
                        color = if (commentText.isNotBlank()) SakuinBlue else Color(0xFFEAEAEA),
                        shape = CircleShape
                    )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send comment",
                    tint = if (commentText.isNotBlank()) SakuinWhite else Color.Gray,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

data class Comment(
    val authorName: String,
    val authorProfilePictureUrl: String?,
    val timestamp: String,
    val text: String
)
