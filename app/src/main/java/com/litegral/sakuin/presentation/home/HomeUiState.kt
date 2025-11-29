package com.litegral.sakuin.presentation.home

import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.CoinchPlan
import com.litegral.sakuin.domain.model.User
import java.time.LocalDate

data class HomeUiState(
    val isLoading: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val user: User? = null,
    val points: Int = 0, // Fetched from user's quiz achievements
    val activePlans: List<CoinchPlan> = emptyList(),
    val articles: List<Article> = emptyList(),
    val selectedDate: Int = LocalDate.now().dayOfMonth, // Current date
    val unreadNotificationCount: Int = 0,
    val rewards: List<Reward> = listOf(
        Reward("Voucher Kopi Jaya", "50%"),
        Reward("Voucher Kopi Jaya", "50%"),
        Reward("Voucher Kopi Jaya", "50%")
    )
)

data class Reward(
    val title: String,
    val discount: String
)
