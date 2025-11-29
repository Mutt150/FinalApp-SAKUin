package com.litegral.sakuin.data.firebase

import com.google.firebase.firestore.FirebaseFirestore
import com.litegral.sakuin.data.mapper.ArticleMapper
import com.litegral.sakuin.data.mapper.QuizMapper
import com.litegral.sakuin.data.sample.ArticleSampleData
import kotlinx.coroutines.tasks.await

class FirebaseDataSeeder(
    private val firestore: FirebaseFirestore,
    private val articleMapper: ArticleMapper,
    private val quizMapper: QuizMapper
) {
    
    suspend fun seedSampleData(): Result<Unit> {
        return try {
            val sampleArticles = ArticleSampleData.getSampleArticles()
            
            // Clear existing data first (optional - remove if you want to keep existing data)
            // clearExistingData()
            
            // Add articles to Firestore
            sampleArticles.forEach { article ->
                val articleData = articleMapper.toFirestore(article)
                firestore.collection("articles")
                    .document(article.id)
                    .set(articleData)
                    .await()
                
                // Add quiz if exists
                article.quiz?.let { quiz ->
                    val quizData = quizMapper.toFirestore(quiz)
                    firestore.collection("quizzes")
                        .document(quiz.id)
                        .set(quizData)
                        .await()
                }
            }
            
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    private suspend fun clearExistingData() {
        try {
            // Clear articles
            val articlesSnapshot = firestore.collection("articles").get().await()
            articlesSnapshot.documents.forEach { document ->
                document.reference.delete().await()
            }
            
            // Clear quizzes
            val quizzesSnapshot = firestore.collection("quizzes").get().await()
            quizzesSnapshot.documents.forEach { document ->
                document.reference.delete().await()
            }
        } catch (e: Exception) {
            // Log error but don't fail the seeding process
            println("Error clearing existing data: ${e.message}")
        }
    }
    
    suspend fun checkIfDataExists(): Boolean {
        return try {
            val articlesSnapshot = firestore.collection("articles").limit(1).get().await()
            !articlesSnapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }
}
