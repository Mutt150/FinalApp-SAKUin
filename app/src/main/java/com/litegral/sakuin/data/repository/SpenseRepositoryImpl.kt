package com.litegral.sakuin.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.litegral.sakuin.domain.model.SpensePost
import com.litegral.sakuin.domain.model.SpenseInteractions
import com.litegral.sakuin.domain.model.SpenseComment
import com.litegral.sakuin.domain.model.SpenseQuota
import com.litegral.sakuin.domain.model.QuotaTransaction
import com.litegral.sakuin.domain.model.QuotaTransactionType
import com.litegral.sakuin.domain.model.QuotaTransactionStatus
import com.litegral.sakuin.domain.repository.SpenseRepository
import com.litegral.sakuin.domain.repository.UserRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class SpenseRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val articleRepository: ArticleRepository,
    private val userRepository: UserRepository
) : SpenseRepository {
    
    private val postsCollection = firestore.collection("spense_posts")
    private val commentsCollection = firestore.collection("spense_comments")
    private val quotaCollection = firestore.collection("spense_quota")
    private val quotaTransactionsCollection = firestore.collection("spense_quota_transactions")
    
    override suspend fun getAllPosts(): Flow<List<SpensePost>> = callbackFlow {
        // First, try to get initial data
        try {
            val initialSnapshot = postsCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val initialPosts = initialSnapshot.documents.mapNotNull { document ->
                try {
                    val post = document.toObject(SpensePost::class.java)
                    post?.copy(id = document.id)
                } catch (e: Exception) {
                    println("Error mapping initial document ${document.id}: ${e.message}")
                    null
                }
            }
            println("Initial fetch: ${initialPosts.size} posts from Firestore")
            trySend(initialPosts)
        } catch (e: Exception) {
            println("Error in initial fetch: ${e.message}")
            trySend(emptyList())
        }
        
        // Then set up the listener for real-time updates
        val listener = postsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("Firestore listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val posts = snapshot.documents.mapNotNull { document ->
                        try {
                            val post = document.toObject(SpensePost::class.java)
                            post?.copy(id = document.id)
                        } catch (e: Exception) {
                            println("Error mapping document ${document.id}: ${e.message}")
                            null
                        }
                    }
                    println("Real-time update: ${posts.size} posts from Firestore")
                    trySend(posts)
                }
            }
        
        awaitClose { listener.remove() }
    }
    
    override suspend fun getUserPosts(userId: String): Flow<List<SpensePost>> = callbackFlow {
        // First, try to get initial data - fetch all posts and filter in memory to avoid index requirement
        try {
            val initialSnapshot = postsCollection
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val initialPosts = initialSnapshot.documents.mapNotNull { document ->
                try {
                    val post = document.toObject(SpensePost::class.java)
                    post?.copy(id = document.id)
                } catch (e: Exception) {
                    println("Error mapping initial user document ${document.id}: ${e.message}")
                    null
                }
            }.filter { it.authorId == userId }
            
            println("Initial user fetch: ${initialPosts.size} posts for user $userId")
            trySend(initialPosts)
        } catch (e: Exception) {
            println("Error in initial user fetch: ${e.message}")
            trySend(emptyList())
        }
        
        // Then set up the listener for real-time updates - listen to all posts and filter
        val listener = postsCollection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("User posts listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val posts = snapshot.documents.mapNotNull { document ->
                        try {
                            val post = document.toObject(SpensePost::class.java)
                            post?.copy(id = document.id)
                        } catch (e: Exception) {
                            println("Error mapping user document ${document.id}: ${e.message}")
                            null
                        }
                    }.filter { it.authorId == userId }
                    
                    println("Real-time user update: ${posts.size} posts for user $userId")
                    trySend(posts)
                }
            }
        
        awaitClose { listener.remove() }
    }
    
    override suspend fun createPost(post: SpensePost): Result<SpensePost> {
        return try {
            val documentRef = postsCollection.add(post).await()
            val createdPost = post.copy(id = documentRef.id)
            Result.success(createdPost)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun updatePostInteractions(
        postId: String, 
        interactions: SpenseInteractions
    ): Result<Unit> {
        return try {
            postsCollection.document(postId)
                .update("interactions", interactions)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun likePost(postId: String, userId: String): Result<Unit> {
        return try {
            val postRef = postsCollection.document(postId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(postRef)
                val post = snapshot.toObject(SpensePost::class.java)
                    ?: throw Exception("Post not found")
                
                val currentInteractions = post.interactions
                
                // Check if user already liked this post
                if (currentInteractions.likedBy.contains(userId)) {
                    throw Exception("User has already liked this post")
                }
                
                // Check if user previously disliked this post
                val wasDisliked = currentInteractions.dislikedBy.contains(userId)
                val newDislikedBy = if (wasDisliked) {
                    currentInteractions.dislikedBy - userId
                } else {
                    currentInteractions.dislikedBy
                }
                
                val updatedInteractions = currentInteractions.copy(
                    likes = currentInteractions.likes + 1,
                    dislikes = if (wasDisliked) currentInteractions.dislikes - 1 else currentInteractions.dislikes,
                    likedBy = currentInteractions.likedBy + userId,
                    dislikedBy = newDislikedBy
                )
                
                transaction.update(postRef, "interactions", updatedInteractions)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun dislikePost(postId: String, userId: String): Result<Unit> {
        return try {
            val postRef = postsCollection.document(postId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(postRef)
                val post = snapshot.toObject(SpensePost::class.java)
                    ?: throw Exception("Post not found")
                
                val currentInteractions = post.interactions
                
                // Check if user already disliked this post
                if (currentInteractions.dislikedBy.contains(userId)) {
                    throw Exception("User has already disliked this post")
                }
                
                // Check if user previously liked this post
                val wasLiked = currentInteractions.likedBy.contains(userId)
                val newLikedBy = if (wasLiked) {
                    currentInteractions.likedBy - userId
                } else {
                    currentInteractions.likedBy
                }
                
                val updatedInteractions = currentInteractions.copy(
                    likes = if (wasLiked) currentInteractions.likes - 1 else currentInteractions.likes,
                    dislikes = currentInteractions.dislikes + 1,
                    likedBy = newLikedBy,
                    dislikedBy = currentInteractions.dislikedBy + userId
                )
                
                transaction.update(postRef, "interactions", updatedInteractions)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun unlikePost(postId: String, userId: String): Result<Unit> {
        return try {
            val postRef = postsCollection.document(postId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(postRef)
                val post = snapshot.toObject(SpensePost::class.java)
                    ?: throw Exception("Post not found")
                
                val currentInteractions = post.interactions
                
                // Check if user has liked this post
                if (!currentInteractions.likedBy.contains(userId)) {
                    throw Exception("User has not liked this post")
                }
                
                val updatedInteractions = currentInteractions.copy(
                    likes = currentInteractions.likes - 1,
                    likedBy = currentInteractions.likedBy - userId
                )
                
                transaction.update(postRef, "interactions", updatedInteractions)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun undislikePost(postId: String, userId: String): Result<Unit> {
        return try {
            val postRef = postsCollection.document(postId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(postRef)
                val post = snapshot.toObject(SpensePost::class.java)
                    ?: throw Exception("Post not found")
                
                val currentInteractions = post.interactions
                
                // Check if user has disliked this post
                if (!currentInteractions.dislikedBy.contains(userId)) {
                    throw Exception("User has not disliked this post")
                }
                
                val updatedInteractions = currentInteractions.copy(
                    dislikes = currentInteractions.dislikes - 1,
                    dislikedBy = currentInteractions.dislikedBy - userId
                )
                
                transaction.update(postRef, "interactions", updatedInteractions)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun addComment(postId: String, userId: String): Result<Unit> {
        return try {
            val postRef = postsCollection.document(postId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(postRef)
                val post = snapshot.toObject(SpensePost::class.java)
                    ?: throw Exception("Post not found")
                
                val currentInteractions = post.interactions
                val updatedInteractions = currentInteractions.copy(
                    comments = currentInteractions.comments + 1
                )
                
                transaction.update(postRef, "interactions", updatedInteractions)
            }.await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getComments(postId: String): Flow<List<SpenseComment>> = callbackFlow {
        // Set up the real-time listener immediately for instant updates
        val listener = commentsCollection
            .whereEqualTo("postId", postId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("Comments listener error: ${error.message}")
                    // Don't close the flow on error, just send empty list
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val comments = snapshot.documents.mapNotNull { document ->
                        try {
                            val comment = document.toObject(SpenseComment::class.java)
                            comment?.copy(id = document.id)
                        } catch (e: Exception) {
                            println("Error mapping comment document ${document.id}: ${e.message}")
                            null
                        }
                    }.sortedBy { it.createdAt } // Sort in memory instead of Firestore
                    
                    println("Real-time comments update: ${comments.size} comments for post $postId")
                    trySend(comments)
                }
            }
        
        // Also try to get initial data for immediate display
        try {
            val initialSnapshot = commentsCollection
                .whereEqualTo("postId", postId)
                .get()
                .await()
            
            val initialComments = initialSnapshot.documents.mapNotNull { document ->
                try {
                    val comment = document.toObject(SpenseComment::class.java)
                    comment?.copy(id = document.id)
                } catch (e: Exception) {
                    println("Error mapping initial comment document ${document.id}: ${e.message}")
                    null
                }
            }.sortedBy { it.createdAt } // Sort in memory instead of Firestore
            
            println("Initial comments fetch: ${initialComments.size} comments for post $postId")
            trySend(initialComments)
        } catch (e: Exception) {
            println("Error in initial comment fetch: ${e.message}")
            // Don't send empty list here as the listener will handle it
        }
        
        awaitClose { listener.remove() }
    }
    
    override suspend fun createComment(comment: SpenseComment): Result<SpenseComment> {
        return try {
            // Fetch the user's profile picture URL
            val userResult = userRepository.getUserProfile(comment.authorId)
            val profilePictureUrl = when (userResult) {
                is com.litegral.sakuin.domain.model.AuthResult.Success -> userResult.data.profilePictureUrl
                else -> null
            }
            
            // Create comment with profile picture URL
            val commentWithProfile = comment.copy(authorProfilePictureUrl = profilePictureUrl)
            
            val documentRef = commentsCollection.add(commentWithProfile).await()
            val createdComment = commentWithProfile.copy(id = documentRef.id)
            Result.success(createdComment)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deletePost(postId: String, userId: String): Result<Unit> {
        return try {
            val postRef = postsCollection.document(postId)
            val post = postRef.get().await().toObject(SpensePost::class.java)
            
            if (post?.authorId != userId) {
                return Result.failure(Exception("Unauthorized: You can only delete your own posts"))
            }
            
            postRef.delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Quota Management Implementation
    override suspend fun getUserQuota(userId: String): Flow<SpenseQuota> = callbackFlow {
        val listener = quotaCollection.document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("Quota listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                
                if (snapshot != null && snapshot.exists()) {
                    val quota = snapshot.data?.let { SpenseQuota.fromMap(it) }
                        ?: SpenseQuota(userId = userId)
                    trySend(quota)
                } else {
                    // If no quota document exists, initialize with default values
                    trySend(SpenseQuota(userId = userId))
                }
            }
        
        awaitClose { listener.remove() }
    }
    
    override suspend fun initializeUserQuota(userId: String): Result<SpenseQuota> {
        return try {
            val defaultQuota = SpenseQuota(userId = userId)
            quotaCollection.document(userId)
                .set(defaultQuota.toMap())
                .await()
            Result.success(defaultQuota)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun purchaseQuota(userId: String, quotaAmount: Int, price: Long, userPoints: Int): Result<QuotaTransaction> {
        return try {
            // Check if user has enough points
            if (userPoints < price) {
                return Result.failure(Exception("Insufficient points. You need ${price} points but only have ${userPoints} points."))
            }
            
            // Deduct points from user
            val deductResult = articleRepository.deductUserPoints(
                userId = userId,
                points = price.toInt(),
                description = "Purchased $quotaAmount Spense posting quota"
            )
            
            if (deductResult.isFailure) {
                return Result.failure(deductResult.exceptionOrNull() ?: Exception("Failed to deduct points"))
            }
            
            val transaction = QuotaTransaction(
                userId = userId,
                quotaAmount = quotaAmount,
                price = price,
                transactionType = QuotaTransactionType.PURCHASE,
                status = QuotaTransactionStatus.COMPLETED
            )
            
            // Add transaction record
            val docRef = quotaTransactionsCollection.add(transaction.toMap()).await()
            val completedTransaction = transaction.copy(id = docRef.id)
            
            // Update user quota
            val quotaRef = quotaCollection.document(userId)
            firestore.runTransaction { transactionObj ->
                val snapshot = transactionObj.get(quotaRef)
                
                val currentQuota = if (snapshot.exists()) {
                    snapshot.data?.let { SpenseQuota.fromMap(it) } ?: SpenseQuota(userId = userId)
                } else {
                    SpenseQuota(userId = userId)
                }
                
                val newTotalQuota = currentQuota.totalQuota + quotaAmount
                val newRemainingQuota = currentQuota.remainingQuota + quotaAmount
                
                val updatedQuota = currentQuota.copy(
                    totalQuota = newTotalQuota,
                    remainingQuota = newRemainingQuota
                )
                
                transactionObj.set(quotaRef, updatedQuota.toMap())
            }.await()
            
            Result.success(completedTransaction)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun useQuota(userId: String): Result<Unit> {
        return try {
            val quotaRef = quotaCollection.document(userId)
            firestore.runTransaction { transaction ->
                val snapshot = transaction.get(quotaRef)
                
                val currentQuota = if (snapshot.exists()) {
                    snapshot.data?.let { SpenseQuota.fromMap(it) } ?: SpenseQuota(userId = userId)
                } else {
                    SpenseQuota(userId = userId)
                }
                
                if (currentQuota.remainingQuota <= 0) {
                    throw Exception("No quota remaining. Please purchase more quota.")
                }
                
                val updatedQuota = currentQuota.copy(
                    usedQuota = currentQuota.usedQuota + 1,
                    remainingQuota = currentQuota.remainingQuota - 1
                )
                
                transaction.set(quotaRef, updatedQuota.toMap())
            }.await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getQuotaTransactionHistory(userId: String): Flow<List<QuotaTransaction>> = callbackFlow {
        val listener = quotaTransactionsCollection
            .whereEqualTo("userId", userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    println("Quota transactions listener error: ${error.message}")
                    close(error)
                    return@addSnapshotListener
                }
                
                if (snapshot != null) {
                    val transactions = snapshot.documents.mapNotNull { document ->
                        try {
                            val data = document.data ?: return@mapNotNull null
                            QuotaTransaction(
                                id = document.id,
                                userId = data["userId"] as? String ?: "",
                                quotaAmount = (data["quotaAmount"] as? Long)?.toInt() ?: 0,
                                price = data["price"] as? Long ?: 0,
                                transactionDate = data["transactionDate"] as? Long ?: System.currentTimeMillis(),
                                transactionType = QuotaTransactionType.valueOf(
                                    data["transactionType"] as? String ?: QuotaTransactionType.PURCHASE.name
                                ),
                                status = QuotaTransactionStatus.valueOf(
                                    data["status"] as? String ?: QuotaTransactionStatus.PENDING.name
                                )
                            )
                        } catch (e: Exception) {
                            println("Error mapping quota transaction document ${document.id}: ${e.message}")
                            null
                        }
                    }.sortedByDescending { it.transactionDate }
                    
                    trySend(transactions)
                }
            }
        
        awaitClose { listener.remove() }
    }
    
}
