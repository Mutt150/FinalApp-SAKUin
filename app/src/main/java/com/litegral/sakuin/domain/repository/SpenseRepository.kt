package com.litegral.sakuin.domain.repository

import com.litegral.sakuin.domain.model.SpensePost
import com.litegral.sakuin.domain.model.SpenseInteractions
import com.litegral.sakuin.domain.model.SpenseComment
import com.litegral.sakuin.domain.model.SpenseQuota
import com.litegral.sakuin.domain.model.QuotaTransaction
import kotlinx.coroutines.flow.Flow

interface SpenseRepository {
    suspend fun getAllPosts(): Flow<List<SpensePost>>
    suspend fun getUserPosts(userId: String): Flow<List<SpensePost>>
    
    suspend fun createPost(post: SpensePost): Result<SpensePost>
    
    suspend fun updatePostInteractions(
        postId: String, 
        interactions: SpenseInteractions
    ): Result<Unit>
    
    suspend fun likePost(postId: String, userId: String): Result<Unit>
    
    suspend fun dislikePost(postId: String, userId: String): Result<Unit>
    
    suspend fun unlikePost(postId: String, userId: String): Result<Unit>
    
    suspend fun undislikePost(postId: String, userId: String): Result<Unit>
    
    suspend fun addComment(postId: String, userId: String): Result<Unit>
    
    suspend fun getComments(postId: String): Flow<List<SpenseComment>>
    
    suspend fun createComment(comment: SpenseComment): Result<SpenseComment>
    
    suspend fun deletePost(postId: String, userId: String): Result<Unit>
    
    // Quota management
    suspend fun getUserQuota(userId: String): Flow<SpenseQuota>
    
    suspend fun initializeUserQuota(userId: String): Result<SpenseQuota>
    
    suspend fun purchaseQuota(userId: String, quotaAmount: Int, price: Long, userPoints: Int): Result<QuotaTransaction>
    
    suspend fun useQuota(userId: String): Result<Unit>
    
    suspend fun getQuotaTransactionHistory(userId: String): Flow<List<QuotaTransaction>>
}
