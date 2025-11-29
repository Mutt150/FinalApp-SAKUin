package com.litegral.sakuin.domain.repository

import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.Notification
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    /**
     * Get all notifications for a user
     */
    suspend fun getUserNotifications(userId: String): Flow<List<Notification>>
    
    /**
     * Create a new notification
     */
    suspend fun createNotification(notification: Notification): AuthResult<String>
    
    /**
     * Mark notification as read
     */
    suspend fun markAsRead(notificationId: String): AuthResult<Unit>
    
    /**
     * Delete a notification
     */
    suspend fun deleteNotification(notificationId: String): AuthResult<Unit>
    
    /**
     * Get unread notification count
     */
    suspend fun getUnreadCount(userId: String): Flow<Int>
    
    /**
     * Mark all notifications as read
     */
    suspend fun markAllAsRead(userId: String): AuthResult<Unit>
    
    /**
     * Create a Coinch plan invitation notification
     */
    suspend fun createCoinchInvitationNotification(
        recipientUserId: String,
        senderUsername: String,
        senderAvatarUrl: String?,
        planId: String,
        planTitle: String
    ): AuthResult<String>
    
    /**
     * Create a Spense comment notification
     */
    suspend fun createSpenseCommentNotification(
        recipientUserId: String,
        commenterUsername: String,
        commenterAvatarUrl: String?,
        postId: String,
        commentText: String
    ): AuthResult<String>
}
