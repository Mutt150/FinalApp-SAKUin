package com.litegral.sakuin.presentation.spense

sealed class SpenseUiEvent {
    object LoadPosts : SpenseUiEvent()
    data class LoadUserPosts(val userId: String) : SpenseUiEvent()
    data class LikePost(val postId: String) : SpenseUiEvent()
    data class DislikePost(val postId: String) : SpenseUiEvent()
    data class UnlikePost(val postId: String) : SpenseUiEvent()
    data class UndislikePost(val postId: String) : SpenseUiEvent()
    data class CommentOnPost(val postId: String) : SpenseUiEvent()
    data class CreatePost(val post: com.litegral.sakuin.domain.model.SpensePost) : SpenseUiEvent()
    data class LoadComments(val postId: String) : SpenseUiEvent()
    data class CreateComment(val comment: com.litegral.sakuin.domain.model.SpenseComment) : SpenseUiEvent()
    data class DeletePost(val postId: String) : SpenseUiEvent()
    object ClearComments : SpenseUiEvent()
    data class LoadUserQuota(val userId: String) : SpenseUiEvent()
    data class PurchaseQuota(val quotaAmount: Int, val price: Long) : SpenseUiEvent()
    data class LoadQuotaTransactionHistory(val userId: String) : SpenseUiEvent()
}

