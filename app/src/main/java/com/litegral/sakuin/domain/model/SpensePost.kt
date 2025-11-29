package com.litegral.sakuin.domain.model

data class SpensePost(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val price: String = "",
    val balance: String = "",
    val minParticipants: Int = 0,
    val interactions: SpenseInteractions = SpenseInteractions(),
    val authorId: String = "",
    val createdAt: Long = System.currentTimeMillis()
) {
    // No-argument constructor for Firestore deserialization
    constructor() : this(
        id = "",
        title = "",
        description = "",
        price = "",
        balance = "",
        minParticipants = 0,
        interactions = SpenseInteractions(),
        authorId = "",
        createdAt = System.currentTimeMillis()
    )
}

data class SpenseInteractions(
    val likes: Int = 0,
    val dislikes: Int = 0,
    val comments: Int = 0,
    val likedBy: List<String> = emptyList(),
    val dislikedBy: List<String> = emptyList()
) {
    // No-argument constructor for Firestore deserialization
    constructor() : this(
        likes = 0,
        dislikes = 0,
        comments = 0,
        likedBy = emptyList(),
        dislikedBy = emptyList()
    )
}

