package com.litegral.sakuin.presentation.home

sealed class HomeUiEvent {
    object LoadData : HomeUiEvent()
    object RefreshData : HomeUiEvent()
    data class SelectDate(val date: Int) : HomeUiEvent()
}
