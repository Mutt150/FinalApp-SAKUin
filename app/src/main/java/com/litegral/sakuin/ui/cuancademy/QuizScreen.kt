package com.litegral.sakuin.ui.cuancademy

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.domain.model.Question
import com.litegral.sakuin.domain.model.QuizResult
import com.litegral.sakuin.presentation.cuancademy.QuizViewModel
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory

@Composable
fun QuizScreen(
    articleId: String,
    articleTitle: String,
    quizType: com.litegral.sakuin.ui.main.QuizType,
    onBackClick: () -> Unit,
    onComplete: (QuizResult, Quiz) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: QuizViewModel = viewModel(factory = ViewModelFactory.createQuizViewModel())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    
    LaunchedEffect(articleId) {
        viewModel.loadQuiz(articleId)
    }
    
    uiState.quiz?.let { quiz ->
        QuizContent(
            quiz = quiz,
            articleTitle = articleTitle,
            quizType = quizType,
            onBackClick = onBackClick,
            onComplete = onComplete,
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
                    text = uiState.error ?: "Quiz not found",
                    color = Color.Red
                )
            }
        }
    }
}

@Composable
fun QuizContent(
    quiz: Quiz,
    articleTitle: String,
    quizType: com.litegral.sakuin.ui.main.QuizType,
    onBackClick: () -> Unit,
    onComplete: (QuizResult, Quiz) -> Unit,
    modifier: Modifier = Modifier
) {
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedAnswers by remember { mutableStateOf(listOf<Int>()) }
    var isCompleted by remember { mutableStateOf(false) }
    
    val currentQuestion = quiz.questions[currentQuestionIndex]
    val isLastQuestion = currentQuestionIndex == quiz.questions.size - 1
    
    val quizTypeLabel = when (quizType) {
        com.litegral.sakuin.ui.main.QuizType.PRE_TEST -> "Pre-Test"
        com.litegral.sakuin.ui.main.QuizType.POST_TEST -> "Post-Test"
    }
    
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
            
            // Header
            QuizHeader(
                title = "$quizTypeLabel: $articleTitle",
                onBackClick = onBackClick
            )
            
            // Progress indicator
            QuizProgress(
                currentQuestion = currentQuestionIndex + 1,
                totalQuestions = quiz.questions.size
            )
            
            // Scrollable content
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Instruction text
                val instructionText = if (quizType == com.litegral.sakuin.ui.main.QuizType.PRE_TEST) {
                    "Jawablah pertanyaan-pertanyaan di bawah ini untuk mengukur pemahaman awalmu sebelum membaca artikel!"
                } else {
                    "Jawablah pertanyaan-pertanyaan di bawah ini untuk menguji pemahamanmu setelah membaca artikel!"
                }
                
                Text(
                    text = instructionText,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    textAlign = TextAlign.Justify,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                
                // Question card
                QuestionCard(
                    question = currentQuestion,
                    selectedAnswer = selectedAnswers.getOrNull(currentQuestionIndex),
                    onAnswerSelected = { answerIndex ->
                        val newAnswers = selectedAnswers.toMutableList()
                        // Ensure the list is large enough
                        while (newAnswers.size <= currentQuestionIndex) {
                            newAnswers.add(-1) // -1 means no answer selected
                        }
                        newAnswers[currentQuestionIndex] = answerIndex
                        selectedAnswers = newAnswers
                    }
                )
                
                // Navigation buttons
                QuizNavigation(
                    isLastQuestion = isLastQuestion,
                    hasAnswer = selectedAnswers.getOrNull(currentQuestionIndex)?.let { it >= 0 } ?: false,
                    onNext = {
                        if (isLastQuestion) {
                            // Calculate score and complete quiz
                            val score = calculateScore(quiz.questions, selectedAnswers)
                            val result = QuizResult(
                                quizId = quiz.id,
                                userId = "current_user", // Replace with actual user ID
                                answers = selectedAnswers,
                                score = score,
                                totalQuestions = quiz.questions.size
                            )
                            onComplete(result, quiz)
                        } else {
                            currentQuestionIndex++
                        }
                    },
                    onPrevious = {
                        if (currentQuestionIndex > 0) {
                            currentQuestionIndex--
                        }
                    },
                    modifier = Modifier.padding(bottom = 20.dp)
                )
            }
        }
    }
}

@Composable
fun QuizHeader(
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
fun QuizProgress(
    currentQuestion: Int,
    totalQuestions: Int,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(totalQuestions) { index ->
            val isActive = index < currentQuestion
            val isCurrent = index == currentQuestion - 1
            
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(57.dp)
                    .background(
                        color = if (isActive) Color(0xFF1D3DA0) else Color(0xFFEAEAEA),
                        shape = RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isActive) Color(0xFFCAEB78) else Color(0xFF8A8A8A)
                )
            }
        }
    }
}

@Composable
fun QuestionCard(
    question: Question,
    selectedAnswer: Int?,
    onAnswerSelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Color.White,
                RoundedCornerShape(10.dp)
            )
            .border(
                1.dp,
                Color(0xFFEAEAEA),
                RoundedCornerShape(10.dp)
            )
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Question text
        Text(
            text = question.question,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = Color(0xFF1A1A1A),
            textAlign = TextAlign.Justify,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        // Answer options
        question.options.forEachIndexed { index, option ->
            val isSelected = selectedAnswer == index
            val optionLabel = when (index) {
                0 -> "A."
                1 -> "B."
                2 -> "C."
                3 -> "D."
                4 -> "E."
                else -> "${('A' + index)}."
            }
            
            Button(
                onClick = { 
                    onAnswerSelected(index)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSelected) Color(0xFFE3F2FD) else Color.White,
                    contentColor = if (isSelected) Color(0xFF1D3DA0) else Color(0xFF1A1A1A)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    if (isSelected) Color(0xFF1D3DA0) else Color(0xFFEAEAEA)
                ),
                shape = RoundedCornerShape(20.dp),
                contentPadding = PaddingValues(horizontal = 16.dp)
            ) {
                Text(
                    text = "$optionLabel $option",
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Normal,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
fun QuizNavigation(
    isLastQuestion: Boolean,
    hasAnswer: Boolean,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Next/Complete button
        Button(
            onClick = onNext,
            enabled = hasAnswer,
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFCAEB78),
                disabledContainerColor = Color(0xFFEAEAEA)
            ),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text(
                text = if (isLastQuestion) "Selesai" else "Lanjut",
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal,
                color = if (hasAnswer) Color(0xFF1A1A1A) else Color(0xFF8A8A8A)
            )
        }
        
        // Previous button (only show if not first question)
        if (!isLastQuestion) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = Color(0xFF1D3DA0)
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    Color(0xFF1D3DA0)
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Sebelumnya",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

private fun calculateScore(questions: List<Question>, answers: List<Int>): Int {
    var score = 0
    questions.forEachIndexed { index, question ->
        if (index < answers.size && answers[index] == question.correctAnswer) {
            score += question.points
        }
    }
    return score
}
