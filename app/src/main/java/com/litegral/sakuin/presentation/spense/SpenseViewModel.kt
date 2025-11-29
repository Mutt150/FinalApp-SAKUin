package com.litegral.sakuin.presentation.spense

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.litegral.sakuin.domain.model.SpensePost
import com.litegral.sakuin.domain.model.SpenseComment
import com.litegral.sakuin.domain.repository.SpenseRepository
import com.litegral.sakuin.domain.repository.NotificationRepository
import com.litegral.sakuin.data.repository.ArticleRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class SpenseViewModel(
    private val spenseRepository: SpenseRepository,
    private val articleRepository: ArticleRepository,
    private val notificationRepository: NotificationRepository,
    private val firebaseAuth: FirebaseAuth
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(SpenseUiState())
    val uiState: StateFlow<SpenseUiState> = _uiState.asStateFlow()
    
    init {
        loadPosts()
        // Load user quota when ViewModel is initialized
        firebaseAuth.currentUser?.uid?.let { userId ->
            loadUserQuota(userId)
            loadUserPoints(userId)
        }
    }
    
    fun onEvent(event: SpenseUiEvent) {
        when (event) {
            is SpenseUiEvent.LoadPosts -> loadPosts()
            is SpenseUiEvent.LoadUserPosts -> loadUserPosts(event.userId)
            is SpenseUiEvent.LikePost -> likePost(event.postId)
            is SpenseUiEvent.DislikePost -> dislikePost(event.postId)
            is SpenseUiEvent.UnlikePost -> unlikePost(event.postId)
            is SpenseUiEvent.UndislikePost -> undislikePost(event.postId)
            is SpenseUiEvent.CommentOnPost -> commentOnPost(event.postId)
            is SpenseUiEvent.CreatePost -> createPost(event.post)
            is SpenseUiEvent.LoadComments -> loadComments(event.postId)
            is SpenseUiEvent.CreateComment -> createComment(event.comment)
            is SpenseUiEvent.DeletePost -> deletePost(event.postId)
            is SpenseUiEvent.ClearComments -> clearComments()
            is SpenseUiEvent.LoadUserQuota -> loadUserQuota(event.userId)
            is SpenseUiEvent.PurchaseQuota -> purchaseQuota(event.quotaAmount, event.price)
            is SpenseUiEvent.LoadQuotaTransactionHistory -> loadQuotaTransactionHistory(event.userId)
        }
    }
    
    private fun loadPosts() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            spenseRepository.getAllPosts()
                .catch { exception ->
                    println("Error loading posts: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
                .collect { posts ->
                    println("Received ${posts.size} posts in ViewModel")
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        posts = posts,
                        error = null
                    )
                }
        }
    }
    
    private fun loadUserPosts(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingUserPosts = true)
            
            spenseRepository.getUserPosts(userId)
                .catch { exception ->
                    println("Error loading user posts: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoadingUserPosts = false,
                        error = exception.message
                    )
                }
                .collect { posts ->
                    println("Received ${posts.size} user posts in ViewModel")
                    _uiState.value = _uiState.value.copy(
                        isLoadingUserPosts = false,
                        userPosts = posts,
                        error = null
                    )
                }
        }
    }
    
    private fun createPost(post: SpensePost) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            // Check if user has quota before creating post
            val currentUser = firebaseAuth.currentUser
            if (currentUser == null) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "User not authenticated"
                )
                return@launch
            }
            
            // Check quota
            val currentQuota = _uiState.value.userQuota
            if (currentQuota == null || !currentQuota.hasQuota()) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = "You have no remaining quota. Please purchase more quota to create posts."
                )
                return@launch
            }
            
            // Use quota first
            spenseRepository.useQuota(currentUser.uid)
                .onSuccess {
                    // Then create the post
                    spenseRepository.createPost(post)
                        .onSuccess {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = null
                            )
                        }
                        .onFailure { exception ->
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = exception.message
                            )
                        }
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }
    
    private fun likePost(postId: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            _uiState.value = _uiState.value.copy(error = "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            spenseRepository.likePost(postId, currentUser.uid)
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    private fun dislikePost(postId: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            _uiState.value = _uiState.value.copy(error = "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            spenseRepository.dislikePost(postId, currentUser.uid)
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    private fun unlikePost(postId: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            _uiState.value = _uiState.value.copy(error = "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            spenseRepository.unlikePost(postId, currentUser.uid)
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    private fun undislikePost(postId: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            _uiState.value = _uiState.value.copy(error = "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            spenseRepository.undislikePost(postId, currentUser.uid)
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    private fun commentOnPost(postId: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            _uiState.value = _uiState.value.copy(error = "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            spenseRepository.addComment(postId, currentUser.uid)
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    private fun loadComments(postId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingComments = true)
            
            spenseRepository.getComments(postId)
                .catch { exception ->
                    println("Error loading comments: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoadingComments = false,
                        error = exception.message
                    )
                }
                .collect { comments ->
                    println("Comments loaded: ${comments.size} comments")
                    _uiState.value = _uiState.value.copy(
                        isLoadingComments = false,
                        comments = comments,
                        error = null
                    )
                }
        }
    }
    
    private fun createComment(comment: SpenseComment) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            spenseRepository.createComment(comment)
                .onSuccess { _ ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                    // Also increment the comment count on the post
                    spenseRepository.addComment(comment.postId, comment.authorId)
                    
                    // Send notification to post author (if not commenting on own post)
                    val post = _uiState.value.posts.find { it.id == comment.postId }
                    if (post != null && post.authorId != comment.authorId) {
                        launch {
                            try {
                                // Get commenter's user info for the notification
                                // Note: comment.authorName already has the username
                                notificationRepository.createSpenseCommentNotification(
                                    recipientUserId = post.authorId,
                                    commenterUsername = comment.authorName,
                                    commenterAvatarUrl = null, // Could be enhanced to include avatar
                                    postId = post.id,
                                    commentText = comment.text
                                )
                            } catch (e: Exception) {
                                // Silently fail for notification sending
                            }
                        }
                    }
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }
    
    private fun deletePost(postId: String) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            _uiState.value = _uiState.value.copy(error = "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            spenseRepository.deletePost(postId, currentUser.uid)
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
        }
    }
    
    private fun clearComments() {
        _uiState.value = _uiState.value.copy(comments = emptyList())
    }
    
    private fun loadUserQuota(userId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingQuota = true)
            
            // First check if quota exists, if not initialize it
            try {
                spenseRepository.initializeUserQuota(userId)
                    .onSuccess {
                        println("Quota initialized for user $userId")
                    }
                    .onFailure { exception ->
                        println("Quota might already exist or error: ${exception.message}")
                    }
            } catch (e: Exception) {
                println("Error initializing quota: ${e.message}")
            }
            
            // Then load the quota
            spenseRepository.getUserQuota(userId)
                .catch { exception ->
                    println("Error loading user quota: ${exception.message}")
                    _uiState.value = _uiState.value.copy(
                        isLoadingQuota = false,
                        error = exception.message
                    )
                }
                .collect { quota ->
                    println("User quota loaded: $quota")
                    _uiState.value = _uiState.value.copy(
                        isLoadingQuota = false,
                        userQuota = quota,
                        error = null
                    )
                }
        }
    }
    
    private fun purchaseQuota(quotaAmount: Int, price: Long) {
        val currentUser = firebaseAuth.currentUser
        if (currentUser == null) {
            _uiState.value = _uiState.value.copy(error = "User not authenticated")
            return
        }
        
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            
            spenseRepository.purchaseQuota(currentUser.uid, quotaAmount, price, _uiState.value.userPoints)
                .onSuccess { transaction ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = null
                    )
                    println("Quota purchased successfully: $transaction")
                }
                .onFailure { exception ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = exception.message
                    )
                }
        }
    }
    
    private fun loadQuotaTransactionHistory(userId: String) {
        viewModelScope.launch {
            spenseRepository.getQuotaTransactionHistory(userId)
                .catch { exception ->
                    println("Error loading quota transaction history: ${exception.message}")
                    _uiState.value = _uiState.value.copy(error = exception.message)
                }
                .collect { transactions ->
                    _uiState.value = _uiState.value.copy(
                        quotaTransactions = transactions,
                        error = null
                    )
                }
        }
    }
    
    private fun loadUserPoints(userId: String) {
        viewModelScope.launch {
            articleRepository.getUserTotalPoints(userId)
                .catch { exception ->
                    println("Error loading user points: ${exception.message}")
                }
                .collect { totalPoints ->
                    _uiState.value = _uiState.value.copy(userPoints = totalPoints)
                }
        }
    }
}

