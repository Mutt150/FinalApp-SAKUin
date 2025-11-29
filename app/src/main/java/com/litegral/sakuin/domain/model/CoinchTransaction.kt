package com.litegral.sakuin.domain.model

import com.google.firebase.Timestamp

/**
 * Represents a transaction for a Coinch plan
 */
data class CoinchTransaction(
    val id: String = "",
    val planId: String = "",
    val userId: String = "",
    val username: String = "",
    val amount: Long = 0,
    val type: CoinchTransactionType = CoinchTransactionType.DEPOSIT,
    val status: CoinchTransactionStatus = CoinchTransactionStatus.PENDING,
    val uniqueCode: Int = 0,
    val description: String = "",
    val createdAt: Timestamp = Timestamp.now(),
    val verifiedAt: Timestamp? = null,
    val verifiedBy: String? = null
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "planId" to planId,
        "userId" to userId,
        "username" to username,
        "amount" to amount,
        "type" to type.name,
        "status" to status.name,
        "uniqueCode" to uniqueCode,
        "description" to description,
        "createdAt" to createdAt,
        "verifiedAt" to (verifiedAt ?: Timestamp.now()),
        "verifiedBy" to (verifiedBy ?: "")
    )

    companion object {
        fun fromMap(map: Map<String, Any>): CoinchTransaction {
            return CoinchTransaction(
                id = map["id"] as? String ?: "",
                planId = map["planId"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                username = map["username"] as? String ?: "",
                amount = (map["amount"] as? Number)?.toLong() ?: 0L,
                type = CoinchTransactionType.valueOf(map["type"] as? String ?: "DEPOSIT"),
                status = CoinchTransactionStatus.valueOf(map["status"] as? String ?: "PENDING"),
                uniqueCode = (map["uniqueCode"] as? Number)?.toInt() ?: 0,
                description = map["description"] as? String ?: "",
                createdAt = map["createdAt"] as? Timestamp ?: Timestamp.now(),
                verifiedAt = map["verifiedAt"] as? Timestamp,
                verifiedBy = map["verifiedBy"] as? String
            )
        }
    }
}

enum class CoinchTransactionType {
    DEPOSIT,
    WITHDRAWAL,
    INITIAL_TRANSFER
}

enum class CoinchTransactionStatus {
    PENDING,
    VERIFIED,
    REJECTED
}
