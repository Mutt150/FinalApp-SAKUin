package com.litegral.sakuin.data.mapper

import com.litegral.sakuin.data.firebase.FirebaseArticleStructure
import com.litegral.sakuin.domain.model.QuizResult

class QuizResultMapper {
    
    fun toDomain(data: Map<String, Any?>): QuizResult {
        return QuizResult(
            quizId = data[FirebaseArticleStructure.QuizResultFields.QUIZ_ID] as? String ?: "",
            userId = data[FirebaseArticleStructure.QuizResultFields.USER_ID] as? String ?: "",
            answers = (data[FirebaseArticleStructure.QuizResultFields.ANSWERS] as? List<*>)?.mapNotNull { (it as? Number)?.toInt() } ?: emptyList(),
            score = (data[FirebaseArticleStructure.QuizResultFields.SCORE] as? Number)?.toInt() ?: 0,
            totalQuestions = (data[FirebaseArticleStructure.QuizResultFields.TOTAL_QUESTIONS] as? Number)?.toInt() ?: 0,
            completedAt = (data[FirebaseArticleStructure.QuizResultFields.COMPLETED_AT] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }
    
    fun toFirestore(result: QuizResult): Map<String, Any?> {
        return mapOf(
            FirebaseArticleStructure.QuizResultFields.QUIZ_ID to result.quizId,
            FirebaseArticleStructure.QuizResultFields.USER_ID to result.userId,
            FirebaseArticleStructure.QuizResultFields.ANSWERS to result.answers,
            FirebaseArticleStructure.QuizResultFields.SCORE to result.score,
            FirebaseArticleStructure.QuizResultFields.TOTAL_QUESTIONS to result.totalQuestions,
            FirebaseArticleStructure.QuizResultFields.COMPLETED_AT to result.completedAt
        )
    }
}
