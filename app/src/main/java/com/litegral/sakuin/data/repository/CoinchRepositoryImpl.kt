package com.litegral.sakuin.data.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.Timestamp
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.CoinchTransaction
import com.litegral.sakuin.domain.model.CoinchTransactionStatus
import com.litegral.sakuin.domain.model.Vote
import com.litegral.sakuin.domain.model.VoteSession
import com.litegral.sakuin.domain.model.VoteStats
import com.litegral.sakuin.domain.model.VoteStatus
import com.litegral.sakuin.domain.model.VoteType
import com.litegral.sakuin.domain.repository.CoinchRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.io.File
import java.util.Calendar
import kotlin.random.Random

class CoinchRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : CoinchRepository {

    companion object {
        private const val PLANS_COLLECTION = "coinch_plans"
        private const val TRANSACTIONS_COLLECTION = "coinch_transactions"
        private const val VOTE_SESSIONS_COLLECTION = "vote_sessions"
        private const val VOTES_COLLECTION = "votes"
    }

    override suspend fun createPlan(plan: CoinchPlan): AuthResult<String> {
        return try {
            val planId = if (plan.id.isEmpty()) {
                firestore.collection(PLANS_COLLECTION).document().id
            } else {
                plan.id
            }
            
            val planWithId = plan.copy(id = planId)
            
            firestore.collection(PLANS_COLLECTION)
                .document(planId)
                .set(planWithId.toMap())
                .await()
            
            AuthResult.Success(planId)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun getUserPlans(username: String): Flow<List<CoinchPlan>> = callbackFlow {
        // Fetch all plans and filter client-side to avoid complex composite index
        val listener = firestore.collection(PLANS_COLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val allPlans = snapshot.documents.mapNotNull { document ->
                        try {
                            CoinchPlan.fromMap(document.data ?: emptyMap())
                        } catch (e: Exception) {
                            null
                        }
                    }
                    
                    // Filter plans where user is creator or member
                    val userPlans = allPlans.filter { plan ->
                        plan.creatorUserId == username || plan.memberUsernames.contains(username)
                    }.sortedByDescending { it.createdAt.seconds }
                    
                    trySend(userPlans)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun getPlanById(planId: String): AuthResult<CoinchPlan> {
        return try {
            val document = firestore.collection(PLANS_COLLECTION)
                .document(planId)
                .get()
                .await()
            
            if (document.exists()) {
                val plan = CoinchPlan.fromMap(document.data ?: emptyMap())
                AuthResult.Success(plan)
            } else {
                AuthResult.Error(Exception("Plan not found"))
            }
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun updatePlan(plan: CoinchPlan): AuthResult<Unit> {
        return try {
            firestore.collection(PLANS_COLLECTION)
                .document(plan.id)
                .update(plan.toMap())
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun updatePlanStatus(
        planId: String,
        status: com.litegral.sakuin.domain.model.CoinchPlanStatus
    ): AuthResult<Unit> {
        return try {
            firestore.collection(PLANS_COLLECTION)
                .document(planId)
                .update("status", status.name)
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun deletePlan(planId: String): AuthResult<Unit> {
        return try {
            firestore.collection(PLANS_COLLECTION)
                .document(planId)
                .delete()
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun createInitialTransfer(transaction: CoinchTransaction): AuthResult<String> {
        return try {
            val transactionId = if (transaction.id.isEmpty()) {
                firestore.collection(TRANSACTIONS_COLLECTION).document().id
            } else {
                transaction.id
            }
            
            val transactionWithId = transaction.copy(id = transactionId)
            
            firestore.collection(TRANSACTIONS_COLLECTION)
                .document(transactionId)
                .set(transactionWithId.toMap())
                .await()
            
            AuthResult.Success(transactionId)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun getPlanTransactions(planId: String): Flow<List<CoinchTransaction>> = callbackFlow {
        val listener = firestore.collection(TRANSACTIONS_COLLECTION)
            .whereEqualTo("planId", planId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val transactions = snapshot.documents.mapNotNull { document ->
                        try {
                            CoinchTransaction.fromMap(document.data ?: emptyMap())
                        } catch (e: Exception) {
                            null
                        }
                    }.sortedByDescending { it.createdAt.seconds }
                    
                    trySend(transactions)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun updateTransactionStatus(
        transactionId: String,
        status: CoinchTransactionStatus,
        verifiedBy: String?
    ): AuthResult<Unit> {
        return try {
            val updates = mutableMapOf<String, Any>(
                "status" to status.name
            )
            
            if (verifiedBy != null) {
                updates["verifiedBy"] = verifiedBy
                updates["verifiedAt"] = com.google.firebase.Timestamp.now()
            }
            
            firestore.collection(TRANSACTIONS_COLLECTION)
                .document(transactionId)
                .update(updates)
                .await()
            
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override fun generateAccountNumber(): String {
        // Generate a 12-digit account number with spaces (e.g., "3847 2342 5578")
        val part1 = Random.nextInt(1000, 9999)
        val part2 = Random.nextInt(1000, 9999)
        val part3 = Random.nextInt(1000, 9999)
        return "$part1 $part2 $part3"
    }

    override fun generateUniqueCode(): Int {
        // Generate a 3-digit unique code (100-999)
        return Random.nextInt(100, 999)
    }

    // ============ Voting Implementation ============

    override suspend fun createVoteSession(
        planId: String,
        createdBy: String,
        durationHours: Int
    ): AuthResult<VoteSession> {
        return try {
            val sessionId = firestore.collection(VOTE_SESSIONS_COLLECTION).document().id
            
            val calendar = Calendar.getInstance()
            val startTime = Timestamp.now()
            calendar.timeInMillis = startTime.toDate().time
            calendar.add(Calendar.HOUR_OF_DAY, durationHours)
            val endTime = Timestamp(calendar.time)
            
            val voteSession = VoteSession(
                id = sessionId,
                planId = planId,
                type = VoteType.EARLY_WITHDRAWAL,
                startTime = startTime,
                endTime = endTime,
                status = VoteStatus.ACTIVE,
                requiredPercentage = 100, // All members must vote
                createdBy = createdBy,
                createdAt = startTime
            )
            
            firestore.collection(VOTE_SESSIONS_COLLECTION)
                .document(sessionId)
                .set(voteSession.toMap())
                .await()
            
            AuthResult.Success(voteSession)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun submitVote(
        voteSessionId: String,
        planId: String,
        userId: String,
        username: String,
        vote: Boolean
    ): AuthResult<Vote> {
        return try {
            // Check if user already voted
            val existingVotes = firestore.collection(VOTES_COLLECTION)
                .whereEqualTo("voteSessionId", voteSessionId)
                .whereEqualTo("username", username)
                .get()
                .await()
            
            if (!existingVotes.isEmpty) {
                return AuthResult.Error(Exception("User has already voted"))
            }
            
            val voteId = firestore.collection(VOTES_COLLECTION).document().id
            val voteData = Vote(
                id = voteId,
                voteSessionId = voteSessionId,
                planId = planId,
                userId = userId,
                username = username,
                vote = vote,
                timestamp = Timestamp.now()
            )
            
            firestore.collection(VOTES_COLLECTION)
                .document(voteId)
                .set(voteData.toMap())
                .await()
            
            AuthResult.Success(voteData)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun getActiveVoteSession(planId: String): Flow<VoteSession?> = callbackFlow {
        val listener = firestore.collection(VOTE_SESSIONS_COLLECTION)
            .whereEqualTo("planId", planId)
            .whereEqualTo("status", VoteStatus.ACTIVE.name)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val document = snapshot.documents.first()
                    try {
                        val session = VoteSession.fromMap(document.data ?: emptyMap())
                        trySend(session)
                    } catch (e: Exception) {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun getVotesForSession(voteSessionId: String): Flow<List<Vote>> = callbackFlow {
        val listener = firestore.collection(VOTES_COLLECTION)
            .whereEqualTo("voteSessionId", voteSessionId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val votes = snapshot.documents.mapNotNull { document ->
                        try {
                            Vote.fromMap(document.data ?: emptyMap())
                        } catch (e: Exception) {
                            null
                        }
                    }
                    trySend(votes)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun hasUserVoted(voteSessionId: String, username: String): Boolean {
        return try {
            val votes = firestore.collection(VOTES_COLLECTION)
                .whereEqualTo("voteSessionId", voteSessionId)
                .whereEqualTo("username", username)
                .get()
                .await()
            
            !votes.isEmpty
        } catch (e: Exception) {
            false
        }
    }

    override suspend fun getUserVote(voteSessionId: String, username: String): Boolean? {
        return try {
            val votes = firestore.collection(VOTES_COLLECTION)
                .whereEqualTo("voteSessionId", voteSessionId)
                .whereEqualTo("username", username)
                .limit(1)
                .get()
                .await()
            
            if (!votes.isEmpty) {
                Vote.fromMap(votes.documents.first().data ?: emptyMap()).vote
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    override suspend fun getVoteStats(voteSessionId: String, totalMembers: Int): Flow<VoteStats> = callbackFlow {
        val listener = firestore.collection(VOTES_COLLECTION)
            .whereEqualTo("voteSessionId", voteSessionId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val votes = snapshot.documents.mapNotNull { document ->
                        try {
                            Vote.fromMap(document.data ?: emptyMap())
                        } catch (e: Exception) {
                            null
                        }
                    }
                    
                    val agreeCount = votes.count { it.vote }
                    val disagreeCount = votes.count { !it.vote }
                    
                    val stats = VoteStats(
                        totalMembers = totalMembers,
                        votedCount = votes.size,
                        agreeCount = agreeCount,
                        disagreeCount = disagreeCount
                    )
                    
                    trySend(stats)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun finalizeVoteSession(voteSessionId: String): AuthResult<VoteSession> {
        return try {
            val document = firestore.collection(VOTE_SESSIONS_COLLECTION)
                .document(voteSessionId)
                .get()
                .await()
            
            if (!document.exists()) {
                return AuthResult.Error(Exception("Vote session not found"))
            }
            
            val session = VoteSession.fromMap(document.data ?: emptyMap())
            val votes = firestore.collection(VOTES_COLLECTION)
                .whereEqualTo("voteSessionId", voteSessionId)
                .get()
                .await()
            
            val agreeCount = votes.documents.count { 
                Vote.fromMap(it.data ?: emptyMap()).vote 
            }
            val disagreeCount = votes.documents.count { 
                !Vote.fromMap(it.data ?: emptyMap()).vote 
            }
            
            val newStatus = if (agreeCount > disagreeCount) {
                VoteStatus.PASSED
            } else {
                VoteStatus.FAILED
            }
            
            firestore.collection(VOTE_SESSIONS_COLLECTION)
                .document(voteSessionId)
                .update("status", newStatus.name)
                .await()
            
            val updatedSession = session.copy(status = newStatus)
            AuthResult.Success(updatedSession)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun cancelVoteSession(voteSessionId: String): AuthResult<Unit> {
        return try {
            firestore.collection(VOTE_SESSIONS_COLLECTION)
                .document(voteSessionId)
                .update("status", VoteStatus.FAILED.name)
                .await()
            
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
    
    // ============ Document Upload Implementation ============
    
    override suspend fun uploadSuratKuasa(planId: String, file: File): AuthResult<String> {
        return try {
            // Create a reference to the file location in Firebase Storage
            val timestamp = System.currentTimeMillis()
            val fileName = "surat_kuasa_${planId}_$timestamp.${file.extension}"
            val storageRef = storage.reference
                .child("coinch_documents")
                .child(planId)
                .child(fileName)
            
            // Upload the file
            val uploadTask = storageRef.putFile(Uri.fromFile(file)).await()
            
            // Get the download URL
            val downloadUrl = storageRef.downloadUrl.await()
            
            AuthResult.Success(downloadUrl.toString())
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
    
    override suspend fun updatePlanSuratKuasa(planId: String, documentUrl: String): AuthResult<Unit> {
        return try {
            firestore.collection(PLANS_COLLECTION)
                .document(planId)
                .update("suratKuasaUrl", documentUrl)
                .await()
            
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
}
