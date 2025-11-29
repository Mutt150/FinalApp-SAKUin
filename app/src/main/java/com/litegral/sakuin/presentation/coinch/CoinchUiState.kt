package com.litegral.sakuin.presentation.coinch

import com.litegral.sakuin.domain.model.CoinchPlan

data class CoinchUiState(
    val plans: List<CoinchPlan> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val selectedTab: Int = 0
)

sealed class CoinchUiEvent {
    data object LoadPlans : CoinchUiEvent()
    data class SelectTab(val tabIndex: Int) : CoinchUiEvent()
    data object RefreshPlans : CoinchUiEvent()
    data object ClearError : CoinchUiEvent()
}
