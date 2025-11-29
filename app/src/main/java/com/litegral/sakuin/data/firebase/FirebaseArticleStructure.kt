package com.litegral.sakuin.data.firebase

/**
 * Firebase Firestore structure for Articles and Quizzes
 * 
 * Collections:
 * 
 * /articles/{articleId}
 * {
 *   "id": "article_001",
 *   "title": "Menabung untuk Hari Sulit",
 *   "content": "Menabung untuk hari sulit adalah langkah penting...",
 *   "videoUrl": "https://youtu.be/sCUghGYNGC4",
 *   "thumbnailUrl": null,
 *   "category": "Dasar Keuangan",
 *   "readTime": 5,
 *   "difficulty": "Pemula",
 *   "points": 50,
 *   "createdAt": 1704067200000,
 *   "updatedAt": 1704067200000
 * }
 * 
 * /quizzes/{quizId}
 * {
 *   "id": "quiz_001",
 *   "articleId": "article_001",
 *   "totalPoints": 50,
 *   "questions": [
 *     {
 *       "id": "q1_001",
 *       "question": "Apa yang sebaiknya dilakukan untuk menghindari penggunaan dana darurat secara sembarangan?",
 *       "options": [
 *         "Menyimpannya di dompet",
 *         "Menggunakannya untuk liburan",
 *         "Menyimpannya di rekening terpisah",
 *         "Menaruhnya di rumah",
 *         "Membuang ke tong sampah"
 *       ],
 *       "correctAnswer": 2,
 *       "explanation": "Menyimpan dana darurat di rekening terpisah membantu mencegah penggunaan yang tidak perlu...",
 *       "points": 10
 *     }
 *   ]
 * }
 * 
 * /quizResults/{resultId}
 * {
 *   "quizId": "quiz_001",
 *   "userId": "user_123",
 *   "answers": [2, 1, 2, 1, 1],
 *   "score": 50,
 *   "totalQuestions": 5,
 *   "completedAt": 1704067200000
 * }
 * 
 * /users/{userId}/achievements/{achievementId}
 * {
 *   "articleId": "article_001",
 *   "quizId": "quiz_001",
 *   "score": 50,
 *   "pointsEarned": 50,
 *   "completedAt": 1704067200000
 * }
 */

object FirebaseArticleStructure {
    
    // Collection names
    const val ARTICLES_COLLECTION = "articles"
    const val QUIZZES_COLLECTION = "quizzes"
    const val QUIZ_RESULTS_COLLECTION = "quizResults"
    const val USERS_COLLECTION = "users"
    const val ACHIEVEMENTS_SUBCOLLECTION = "achievements"
    
    // Field names for Article
    object ArticleFields {
        const val ID = "id"
        const val TITLE = "title"
        const val CONTENT = "content"
        const val VIDEO_URL = "videoUrl"
        const val THUMBNAIL_URL = "thumbnailUrl"
        const val CATEGORY = "category"
        const val READ_TIME = "readTime"
        const val DIFFICULTY = "difficulty"
        const val POINTS = "points"
        const val CREATED_AT = "createdAt"
        const val UPDATED_AT = "updatedAt"
    }
    
    // Field names for Quiz
    object QuizFields {
        const val ID = "id"
        const val ARTICLE_ID = "articleId"
        const val TOTAL_POINTS = "totalPoints"
        const val QUESTIONS = "questions"
    }
    
    // Field names for Question
    object QuestionFields {
        const val ID = "id"
        const val QUESTION = "question"
        const val OPTIONS = "options"
        const val CORRECT_ANSWER = "correctAnswer"
        const val EXPLANATION = "explanation"
        const val POINTS = "points"
    }
    
    // Field names for QuizResult
    object QuizResultFields {
        const val QUIZ_ID = "quizId"
        const val USER_ID = "userId"
        const val ANSWERS = "answers"
        const val SCORE = "score"
        const val TOTAL_QUESTIONS = "totalQuestions"
        const val COMPLETED_AT = "completedAt"
    }
    
    // Field names for Achievement
    object AchievementFields {
        const val ARTICLE_ID = "articleId"
        const val QUIZ_ID = "quizId"
        const val SCORE = "score"
        const val POINTS_EARNED = "pointsEarned"
        const val COMPLETED_AT = "completedAt"
    }
}
