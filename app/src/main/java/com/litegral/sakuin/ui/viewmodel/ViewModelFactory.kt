package com.litegral.sakuin.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.litegral.sakuin.data.repository.AuthRepositoryImpl
import com.litegral.sakuin.data.repository.UserRepositoryImpl
import com.litegral.sakuin.data.repository.SpenseRepositoryImpl
import com.litegral.sakuin.data.repository.CoinchRepositoryImpl
import com.litegral.sakuin.data.repository.NotificationRepositoryImpl
import com.litegral.sakuin.presentation.auth.AuthViewModel
import com.litegral.sakuin.presentation.pin.PinCreationViewModel
import com.litegral.sakuin.presentation.profile.ProfileViewModel
import com.litegral.sakuin.presentation.spense.SpenseViewModel
import com.litegral.sakuin.presentation.coinch.CoinchViewModel
import com.litegral.sakuin.presentation.cuancademy.CuancademyViewModel
import com.litegral.sakuin.presentation.cuancademy.ArticleDetailViewModel
import com.litegral.sakuin.presentation.cuancademy.QuizViewModel
import com.litegral.sakuin.presentation.cuancademy.QuizResultsViewModel
import com.litegral.sakuin.presentation.home.HomeViewModel
import com.litegral.sakuin.presentation.notification.NotificationViewModel
import com.litegral.sakuin.data.repository.FirebaseArticleRepository
import com.litegral.sakuin.data.mapper.ArticleMapper
import com.litegral.sakuin.data.mapper.QuizMapper
import com.litegral.sakuin.data.mapper.QuizResultMapper

object ViewModelFactory {
    
    private val authRepository by lazy { 
        AuthRepositoryImpl(FirebaseAuth.getInstance()) 
    }
    
    private val userRepository by lazy { 
        UserRepositoryImpl(FirebaseFirestore.getInstance()) 
    }
    
    private val spenseRepository by lazy { 
        SpenseRepositoryImpl(FirebaseFirestore.getInstance(), articleRepository, userRepository) 
    }
    
    private val coinchRepository by lazy { 
        CoinchRepositoryImpl(FirebaseFirestore.getInstance()) 
    }
    
    private val notificationRepository by lazy {
        NotificationRepositoryImpl(FirebaseFirestore.getInstance())
    }
    
    private val articleRepository by lazy {
        FirebaseArticleRepository(
            FirebaseFirestore.getInstance(),
            ArticleMapper(),
            QuizMapper(),
            QuizResultMapper()
        )
    }
    
    fun createAuthViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
                    return AuthViewModel(authRepository, userRepository, spenseRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createPinCreationViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(PinCreationViewModel::class.java)) {
                    return PinCreationViewModel(authRepository, userRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createProfileViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
                    return ProfileViewModel(authRepository, userRepository, articleRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createSpenseViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(SpenseViewModel::class.java)) {
                    return SpenseViewModel(spenseRepository, articleRepository, notificationRepository, FirebaseAuth.getInstance()) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createCuancademyViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(CuancademyViewModel::class.java)) {
                    return CuancademyViewModel(articleRepository, authRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createArticleDetailViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(ArticleDetailViewModel::class.java)) {
                    return ArticleDetailViewModel(articleRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createQuizViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(QuizViewModel::class.java)) {
                    return QuizViewModel(articleRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createQuizResultsViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(QuizResultsViewModel::class.java)) {
                    return QuizResultsViewModel(articleRepository, authRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createCoinchViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(CoinchViewModel::class.java)) {
                    return CoinchViewModel(coinchRepository, authRepository, userRepository, notificationRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createHomeViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(HomeViewModel::class.java)) {
                    return HomeViewModel(userRepository, coinchRepository, articleRepository, notificationRepository) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
    
    fun createNotificationViewModel(): ViewModelProvider.Factory {
        return object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                if (modelClass.isAssignableFrom(NotificationViewModel::class.java)) {
                    return NotificationViewModel(notificationRepository, coinchRepository, userRepository, FirebaseAuth.getInstance()) as T
                }
                throw IllegalArgumentException("Unknown ViewModel class")
            }
        }
    }
}
