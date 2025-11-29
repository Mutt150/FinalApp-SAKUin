package com.litegral.sakuin.data.firebase

import com.litegral.sakuin.data.repository.ArticleRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class FirebaseDataInitializer(
    private val articleRepository: ArticleRepository
) {
    
    fun initializeSampleData() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val result = articleRepository.addSampleData()
                if (result.isSuccess) {
                    println("Sample data successfully added to Firebase!")
                } else {
                    println("Failed to add sample data: ${result.exceptionOrNull()?.message}")
                }
            } catch (e: Exception) {
                println("Error initializing sample data: ${e.message}")
            }
        }
    }
}
