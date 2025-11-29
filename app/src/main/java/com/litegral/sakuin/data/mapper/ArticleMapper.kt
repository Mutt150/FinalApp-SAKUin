package com.litegral.sakuin.data.mapper

import com.litegral.sakuin.data.firebase.FirebaseArticleStructure
import com.litegral.sakuin.domain.model.Article

class ArticleMapper {
    
    fun toDomain(data: Map<String, Any?>): Article {
        return Article(
            id = data[FirebaseArticleStructure.ArticleFields.ID] as? String ?: "",
            title = data[FirebaseArticleStructure.ArticleFields.TITLE] as? String ?: "",
            content = data[FirebaseArticleStructure.ArticleFields.CONTENT] as? String ?: "",
            videoUrl = data[FirebaseArticleStructure.ArticleFields.VIDEO_URL] as? String,
            thumbnailUrl = data[FirebaseArticleStructure.ArticleFields.THUMBNAIL_URL] as? String,
            category = data[FirebaseArticleStructure.ArticleFields.CATEGORY] as? String ?: "",
            readTime = (data[FirebaseArticleStructure.ArticleFields.READ_TIME] as? Number)?.toInt() ?: 0,
            difficulty = data[FirebaseArticleStructure.ArticleFields.DIFFICULTY] as? String ?: "",
            points = (data[FirebaseArticleStructure.ArticleFields.POINTS] as? Number)?.toInt() ?: 0,
            quiz = null, // Quiz is stored separately
            createdAt = (data[FirebaseArticleStructure.ArticleFields.CREATED_AT] as? Number)?.toLong() ?: System.currentTimeMillis(),
            updatedAt = (data[FirebaseArticleStructure.ArticleFields.UPDATED_AT] as? Number)?.toLong() ?: System.currentTimeMillis()
        )
    }
    
    fun toFirestore(article: Article): Map<String, Any?> {
        return mapOf(
            FirebaseArticleStructure.ArticleFields.ID to article.id,
            FirebaseArticleStructure.ArticleFields.TITLE to article.title,
            FirebaseArticleStructure.ArticleFields.CONTENT to article.content,
            FirebaseArticleStructure.ArticleFields.VIDEO_URL to article.videoUrl,
            FirebaseArticleStructure.ArticleFields.THUMBNAIL_URL to article.thumbnailUrl,
            FirebaseArticleStructure.ArticleFields.CATEGORY to article.category,
            FirebaseArticleStructure.ArticleFields.READ_TIME to article.readTime,
            FirebaseArticleStructure.ArticleFields.DIFFICULTY to article.difficulty,
            FirebaseArticleStructure.ArticleFields.POINTS to article.points,
            FirebaseArticleStructure.ArticleFields.CREATED_AT to article.createdAt,
            FirebaseArticleStructure.ArticleFields.UPDATED_AT to article.updatedAt
        )
    }
}
