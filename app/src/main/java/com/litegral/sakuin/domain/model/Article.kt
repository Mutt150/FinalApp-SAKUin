package com.litegral.sakuin.domain.model

data class Article(
    val id: String,
    val title: String,
    val content: String,
    val videoUrl: String? = null,
    val thumbnailUrl: String? = null,
    val category: String,
    val readTime: Int, // in minutes
    val difficulty: String, // "Pemula", "Menengah", "Lanjutan"
    val points: Int,
    val quiz: Quiz? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class Quiz(
    val id: String,
    val articleId: String,
    val questions: List<Question>,
    val totalPoints: Int
)

data class Question(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctAnswer: Int, // index of correct answer (0-based)
    val explanation: String? = null,
    val points: Int = 10
)

data class QuizResult(
    val quizId: String,
    val userId: String,
    val answers: List<Int>, // user's answers (0-based indices)
    val score: Int,
    val totalQuestions: Int,
    val completedAt: Long = System.currentTimeMillis()
)
