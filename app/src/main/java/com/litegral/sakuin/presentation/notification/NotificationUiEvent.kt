package com.litegral.sakuin.presentation.notification

sealed class NotificationUiEvent {
    object LoadNotifications : NotificationUiEvent()
    data class MarkAsRead(val notificationId: String) : NotificationUiEvent()
    data class DeleteNotification(val notificationId: String) : NotificationUiEvent()
    object MarkAllAsRead : NotificationUiEvent()
    data class AcceptCoinchInvitation(val notificationId: String, val planId: String) : NotificationUiEvent()
    data class RejectCoinchInvitation(val notificationId: String, val planId: String) : NotificationUiEvent()
    data class NavigateToSpensePost(val notificationId: String, val postId: String) : NotificationUiEvent()
}
