package com.litegral.sakuin.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litegral.sakuin.R
import com.litegral.sakuin.ui.theme.SakuinTheme
import com.litegral.sakuin.ui.home.BerandaScreen
import com.litegral.sakuin.ui.coinch.CoinchScreen
import com.litegral.sakuin.ui.cuancademy.CuancademyNavigation
import com.litegral.sakuin.ui.cuancademy.ArticleDetailScreen
import com.litegral.sakuin.ui.cuancademy.QuizScreen
import com.litegral.sakuin.ui.cuancademy.QuizResultsScreen
import com.litegral.sakuin.ui.spense.SpenseScreen
import com.litegral.sakuin.ui.spense.SpensePostCreationScreen
import com.litegral.sakuin.ui.spense.SpenseDetailScreen
import com.litegral.sakuin.ui.spense.SpenseHistoryScreen
import com.litegral.sakuin.ui.spense.SpenseQuotaPurchaseScreen
import com.litegral.sakuin.ui.profile.ProfilScreen
import com.litegral.sakuin.ui.profile.EditProfileScreen
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.Quiz

enum class BottomNavTab {
    BERANDA, COINCH, CUANCADEMY, SPENSE, PROFIL
}

enum class QuizType {
    PRE_TEST, POST_TEST
}

sealed class MainScreenDestination {
    object Main : MainScreenDestination()
    object Notification : MainScreenDestination()
    object SpensePostCreation : MainScreenDestination()
    object SpenseHistory : MainScreenDestination()
    object SpenseQuotaPurchase : MainScreenDestination()
    object EditProfile : MainScreenDestination()
    data class SpenseDetail(val post: com.litegral.sakuin.domain.model.SpensePost) : MainScreenDestination()
    data class CuancademyArticleDetail(val articleId: String, val hasCompletedPreTest: Boolean = false) : MainScreenDestination()
    data class CuancademyQuiz(val articleId: String, val articleTitle: String, val quizType: QuizType) : MainScreenDestination()
    data class QuizResults(val result: com.litegral.sakuin.domain.model.QuizResult, val quiz: com.litegral.sakuin.domain.model.Quiz, val quizType: QuizType, val articleId: String) : MainScreenDestination()
    object CoinchPlanCreation : MainScreenDestination()
    data class CoinchPaymentMethodSelection(
        val title: String,
        val goalAmount: Long,
        val durationMonths: Int,
        val amountFormatted: String, // monthly contribution formatted
        val duration: String, // duration text like "12 Bulan"
        val members: List<String>,
        val bank: String
    ) : MainScreenDestination()
    data class CoinchSuratKuasaUpload(
        val planId: String,
        val title: String,
        val amountFormatted: String,
        val duration: String,
        val members: List<String>,
        val bank: String
    ) : MainScreenDestination()
    data class CoinchDocumentCamera(
        val planId: String,
        val title: String,
        val amountFormatted: String,
        val duration: String,
        val members: List<String>,
        val bank: String
    ) : MainScreenDestination()
    data class CoinchPlanDetail(val planId: String) : MainScreenDestination()
    data class CoinchPlanTransactions(val planId: String) : MainScreenDestination()
    data class CoinchMemberDetail(val planId: String, val username: String) : MainScreenDestination()
    data class CoinchPayment(
        val planId: String,
        val title: String,
        val monthlyAmount: Long,
        val duration: String,
        val members: List<String>,
        val bank: String
    ) : MainScreenDestination()
    data class CoinchInitialTransfer(
        val planId: String,
        val title: String,
        val amountFormatted: String,
        val duration: String,
        val members: List<String>,
        val bank: String
    ) : MainScreenDestination()
    data class CoinchTransferConfirmation(val planId: String) : MainScreenDestination()
    data class CoinchWithdrawVote(val planId: String) : MainScreenDestination()
    data class CoinchWithdraw(val planId: String) : MainScreenDestination()
    data class CoinchWithdrawSuccess(val planId: String) : MainScreenDestination()
}

@Composable
fun MainScreen(
    modifier: Modifier = Modifier,
    onLogout: () -> Unit = {}
) {
    var selectedTab by remember { mutableStateOf(BottomNavTab.BERANDA) }
    var currentDestination by remember { mutableStateOf<MainScreenDestination>(MainScreenDestination.Main) }
    val spenseViewModel: com.litegral.sakuin.presentation.spense.SpenseViewModel = viewModel(factory = ViewModelFactory.createSpenseViewModel())
    
    Column(
        modifier = modifier.fillMaxSize()
    ) {
        // Main content area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when (currentDestination) {
                is MainScreenDestination.Main -> {
                    when (selectedTab) {
                        BottomNavTab.BERANDA -> BerandaScreen(
                            onArticleClick = { articleId ->
                                currentDestination = MainScreenDestination.CuancademyArticleDetail(articleId)
                            },
                            onPlanClick = { planId ->
                                currentDestination = MainScreenDestination.CoinchPlanDetail(planId)
                            },
                            onNotificationClick = {
                                currentDestination = MainScreenDestination.Notification
                            },
                            onBuyQuotaClick = {
                                currentDestination = MainScreenDestination.SpenseQuotaPurchase
                            }
                        )
                        BottomNavTab.COINCH -> CoinchScreen(
                            onNavigateToPlanCreation = {
                                currentDestination = MainScreenDestination.CoinchPlanCreation
                            },
                            onNavigateToPlanDetail = { planId ->
                                currentDestination = MainScreenDestination.CoinchPlanDetail(planId)
                            }
                        )
                        BottomNavTab.CUANCADEMY -> CuancademyNavigation(
                            onNavigateToArticleDetail = { articleId ->
                                // Navigate to article detail without pre-test completion
                                currentDestination = MainScreenDestination.CuancademyArticleDetail(articleId, hasCompletedPreTest = false)
                            }
                        )
                        BottomNavTab.SPENSE -> SpenseScreen(
                            viewModel = spenseViewModel,
                            onNavigateToPostCreation = {
                                currentDestination = MainScreenDestination.SpensePostCreation
                            },
                            onNavigateToDetail = { post ->
                                currentDestination = MainScreenDestination.SpenseDetail(post)
                            },
                            onNavigateToHistory = {
                                currentDestination = MainScreenDestination.SpenseHistory
                            },
                            onNavigateToQuotaPurchase = {
                                currentDestination = MainScreenDestination.SpenseQuotaPurchase
                            },
                            onNavigateToNotifications = {
                                currentDestination = MainScreenDestination.Notification
                            }
                        )
                        BottomNavTab.PROFIL -> ProfilScreen(
                            onLogout = onLogout,
                            onNavigateToEditProfile = {
                                currentDestination = MainScreenDestination.EditProfile
                            }
                        )
                    }
                }
                is MainScreenDestination.Notification -> {
                    com.litegral.sakuin.ui.notification.NotificationScreen(
                        onBack = {
                            currentDestination = MainScreenDestination.Main
                        },
                        onNavigateToSpensePost = { postId ->
                            // Find the post and navigate to detail
                            val post = spenseViewModel.uiState.value.posts.find { it.id == postId }
                            if (post != null) {
                                currentDestination = MainScreenDestination.SpenseDetail(post)
                            }
                        },
                        onNavigateToCoinchPlan = { planId ->
                            currentDestination = MainScreenDestination.CoinchPlanDetail(planId)
                        }
                    )
                }
                is MainScreenDestination.SpensePostCreation -> {
                    val uiState by spenseViewModel.uiState.collectAsStateWithLifecycle()
                    SpensePostCreationScreen(
                        onNavigateBack = {
                            currentDestination = MainScreenDestination.Main
                        },
                        onPostCreated = {
                            currentDestination = MainScreenDestination.Main
                        },
                        onCreatePost = { post ->
                            spenseViewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.CreatePost(post))
                        },
                        viewModel = spenseViewModel,
                        remainingQuota = uiState.userQuota?.remainingQuota ?: 0
                    )
                }
                is MainScreenDestination.SpenseQuotaPurchase -> {
                    SpenseQuotaPurchaseScreen(
                        viewModel = spenseViewModel,
                        onNavigateBack = {
                            currentDestination = MainScreenDestination.Main
                        }
                    )
                }
                is MainScreenDestination.EditProfile -> {
                    EditProfileScreen(
                        onNavigateBack = {
                            currentDestination = MainScreenDestination.Main
                        }
                    )
                }
                is MainScreenDestination.SpenseHistory -> {
                    SpenseHistoryScreen(
                        viewModel = spenseViewModel,
                        onNavigateBack = {
                            currentDestination = MainScreenDestination.Main
                        },
                        onNavigateToDetail = { post ->
                            currentDestination = MainScreenDestination.SpenseDetail(post)
                        }
                    )
                }
                is MainScreenDestination.SpenseDetail -> {
                    val detailPost = (currentDestination as MainScreenDestination.SpenseDetail).post
                    SpenseDetailScreen(
                        post = detailPost,
                        currentUserId = com.google.firebase.auth.FirebaseAuth.getInstance().currentUser?.uid ?: "",
                        viewModel = spenseViewModel,
                        onNavigateBack = {
                            spenseViewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.ClearComments)
                            currentDestination = MainScreenDestination.Main
                        },
                        onLike = { 
                            spenseViewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.LikePost(detailPost.id)) 
                        },
                        onDislike = { 
                            spenseViewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.DislikePost(detailPost.id)) 
                        },
                        onUnlike = { 
                            spenseViewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.UnlikePost(detailPost.id)) 
                        },
                        onUndislike = { 
                            spenseViewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.UndislikePost(detailPost.id)) 
                        },
                        onComment = { 
                            spenseViewModel.onEvent(com.litegral.sakuin.presentation.spense.SpenseUiEvent.CommentOnPost(detailPost.id)) 
                        }
                    )
                }
                is MainScreenDestination.CuancademyArticleDetail -> {
                    val dest = currentDestination as MainScreenDestination.CuancademyArticleDetail
                    val articleId = dest.articleId
                    val hasCompletedPreTest = dest.hasCompletedPreTest
                    
                    ArticleDetailScreen(
                        articleId = articleId,
                        hasCompletedPreTest = hasCompletedPreTest,
                        onBackClick = {
                            currentDestination = MainScreenDestination.Main
                        },
                        onStartPreTest = { quiz, articleTitle ->
                            currentDestination = MainScreenDestination.CuancademyQuiz(articleId, articleTitle, QuizType.PRE_TEST)
                        },
                        onStartPostTest = { quiz, articleTitle ->
                            currentDestination = MainScreenDestination.CuancademyQuiz(articleId, articleTitle, QuizType.POST_TEST)
                        }
                    )
                }
                is MainScreenDestination.CuancademyQuiz -> {
                    val dest = currentDestination as MainScreenDestination.CuancademyQuiz
                    val articleId = dest.articleId
                    val articleTitle = dest.articleTitle
                    val quizType = dest.quizType
                    
                    QuizScreen(
                        articleId = articleId,
                        articleTitle = articleTitle,
                        quizType = quizType,
                        onBackClick = {
                            // Go back based on quiz type
                            if (quizType == QuizType.PRE_TEST) {
                                currentDestination = MainScreenDestination.Main
                            } else {
                                currentDestination = MainScreenDestination.CuancademyArticleDetail(articleId, hasCompletedPreTest = true)
                            }
                        },
                        onComplete = { result, quiz ->
                            // Handle quiz completion and navigate to results screen
                            currentDestination = MainScreenDestination.QuizResults(result, quiz, quizType, articleId)
                        }
                    )
                }
                is MainScreenDestination.QuizResults -> {
                    val dest = currentDestination as MainScreenDestination.QuizResults
                    val result = dest.result
                    val quiz = dest.quiz
                    val quizType = dest.quizType
                    val articleId = dest.articleId
                    
                    QuizResultsScreen(
                        quizResult = result,
                        quiz = quiz,
                        quizType = quizType,
                        onBackToHome = {
                            // After pre-test, go to article. After post-test, go to home
                            if (quizType == QuizType.PRE_TEST) {
                                currentDestination = MainScreenDestination.CuancademyArticleDetail(articleId, hasCompletedPreTest = true)
                            } else {
                                currentDestination = MainScreenDestination.Main
                            }
                        }
                    )
                }
                is MainScreenDestination.CoinchPlanCreation -> {
                    com.litegral.sakuin.ui.coinch.CoinchPlanCreationScreen(
                        onBack = { currentDestination = MainScreenDestination.Main },
                        onProceedToPaymentMethodSelection = { _, title, amountFormatted, duration, members, bank ->
                            // Extract goalAmount and durationMonths from the formatted strings
                            val durationMonths = duration.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 0
                            val monthlyContribution = amountFormatted.replace(Regex("[^0-9]"), "").toLongOrNull() ?: 0L
                            val totalMembers = members.size + 1 // +1 for creator
                            val goalAmount = monthlyContribution * totalMembers * durationMonths
                            
                            currentDestination = MainScreenDestination.CoinchPaymentMethodSelection(
                                title = title,
                                goalAmount = goalAmount,
                                durationMonths = durationMonths,
                                amountFormatted = amountFormatted,
                                duration = duration,
                                members = members,
                                bank = bank
                            )
                        }
                    )
                }
                is MainScreenDestination.CoinchPaymentMethodSelection -> {
                    val data = currentDestination as MainScreenDestination.CoinchPaymentMethodSelection
                    com.litegral.sakuin.ui.coinch.CoinchPaymentMethodSelectionScreen(
                        title = data.title,
                        goalAmount = data.goalAmount,
                        durationMonths = data.durationMonths,
                        monthlyContribution = data.amountFormatted,
                        bankName = data.bank,
                        memberUsernames = data.members,
                        onBack = { currentDestination = MainScreenDestination.CoinchPlanCreation },
                        onContinueToSuratKuasa = { planId ->
                            // Navigate to Surat Kuasa upload screen with the new planId
                            currentDestination = MainScreenDestination.CoinchSuratKuasaUpload(
                                planId = planId,
                                title = data.title,
                                amountFormatted = data.amountFormatted,
                                duration = data.duration,
                                members = data.members,
                                bank = data.bank
                            )
                        },
                        onContinueToInitialTransfer = { planId ->
                            // Navigate directly to initial transfer with the new planId
                            currentDestination = MainScreenDestination.CoinchInitialTransfer(
                                planId = planId,
                                title = data.title,
                                amountFormatted = data.amountFormatted,
                                duration = data.duration,
                                members = data.members,
                                bank = data.bank
                            )
                        }
                    )
                }
                is MainScreenDestination.CoinchSuratKuasaUpload -> {
                    val data = currentDestination as MainScreenDestination.CoinchSuratKuasaUpload
                    val coinchViewModel: com.litegral.sakuin.presentation.coinch.CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
                    var isUploading by remember { mutableStateOf(false) }
                    var uploadError by remember { mutableStateOf<String?>(null) }
                    
                    com.litegral.sakuin.ui.coinch.CoinchSuratKuasaUploadScreen(
                        planId = data.planId,
                        onBack = {
                            // Go back to payment method selection but need to reconstruct the data
                            currentDestination = MainScreenDestination.Main
                        },
                        onUploadComplete = {
                            // After upload screen, navigate to initial transfer
                            currentDestination = MainScreenDestination.CoinchInitialTransfer(
                                planId = data.planId,
                                title = data.title,
                                amountFormatted = data.amountFormatted,
                                duration = data.duration,
                                members = data.members,
                                bank = data.bank
                            )
                        },
                        onCancel = { currentDestination = MainScreenDestination.Main },
                        onOpenCamera = {
                            currentDestination = MainScreenDestination.CoinchDocumentCamera(
                                planId = data.planId,
                                title = data.title,
                                amountFormatted = data.amountFormatted,
                                duration = data.duration,
                                members = data.members,
                                bank = data.bank
                            )
                        }
                    )
                }
                is MainScreenDestination.CoinchDocumentCamera -> {
                    val data = currentDestination as MainScreenDestination.CoinchDocumentCamera
                    val coinchViewModel: com.litegral.sakuin.presentation.coinch.CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
                    var isUploading by remember { mutableStateOf(false) }
                    var uploadError by remember { mutableStateOf<String?>(null) }
                    var showSuccessDialog by remember { mutableStateOf(false) }
                    
                    // Auto-navigate after showing success dialog
                    LaunchedEffect(showSuccessDialog) {
                        if (showSuccessDialog) {
                            kotlinx.coroutines.delay(3000) // Show dialog for 3 seconds
                            currentDestination = MainScreenDestination.Main
                            selectedTab = BottomNavTab.COINCH
                        }
                    }
                    
                    com.litegral.sakuin.ui.coinch.CoinchDocumentCameraScreen(
                        onBack = {
                            currentDestination = MainScreenDestination.CoinchSuratKuasaUpload(
                                planId = data.planId,
                                title = data.title,
                                amountFormatted = data.amountFormatted,
                                duration = data.duration,
                                members = data.members,
                                bank = data.bank
                            )
                        },
                        onImageCaptured = { file ->
                            isUploading = true
                            uploadError = null
                            coinchViewModel.uploadSuratKuasa(
                                planId = data.planId,
                                file = file,
                                onSuccess = {
                                    isUploading = false
                                    showSuccessDialog = true
                                },
                                onError = { error ->
                                    isUploading = false
                                    uploadError = error
                                }
                            )
                        }
                    )
                    
                    // Show loading indicator
                    if (isUploading) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.5f)),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = Color(0xFFCAEB78))
                        }
                    }
                    
                    // Show success dialog
                    if (showSuccessDialog) {
                        androidx.compose.ui.window.Dialog(
                            onDismissRequest = { /* Prevent dismissal */ },
                            properties = androidx.compose.ui.window.DialogProperties(
                                dismissOnBackPress = false,
                                dismissOnClickOutside = false
                            )
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(326.dp)
                                    .height(280.dp)
                                    .background(
                                        color = Color.White,
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        width = 1.dp,
                                        color = Color(0xFFEAEAEA),
                                        shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 23.dp)
                                ) {
                                    // Success icon
                                    Box(
                                        modifier = Modifier
                                            .size(123.dp)
                                            .clip(androidx.compose.foundation.shape.CircleShape)
                                            .background(Color(0xFFCAEB78)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "✓",
                                            fontSize = 80.sp,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    
                                    Spacer(modifier = Modifier.height(11.dp))
                                    
                                    Text(
                                        text = "Surat Kuasa Berhasil Diunggah",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 20.sp,
                                        lineHeight = 46.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    
                                    Text(
                                        text = "Tunggu sebentar...",
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 16.sp,
                                        lineHeight = 46.sp,
                                        color = Color.Black,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                    
                    // Show error dialog
                    uploadError?.let { error ->
                        androidx.compose.material3.AlertDialog(
                            onDismissRequest = { uploadError = null },
                            title = { Text("Upload Failed") },
                            text = { Text(error) },
                            confirmButton = {
                                TextButton(onClick = { uploadError = null }) {
                                    Text("OK")
                                }
                            }
                        )
                    }
                }
                is MainScreenDestination.CoinchPlanDetail -> {
                    val planDetailData = currentDestination as MainScreenDestination.CoinchPlanDetail
                    val coinchViewModel: com.litegral.sakuin.presentation.coinch.CoinchViewModel = viewModel(factory = ViewModelFactory.createCoinchViewModel())
                    var plan by remember { mutableStateOf<com.litegral.sakuin.domain.model.CoinchPlan?>(null) }
                    
                    LaunchedEffect(planDetailData.planId) {
                        plan = coinchViewModel.getPlanById(planDetailData.planId)
                    }
                    
                    com.litegral.sakuin.ui.coinch.CoinchPlanDetailScreen(
                        planId = planDetailData.planId,
                        onBack = { currentDestination = MainScreenDestination.Main },
                        onPaySavings = {
                            plan?.let { p ->
                                currentDestination = MainScreenDestination.CoinchPayment(
                                    planId = p.id,
                                    title = p.title,
                                    monthlyAmount = p.monthlyContribution,
                                    duration = "${p.durationMonths} Bulan",
                                    members = p.memberUsernames,
                                    bank = "Bank Central Asia"
                                )
                            }
                        },
                        onWithdraw = {
                            plan?.let { p ->
                                // Check plan status to determine which withdrawal flow to use
                                if (p.status == com.litegral.sakuin.domain.model.CoinchPlanStatus.COMPLETED) {
                                    // Direct withdrawal (goal achieved, no voting needed)
                                    currentDestination = MainScreenDestination.CoinchWithdraw(planDetailData.planId)
                                } else {
                                    // Early withdrawal (requires voting)
                                    currentDestination = MainScreenDestination.CoinchWithdrawVote(planDetailData.planId)
                                }
                            }
                        },
                        onNavigateToMemberDetail = { planId, username ->
                            currentDestination = MainScreenDestination.CoinchMemberDetail(planId, username)
                        },
                        onNavigateToPlanTransactions = { planId ->
                            currentDestination = MainScreenDestination.CoinchPlanTransactions(planId)
                        }
                    )
                }
                is MainScreenDestination.CoinchPlanTransactions -> {
                    val data = currentDestination as MainScreenDestination.CoinchPlanTransactions
                    com.litegral.sakuin.ui.coinch.CoinchPlanTransactionsScreen(
                        planId = data.planId,
                        onBack = { currentDestination = MainScreenDestination.CoinchPlanDetail(data.planId) }
                    )
                }
                is MainScreenDestination.CoinchMemberDetail -> {
                    val data = currentDestination as MainScreenDestination.CoinchMemberDetail
                    com.litegral.sakuin.ui.coinch.CoinchMemberDetailScreen(
                        planId = data.planId,
                        username = data.username,
                        onBack = { currentDestination = MainScreenDestination.CoinchPlanDetail(data.planId) }
                    )
                }
                is MainScreenDestination.CoinchPayment -> {
                    val data = currentDestination as MainScreenDestination.CoinchPayment
                    com.litegral.sakuin.ui.coinch.CoinchPaymentScreen(
                        title = data.title,
                        monthlyAmount = data.monthlyAmount,
                        duration = data.duration,
                        members = data.members,
                        bank = data.bank,
                        planId = data.planId,
                        onBack = { currentDestination = MainScreenDestination.CoinchPlanDetail(data.planId) },
                        onConfirmTransferred = {
                            // Navigate to transfer confirmation
                            currentDestination = MainScreenDestination.CoinchTransferConfirmation(data.planId)
                        }
                    )
                }
                is MainScreenDestination.CoinchInitialTransfer -> {
                    val data = currentDestination as MainScreenDestination.CoinchInitialTransfer
                    com.litegral.sakuin.ui.coinch.CoinchInitialTransferScreen(
                        title = data.title,
                        amountFormatted = data.amountFormatted,
                        duration = data.duration,
                        members = data.members,
                        bank = data.bank,
                        planId = data.planId,
                        onBack = { 
                            currentDestination = MainScreenDestination.Main
                            selectedTab = BottomNavTab.COINCH
                        },
                        onConfirmTransferred = {
                            currentDestination = MainScreenDestination.CoinchTransferConfirmation(data.planId)
                        }
                    )
                }
                is MainScreenDestination.CoinchTransferConfirmation -> {
                    val data = currentDestination as MainScreenDestination.CoinchTransferConfirmation
                    
                    // Initial transfer confirmation - plan remains ACTIVE
                    com.litegral.sakuin.ui.coinch.CoinchTransferConfirmationScreen(
                        onBackToHome = { currentDestination = MainScreenDestination.Main }
                    )
                }
                is MainScreenDestination.CoinchWithdrawVote -> {
                    val data = currentDestination as MainScreenDestination.CoinchWithdrawVote
                    com.litegral.sakuin.ui.coinch.CoinchWithdrawVoteScreen(
                        planId = data.planId,
                        onBack = { currentDestination = MainScreenDestination.CoinchPlanDetail(data.planId) },
                        onWithdrawNow = {
                            // Navigate to actual withdrawal screen after vote passes
                            currentDestination = MainScreenDestination.CoinchWithdraw(data.planId)
                        },
                        onCancel = {
                            // Go back to plan detail
                            currentDestination = MainScreenDestination.CoinchPlanDetail(data.planId)
                        }
                    )
                }
                is MainScreenDestination.CoinchWithdraw -> {
                    val data = currentDestination as MainScreenDestination.CoinchWithdraw
                    com.litegral.sakuin.ui.coinch.CoinchWithdrawScreen(
                        planId = data.planId,
                        onBack = { currentDestination = MainScreenDestination.CoinchPlanDetail(data.planId) },
                        onWithdrawComplete = {
                            // Navigate to success screen after withdrawal
                            currentDestination = MainScreenDestination.CoinchWithdrawSuccess(data.planId)
                        }
                    )
                }
                is MainScreenDestination.CoinchWithdrawSuccess -> {
                    val data = currentDestination as MainScreenDestination.CoinchWithdrawSuccess
                    val coinchViewModel: com.litegral.sakuin.presentation.coinch.CoinchViewModel = viewModel(
                        factory = ViewModelFactory.createCoinchViewModel()
                    )
                    
                    // Mark plan as completed when showing withdrawal success screen
                    LaunchedEffect(data.planId) {
                        coinchViewModel.markPlanAsCompleted(
                            planId = data.planId,
                            onSuccess = {
                                // Plan marked as completed successfully
                            },
                            onError = { error ->
                                // Log error but don't block the UI
                                android.util.Log.e("MainScreen", "Failed to mark plan as completed: $error")
                            }
                        )
                    }
                    
                    com.litegral.sakuin.ui.coinch.CoinchWithdrawSuccessScreen(
                        onBackToHome = {
                            currentDestination = MainScreenDestination.Main
                        },
                        onDownloadReceipt = {
                            // TODO: Implement receipt download
                        },
                        onShare = {
                            // TODO: Implement sharing
                        },
                        onClose = {
                            currentDestination = MainScreenDestination.Main
                        }
                    )
                }
            }
        }
        
        // Bottom Navigation Bar (only show on main destination)
        if (currentDestination is MainScreenDestination.Main) {
            BottomNavigationBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    }
}

@Composable
fun BottomNavigationBar(
    selectedTab: BottomNavTab,
    onTabSelected: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    // Determine if we should use blue theme (for Cuancademy and Coinch)
    val useBlueTheme = selectedTab == BottomNavTab.CUANCADEMY || selectedTab == BottomNavTab.COINCH
    val backgroundColor = if (useBlueTheme) Color(0xFF1D3DA0) else Color.White
    
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(96.dp)
            .background(backgroundColor)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Beranda
        BottomNavItem(
            icon = R.drawable.beranda,
            label = "Beranda",
            isSelected = selectedTab == BottomNavTab.BERANDA,
            useBlueTheme = useBlueTheme,
            onClick = { onTabSelected(BottomNavTab.BERANDA) },
            modifier = Modifier.weight(1f)
        )
        
        // Coinch
        BottomNavItem(
            icon = R.drawable.coinch,
            label = "Coinch",
            isSelected = selectedTab == BottomNavTab.COINCH,
            useBlueTheme = useBlueTheme,
            onClick = { onTabSelected(BottomNavTab.COINCH) },
            modifier = Modifier.weight(1f)
        )
        
        // Cuancademy
        BottomNavItem(
            icon = R.drawable.cuancademy,
            label = "Cuancademy",
            isSelected = selectedTab == BottomNavTab.CUANCADEMY,
            useBlueTheme = useBlueTheme,
            onClick = { onTabSelected(BottomNavTab.CUANCADEMY) },
            modifier = Modifier.weight(1f)
        )
        
        // Spense
        BottomNavItem(
            icon = R.drawable.spense,
            label = "Spense",
            isSelected = selectedTab == BottomNavTab.SPENSE,
            useBlueTheme = useBlueTheme,
            onClick = { onTabSelected(BottomNavTab.SPENSE) },
            modifier = Modifier.weight(1f)
        )
        
        // Profil
        BottomNavItem(
            icon = R.drawable.profil,
            label = "Profil",
            isSelected = selectedTab == BottomNavTab.PROFIL,
            useBlueTheme = useBlueTheme,
            onClick = { onTabSelected(BottomNavTab.PROFIL) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
fun BottomNavItem(
    icon: Int,
    label: String,
    isSelected: Boolean,
    useBlueTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    
    // Determine colors based on theme and selection
    val iconColor = if (useBlueTheme) {
        if (isSelected) {
            if (label == "Cuancademy" || label == "Coinch") Color(0xFFCAEB78) else Color(0xFF95ABFE)
        } else {
            Color(0xFF95ABFE)
        }
    } else {
        if (isSelected) Color(0xFF1D3DA0) else Color(0xFF1A1A1A)
    }
    
    val textColor = if (useBlueTheme) {
        if (isSelected) {
            if (label == "Cuancademy" || label == "Coinch") Color(0xFFCAEB78) else Color(0xFF95ABFE)
        } else {
            Color(0xFF95ABFE)
        }
    } else {
        if (isSelected) Color(0xFF1D3DA0) else Color(0xFF1A1A1A)
    }
    
    val rippleColor = if (useBlueTheme) {
        Color.White.copy(alpha = 0.1f)
    } else {
        Color(0xFF1A1A1A).copy(alpha = 0.1f)
    }
    
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    radius = 32.dp,
                    color = rippleColor
                )
            ) { onClick() }
            .padding(horizontal = 2.dp, vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Icon(
            painter = painterResource(id = icon),
            contentDescription = label,
            tint = iconColor,
            modifier = Modifier.size(24.dp)
        )
        
        Text(
            text = label,
            fontSize = 9.sp,
            fontWeight = FontWeight.W400,
            color = textColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(0.95f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    SakuinTheme {
        MainScreen()
    }
}
