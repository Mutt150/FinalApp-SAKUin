package com.litegral.sakuin.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.Timestamp
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.Notification
import com.litegral.sakuin.domain.model.NotificationType
import com.litegral.sakuin.domain.repository.NotificationRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class NotificationRepositoryImpl(
    private val firestore: FirebaseFirestore
) : NotificationRepository {

    companion object {
        private const val NOTIFICATIONS_COLLECTION = "notifications"
    }

    override suspend fun getUserNotifications(userId: String): Flow<List<Notification>> = callbackFlow {
        val listener = firestore.collection(NOTIFICATIONS_COLLECTION)
            .whereEqualTo("recipientUserId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val notifications = snapshot.documents.mapNotNull { document ->
                        try {
                            Notification.fromMap(document.data ?: emptyMap())
                        } catch (e: Exception) {
                            null
                        }
                    }
                    trySend(notifications)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun createNotification(notification: Notification): AuthResult<String> {
        return try {
            val notificationId = if (notification.id.isEmpty()) {
                firestore.collection(NOTIFICATIONS_COLLECTION).document().id
            } else {
                notification.id
            }
            
            val notificationWithId = notification.copy(id = notificationId)
            
            firestore.collection(NOTIFICATIONS_COLLECTION)
                .document(notificationId)
                .set(notificationWithId.toMap())
                .await()
            
            AuthResult.Success(notificationId)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun markAsRead(notificationId: String): AuthResult<Unit> {
        return try {
            firestore.collection(NOTIFICATIONS_COLLECTION)
                .document(notificationId)
                .update("isRead", true)
                .await()
            
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun deleteNotification(notificationId: String): AuthResult<Unit> {
        return try {
            firestore.collection(NOTIFICATIONS_COLLECTION)
                .document(notificationId)
                .delete()
                .await()
            
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun getUnreadCount(userId: String): Flow<Int> = callbackFlow {
        val listener = firestore.collection(NOTIFICATIONS_COLLECTION)
            .whereEqualTo("recipientUserId", userId)
            .whereEqualTo("isRead", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    trySend(snapshot.size())
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun markAllAsRead(userId: String): AuthResult<Unit> {
        return try {
            val unreadNotifications = firestore.collection(NOTIFICATIONS_COLLECTION)
                .whereEqualTo("recipientUserId", userId)
                .whereEqualTo("isRead", false)
                .get()
                .await()
            
            val batch = firestore.batch()
            unreadNotifications.documents.forEach { document ->
                batch.update(document.reference, "isRead", true)
            }
            batch.commit().await()
            
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun createCoinchInvitationNotification(
        recipientUserId: String,
        senderUsername: String,
        senderAvatarUrl: String?,
        planId: String,
        planTitle: String
    ): AuthResult<String> {
        val notification = Notification(
            recipientUserId = recipientUserId,
            type = NotificationType.COINCH_INVITATION,
            title = "",
            message = "$senderUsername mengundang kamu ke tabungan $planTitle.",
            isRead = false,
            createdAt = Timestamp.now(),
            actionable = true,
            primaryActionLabel = "Terima",
            secondaryActionLabel = "Tolak",
            relatedId = planId,
            senderId = senderUsername,
            senderUsername = senderUsername,
            senderAvatarUrl = senderAvatarUrl
        )
        
        return createNotification(notification)
    }

    override suspend fun createSpenseCommentNotification(
        recipientUserId: String,
        commenterUsername: String,
        commenterAvatarUrl: String?,
        postId: String,
        commentText: String
    ): AuthResult<String> {
        val notification = Notification(
            recipientUserId = recipientUserId,
            type = NotificationType.SPENSE_COMMENT,
            title = "",
            message = "$commenterUsername berkomentar di Spense mu:",
            isRead = false,
            createdAt = Timestamp.now(),
            actionable = false,
            relatedId = postId,
            senderId = commenterUsername,
            senderUsername = commenterUsername,
            senderAvatarUrl = commenterAvatarUrl,
            quoteText = "\"$commentText\""
        )
        
        return createNotification(notification)
    }
}
