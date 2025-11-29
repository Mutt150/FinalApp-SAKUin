package com.litegral.sakuin.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.litegral.sakuin.data.firebase.FirebaseArticleStructure
import com.litegral.sakuin.data.mapper.ArticleMapper
import com.litegral.sakuin.data.mapper.QuizMapper
import com.litegral.sakuin.data.mapper.QuizResultMapper
import com.litegral.sakuin.data.sample.ArticleSampleData
import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.domain.model.QuizResult
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class FirebaseArticleRepository(
    private val firestore: FirebaseFirestore,
    private val articleMapper: ArticleMapper,
    private val quizMapper: QuizMapper,
    private val quizResultMapper: QuizResultMapper
) : ArticleRepository {

    override suspend fun getAllArticles(): Flow<List<Article>> = callbackFlow {
        val listener = firestore.collection(FirebaseArticleStructure.ARTICLES_COLLECTION)
            .orderBy(FirebaseArticleStructure.ArticleFields.CREATED_AT, Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val articles = snapshot.documents.mapNotNull { document ->
                        try {
                            articleMapper.toDomain(document.data ?: emptyMap())
                        } catch (e: Exception) {
                            null
                        }
                    }
                    trySend(articles)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun getArticleById(id: String): Flow<Article?> = callbackFlow {
        val listener = firestore.collection(FirebaseArticleStructure.ARTICLES_COLLECTION)
            .document(id)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    try {
                        val article = articleMapper.toDomain(snapshot.data ?: emptyMap())
                        trySend(article)
                    } catch (e: Exception) {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun getQuizByArticleId(articleId: String): Flow<Quiz?> = callbackFlow {
        val listener = firestore.collection(FirebaseArticleStructure.QUIZZES_COLLECTION)
            .whereEqualTo(FirebaseArticleStructure.QuizFields.ARTICLE_ID, articleId)
            .limit(1)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null && !snapshot.isEmpty) {
                    val document = snapshot.documents.first()
                    try {
                        val quiz = quizMapper.toDomain(document.data ?: emptyMap())
                        trySend(quiz)
                    } catch (e: Exception) {
                        trySend(null)
                    }
                } else {
                    trySend(null)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun saveQuizResult(result: QuizResult): Result<Unit> {
        return try {
            val documentData = quizResultMapper.toFirestore(result)
            firestore.collection(FirebaseArticleStructure.QUIZ_RESULTS_COLLECTION)
                .add(documentData)
                .await()
            
            // Also save to user's achievements subcollection
            val achievementData = mapOf(
                FirebaseArticleStructure.QuizResultFields.QUIZ_ID to result.quizId,
                FirebaseArticleStructure.QuizResultFields.SCORE to result.score,
                "pointsEarned" to result.score,
                FirebaseArticleStructure.QuizResultFields.COMPLETED_AT to result.completedAt
            )
            
            firestore.collection(FirebaseArticleStructure.USERS_COLLECTION)
                .document(result.userId)
                .collection(FirebaseArticleStructure.ACHIEVEMENTS_SUBCOLLECTION)
                .add(achievementData)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserQuizResults(userId: String): Flow<List<QuizResult>> = callbackFlow {
        val listener = firestore.collection(FirebaseArticleStructure.QUIZ_RESULTS_COLLECTION)
            .whereEqualTo(FirebaseArticleStructure.QuizResultFields.USER_ID, userId)
            .orderBy(FirebaseArticleStructure.QuizResultFields.COMPLETED_AT, Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val results = snapshot.documents.mapNotNull { document ->
                        try {
                            quizResultMapper.toDomain(document.data ?: emptyMap())
                        } catch (e: Exception) {
                            null
                        }
                    }
                    trySend(results)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun getUserAchievements(userId: String): Flow<List<QuizResult>> = callbackFlow {
        val listener = firestore.collection(FirebaseArticleStructure.USERS_COLLECTION)
            .document(userId)
            .collection(FirebaseArticleStructure.ACHIEVEMENTS_SUBCOLLECTION)
            .orderBy(FirebaseArticleStructure.QuizResultFields.COMPLETED_AT, Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val achievements = snapshot.documents.mapNotNull { document ->
                        try {
                            val data = document.data ?: emptyMap()
                            QuizResult(
                                quizId = data[FirebaseArticleStructure.QuizResultFields.QUIZ_ID] as? String ?: "",
                                userId = userId,
                                answers = emptyList(), // Not stored in achievements
                                score = (data[FirebaseArticleStructure.QuizResultFields.SCORE] as? Number)?.toInt() ?: 0,
                                totalQuestions = 0, // Not stored in achievements
                                completedAt = (data[FirebaseArticleStructure.QuizResultFields.COMPLETED_AT] as? Number)?.toLong() ?: 0L
                            )
                        } catch (e: Exception) {
                            null
                        }
                    }
                    trySend(achievements)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun getUserTotalPoints(userId: String): Flow<Int> = callbackFlow {
        val listener = firestore.collection(FirebaseArticleStructure.USERS_COLLECTION)
            .document(userId)
            .collection(FirebaseArticleStructure.ACHIEVEMENTS_SUBCOLLECTION)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }

                if (snapshot != null) {
                    val totalPoints = snapshot.documents.sumOf { document ->
                        val data = document.data ?: emptyMap()
                        (data["pointsEarned"] as? Number)?.toInt() ?: 0
                    }
                    trySend(totalPoints)
                }
            }

        awaitClose { listener.remove() }
    }

    override suspend fun addSampleData(): Result<Unit> {
        return try {
            val sampleArticles = ArticleSampleData.getSampleArticles()
            
            // Add articles to Firestore (only if they don't exist)
            sampleArticles.forEach { article ->
                val articleDoc = firestore.collection(FirebaseArticleStructure.ARTICLES_COLLECTION)
                    .document(article.id)
                
                // Check if document exists
                val snapshot = articleDoc.get().await()
                if (!snapshot.exists()) {
                    // Only set if document doesn't exist
                    val articleData = articleMapper.toFirestore(article)
                    articleDoc.set(articleData).await()
                }
                
                // Add quiz if exists (only if it doesn't exist)
                article.quiz?.let { quiz ->
                    val quizDoc = firestore.collection(FirebaseArticleStructure.QUIZZES_COLLECTION)
                        .document(quiz.id)
                    
                    val quizSnapshot = quizDoc.get().await()
                    if (!quizSnapshot.exists()) {
                        val quizData = quizMapper.toFirestore(quiz)
                        quizDoc.set(quizData).await()
                    }
                }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deductUserPoints(userId: String, points: Int, description: String): Result<Unit> {
        return try {
            val deductionData = mapOf(
                "pointsEarned" to -points,  // Negative value to deduct points
                "description" to description,
                "timestamp" to com.google.firebase.Timestamp.now(),
                "type" to "spense_quota_purchase"
            )
            
            firestore.collection(FirebaseArticleStructure.USERS_COLLECTION)
                .document(userId)
                .collection(FirebaseArticleStructure.ACHIEVEMENTS_SUBCOLLECTION)
                .add(deductionData)
                .await()
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
