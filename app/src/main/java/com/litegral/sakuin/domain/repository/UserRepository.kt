package com.litegral.sakuin.domain.repository

import android.net.Uri
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.User
import com.litegral.sakuin.domain.model.UserPin

interface UserRepository {
    suspend fun createUserProfile(user: User): AuthResult<Unit>
    
    suspend fun getUserProfile(uid: String): AuthResult<User>
    
    suspend fun updateUserProfile(user: User): AuthResult<Unit>
    
    suspend fun deleteUserProfile(uid: String): AuthResult<Unit>
    
    suspend fun createUserPin(userPin: UserPin): AuthResult<Unit>
    
    suspend fun getUserPin(uid: String): AuthResult<UserPin>
    
    suspend fun updateUserPin(userPin: UserPin): AuthResult<Unit>
    
    suspend fun verifyUserPin(uid: String, pin: String): AuthResult<Boolean>
    
    suspend fun deleteUserPin(uid: String): AuthResult<Unit>
    
    suspend fun isUsernameAvailable(username: String): AuthResult<Boolean>

    suspend fun searchUsernames(query: String, limit: Int = 10): AuthResult<List<String>>
    
    suspend fun getUserIdByUsername(username: String): AuthResult<String>
    
    suspend fun addAchievementPoints(uid: String, points: Int, description: String): AuthResult<Unit>
    
    suspend fun deductPoints(uid: String, points: Int, description: String): AuthResult<Unit>
    
    suspend fun uploadProfilePicture(uid: String, imageUri: Uri): AuthResult<String>
}
