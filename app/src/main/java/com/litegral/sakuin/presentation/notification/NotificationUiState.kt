package com.litegral.sakuin.presentation.notification

import com.litegral.sakuin.domain.model.Notification

data class NotificationUiState(
    val notifications: List<Notification> = emptyList(),
    val unreadCount: Int = 0,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
