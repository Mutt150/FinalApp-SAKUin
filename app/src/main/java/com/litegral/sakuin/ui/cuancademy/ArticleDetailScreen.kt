package com.litegral.sakuin.ui.cuancademy

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.domain.model.QuizResult
import com.litegral.sakuin.presentation.cuancademy.ArticleDetailViewModel
import com.litegral.sakuin.ui.cuancademy.components.VideoPlayer
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory

@Composable
fun ArticleDetailScreen(
    articleId: String,
    hasCompletedPreTest: Boolean = false,
    onBackClick: () -> Unit,
    onStartPreTest: (Quiz, String) -> Unit,
    onStartPostTest: (Quiz, String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ArticleDetailViewModel = viewModel(factory = ViewModelFactory.createArticleDetailViewModel())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(articleId) {
        viewModel.loadArticle(articleId)
        viewModel.loadQuiz(articleId)
    }
    
    uiState.article?.let { article ->
        ArticleContent(
            article = article,
            quiz = uiState.quiz,
            hasCompletedPreTest = hasCompletedPreTest,
            onBackClick = onBackClick,
            onStartPreTest = { 
                uiState.quiz?.let { quiz ->
                    onStartPreTest(quiz, article.title)
                }
            },
            onStartPostTest = { 
                uiState.quiz?.let { quiz ->
                    onStartPostTest(quiz, article.title)
                }
            },
            modifier = modifier
        )
    } ?: run {
        // Show loading or error state
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                Text(
                    text = uiState.error ?: "Article not found",
                    color = Color.Red
                )
            }
        }
    }
}

@Composable
fun ArticleContent(
    article: Article,
    quiz: Quiz?,
    hasCompletedPreTest: Boolean,
    onBackClick: () -> Unit,
    onStartPreTest: () -> Unit,
    onStartPostTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Status bar space
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(47.dp)
            )
            
            // Header with back button and title
            ArticleHeader(
                title = article.title,
                onBackClick = onBackClick
            )
            
            // If pre-test not completed, show pre-test prompt
            if (!hasCompletedPreTest && quiz != null) {
                PreTestPrompt(
                    articleTitle = article.title,
                    onStartPreTest = onStartPreTest,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                // Scrollable content (shown after pre-test)
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Video section
                    if (article.videoUrl != null) {
                        VideoPlayer(
                            videoUrl = article.videoUrl,
                            onPlayClick = {
                                // Handle video play action
                            }
                        )
                    }
                    
                    // Article content
                    ArticleTextContent(
                        content = article.content
                    )
                    
                    // Post-test button
                    if (quiz != null) {
                        PostTestButton(
                            onClick = onStartPostTest,
                            modifier = Modifier.padding(bottom = 20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ArticleHeader(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button
        IconButton(
            onClick = onBackClick,
            modifier = Modifier.size(48.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color(0xFF1D3DA0),
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Title
        Text(
            text = title,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D3DA0),
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
            textAlign = TextAlign.Center
        )
        
        // Spacer for balance
        Spacer(modifier = Modifier.size(48.dp))
    }
}


@Composable
fun ArticleTextContent(
    content: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = content,
        fontSize = 14.sp,
        lineHeight = 21.sp,
        color = Color(0xFF484848),
        modifier = modifier
    )
}

@Composable
fun PreTestPrompt(
    articleTitle: String,
    onStartPreTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Lock icon or illustration
        Text(
            text = "🔒",
            fontSize = 64.sp,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        // Title
        Text(
            text = "Pre-Test Diperlukan",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D3DA0),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        // Description
        Text(
            text = "Sebelum membaca artikel ini, kamu perlu mengerjakan pre-test terlebih dahulu untuk mengukur pemahaman awalmu.",
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF484848),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        
        // Start Pre-test button
        Button(
            onClick = onStartPreTest,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFCAEB78)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = "Mulai Pre-Test",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A)
            )
        }
        
        // Info text
        Text(
            text = "Kamu akan mengerjakan ${articleTitle}",
            fontSize = 14.sp,
            color = Color(0xFF8A8A8A),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
fun PostTestButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF1D3DA0)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = "Mulai Post-Test",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun QuizButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFCAEB78)
        ),
        shape = RoundedCornerShape(10.dp)
    ) {
        Text(
            text = "Mulai Quiz",
            fontSize = 16.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF1A1A1A)
        )
    }
}
