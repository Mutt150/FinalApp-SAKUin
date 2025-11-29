package com.litegral.sakuin.domain.model

import com.google.firebase.Timestamp
import java.security.MessageDigest

data class UserPin(
    val uid: String = "",
    val hashedPin: String = "",
    val salt: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now()
) {
    // Convert to map for Firestore
    fun toMap(): Map<String, Any> = mapOf(
        "uid" to uid,
        "hashedPin" to hashedPin,
        "salt" to salt,
        "createdAt" to createdAt,
        "updatedAt" to updatedAt
    )
    
    companion object {
        // Create from Firestore map
        fun fromMap(map: Map<String, Any>): UserPin {
            return UserPin(
                uid = map["uid"] as? String ?: "",
                hashedPin = map["hashedPin"] as? String ?: "",
                salt = map["salt"] as? String ?: "",
                createdAt = map["createdAt"] as? Timestamp ?: Timestamp.now(),
                updatedAt = map["updatedAt"] as? Timestamp ?: Timestamp.now()
            )
        }
        
        // Generate salt and hash PIN
        fun createHashedPin(pin: String, uid: String): UserPin {
            val salt = generateSalt(uid)
            val hashedPin = hashPin(pin, salt)
            
            return UserPin(
                uid = uid,
                hashedPin = hashedPin,
                salt = salt,
                createdAt = Timestamp.now(),
                updatedAt = Timestamp.now()
            )
        }
        
        // Verify PIN against stored hash
        fun verifyPin(pin: String, storedPin: UserPin): Boolean {
            val hashedInput = hashPin(pin, storedPin.salt)
            return hashedInput == storedPin.hashedPin
        }
        
        private fun generateSalt(uid: String): String {
            // Use UID + current timestamp for salt generation
            val saltInput = uid + System.currentTimeMillis().toString()
            return hashString(saltInput).take(16)
        }
        
        private fun hashPin(pin: String, salt: String): String {
            return hashString(pin + salt)
        }
        
        private fun hashString(input: String): String {
            val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray())
            return bytes.joinToString("") { "%02x".format(it) }
        }
    }
}
