package com.litegral.sakuin.domain.repository

import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.User
import com.google.firebase.auth.FirebaseUser

interface AuthRepository {
    suspend fun signUp(
        email: String,
        password: String,
        username: String,
        fullName: String,
        contactNumber: String
    ): AuthResult<FirebaseUser>
    
    suspend fun signIn(email: String, password: String): AuthResult<FirebaseUser>
    
    suspend fun signOut(): AuthResult<Unit>
    
    suspend fun getCurrentUser(): FirebaseUser?
    
    suspend fun sendPasswordReset(email: String): AuthResult<Unit>
    
    suspend fun deleteAccount(): AuthResult<Unit>
    
    suspend fun sendEmailVerification(): AuthResult<Unit>
    
    suspend fun reloadUser(): AuthResult<Unit>
    
    fun isUserSignedIn(): Boolean
    
    fun isEmailVerified(): Boolean
}
