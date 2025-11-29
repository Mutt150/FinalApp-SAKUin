package com.litegral.sakuin.ui.cuancademy

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.litegral.sakuin.domain.model.QuizResult
import com.litegral.sakuin.domain.model.Quiz

@Composable
fun CuancademyNavigation(
    onNavigateToArticleDetail: (String) -> Unit = {},
    onNavigateToQuizResults: (QuizResult, Quiz) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    CuancademyScreen(
        onArticleClick = { articleId ->
            onNavigateToArticleDetail(articleId)
        },
        onQuizComplete = { result, quiz ->
            onNavigateToQuizResults(result, quiz)
        },
        modifier = modifier
    )
}

private fun handleQuizCompletion(result: QuizResult) {
    // Here you would typically:
    // 1. Save the quiz result to Firebase
    // 2. Update user's points/achievements
    // 3. Show completion dialog or navigate to results screen
    
    println("Quiz completed! Score: ${result.score}/${result.totalQuestions * 10}")
    println("User answers: ${result.answers}")
}
