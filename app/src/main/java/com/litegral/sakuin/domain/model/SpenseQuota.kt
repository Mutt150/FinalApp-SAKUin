package com.litegral.sakuin.domain.model

data class SpenseQuota(
    val userId: String = "",
    val totalQuota: Int = 10, // Default 10 posts
    val usedQuota: Int = 0,
    val remainingQuota: Int = 10,
    val lastResetDate: Long = System.currentTimeMillis(),
    val quotaHistory: List<QuotaTransaction> = emptyList()
) {
    // No-argument constructor for Firestore deserialization
    constructor() : this(
        userId = "",
        totalQuota = 10,
        usedQuota = 0,
        remainingQuota = 10,
        lastResetDate = System.currentTimeMillis(),
        quotaHistory = emptyList()
    )
    
    fun hasQuota(): Boolean = remainingQuota > 0
    
    fun toMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "totalQuota" to totalQuota,
        "usedQuota" to usedQuota,
        "remainingQuota" to remainingQuota,
        "lastResetDate" to lastResetDate
    )
    
    companion object {
        fun fromMap(map: Map<String, Any>): SpenseQuota {
            return SpenseQuota(
                userId = map["userId"] as? String ?: "",
                totalQuota = (map["totalQuota"] as? Long)?.toInt() ?: 10,
                usedQuota = (map["usedQuota"] as? Long)?.toInt() ?: 0,
                remainingQuota = (map["remainingQuota"] as? Long)?.toInt() ?: 10,
                lastResetDate = map["lastResetDate"] as? Long ?: System.currentTimeMillis()
            )
        }
    }
}

data class QuotaTransaction(
    val id: String = "",
    val userId: String = "",
    val quotaAmount: Int = 0,
    val price: Long = 0,
    val transactionDate: Long = System.currentTimeMillis(),
    val transactionType: QuotaTransactionType = QuotaTransactionType.PURCHASE,
    val status: QuotaTransactionStatus = QuotaTransactionStatus.PENDING
) {
    constructor() : this(
        id = "",
        userId = "",
        quotaAmount = 0,
        price = 0,
        transactionDate = System.currentTimeMillis(),
        transactionType = QuotaTransactionType.PURCHASE,
        status = QuotaTransactionStatus.PENDING
    )
    
    fun toMap(): Map<String, Any> = mapOf(
        "userId" to userId,
        "quotaAmount" to quotaAmount,
        "price" to price,
        "transactionDate" to transactionDate,
        "transactionType" to transactionType.name,
        "status" to status.name
    )
}

enum class QuotaTransactionType {
    PURCHASE,
    RESET,
    BONUS,
    ADMIN_ADJUSTMENT
}

enum class QuotaTransactionStatus {
    PENDING,
    COMPLETED,
    FAILED,
    CANCELLED
}
