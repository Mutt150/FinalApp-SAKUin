package com.litegral.sakuin.presentation.cuancademy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.domain.model.QuizResult
import com.litegral.sakuin.domain.model.Question
import com.litegral.sakuin.data.repository.ArticleRepository
import com.litegral.sakuin.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizResultsViewModel(
    private val articleRepository: ArticleRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(QuizResultsUiState())
    val uiState: StateFlow<QuizResultsUiState> = _uiState.asStateFlow()
    
    fun calculateResults(quizResult: QuizResult, quiz: Quiz) {
        viewModelScope.launch {
            val questionResults = mutableListOf<QuestionResult>()
            var totalScore = 0
            var totalPossibleScore = 0
            
            quiz.questions.forEachIndexed { index, question ->
                val userAnswer = if (index < quizResult.answers.size) {
                    quizResult.answers[index]
                } else -1
                
                val isCorrect = userAnswer == question.correctAnswer
                val pointsEarned = if (isCorrect) question.points else 0
                
                questionResults.add(
                    QuestionResult(
                        question = question,
                        userAnswer = userAnswer,
                        isCorrect = isCorrect,
                        pointsEarned = pointsEarned
                    )
                )
                
                totalScore += pointsEarned
                totalPossibleScore += question.points
            }
            
            _uiState.value = _uiState.value.copy(
                questionResults = questionResults,
                totalScore = totalScore,
                totalPossibleScore = totalPossibleScore,
                correctAnswers = questionResults.count { it.isCorrect },
                totalQuestions = quiz.questions.size
            )
            
            // Save the quiz result to Firebase
            saveQuizResult(quizResult.copy(score = totalScore))
        }
    }
    
    private fun saveQuizResult(quizResult: QuizResult) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, saveError = null)
            
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser != null) {
                    val resultWithUserId = quizResult.copy(userId = currentUser.uid)
                    val saveResult = articleRepository.saveQuizResult(resultWithUserId)
                    
                    if (saveResult.isSuccess) {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            saveError = null,
                            isSaved = true
                        )
                    } else {
                        _uiState.value = _uiState.value.copy(
                            isSaving = false,
                            saveError = saveResult.exceptionOrNull()?.message ?: "Failed to save quiz result"
                        )
                    }
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        saveError = "User not authenticated"
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isSaving = false,
                    saveError = e.message ?: "Failed to save quiz result"
                )
            }
        }
    }
}

data class QuizResultsUiState(
    val questionResults: List<QuestionResult> = emptyList(),
    val totalScore: Int = 0,
    val totalPossibleScore: Int = 0,
    val correctAnswers: Int = 0,
    val totalQuestions: Int = 0,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val saveError: String? = null
)

data class QuestionResult(
    val question: Question,
    val userAnswer: Int,
    val isCorrect: Boolean,
    val pointsEarned: Int
)
