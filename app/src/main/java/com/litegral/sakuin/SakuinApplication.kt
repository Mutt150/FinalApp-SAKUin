package com.litegral.sakuin

import android.app.Application
import com.litegral.sakuin.data.firebase.FirebaseDataInitializer
import com.litegral.sakuin.data.repository.FirebaseArticleRepository
import com.litegral.sakuin.data.mapper.ArticleMapper
import com.litegral.sakuin.data.mapper.QuizMapper
import com.litegral.sakuin.data.mapper.QuizResultMapper
import com.google.firebase.firestore.FirebaseFirestore

class SakuinApplication : Application() {
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize sample data in Firebase (only runs once)
        val articleRepository = FirebaseArticleRepository(
            FirebaseFirestore.getInstance(),
            ArticleMapper(),
            QuizMapper(),
            QuizResultMapper()
        )
        val firebaseDataInitializer = FirebaseDataInitializer(articleRepository)
        firebaseDataInitializer.initializeSampleData()
    }
}
