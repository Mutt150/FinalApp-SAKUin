package com.litegral.sakuin.presentation.notification

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.repository.NotificationRepository
import com.litegral.sakuin.domain.repository.CoinchRepository
import com.litegral.sakuin.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val notificationRepository: NotificationRepository,
    private val coinchRepository: CoinchRepository,
    private val userRepository: UserRepository,
    private val auth: FirebaseAuth
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationUiState())
    val uiState: StateFlow<NotificationUiState> = _uiState.asStateFlow()

    private val currentUserId: String?
        get() = auth.currentUser?.uid

    fun onEvent(event: NotificationUiEvent) {
        when (event) {
            is NotificationUiEvent.LoadNotifications -> loadNotifications()
            is NotificationUiEvent.MarkAsRead -> markAsRead(event.notificationId)
            is NotificationUiEvent.DeleteNotification -> deleteNotification(event.notificationId)
            is NotificationUiEvent.MarkAllAsRead -> markAllAsRead()
            is NotificationUiEvent.AcceptCoinchInvitation -> acceptCoinchInvitation(event.notificationId, event.planId)
            is NotificationUiEvent.RejectCoinchInvitation -> rejectCoinchInvitation(event.notificationId, event.planId)
            is NotificationUiEvent.NavigateToSpensePost -> markAsRead(event.notificationId)
        }
    }

    private fun loadNotifications() {
        val userId = currentUserId ?: return
        
        _uiState.update { it.copy(isLoading = true) }

        viewModelScope.launch {
            try {
                // Load notifications
                notificationRepository.getUserNotifications(userId).collect { notifications ->
                    _uiState.update { 
                        it.copy(
                            notifications = notifications,
                            isLoading = false,
                            errorMessage = null
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update { 
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message
                    )
                }
            }
        }

        // Load unread count
        viewModelScope.launch {
            try {
                notificationRepository.getUnreadCount(userId).collect { count ->
                    _uiState.update { it.copy(unreadCount = count) }
                }
            } catch (e: Exception) {
                // Silently fail for unread count
            }
        }
    }

    private fun markAsRead(notificationId: String) {
        viewModelScope.launch {
            notificationRepository.markAsRead(notificationId)
        }
    }

    private fun deleteNotification(notificationId: String) {
        viewModelScope.launch {
            notificationRepository.deleteNotification(notificationId)
        }
    }

    private fun markAllAsRead() {
        val userId = currentUserId ?: return
        
        viewModelScope.launch {
            notificationRepository.markAllAsRead(userId)
        }
    }

    private fun acceptCoinchInvitation(notificationId: String, planId: String) {
        viewModelScope.launch {
            // Get the plan details
            when (val result = coinchRepository.getPlanById(planId)) {
                is AuthResult.Success -> {
                    val plan = result.data
                    val currentUserId = auth.currentUser?.uid ?: return@launch
                    
                    // Get current user's profile to get username
                    when (val userResult = userRepository.getUserProfile(currentUserId)) {
                        is AuthResult.Success -> {
                            val currentUsername = userResult.data.username
                            
                            // Move user from pendingInvitations to memberUsernames
                            if (plan.pendingInvitations.contains(currentUsername)) {
                                val updatedPlan = plan.copy(
                                    memberUsernames = plan.memberUsernames + currentUsername,
                                    pendingInvitations = plan.pendingInvitations - currentUsername
                                )
                                coinchRepository.updatePlan(updatedPlan)
                            }
                            
                            // Mark notification as read and delete it
                            notificationRepository.markAsRead(notificationId)
                            notificationRepository.deleteNotification(notificationId)
                        }
                        else -> {
                            _uiState.update { 
                                it.copy(errorMessage = "Failed to get user profile")
                            }
                        }
                    }
                }
                is AuthResult.Error -> {
                    _uiState.update { 
                        it.copy(errorMessage = "Failed to accept invitation: ${result.exception.message}")
                    }
                }
                else -> {}
            }
        }
    }

    private fun rejectCoinchInvitation(notificationId: String, planId: String) {
        viewModelScope.launch {
            // Simply delete the notification
            notificationRepository.deleteNotification(notificationId)
        }
    }
}
