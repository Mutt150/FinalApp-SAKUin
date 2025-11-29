package com.litegral.sakuin.data.repository

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import com.litegral.sakuin.domain.model.AuthResult
import com.litegral.sakuin.domain.model.User
import com.litegral.sakuin.domain.model.UserPin
import com.litegral.sakuin.domain.repository.UserRepository
import kotlinx.coroutines.tasks.await
class UserRepositoryImpl(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : UserRepository {

    companion object {
        private const val USERS_COLLECTION = "users"
        private const val PINS_COLLECTION = "user_pins"
    }

    override suspend fun createUserProfile(user: User): AuthResult<Unit> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(user.uid)
                .set(user.toMap())
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun getUserProfile(uid: String): AuthResult<User> {
        return try {
            val document = firestore.collection(USERS_COLLECTION)
                .document(uid)
                .get()
                .await()
            
            if (document.exists()) {
                val userData = document.data ?: emptyMap()
                val user = User.fromMap(userData)
                AuthResult.Success(user)
            } else {
                AuthResult.Error(Exception("User profile not found"))
            }
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun updateUserProfile(user: User): AuthResult<Unit> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(user.uid)
                .update(user.toMap())
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun deleteUserProfile(uid: String): AuthResult<Unit> {
        return try {
            firestore.collection(USERS_COLLECTION)
                .document(uid)
                .delete()
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun createUserPin(userPin: UserPin): AuthResult<Unit> {
        return try {
            firestore.collection(PINS_COLLECTION)
                .document(userPin.uid)
                .set(userPin.toMap())
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun getUserPin(uid: String): AuthResult<UserPin> {
        return try {
            val document = firestore.collection(PINS_COLLECTION)
                .document(uid)
                .get()
                .await()
            
            if (document.exists()) {
                val pinData = document.data ?: emptyMap()
                val userPin = UserPin.fromMap(pinData)
                AuthResult.Success(userPin)
            } else {
                AuthResult.Error(Exception("User PIN not found"))
            }
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun updateUserPin(userPin: UserPin): AuthResult<Unit> {
        return try {
            firestore.collection(PINS_COLLECTION)
                .document(userPin.uid)
                .update(userPin.toMap())
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun verifyUserPin(uid: String, pin: String): AuthResult<Boolean> {
        return try {
            val storedPinResult = getUserPin(uid)
            when (storedPinResult) {
                is AuthResult.Success -> {
                    val isValid = UserPin.verifyPin(pin, storedPinResult.data)
                    AuthResult.Success(isValid)
                }
                is AuthResult.Error -> storedPinResult
                else -> AuthResult.Error(Exception("Unexpected result type"))
            }
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun deleteUserPin(uid: String): AuthResult<Unit> {
        return try {
            firestore.collection(PINS_COLLECTION)
                .document(uid)
                .delete()
                .await()
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun isUsernameAvailable(username: String): AuthResult<Boolean> {
        return try {
            val querySnapshot = firestore.collection(USERS_COLLECTION)
                .whereEqualTo("username", username)
                .limit(1)
                .get()
                .await()
            
            val isAvailable = querySnapshot.isEmpty
            AuthResult.Success(isAvailable)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }

    override suspend fun searchUsernames(query: String, limit: Int): AuthResult<List<String>> {
        return try {
            if (query.isBlank()) return AuthResult.Success(emptyList())
            val normalized = query.lowercase()
            val end = normalized + '\uf8ff'
            val snapshot = firestore.collection(USERS_COLLECTION)
                .orderBy("usernameLower", Query.Direction.ASCENDING)
                .startAt(normalized)
                .endAt(end)
                .limit(limit.toLong())
                .get()
                .await()

            var usernames = snapshot.documents.mapNotNull { it.getString("username") }

            if (usernames.isEmpty()) {
                val fallbackSnapshot = firestore.collection(USERS_COLLECTION)
                    .orderBy("username", Query.Direction.ASCENDING)
                    .startAt(query)
                    .endAt(query + '\uf8ff')
                    .limit(limit.toLong())
                    .get()
                    .await()
                usernames = fallbackSnapshot.documents.mapNotNull { it.getString("username") }
            }

            AuthResult.Success(usernames)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
    
    override suspend fun getUserIdByUsername(username: String): AuthResult<String> {
        return try {
            val snapshot = firestore.collection(USERS_COLLECTION)
                .whereEqualTo("username", username)
                .limit(1)
                .get()
                .await()
            
            if (snapshot.documents.isNotEmpty()) {
                AuthResult.Success(snapshot.documents[0].id)
            } else {
                AuthResult.Error(Exception("User not found"))
            }
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
    
    override suspend fun addAchievementPoints(
        uid: String, 
        points: Int, 
        description: String
    ): AuthResult<Unit> {
        return try {
            val achievementData = mapOf(
                "pointsEarned" to points,  // Changed from 'points' to 'pointsEarned' to match getUserTotalPoints
                "description" to description,
                "timestamp" to com.google.firebase.Timestamp.now(),
                "type" to "coinch_unique_code"
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(uid)
                .collection("achievements")
                .add(achievementData)
                .await()
            
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
    
    override suspend fun deductPoints(
        uid: String,
        points: Int,
        description: String
    ): AuthResult<Unit> {
        return try {
            val deductionData = mapOf(
                "pointsEarned" to -points,  // Negative value to deduct points
                "description" to description,
                "timestamp" to com.google.firebase.Timestamp.now(),
                "type" to "spense_quota_purchase"
            )
            
            firestore.collection(USERS_COLLECTION)
                .document(uid)
                .collection("achievements")
                .add(deductionData)
                .await()
            
            AuthResult.Success(Unit)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
    
    override suspend fun uploadProfilePicture(uid: String, imageUri: Uri): AuthResult<String> {
        return try {
            // Create a reference to the profile picture location
            val storageRef = storage.reference
            val profilePicRef = storageRef.child("profile_pictures/$uid.jpg")
            
            // Upload the file
            profilePicRef.putFile(imageUri).await()
            
            // Get the download URL
            val downloadUrl = profilePicRef.downloadUrl.await().toString()
            
            // Update user profile with new URL
            firestore.collection(USERS_COLLECTION)
                .document(uid)
                .update("profilePictureUrl", downloadUrl)
                .await()
            
            AuthResult.Success(downloadUrl)
        } catch (e: Exception) {
            AuthResult.Error(e)
        }
    }
}
