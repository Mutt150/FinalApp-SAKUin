package com.litegral.sakuin.ui.cuancademy.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import android.content.Intent
import android.net.Uri
import coil.compose.AsyncImage

@Composable
fun VideoPlayer(
    videoUrl: String,
    modifier: Modifier = Modifier,
    onPlayClick: () -> Unit = {}
) {
    val context = LocalContext.current
    
    // Show video thumbnail with play button that opens YouTube
    VideoThumbnail(
        videoUrl = videoUrl,
        onPlayClick = {
            // Open YouTube URL in external app
            try {
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(videoUrl))
                context.startActivity(intent)
            } catch (e: Exception) {
                // Handle error - maybe show a toast or fallback
            }
            onPlayClick()
        },
        modifier = modifier
    )
}

@Composable
fun VideoThumbnail(
    videoUrl: String,
    onPlayClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val videoId = extractVideoId(videoUrl)
    val thumbnailUrl = videoId?.let { generateYouTubeThumbnailUrl(it) }
    
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFE6E6E6))
    ) {
        // YouTube thumbnail or placeholder
        if (thumbnailUrl != null) {
            AsyncImage(
                model = thumbnailUrl,
                contentDescription = "Video Thumbnail",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        } else {
            // Fallback placeholder if no video ID found
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF0F2F5))
            )
        }
        
        // Play button overlay
        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(80.dp)
                .background(
                    Color(0xFF6845E5),
                    RoundedCornerShape(40.dp)
                )
                .clickable { onPlayClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play Video",
                tint = Color.White,
                modifier = Modifier.size(40.dp)
            )
        }
    }
}

private fun extractVideoId(url: String): String? {
    return when {
        url.contains("youtu.be/") -> {
            url.substringAfter("youtu.be/").substringBefore("?")
        }
        url.contains("youtube.com/watch?v=") -> {
            url.substringAfter("v=").substringBefore("&")
        }
        url.contains("youtube.com/embed/") -> {
            url.substringAfter("embed/").substringBefore("?")
        }
        else -> null
    }
}

private fun generateYouTubeThumbnailUrl(videoId: String): String {
    // YouTube provides several thumbnail qualities:
    // - maxresdefault: 1280x720 (best quality, but not always available)
    // - hqdefault: 480x360 (high quality, usually available)
    // - mqdefault: 320x180 (medium quality)
    // - default: 120x90 (lowest quality)
    
    // We'll use hqdefault as it's usually available and good quality
    return "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
}
