package com.litegral.sakuin.domain.model

data class SpenseComment(
    val id: String = "",
    val postId: String = "",
    val authorId: String = "",
    val authorName: String = "",
    val authorProfilePictureUrl: String? = null,
    val text: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    // No-argument constructor for Firestore deserialization
    constructor() : this(
        id = "",
        postId = "",
        authorId = "",
        authorName = "",
        authorProfilePictureUrl = null,
        text = "",
        createdAt = System.currentTimeMillis()
    )
}
