package com.litegral.sakuin.domain.model

import com.google.firebase.Timestamp

/**
 * Represents a Coinch savings plan
 */
data class CoinchPlan(
    val id: String = "",
    val title: String = "",
    val goalAmount: Long = 0,
    val durationMonths: Int = 0,
    val bankName: String = "",
    val accountNumber: String = "",
    val status: CoinchPlanStatus = CoinchPlanStatus.ACTIVE,
    val currentBalance: Long = 0,
    val monthlyContribution: Long = 0,
    val adminFee: Long = 5000,
    val uniqueCode: Int = 0,
    val memberUsernames: List<String> = emptyList(),
    val memberProfilePictures: Map<String, String> = emptyMap(), // username -> profilePictureUrl
    val pendingInvitations: List<String> = emptyList(), // Usernames of users who haven't accepted yet
    val creatorUserId: String = "",
    val suratKuasaUrl: String? = null, // URL of the uploaded surat kuasa document
    val createdAt: Timestamp = Timestamp.now(),
    val updatedAt: Timestamp = Timestamp.now(),
    val startDate: Timestamp = Timestamp.now(),
    val endDate: Timestamp? = null,
    val completedAt: Timestamp? = null
) {
    val progress: Float
        get() = if (goalAmount > 0) (currentBalance.toFloat() / goalAmount.toFloat()).coerceIn(0f, 1f) else 0f

    val perMemberAmount: Long
        get() = if (memberUsernames.isNotEmpty()) {
            (goalAmount + adminFee) / memberUsernames.size
        } else goalAmount + adminFee

    val perMemberAmountWithCode: Long
        get() = perMemberAmount + uniqueCode

    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "title" to title,
        "goalAmount" to goalAmount,
        "durationMonths" to durationMonths,
        "bankName" to bankName,
        "accountNumber" to accountNumber,
        "status" to status.name,
        "currentBalance" to currentBalance,
        "monthlyContribution" to monthlyContribution,
        "adminFee" to adminFee,
        "uniqueCode" to uniqueCode,
        "memberUsernames" to memberUsernames,
        "memberProfilePictures" to memberProfilePictures,
        "pendingInvitations" to pendingInvitations,
        "creatorUserId" to creatorUserId,
        "suratKuasaUrl" to (suratKuasaUrl ?: ""),
        "createdAt" to createdAt,
        "updatedAt" to updatedAt,
        "startDate" to startDate,
        "endDate" to (endDate ?: Timestamp.now()),
        "completedAt" to (completedAt ?: Timestamp.now())
    )

    companion object {
        fun fromMap(map: Map<String, Any>): CoinchPlan {
            return CoinchPlan(
                id = map["id"] as? String ?: "",
                title = map["title"] as? String ?: "",
                goalAmount = (map["goalAmount"] as? Number)?.toLong() ?: 0L,
                durationMonths = (map["durationMonths"] as? Number)?.toInt() ?: 0,
                bankName = map["bankName"] as? String ?: "",
                accountNumber = map["accountNumber"] as? String ?: "",
                status = CoinchPlanStatus.valueOf(map["status"] as? String ?: "ACTIVE"),
                currentBalance = (map["currentBalance"] as? Number)?.toLong() ?: 0L,
                monthlyContribution = (map["monthlyContribution"] as? Number)?.toLong() ?: 0L,
                adminFee = (map["adminFee"] as? Number)?.toLong() ?: 5000L,
                uniqueCode = (map["uniqueCode"] as? Number)?.toInt() ?: 0,
                memberUsernames = (map["memberUsernames"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                memberProfilePictures = (map["memberProfilePictures"] as? Map<*, *>)?.mapNotNull { (k, v) ->
                    if (k is String && v is String) k to v else null
                }?.toMap() ?: emptyMap(),
                pendingInvitations = (map["pendingInvitations"] as? List<*>)?.filterIsInstance<String>() ?: emptyList(),
                creatorUserId = map["creatorUserId"] as? String ?: "",
                suratKuasaUrl = (map["suratKuasaUrl"] as? String)?.takeIf { it.isNotEmpty() },
                createdAt = map["createdAt"] as? Timestamp ?: Timestamp.now(),
                updatedAt = map["updatedAt"] as? Timestamp ?: Timestamp.now(),
                startDate = map["startDate"] as? Timestamp ?: Timestamp.now(),
                endDate = map["endDate"] as? Timestamp,
                completedAt = map["completedAt"] as? Timestamp
            )
        }
    }
}

enum class CoinchPlanStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED,
    WITHDRAWN
}
