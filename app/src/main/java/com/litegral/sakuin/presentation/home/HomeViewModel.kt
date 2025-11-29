package com.litegral.sakuin.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.CoinchPlanStatus
import com.litegral.sakuin.data.repository.ArticleRepository
import com.litegral.sakuin.domain.repository.CoinchRepository
import com.litegral.sakuin.domain.repository.UserRepository
import com.litegral.sakuin.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class HomeViewModel(
    private val userRepository: UserRepository,
    private val coinchRepository: CoinchRepository,
    private val articleRepository: ArticleRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()
    
    init {
        loadHomeData()
        loadUserPoints()
        loadUnreadNotificationCount()
    }
    
    fun onEvent(event: HomeUiEvent) {
        when (event) {
            is HomeUiEvent.LoadData -> loadHomeData()
            is HomeUiEvent.RefreshData -> refreshData()
            is HomeUiEvent.SelectDate -> selectDate(event.date)
        }
    }
    
    private fun loadHomeData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
            if (currentUserId == null) {
                _uiState.update { 
                    it.copy(
                        isLoading = false, 
                        error = "User not authenticated"
                    ) 
                }
                return@launch
            }
            
            // Load user profile
            when (val userResult = userRepository.getUserProfile(currentUserId)) {
                is AuthResult.Success -> {
                    _uiState.update { it.copy(user = userResult.data) }
                }
                is AuthResult.Error -> {
                    _uiState.update { it.copy(error = userResult.exception.message) }
                }
                is AuthResult.Loading -> {
                    // Already loading
                }
            }
            
            // Load active Coinch plans
            val currentUser = FirebaseAuth.getInstance().currentUser
            if (currentUser != null) {
                // Get user profile to get username
                val userProfile = when (val result = userRepository.getUserProfile(currentUserId)) {
                    is AuthResult.Success -> result.data
                    else -> null
                }
                
                userProfile?.username?.let { username ->
                    launch {
                        try {
                            coinchRepository.getUserPlans(username)
                                .catch { _ ->
                                    // Handle error silently, continue with other data
                                }
                                .collect { plans ->
                                    val activePlans = plans
                                        .filter { it.status == CoinchPlanStatus.ACTIVE }
                                        .take(2) // Show top 2 active plans
                                    
                                    // Enrich plans with member profile pictures
                                    val enrichedPlans = activePlans.map { plan ->
                                        enrichPlanWithProfilePictures(plan)
                                    }
                                    
                                    _uiState.update { it.copy(activePlans = enrichedPlans) }
                                }
                        } catch (e: Exception) {
                            // Continue loading other data even if plans fail
                        }
                    }
                }
            }
            
            // Load articles for "Berita Terkini" section
            launch {
                try {
                    articleRepository.getAllArticles()
                        .catch { _ ->
                            // Handle error silently
                        }
                        .collect { articles ->
                            val recentArticles = articles
                                .sortedByDescending { it.createdAt }
                                .take(4) // Show 4 most recent articles
                            _uiState.update { it.copy(articles = recentArticles, isLoading = false) }
                        }
                } catch (e: Exception) {
                    // Continue even if articles fail
                    _uiState.update { it.copy(isLoading = false) }
                }
            }
        }
    }
    
    private fun refreshData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            loadHomeData()
            loadUserPoints()
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }
    
    private fun loadUserPoints() {
        viewModelScope.launch {
            try {
                val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
                if (currentUserId != null) {
                    articleRepository.getUserTotalPoints(currentUserId).collect { totalPoints ->
                        _uiState.update { it.copy(points = totalPoints) }
                    }
                } else {
                    _uiState.update { it.copy(points = 0) }
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(points = 0) }
            }
        }
    }
    
    private fun selectDate(date: Int) {
        _uiState.update { it.copy(selectedDate = date) }
    }
    
    private fun loadUnreadNotificationCount() {
        viewModelScope.launch {
            try {
                val currentUserId = FirebaseAuth.getInstance().currentUser?.uid
                if (currentUserId != null) {
                    notificationRepository.getUnreadCount(currentUserId).collect { count ->
                        _uiState.update { it.copy(unreadNotificationCount = count) }
                    }
                }
            } catch (e: Exception) {
                // Silently fail for notification count
                _uiState.update { it.copy(unreadNotificationCount = 0) }
            }
        }
    }
    
    private suspend fun enrichPlanWithProfilePictures(plan: CoinchPlan): CoinchPlan {
        val profilePicturesMap = mutableMapOf<String, String>()
        
        // Fetch profile pictures for all members
        plan.memberUsernames.forEach { username ->
            try {
                // Get user ID by username
                when (val userIdResult = userRepository.getUserIdByUsername(username)) {
                    is AuthResult.Success -> {
                        val userId = userIdResult.data
                        // Get user profile with picture
                        when (val userProfileResult = userRepository.getUserProfile(userId)) {
                            is AuthResult.Success -> {
                                val profilePictureUrl = userProfileResult.data.profilePictureUrl
                                if (!profilePictureUrl.isNullOrEmpty()) {
                                    profilePicturesMap[username] = profilePictureUrl
                                }
                            }
                            else -> {
                                // Skip this user if profile fetch fails
                            }
                        }
                    }
                    else -> {
                        // Skip this user if username lookup fails
                    }
                }
            } catch (e: Exception) {
                // Skip this user if any error occurs
            }
        }
        
        return plan.copy(memberProfilePictures = profilePicturesMap)
    }
}
