package com.litegral.sakuin.data.mapper

import com.litegral.sakuin.data.firebase.FirebaseArticleStructure
import com.litegral.sakuin.domain.model.Question
import com.litegral.sakuin.domain.model.Quiz

class QuizMapper {
    
    fun toDomain(data: Map<String, Any?>): Quiz {
        @Suppress("UNCHECKED_CAST")
        val questionsData = data[FirebaseArticleStructure.QuizFields.QUESTIONS] as? List<Map<String, Any?>> ?: emptyList()
        val questions = questionsData.map { questionData ->
            Question(
                id = questionData[FirebaseArticleStructure.QuestionFields.ID] as? String ?: "",
                question = questionData[FirebaseArticleStructure.QuestionFields.QUESTION] as? String ?: "",
                options = (questionData[FirebaseArticleStructure.QuestionFields.OPTIONS] as? List<*>)?.mapNotNull { it as? String } ?: emptyList(),
                correctAnswer = (questionData[FirebaseArticleStructure.QuestionFields.CORRECT_ANSWER] as? Number)?.toInt() ?: 0,
                explanation = questionData[FirebaseArticleStructure.QuestionFields.EXPLANATION] as? String,
                points = (questionData[FirebaseArticleStructure.QuestionFields.POINTS] as? Number)?.toInt() ?: 10
            )
        }
        
        return Quiz(
            id = data[FirebaseArticleStructure.QuizFields.ID] as? String ?: "",
            articleId = data[FirebaseArticleStructure.QuizFields.ARTICLE_ID] as? String ?: "",
            questions = questions,
            totalPoints = (data[FirebaseArticleStructure.QuizFields.TOTAL_POINTS] as? Number)?.toInt() ?: 0
        )
    }
    
    fun toFirestore(quiz: Quiz): Map<String, Any?> {
        val questionsData = quiz.questions.map { question ->
            mapOf(
                FirebaseArticleStructure.QuestionFields.ID to question.id,
                FirebaseArticleStructure.QuestionFields.QUESTION to question.question,
                FirebaseArticleStructure.QuestionFields.OPTIONS to question.options,
                FirebaseArticleStructure.QuestionFields.CORRECT_ANSWER to question.correctAnswer,
                FirebaseArticleStructure.QuestionFields.EXPLANATION to question.explanation,
                FirebaseArticleStructure.QuestionFields.POINTS to question.points
            )
        }
        
        return mapOf(
            FirebaseArticleStructure.QuizFields.ID to quiz.id,
            FirebaseArticleStructure.QuizFields.ARTICLE_ID to quiz.articleId,
            FirebaseArticleStructure.QuizFields.TOTAL_POINTS to quiz.totalPoints,
            FirebaseArticleStructure.QuizFields.QUESTIONS to questionsData
        )
    }
}
