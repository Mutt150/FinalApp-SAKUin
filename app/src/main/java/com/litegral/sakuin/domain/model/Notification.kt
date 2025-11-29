package com.litegral.sakuin.domain.model

import com.google.firebase.Timestamp

/**
 * Represents a notification in the app
 */
data class Notification(
    val id: String = "",
    val recipientUserId: String = "",
    val type: NotificationType = NotificationType.GENERAL,
    val title: String = "",
    val message: String = "",
    val isRead: Boolean = false,
    val createdAt: Timestamp = Timestamp.now(),
    
    // For action buttons
    val actionable: Boolean = false,
    val primaryActionLabel: String? = null,
    val secondaryActionLabel: String? = null,
    
    // Related data
    val relatedId: String? = null, // planId for coinch, postId for spense
    val senderId: String? = null,
    val senderUsername: String? = null,
    val senderAvatarUrl: String? = null,
    
    // For quote display (e.g., showing the comment text)
    val quoteText: String? = null
) {
    fun toMap(): Map<String, Any?> = mapOf(
        "id" to id,
        "recipientUserId" to recipientUserId,
        "type" to type.name,
        "title" to title,
        "message" to message,
        "isRead" to isRead,
        "createdAt" to createdAt,
        "actionable" to actionable,
        "primaryActionLabel" to primaryActionLabel,
        "secondaryActionLabel" to secondaryActionLabel,
        "relatedId" to relatedId,
        "senderId" to senderId,
        "senderUsername" to senderUsername,
        "senderAvatarUrl" to senderAvatarUrl,
        "quoteText" to quoteText
    )

    companion object {
        fun fromMap(map: Map<String, Any>): Notification {
            return Notification(
                id = map["id"] as? String ?: "",
                recipientUserId = map["recipientUserId"] as? String ?: "",
                type = NotificationType.valueOf(map["type"] as? String ?: "GENERAL"),
                title = map["title"] as? String ?: "",
                message = map["message"] as? String ?: "",
                isRead = map["isRead"] as? Boolean ?: false,
                createdAt = map["createdAt"] as? Timestamp ?: Timestamp.now(),
                actionable = map["actionable"] as? Boolean ?: false,
                primaryActionLabel = map["primaryActionLabel"] as? String,
                secondaryActionLabel = map["secondaryActionLabel"] as? String,
                relatedId = map["relatedId"] as? String,
                senderId = map["senderId"] as? String,
                senderUsername = map["senderUsername"] as? String,
                senderAvatarUrl = map["senderAvatarUrl"] as? String,
                quoteText = map["quoteText"] as? String
            )
        }
    }
}

enum class NotificationType {
    GENERAL,
    COINCH_INVITATION,
    SPENSE_COMMENT,
    ARTICLE_NEW,
    VOUCHER_PROMOTION
}
