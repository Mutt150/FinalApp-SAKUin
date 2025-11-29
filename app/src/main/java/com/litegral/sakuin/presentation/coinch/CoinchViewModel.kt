package com.litegral.sakuin.presentation.coinch

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.CoinchPlanStatus
import com.litegral.sakuin.domain.model.CoinchTransaction
import com.litegral.sakuin.domain.model.CoinchTransactionType
import com.litegral.sakuin.domain.model.CoinchTransactionStatus
import com.litegral.sakuin.domain.model.Vote
import com.litegral.sakuin.domain.model.VoteSession
import com.litegral.sakuin.domain.model.VoteStats
import com.litegral.sakuin.domain.repository.AuthRepository
import com.litegral.sakuin.domain.repository.CoinchRepository
import com.litegral.sakuin.domain.repository.UserRepository
import com.litegral.sakuin.domain.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import com.google.firebase.Timestamp
import java.util.Calendar

class CoinchViewModel(
    val coinchRepository: CoinchRepository, // Make public for direct access in compose
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository,
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CoinchUiState())
    val uiState: StateFlow<CoinchUiState> = _uiState.asStateFlow()

    init {
        loadPlans()
    }

    fun onEvent(event: CoinchUiEvent) {
        when (event) {
            is CoinchUiEvent.LoadPlans -> loadPlans()
            is CoinchUiEvent.SelectTab -> {
                _uiState.value = _uiState.value.copy(selectedTab = event.tabIndex)
            }
            is CoinchUiEvent.RefreshPlans -> loadPlans()
            is CoinchUiEvent.ClearError -> {
                _uiState.value = _uiState.value.copy(error = null)
            }
        }
    }

    private fun loadPlans() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser != null) {
                    // Get user profile to get username
                    when (val result = userRepository.getUserProfile(currentUser.uid)) {
                        is AuthResult.Success -> {
                            val username = result.data.username
                            
                            // Listen to plans
                            coinchRepository.getUserPlans(username).collect { plans ->
                                _uiState.value = _uiState.value.copy(
                                    plans = plans,
                                    isLoading = false,
                                    error = null
                                )
                            }
                        }
                        is AuthResult.Error -> {
                            _uiState.value = _uiState.value.copy(
                                isLoading = false,
                                error = result.exception.message ?: "Failed to load user profile"
                            )
                        }
                        is AuthResult.Loading -> {
                            // Keep loading state
                        }
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        error = "User not logged in"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load plans"
                )
            }
        }
    }

    fun createPlan(
        title: String,
        goalAmount: Long,
        durationMonths: Int,
        bankName: String,
        memberUsernames: List<String>,
        onSuccess: (String) -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser == null) {
                    onError("User not logged in")
                    return@launch
                }

                // Get user profile
                when (val userResult = userRepository.getUserProfile(currentUser.uid)) {
                    is AuthResult.Success -> {
                        val creatorUsername = userResult.data.username
                        val accountNumber = coinchRepository.generateAccountNumber()
                        val uniqueCode = coinchRepository.generateUniqueCode()
                        
                        // Calculate end date
                        val calendar = Calendar.getInstance()
                        calendar.add(Calendar.MONTH, durationMonths)
                        val endDate = Timestamp(calendar.time)
                        
                        // Only include creator as active member initially
                        // Invited users go to pendingInvitations until they accept
                        val activeMembersList = listOf(creatorUsername)
                        val pendingInvitationsList = memberUsernames.filter { it != creatorUsername }
                        
                        // Calculate monthly contribution based on total expected members (active + pending)
                        val totalExpectedMembers = activeMembersList.size + pendingInvitationsList.size
                        // Round down to ensure we don't exceed goal (last payment will be adjusted)
                        val monthlyContribution = (goalAmount / totalExpectedMembers / durationMonths)
                        
                        val plan = CoinchPlan(
                            title = title,
                            goalAmount = goalAmount,
                            durationMonths = durationMonths,
                            bankName = bankName,
                            accountNumber = accountNumber,
                            status = CoinchPlanStatus.ACTIVE,
                            currentBalance = 0,
                            monthlyContribution = monthlyContribution,
                            adminFee = 5000,
                            uniqueCode = uniqueCode,
                            memberUsernames = activeMembersList, // Only creator initially
                            pendingInvitations = pendingInvitationsList, // Invited users
                            creatorUserId = creatorUsername,
                            startDate = Timestamp.now(),
                            endDate = endDate
                        )

                        when (val result = coinchRepository.createPlan(plan)) {
                            is AuthResult.Success -> {
                                val planId = result.data
                                
                                // Send notifications to invited members
                                pendingInvitationsList.forEach { memberUsername ->
                                    launch {
                                        try {
                                            // Get member's user ID by username
                                            when (val userIdResult = userRepository.getUserIdByUsername(memberUsername)) {
                                                is AuthResult.Success -> {
                                                    val recipientUserId = userIdResult.data
                                                    val creatorProfile = userResult.data
                                                    
                                                    notificationRepository.createCoinchInvitationNotification(
                                                        recipientUserId = recipientUserId,
                                                        senderUsername = creatorUsername,
                                                        senderAvatarUrl = creatorProfile.profilePictureUrl,
                                                        planId = planId,
                                                        planTitle = title
                                                    )
                                                }
                                                else -> {
                                                    // Silently fail for notification sending
                                                }
                                            }
                                        } catch (e: Exception) {
                                            // Silently fail for notification sending
                                        }
                                    }
                                }
                                
                                onSuccess(planId)
                            }
                            is AuthResult.Error -> {
                                onError(result.exception.message ?: "Failed to create plan")
                            }
                            is AuthResult.Loading -> {
                                // Should not happen
                            }
                        }
                    }
                    is AuthResult.Error -> {
                        onError(userResult.exception.message ?: "Failed to get user profile")
                    }
                    is AuthResult.Loading -> {
                        // Should not happen
                    }
                }
            } catch (e: Exception) {
                onError(e.message ?: "Failed to create plan")
            }
        }
    }

    fun createInitialTransfer(
        planId: String,
        amount: Long,
        uniqueCode: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser == null) {
                    onError("User not logged in")
                    return@launch
                }

                // Get user profile
                when (val userResult = userRepository.getUserProfile(currentUser.uid)) {
                    is AuthResult.Success -> {
                        val username = userResult.data.username
                        
                        val transaction = CoinchTransaction(
                            planId = planId,
                            userId = currentUser.uid,
                            username = username,
                            amount = amount,
                            type = CoinchTransactionType.INITIAL_TRANSFER,
                            status = CoinchTransactionStatus.PENDING,
                            uniqueCode = uniqueCode,
                            description = "Initial transfer for plan"
                        )

                        when (val result = coinchRepository.createInitialTransfer(transaction)) {
                            is AuthResult.Success -> {
                                // For demo purposes, automatically verify the transaction
                                // In production, this would be done by an admin or payment gateway
                                coinchRepository.updateTransactionStatus(
                                    result.data,
                                    CoinchTransactionStatus.VERIFIED,
                                    "system"
                                )
                                
                                // Add unique code to user's achievements as bonus points
                                userRepository.addAchievementPoints(
                                    uid = currentUser.uid,
                                    points = uniqueCode,
                                    description = "Bonus poin dari kode unik transfer Coinch"
                                )
                                
                                // Update plan balance
                                when (val planResult = coinchRepository.getPlanById(planId)) {
                                    is AuthResult.Success -> {
                                        val plan = planResult.data
                                        
                                        // For initial transfer, don't subtract admin fee - it goes to platform separately
                                        // Just add the contributed amount to plan balance
                                        val amountToAddToPlan = amount
                                        val newBalance = plan.currentBalance + amountToAddToPlan
                                        
                                        // Check if this is approaching the last payment
                                        val remainingAmount = plan.goalAmount - newBalance
                                        
                                        // If remaining amount is less than one regular payment, we're at or near the end
                                        // Adjust to exact goal to handle rounding
                                        val finalBalance = if (remainingAmount <= plan.monthlyContribution && newBalance >= (plan.goalAmount - plan.monthlyContribution * plan.memberUsernames.size)) {
                                            // We're in the last round of payments - adjust to exact goal
                                            plan.goalAmount.coerceAtMost(newBalance)
                                        } else if (newBalance >= plan.goalAmount) {
                                            // Already reached or exceeded goal
                                            plan.goalAmount
                                        } else {
                                            // Normal payment - just add the amount
                                            newBalance
                                        }
                                        
                                        // Check if goal is reached and update status to COMPLETED
                                        val isGoalReached = finalBalance >= plan.goalAmount
                                        val newStatus = if (isGoalReached) CoinchPlanStatus.COMPLETED else plan.status
                                        
                                        val updatedPlan = plan.copy(
                                            currentBalance = finalBalance,
                                            status = newStatus,
                                            completedAt = if (isGoalReached) Timestamp.now() else plan.completedAt
                                        )
                                        coinchRepository.updatePlan(updatedPlan)
                                    }
                                    else -> {}
                                }
                                
                                onSuccess()
                            }
                            is AuthResult.Error -> {
                                onError(result.exception.message ?: "Failed to create transaction")
                            }
                            is AuthResult.Loading -> {
                                // Should not happen
                            }
                        }
                    }
                    is AuthResult.Error -> {
                        onError(userResult.exception.message ?: "Failed to get user profile")
                    }
                    is AuthResult.Loading -> {
                        // Should not happen
                    }
                }
            } catch (e: Exception) {
                onError(e.message ?: "Failed to create transaction")
            }
        }
    }

    fun createMonthlyDeposit(
        planId: String,
        amount: Long,
        uniqueCode: Int,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser == null) {
                    onError("User not logged in")
                    return@launch
                }

                // Get user profile
                when (val userResult = userRepository.getUserProfile(currentUser.uid)) {
                    is AuthResult.Success -> {
                        val username = userResult.data.username
                        
                        // Get plan to calculate which month this is
                        when (val planResult = coinchRepository.getPlanById(planId)) {
                            is AuthResult.Success -> {
                                val plan = planResult.data
                                
                                // Get member's transaction history to calculate which month
                                val memberTransactions = getMemberTransactions(planId, username)
                                    .filter { it.status == CoinchTransactionStatus.VERIFIED }
                                
                                // Count how many payments this member has made (including initial transfer)
                                val paymentCount = memberTransactions.size
                                val monthNumber = paymentCount  // If they have 1 payment (initial), this is month 2, etc.
                                
                                val transaction = CoinchTransaction(
                                    planId = planId,
                                    userId = currentUser.uid,
                                    username = username,
                                    amount = amount,
                                    type = CoinchTransactionType.DEPOSIT,
                                    status = CoinchTransactionStatus.PENDING,
                                    uniqueCode = uniqueCode,
                                    description = "Monthly payment for month $monthNumber"
                                )

                                when (val result = coinchRepository.createInitialTransfer(transaction)) {
                                    is AuthResult.Success -> {
                                        // For demo purposes, automatically verify the transaction
                                        coinchRepository.updateTransactionStatus(
                                            result.data,
                                            CoinchTransactionStatus.VERIFIED,
                                            "system"
                                        )
                                        
                                        // Add unique code to user's achievements as bonus points
                                        userRepository.addAchievementPoints(
                                            uid = currentUser.uid,
                                            points = uniqueCode,
                                            description = "Bonus poin dari kode unik transfer Coinch"
                                        )
                                        
                                        // Update plan balance
                                        val newBalance = plan.currentBalance + amount
                                        
                                        // Check if this is approaching the last payment
                                        val remainingAmount = plan.goalAmount - newBalance
                                        
                                        // If remaining amount is less than one regular payment, we're at or near the end
                                        val finalBalance = if (remainingAmount <= plan.monthlyContribution && newBalance >= (plan.goalAmount - plan.monthlyContribution * plan.memberUsernames.size)) {
                                            plan.goalAmount.coerceAtMost(newBalance)
                                        } else if (newBalance >= plan.goalAmount) {
                                            plan.goalAmount
                                        } else {
                                            newBalance
                                        }
                                        
                                        val isGoalReached = finalBalance >= plan.goalAmount
                                        val newStatus = if (isGoalReached) CoinchPlanStatus.COMPLETED else plan.status
                                        
                                        val updatedPlan = plan.copy(
                                            currentBalance = finalBalance,
                                            status = newStatus,
                                            completedAt = if (isGoalReached) Timestamp.now() else plan.completedAt
                                        )
                                        coinchRepository.updatePlan(updatedPlan)
                                        
                                        onSuccess()
                                    }
                                    is AuthResult.Error -> {
                                        onError(result.exception.message ?: "Failed to create transaction")
                                    }
                                    is AuthResult.Loading -> {
                                        // Should not happen
                                    }
                                }
                            }
                            is AuthResult.Error -> {
                                onError(planResult.exception.message ?: "Failed to get plan details")
                            }
                            is AuthResult.Loading -> {
                                // Should not happen
                            }
                        }
                    }
                    is AuthResult.Error -> {
                        onError(userResult.exception.message ?: "Failed to get user profile")
                    }
                    is AuthResult.Loading -> {
                        // Should not happen
                    }
                }
            } catch (e: Exception) {
                onError(e.message ?: "Failed to create deposit")
            }
        }
    }

    fun getActivePlans(): List<CoinchPlan> {
        return _uiState.value.plans.filter { it.status == CoinchPlanStatus.ACTIVE }
    }

    fun getCompletedPlans(): List<CoinchPlan> {
        return _uiState.value.plans.filter { it.status == CoinchPlanStatus.COMPLETED }
    }
    
    /**
     * Mark a plan as completed
     */
    fun markPlanAsCompleted(
        planId: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            when (val result = coinchRepository.updatePlanStatus(
                planId = planId,
                status = CoinchPlanStatus.COMPLETED
            )) {
                is AuthResult.Success -> {
                    onSuccess()
                }
                is AuthResult.Error -> {
                    onError(result.exception.message ?: "Failed to update plan status")
                }
                is AuthResult.Loading -> {
                    // Loading state - no action needed
                }
            }
        }
    }
    
    suspend fun getCurrentUsername(): String? {
        return try {
            val currentUser = authRepository.getCurrentUser()
            if (currentUser != null) {
                when (val result = userRepository.getUserProfile(currentUser.uid)) {
                    is AuthResult.Success -> result.data.username
                    else -> null
                }
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun getPlanById(planId: String): CoinchPlan? {
        return try {
            when (val result = coinchRepository.getPlanById(planId)) {
                is AuthResult.Success -> result.data
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun getMemberTransactions(planId: String, username: String): List<CoinchTransaction> {
        return try {
            coinchRepository.getPlanTransactions(planId).first().filter { 
                it.username == username && 
                it.status == CoinchTransactionStatus.VERIFIED 
            }
        } catch (e: Exception) {
            emptyList()
        }
    }
    
    /**
     * Get all transactions for a plan
     */
    suspend fun getPlanTransactions(planId: String): Flow<List<CoinchTransaction>> {
        return coinchRepository.getPlanTransactions(planId)
    }
    
    // ============ Voting Methods ============
    
    /**
     * Create or get active vote session for a plan
     */
    suspend fun getOrCreateVoteSession(planId: String): VoteSession? {
        return try {
            val currentUser = authRepository.getCurrentUser()
            if (currentUser == null) return null
            
            // Get user profile
            val userResult = userRepository.getUserProfile(currentUser.uid)
            if (userResult !is AuthResult.Success) return null
            
            val username = userResult.data.username
            
            // Check for existing active session
            val existingSession = coinchRepository.getActiveVoteSession(planId).first()
            if (existingSession != null) {
                return existingSession
            }
            
            // Create new session (6 hours duration)
            when (val result = coinchRepository.createVoteSession(planId, username, 6)) {
                is AuthResult.Success -> result.data
                else -> null
            }
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Submit a vote
     */
    fun submitVote(
        voteSessionId: String,
        planId: String,
        vote: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser == null) {
                    onError("User not logged in")
                    return@launch
                }
                
                val userResult = userRepository.getUserProfile(currentUser.uid)
                if (userResult !is AuthResult.Success) {
                    onError("Failed to get user profile")
                    return@launch
                }
                
                val username = userResult.data.username
                
                when (val result = coinchRepository.submitVote(
                    voteSessionId = voteSessionId,
                    planId = planId,
                    userId = currentUser.uid,
                    username = username,
                    vote = vote
                )) {
                    is AuthResult.Success -> onSuccess()
                    is AuthResult.Error -> onError(result.exception.message ?: "Failed to submit vote")
                    else -> onError("Unknown error")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Failed to submit vote")
            }
        }
    }
    
    /**
     * Check if current user has voted
     */
    suspend fun hasCurrentUserVoted(voteSessionId: String): Boolean {
        return try {
            val currentUser = authRepository.getCurrentUser() ?: return false
            val userResult = userRepository.getUserProfile(currentUser.uid)
            if (userResult !is AuthResult.Success) return false
            
            val username = userResult.data.username
            coinchRepository.hasUserVoted(voteSessionId, username)
        } catch (e: Exception) {
            false
        }
    }
    
    /**
     * Get current user's vote
     */
    suspend fun getCurrentUserVote(voteSessionId: String): Boolean? {
        return try {
            val currentUser = authRepository.getCurrentUser() ?: return null
            val userResult = userRepository.getUserProfile(currentUser.uid)
            if (userResult !is AuthResult.Success) return null
            
            val username = userResult.data.username
            coinchRepository.getUserVote(voteSessionId, username)
        } catch (e: Exception) {
            null
        }
    }
    
    /**
     * Cancel a vote session
     */
    fun cancelVoteSession(
        voteSessionId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                when (val result = coinchRepository.cancelVoteSession(voteSessionId)) {
                    is AuthResult.Success -> onSuccess()
                    is AuthResult.Error -> onError(result.exception.message ?: "Failed to cancel vote")
                    else -> onError("Unknown error")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Failed to cancel vote")
            }
        }
    }

    /**
     * Mark a plan as withdrawn after successful withdrawal
     */
    fun markPlanAsWithdrawn(
        planId: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                when (val result = coinchRepository.updatePlanStatus(planId, CoinchPlanStatus.WITHDRAWN)) {
                    is AuthResult.Success -> {
                        // Reload plans to update UI
                        loadPlans()
                        onSuccess()
                    }
                    is AuthResult.Error -> onError(result.exception.message ?: "Failed to update plan status")
                    else -> onError("Unknown error")
                }
            } catch (e: Exception) {
                onError(e.message ?: "Failed to update plan status")
            }
        }
    }
    
    // ============ Document Upload Methods ============
    
    /**
     * Upload surat kuasa document for a plan
     */
    fun uploadSuratKuasa(
        planId: String,
        file: java.io.File,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            try {
                // Upload file to Firebase Storage
                when (val uploadResult = coinchRepository.uploadSuratKuasa(planId, file)) {
                    is AuthResult.Success -> {
                        val documentUrl = uploadResult.data
                        
                        // Update plan with document URL
                        when (val updateResult = coinchRepository.updatePlanSuratKuasa(planId, documentUrl)) {
                            is AuthResult.Success -> {
                                // Clean up the temporary file
                                try {
                                    file.delete()
                                } catch (e: Exception) {
                                    // Ignore cleanup errors
                                }
                                onSuccess()
                            }
                            is AuthResult.Error -> {
                                onError(updateResult.exception.message ?: "Failed to update plan with document")
                            }
                            is AuthResult.Loading -> {
                                // Should not happen
                            }
                        }
                    }
                    is AuthResult.Error -> {
                        onError(uploadResult.exception.message ?: "Failed to upload document")
                    }
                    is AuthResult.Loading -> {
                        // Should not happen
                    }
                }
            } catch (e: Exception) {
                onError(e.message ?: "Failed to upload document")
            }
        }
    }
}
