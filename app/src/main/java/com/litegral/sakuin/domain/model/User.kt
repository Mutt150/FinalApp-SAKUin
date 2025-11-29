package com.litegral.sakuin.domain.model

import com.google.firebase.Timestamp

data class User(
    val uid: String = "",
    val username: String = "",
    val fullName: String = "",
    val email: String = "",
    val contactNumber: String = "",
    val profilePictureUrl: String? = null,
    val bankName: String = "",
    val accountNumber: String = "",
    val isVerified: Boolean = false,
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
) {
    // Convert to map for Firestore
    fun toMap(): Map<String, Any> = mapOf(
        "uid" to uid,
        "username" to username,
        "usernameLower" to username.lowercase(),
        "fullName" to fullName,
        "email" to email,
        "contactNumber" to contactNumber,
        "profilePictureUrl" to (profilePictureUrl ?: ""),
        "bankName" to bankName,
        "accountNumber" to accountNumber,
        "isVerified" to isVerified,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )
    
    companion object {
        // Create from Firestore map
        fun fromMap(map: Map<String, Any>): User {
            return User(
                uid = map["uid"] as? String ?: "",
                username = map["username"] as? String ?: "",
                fullName = map["fullName"] as? String ?: "",
                email = map["email"] as? String ?: "",
                contactNumber = map["contactNumber"] as? String ?: "",
                profilePictureUrl = map["profilePictureUrl"] as? String,
                bankName = map["bankName"] as? String ?: "",
                accountNumber = map["accountNumber"] as? String ?: "",
                isVerified = map["isVerified"] as? Boolean ?: false,
                createdAt = map["createdAt"] as? Timestamp ?: Timestamp.now(),
                updatedAt = map["updatedAt"] as? Timestamp ?: Timestamp.now()
            )
        }
    }
}
