package com.litegral.sakuin.data.repository

import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.domain.model.QuizResult
import kotlinx.coroutines.flow.Flow

interface ArticleRepository {
    suspend fun getAllArticles(): Flow<List<Article>>
    suspend fun getArticleById(id: String): Flow<Article?>
    suspend fun getQuizByArticleId(articleId: String): Flow<Quiz?>
    suspend fun saveQuizResult(result: QuizResult): Result<Unit>
    suspend fun getUserQuizResults(userId: String): Flow<List<QuizResult>>
    suspend fun getUserAchievements(userId: String): Flow<List<QuizResult>>
    suspend fun getUserTotalPoints(userId: String): Flow<Int>
    suspend fun deductUserPoints(userId: String, points: Int, description: String): Result<Unit>
    suspend fun addSampleData(): Result<Unit>
}
