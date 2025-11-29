package com.litegral.sakuin.presentation.spense

import com.litegral.sakuin.domain.model.SpensePost
import com.litegral.sakuin.domain.model.SpenseComment
import com.litegral.sakuin.domain.model.SpenseQuota
import com.litegral.sakuin.domain.model.QuotaTransaction

data class SpenseUiState(
    val posts: List<SpensePost> = emptyList(),
    val userPosts: List<SpensePost> = emptyList(),
    val comments: List<SpenseComment> = emptyList(),
    val userQuota: SpenseQuota? = null,
    val quotaTransactions: List<QuotaTransaction> = emptyList(),
    val userPoints: Int = 0,
    val isLoading: Boolean = false,
    val isLoadingUserPosts: Boolean = false,
    val isLoadingComments: Boolean = false,
    val isLoadingQuota: Boolean = false,
    val error: String? = null
)

