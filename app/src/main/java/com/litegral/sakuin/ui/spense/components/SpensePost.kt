package com.litegral.sakuin.ui.spense.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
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
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.SpensePost
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinLightGray
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.theme.SakuinBlue

@Composable
fun SpensePost(
    post: SpensePost,
    currentUserId: String,
    onLike: () -> Unit,
    onDislike: () -> Unit,
    onUnlike: () -> Unit,
    onUndislike: () -> Unit,
    onComment: () -> Unit,
    onPostClick: () -> Unit,
    onDelete: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showDeleteDialog by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // Post content
        val isApproved = post.interactions.likes >= post.minParticipants
        val isOwnPost = post.authorId == currentUserId
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(SakuinWhite)
                .then(
                    if (isApproved) {
                        Modifier.border(
                            width = 2.dp,
                            color = SakuinGreen,
                            shape = RoundedCornerShape(8.dp)
                        )
                    } else {
                        Modifier
                    }
                )
                .combinedClickable(
                    onClick = { onPostClick() },
                    onLongClick = if (isOwnPost) { { showDeleteDialog = true } } else null
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Title and Balance row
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
        
        // Interaction buttons
        InteractionButtons(
            interactions = post.interactions,
            currentUserId = currentUserId,
            onLike = onLike,
            onDislike = onDislike,
            onUnlike = onUnlike,
            onUndislike = onUndislike,
            onComment = onComment
        )
        
        // Delete confirmation dialog
        if (showDeleteDialog) {
            AlertDialog(
                onDismissRequest = { showDeleteDialog = false },
                title = {
                    Text(
                        text = "Delete Post",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinDarkText
                    )
                },
                text = {
                    Text(
                        text = "Are you sure you want to delete this post? This action cannot be undone.",
                        fontSize = 14.sp,
                        color = SakuinDarkText
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showDeleteDialog = false
                            onDelete()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFDC3545) // Red color for delete
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Delete")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { showDeleteDialog = false }
                    ) {
                        Text(
                            "Cancel",
                            color = SakuinBlue
                        )
                    }
                }
            )
        }
    }
}

@Composable
private fun InteractionButtons(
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
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 0.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Like/Unlike button
            val hasLiked = interactions.likedBy.contains(currentUserId)
            InteractionButton(
                icon = R.drawable.ic_like,
                count = interactions.likes,
                onClick = if (hasLiked) onUnlike else onLike,
                iconColor = if (hasLiked) Color(0xFF4CAF50) else Color(0xFFE91E63), // Green if liked, Pink if not
                modifier = Modifier.weight(1f)
            )
            
            // Dislike/Undislike button
            val hasDisliked = interactions.dislikedBy.contains(currentUserId)
            InteractionButton(
                icon = R.drawable.ic_dislike,
                count = interactions.dislikes,
                onClick = if (hasDisliked) onUndislike else onDislike,
                iconColor = if (hasDisliked) Color(0xFF4CAF50) else Color(0xFFF44336), // Green if disliked, Red if not
                modifier = Modifier.weight(1f)
            )
            
            // Comment button
            InteractionButton(
                icon = R.drawable.ic_comment,
                count = interactions.comments,
                onClick = onComment,
                iconColor = Color(0xFF2196F3), // Blue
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
