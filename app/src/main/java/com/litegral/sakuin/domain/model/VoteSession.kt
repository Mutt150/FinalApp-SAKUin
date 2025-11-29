package com.litegral.sakuin.domain.model

import com.google.firebase.Timestamp

/**
 * Represents a voting session for early withdrawal
 */
data class VoteSession(
    val id: String = "",
    val planId: String = "",
    val type: VoteType = VoteType.EARLY_WITHDRAWAL,
    val startTime: Timestamp = Timestamp.now(),
    val endTime: Timestamp = Timestamp.now(),
    val status: VoteStatus = VoteStatus.ACTIVE,
    val requiredPercentage: Int = 100, // 100% - all members must vote
    val createdBy: String = "",
    val createdAt: Timestamp = Timestamp.now()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "planId" to planId,
        "type" to type.name,
        "startTime" to startTime,
        "endTime" to endTime,
        "status" to status.name,
        "requiredPercentage" to requiredPercentage,
        "createdBy" to createdBy,
        "createdAt" to createdAt
    )

    companion object {
        fun fromMap(map: Map<String, Any>): VoteSession {
            return VoteSession(
                id = map["id"] as? String ?: "",
                planId = map["planId"] as? String ?: "",
                type = VoteType.valueOf(map["type"] as? String ?: "EARLY_WITHDRAWAL"),
                startTime = map["startTime"] as? Timestamp ?: Timestamp.now(),
                endTime = map["endTime"] as? Timestamp ?: Timestamp.now(),
                status = VoteStatus.valueOf(map["status"] as? String ?: "ACTIVE"),
                requiredPercentage = (map["requiredPercentage"] as? Number)?.toInt() ?: 100,
                createdBy = map["createdBy"] as? String ?: "",
                createdAt = map["createdAt"] as? Timestamp ?: Timestamp.now()
            )
        }
    }
}

enum class VoteType {
    EARLY_WITHDRAWAL
}

enum class VoteStatus {
    ACTIVE,
    PASSED,
    FAILED,
    EXPIRED
}

/**
 * Represents a single vote from a user
 */
data class Vote(
    val id: String = "",
    val voteSessionId: String = "",
    val planId: String = "",
    val userId: String = "",
    val username: String = "",
    val vote: Boolean = false, // true = Setuju, false = Tolak
    val timestamp: Timestamp = Timestamp.now()
) {
    fun toMap(): Map<String, Any> = mapOf(
        "id" to id,
        "voteSessionId" to voteSessionId,
        "planId" to planId,
        "userId" to userId,
        "username" to username,
        "vote" to vote,
        "timestamp" to timestamp
    )

    companion object {
        fun fromMap(map: Map<String, Any>): Vote {
            return Vote(
                id = map["id"] as? String ?: "",
                voteSessionId = map["voteSessionId"] as? String ?: "",
                planId = map["planId"] as? String ?: "",
                userId = map["userId"] as? String ?: "",
                username = map["username"] as? String ?: "",
                vote = map["vote"] as? Boolean ?: false,
                timestamp = map["timestamp"] as? Timestamp ?: Timestamp.now()
            )
        }
    }
}

/**
 * Statistics about voting progress
 */
data class VoteStats(
    val totalMembers: Int = 0,
    val votedCount: Int = 0,
    val agreeCount: Int = 0,
    val disagreeCount: Int = 0
) {
    val agreePercentage: Int
        get() = if (totalMembers > 0) ((agreeCount.toFloat() / totalMembers) * 100).toInt() else 0

    val disagreePercentage: Int
        get() = if (totalMembers > 0) ((disagreeCount.toFloat() / totalMembers) * 100).toInt() else 0

    val allMembersVoted: Boolean
        get() = votedCount >= totalMembers

    val majorityAgrees: Boolean
        get() = agreeCount > disagreeCount
}
