package com.litegral.sakuin.ui.cuancademy

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.litegral.sakuin.R
import com.litegral.sakuin.domain.model.Article
import com.litegral.sakuin.domain.model.QuizResult
import com.litegral.sakuin.domain.model.Quiz
import com.litegral.sakuin.presentation.cuancademy.CuancademyViewModel
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import kotlin.math.*

data class PopularArticle(
    val title: String,
    val description: String,
    val backgroundColor: Color
)

@Composable
fun CuancademyScreen(
    onArticleClick: (String) -> Unit = {},
    onQuizComplete: (QuizResult, Quiz) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier,
    viewModel: CuancademyViewModel = viewModel(factory = ViewModelFactory.createCuancademyViewModel())
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF1D3DA0))
    ) {
        // Purple circles with radial effects
        PurpleBackgroundCircles()
        
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            // Sticky Header
            CuancademyHeader(userPoints = uiState.userPoints)
            
            // Sticky Search Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.Transparent)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                SearchBar(
                    searchQuery = uiState.searchQuery,
                    onSearchQueryChange = viewModel::updateSearchQuery,
                    onClearSearch = viewModel::clearSearch
                )
            }
            
            // Scrollable Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(20.dp),
                contentPadding = PaddingValues(vertical = 20.dp)
            ) {
                if (uiState.searchQuery.isNotEmpty() && uiState.articles.isEmpty()) {
                    item {
                        // No results found message
                        NoResultsFound(
                            searchQuery = uiState.searchQuery,
                            onClearSearch = viewModel::clearSearch
                        )
                    }
                } else {
                    item {
                        // New Articles section
                        NewArticlesSection(
                            articles = uiState.articles,
                            onArticleClick = onArticleClick,
                            isSearchMode = uiState.searchQuery.isNotEmpty()
                        )
                    }
                    
                    if (uiState.searchQuery.isEmpty()) {
                        item {
                            // Ads Carousel section (only show when not searching)
                            AdsCarouselSection()
                        }
                    }
                    
                    if (uiState.searchQuery.isEmpty()) {
                        item {
                            // Popular Articles section (only show when not searching)
                            PopularArticlesSection(
                                articles = uiState.articles,
                                onArticleClick = onArticleClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PurpleBackgroundCircles() {
    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        // Image 1 - Top left area (same as Coinch)
        Image(
            painter = painterResource(id = R.drawable.ellipse),
            contentDescription = null,
            modifier = Modifier
                .offset(x = (-200).dp, y = 202.dp)
                .size(380.dp)
                .blur(100.dp)
                .rotate(90f),
            contentScale = ContentScale.Crop
        )
        
        // Image 2 - Bottom left area
        Image(
            painter = painterResource(id = R.drawable.ellipse),
            contentDescription = null,
            modifier = Modifier
                .offset(x = (-150).dp, y = 764.dp)
                .size(380.dp)
                .blur(100.dp)
                .rotate(90f),
            contentScale = ContentScale.Crop
        )
        
        // Image 3 - Right side area
        Image(
            painter = painterResource(id = R.drawable.ellipse),
            contentDescription = null,
            modifier = Modifier
                .offset(x = 260.dp, y = 378.dp)
                .size(380.dp)
                .blur(100.dp)
                .rotate(-90f),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun CuancademyHeader(userPoints: Int = 0) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .background(Color(0xFF1D3DA0))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 50.dp)
                .background(Color.Transparent),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Logo + Title Group
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f, fill = false)
            ) {
                // Logo
                Image(
                    painter = painterResource(id = R.drawable.logo_sakuin_pocket),
                    contentDescription = "Sakuin Logo",
                    modifier = Modifier.size(60.dp, 65.dp)
                )
                
                // Title
                Text(
                    text = "Cuancademy",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = (-0.5).sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            Spacer(modifier = Modifier.width(8.dp))
            
            // Points section
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                modifier = Modifier
                    .background(
                        Color(0xFFCAEB78),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                // Star icon
                Canvas(
                    modifier = Modifier.size(18.dp)
                ) {
                    drawStar(
                        center = center,
                        radius = size.minDimension / 2f,
                        color = Color(0xFFF197E1),
                        cornerRadius = 2.dp.toPx()
                    )
                }
                
                Text(
                    text = userPoints.toString(),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D3DA0),
                    maxLines = 1
                )
                
                Text(
                    text = "Poin",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF95ABFE),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun SearchBar(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onClearSearch: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(
                Color(0xFFF0F2F5),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Search icon
        Image(
            painter = painterResource(id = R.drawable.search),
            contentDescription = "Search",
            modifier = Modifier.size(24.dp),
            colorFilter = ColorFilter.tint(Color(0xFF1A1A1A))
        )
        
        Spacer(modifier = Modifier.width(8.dp))
        
        // Search text field
        TextField(
            value = searchQuery,
            onValueChange = onSearchQueryChange,
            placeholder = {
                Text(
                    text = "Belajar apa hari ini?",
                    fontSize = 16.sp,
                    color = Color(0xFF1A1A1A).copy(alpha = 0.6f)
                )
            },
            modifier = Modifier.weight(1f),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                cursorColor = Color(0xFF1A1A1A)
            ),
            textStyle = androidx.compose.ui.text.TextStyle(
                fontSize = 16.sp,
                color = Color(0xFF1A1A1A)
            ),
            singleLine = true
        )
        
        // Clear button (only show when there's text)
        if (searchQuery.isNotEmpty()) {
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "✕",
                fontSize = 18.sp,
                color = Color(0xFF1A1A1A).copy(alpha = 0.6f),
                modifier = Modifier
                    .clickable { onClearSearch() }
                    .padding(4.dp)
            )
        }
    }
}

@Composable
fun NewArticlesSection(
    articles: List<Article>,
    onArticleClick: (String) -> Unit = {},
    isSearchMode: Boolean = false
) {
    Column {
        Text(
            text = if (isSearchMode) "Hasil Pencarian" else "Artikel Baru",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        
        if (isSearchMode) {
            // In search mode, show all articles in a grid layout
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                articles.chunked(2).forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEachIndexed { index, article ->
                            val backgroundColor = when (index % 6) {
                                0 -> Color(0xFF4A90E2)
                                1 -> Color(0xFF7ED321)
                                2 -> Color(0xFFF5A623)
                                3 -> Color(0xFFE74C3C)
                                4 -> Color(0xFF9B59B6)
                                5 -> Color(0xFF3498DB)
                                else -> Color(0xFF4A90E2)
                            }
                            
                            ArticleCard(
                                title = article.title,
                                description = article.content.take(80) + if (article.content.length > 80) "..." else "",
                                thumbnailUrl = article.thumbnailUrl,
                                backgroundColor = backgroundColor,
                                modifier = Modifier.weight(1f),
                                onClick = { onArticleClick(article.id) }
                            )
                        }
                        // Fill empty space if odd number of items
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        } else {
            // Normal mode: show first 4 articles horizontally
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Show first 4 articles as "New Articles"
                articles.take(4).forEachIndexed { index, article ->
                    val backgroundColor = when (index % 4) {
                        0 -> Color(0xFF4A90E2)
                        1 -> Color(0xFF7ED321)
                        2 -> Color(0xFFF5A623)
                        3 -> Color(0xFFE74C3C)
                        else -> Color(0xFF4A90E2)
                    }
                    
                    ArticleCard(
                        title = article.title,
                        description = article.content.take(80) + if (article.content.length > 80) "..." else "",
                        thumbnailUrl = article.thumbnailUrl,
                        backgroundColor = backgroundColor,
                        modifier = Modifier.width(280.dp),
                        onClick = { onArticleClick(article.id) }
                    )
                }
            }
        }
    }
}

@Composable
fun NoResultsFound(
    searchQuery: String,
    onClearSearch: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "🔍",
            fontSize = 48.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Text(
            text = "Tidak ada hasil untuk",
            fontSize = 18.sp,
            fontWeight = FontWeight.Medium,
            color = Color.White,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        
        Text(
            text = "\"$searchQuery\"",
            fontSize = 16.sp,
            color = Color(0xFFCAEB78),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 16.dp)
        )
        
        Text(
            text = "Coba kata kunci lain atau hapus pencarian",
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        
        Button(
            onClick = onClearSearch,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFCAEB78)
            ),
            shape = RoundedCornerShape(20.dp)
        ) {
            Text(
                text = "Hapus Pencarian",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1D3DA0),
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
            )
        }
    }
}

@Composable
fun PopularArticlesSection(
    articles: List<Article>,
    onArticleClick: (String) -> Unit = {}
) {
    val popularArticles = articles.mapIndexed { index, article ->
        val backgroundColor = when (index % 6) {
            0 -> Color(0xFF9B59B6)
            1 -> Color(0xFFE74C3C)
            2 -> Color(0xFF3498DB)
            3 -> Color(0xFF2ECC71)
            4 -> Color(0xFFF39C12)
            5 -> Color(0xFF8E44AD)
            else -> Color(0xFF9B59B6)
        }
        
        PopularArticle(
            title = article.title,
            description = article.content.take(80) + if (article.content.length > 80) "..." else "",
            backgroundColor = backgroundColor
        )
    }
    
    Column {
        Text(
            text = "Populer",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
        )
        
        // Create a 2-column grid using regular Column and Row
        Column(
            modifier = Modifier.padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Create rows of 2 items each
            popularArticles.chunked(2).forEach { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { article ->
                        ArticleCard(
                            title = article.title,
                            description = article.description,
                            thumbnailUrl = articles.find { it.title == article.title }?.thumbnailUrl,
                            backgroundColor = article.backgroundColor,
                            modifier = Modifier.weight(1f),
                            onClick = { 
                                // Find the corresponding article ID from the original articles list
                                val articleId = articles.find { it.title == article.title }?.id ?: ""
                                onArticleClick(articleId)
                            }
                        )
                    }
                    // Fill empty space if odd number of items
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun ArticleCard(
    title: String,
    description: String,
    thumbnailUrl: String? = null,
    backgroundColor: Color,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                Color.White,
                RoundedCornerShape(8.dp)
            )
            .clickable { onClick() }
            .padding(16.dp)
            .height(280.dp) // Fixed height for consistent card sizes
    ) {
        // Thumbnail image or colored placeholder
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(135.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(backgroundColor)
        ) {
            if (!thumbnailUrl.isNullOrEmpty()) {
                AsyncImage(
                    model = thumbnailUrl,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Content
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF1A1A1A),
                lineHeight = 24.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = description,
                fontSize = 14.sp,
                color = Color(0xFF666666),
                lineHeight = 21.sp,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private fun DrawScope.drawStar(
    center: androidx.compose.ui.geometry.Offset,
    radius: Float,
    color: Color,
    cornerRadius: Float = 0f,
    numPoints: Int = 5
) {
    val path = Path()
    val outerRadius = radius
    val innerRadius = radius * 0.4f // Inner radius is 40% of outer radius for a nice star shape
    
    // Create points for the star
    val points = mutableListOf<androidx.compose.ui.geometry.Offset>()
    for (i in 0 until numPoints * 2) {
        val angle = (i * PI / numPoints).toFloat()
        val currentRadius = if (i % 2 == 0) outerRadius else innerRadius
        
        val x = center.x + currentRadius * cos(angle - PI.toFloat() / 2)
        val y = center.y + currentRadius * sin(angle - PI.toFloat() / 2)
        points.add(androidx.compose.ui.geometry.Offset(x, y))
    }
    
    // Create path with rounded corners
    path.moveTo(points[0].x, points[0].y)
    for (i in 1 until points.size) {
        path.lineTo(points[i].x, points[i].y)
    }
    path.close()
    
    // Draw the filled star with rounded edges by using a stroke with round caps
    drawPath(
        path = path,
        color = color
    )
    
    // Add a thicker stroke with round joints to make edges much more rounded
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = 4f, // Smaller stroke width for the small star
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
    )
}

@Composable
fun AdsCarouselSection(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    
    Column(
        modifier = modifier.padding(top = 8.dp, bottom = 20.dp)
    ) {
        // Horizontal scrollable ads carousel
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // First ad - BRI Gold
            AdsBanner(
                title = "Semua Bisa Beli Emas di BRImo!",
                subtitle = "Mulai dari Rp10.000\nUntuk Kamu di Masa Depan!",
                imageRes = R.drawable.heap_of_coins, // You'll need to add this image
                onClick = {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(
                        "https://www.bri.co.id/web/promo/detail-promo?p_p_id=BriPromoDetailPortlet&p_p_lifecycle=0&_BriPromoDetailPortlet_contentRef=7781450"
                    ))
                    context.startActivity(intent)
                }
            )
            
            // You can add more ads here
            // Second ad placeholder
            AdsBanner(
                title = "Investasi Cerdas Dimulai Hari Ini",
                subtitle = "Raih Masa Depan Cerah\nBersama Kami!",
                imageRes = R.drawable.heap_of_coins,
                backgroundColor = Color(0xFF4A90E2),
                onClick = {
                    // Add action for second ad
                }
            )
            
            // Third ad placeholder
            AdsBanner(
                title = "Nabung Mudah, Untung Berlipat",
                subtitle = "Capai Impianmu dengan\nTabungan Pintar!",
                imageRes = R.drawable.heap_of_coins,
                backgroundColor = Color(0xFF7ED321),
                onClick = {
                    // Add action for third ad
                }
            )
        }
        
        // Carousel indicators
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(3) { index ->
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(4.dp)
                        .background(
                            if (index == 0) Color.White else Color(0xFF95ABFE).copy(alpha = 0.18f),
                            RoundedCornerShape(2.dp)
                        )
                )
                if (index < 2) {
                    Spacer(modifier = Modifier.width(2.dp))
                }
            }
        }
    }
}

@Composable
fun AdsBanner(
    title: String,
    subtitle: String,
    imageRes: Int,
    backgroundColor: Color = Color(0xFF1D3DA0),
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(353.dp)
            .height(130.dp)
            .background(
                backgroundColor,
                RoundedCornerShape(10.dp)
            )
            .border(
                1.dp,
                Color(0xFF95ABFE),
                RoundedCornerShape(10.dp)
            )
            .clickable { onClick() }
            .padding(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text content
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    lineHeight = 21.5.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                
                Text(
                    text = subtitle,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White,
                    lineHeight = 21.5.sp
                )
            }
            
            // Image
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier
                    .size(79.dp, 82.dp)
                    .padding(start = 8.dp),
                contentScale = ContentScale.Fit
            )
        }
    }
}
