package com.litegral.sakuin.domain.repository

import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.CoinchTransaction
import com.litegral.sakuin.domain.model.Vote
import com.litegral.sakuin.domain.model.VoteSession
import com.litegral.sakuin.domain.model.VoteStats
import kotlinx.coroutines.flow.Flow
import java.io.File

interface CoinchRepository {
    
    /**
     * Create a new Coinch savings plan
     */
    suspend fun createPlan(plan: CoinchPlan): AuthResult<String>
    
    /**
     * Get all plans for a specific user (as creator or member)
     */
    suspend fun getUserPlans(username: String): Flow<List<CoinchPlan>>
    
    /**
     * Get a specific plan by ID
     */
    suspend fun getPlanById(planId: String): AuthResult<CoinchPlan>
    
    /**
     * Update a plan
     */
    suspend fun updatePlan(plan: CoinchPlan): AuthResult<Unit>
    
    /**
     * Update plan status
     */
    suspend fun updatePlanStatus(
        planId: String,
        status: com.litegral.sakuin.domain.model.CoinchPlanStatus
    ): AuthResult<Unit>
    
    /**
     * Delete a plan
     */
    suspend fun deletePlan(planId: String): AuthResult<Unit>
    
    /**
     * Create an initial transfer transaction
     */
    suspend fun createInitialTransfer(transaction: CoinchTransaction): AuthResult<String>
    
    /**
     * Get all transactions for a plan
     */
    suspend fun getPlanTransactions(planId: String): Flow<List<CoinchTransaction>>
    
    /**
     * Update transaction status
     */
    suspend fun updateTransactionStatus(
        transactionId: String,
        status: com.litegral.sakuin.domain.model.CoinchTransactionStatus,
        verifiedBy: String?
    ): AuthResult<Unit>
    
    /**
     * Generate a unique account number for a plan
     */
    fun generateAccountNumber(): String
    
    /**
     * Generate a unique code for transaction verification
     */
    fun generateUniqueCode(): Int
    
    // ============ Voting Methods ============
    
    /**
     * Create a new vote session for early withdrawal
     */
    suspend fun createVoteSession(
        planId: String,
        createdBy: String,
        durationHours: Int = 6
    ): AuthResult<VoteSession>
    
    /**
     * Submit a vote for a session
     */
    suspend fun submitVote(
        voteSessionId: String,
        planId: String,
        userId: String,
        username: String,
        vote: Boolean
    ): AuthResult<Vote>
    
    /**
     * Get active vote session for a plan
     */
    suspend fun getActiveVoteSession(planId: String): Flow<VoteSession?>
    
    /**
     * Get all votes for a session with real-time updates
     */
    suspend fun getVotesForSession(voteSessionId: String): Flow<List<Vote>>
    
    /**
     * Check if user has voted in a session
     */
    suspend fun hasUserVoted(voteSessionId: String, username: String): Boolean
    
    /**
     * Get user's vote in a session
     */
    suspend fun getUserVote(voteSessionId: String, username: String): Boolean?
    
    /**
     * Calculate vote statistics
     */
    suspend fun getVoteStats(voteSessionId: String, totalMembers: Int): Flow<VoteStats>
    
    /**
     * Finalize vote session and update status
     */
    suspend fun finalizeVoteSession(voteSessionId: String): AuthResult<VoteSession>
    
    /**
     * Cancel a vote session
     */
    suspend fun cancelVoteSession(voteSessionId: String): AuthResult<Unit>
    
    // ============ Document Upload Methods ============
    
    /**
     * Upload surat kuasa document to Firebase Storage
     * @param planId The plan ID this document belongs to
     * @param file The file to upload
     * @return URL of the uploaded document
     */
    suspend fun uploadSuratKuasa(planId: String, file: File): AuthResult<String>
    
    /**
     * Update plan with surat kuasa URL
     */
    suspend fun updatePlanSuratKuasa(planId: String, documentUrl: String): AuthResult<Unit>
}
