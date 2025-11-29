package com.litegral.sakuin.ui.coinch

/**
 * Data class to hold plan creation data before it's saved to Firebase.
 * Used to pass data between screens during the plan creation flow.
 */
data class CoinchPlanData(
    val title: String,
    val goalAmount: Long,
    val durationMonths: Int,
    val bankName: String,
    val accountNumber: String,
    val monthlyContribution: Long,
    val uniqueCode: Int,
    val memberUsernames: List<String>,
    val creatorUsername: String
)
