package com.litegral.sakuin.presentation.cuancademy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litegral.sakuin.data.repository.ArticleRepository
import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.Quiz
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ArticleDetailViewModel(
    private val articleRepository: ArticleRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(ArticleDetailUiState())
    val uiState: StateFlow<ArticleDetailUiState> = _uiState.asStateFlow()
    
    fun loadArticle(articleId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                articleRepository.getArticleById(articleId).collect { article ->
                    _uiState.value = _uiState.value.copy(
                        article = article,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Failed to load article"
                )
            }
        }
    }
    
    fun loadQuiz(articleId: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoadingQuiz = true, quizError = null)
            
            try {
                articleRepository.getQuizByArticleId(articleId).collect { quiz ->
                    _uiState.value = _uiState.value.copy(
                        quiz = quiz,
                        isLoadingQuiz = false,
                        quizError = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoadingQuiz = false,
                    quizError = e.message ?: "Failed to load quiz"
                )
            }
        }
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun clearQuizError() {
        _uiState.value = _uiState.value.copy(quizError = null)
    }
}

data class ArticleDetailUiState(
    val article: Article? = null,
    val quiz: Quiz? = null,
    val isLoading: Boolean = false,
    val isLoadingQuiz: Boolean = false,
    val error: String? = null,
    val quizError: String? = null
)
