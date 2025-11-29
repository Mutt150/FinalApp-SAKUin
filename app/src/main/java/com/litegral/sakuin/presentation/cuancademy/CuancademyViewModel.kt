package com.litegral.sakuin.presentation.cuancademy

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.litegral.sakuin.data.repository.ArticleRepository
import com.litegral.sakuin.domain.repository.AuthRepository
import com.litegral.sakuin.domain.model.Article
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class CuancademyViewModel(
    private val articleRepository: ArticleRepository,
    private val authRepository: AuthRepository
) : ViewModel() {
    
    private val _uiState = MutableStateFlow(CuancademyUiState())
    val uiState: StateFlow<CuancademyUiState> = _uiState.asStateFlow()
    
    private val _allArticles = MutableStateFlow<List<Article>>(emptyList())
    
    init {
        loadArticles()
        loadUserPoints()
    }
    
    private fun loadArticles() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            
            try {
                articleRepository.getAllArticles().collect { articles ->
                    _allArticles.value = articles
                    _uiState.value = _uiState.value.copy(
                        articles = filterArticles(articles, _uiState.value.searchQuery),
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error occurred"
                )
            }
        }
    }
    
    fun refreshArticles() {
        loadArticles()
    }
    
    fun clearError() {
        _uiState.value = _uiState.value.copy(error = null)
    }
    
    fun updateSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(
            searchQuery = query,
            articles = filterArticles(_allArticles.value, query)
        )
    }
    
    fun clearSearch() {
        _uiState.value = _uiState.value.copy(
            searchQuery = "",
            articles = _allArticles.value
        )
    }
    
    private fun loadUserPoints() {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.getCurrentUser()
                if (currentUser != null) {
                    articleRepository.getUserTotalPoints(currentUser.uid).collect { totalPoints ->
                        _uiState.value = _uiState.value.copy(userPoints = totalPoints)
                    }
                } else {
                    _uiState.value = _uiState.value.copy(userPoints = 0)
                }
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(userPoints = 0)
            }
        }
    }
    
    private fun filterArticles(articles: List<Article>, query: String): List<Article> {
        if (query.isBlank()) {
            return articles
        }
        
        return articles.filter { article ->
            article.title.contains(query, ignoreCase = true) ||
            article.content.contains(query, ignoreCase = true) ||
            article.category.contains(query, ignoreCase = true)
        }
    }
}

data class CuancademyUiState(
    val articles: List<Article> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val userPoints: Int = 0
)
