package com.litegral.sakuin.presentation.cuancademy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litegral.sakuin.data.repository.ArticleRepository
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.domain.model.QuizResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class QuizViewModel(
    private val articleRepository: ArticleRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(QuizUiState())
    val uiState: StateFlow<QuizUiState> = _uiState.asStateFlow()
    
    fun loadQuiz(articleId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                articleRepository.getQuizByArticleId(articleId).collect { quiz ->
                    _uiState.value = _uiState.value.copy(
                        quiz = quiz,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load quiz"
                )
            }
        }
    }
    
    fun saveQuizResult(result: QuizResult) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSaving = true, saveError = null)
            
            try {
                val saveResult = articleRepository.saveQuizResult(result)
                if (saveResult.isSuccess) {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        saveError = null,
                        isCompleted = true
                    )
                } else {
                    _uiState.value = _uiState.value.copy(
                        isSaving = false,
                        saveError = saveResult.exceptionOrNull()?.message ?: "Failed to save quiz result"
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
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun clearSaveError() {
        _uiState.value = _uiState.value.copy(saveError = null)
    }
    
    fun resetCompletion() {
        _uiState.value = _uiState.value.copy(isCompleted = false)
    }
}

data class QuizUiState(
    val quiz: Quiz? = null,
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val isCompleted: Boolean = false,
    val error: String? = null,
    val saveError: String? = null
)
