package com.litegral.sakuin.ui.profile

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.litegral.sakuin.R
import com.litegral.sakuin.presentation.profile.ProfileUiEvent
import com.litegral.sakuin.presentation.profile.ProfileViewModel
import com.litegral.sakuin.ui.theme.*
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel(factory = ViewModelFactory.createProfileViewModel()),
    onLogout: () -> Unit = {},
    onNavigateToEditProfile: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showBottomSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    
    // Image picker launcher
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            viewModel.onEvent(ProfileUiEvent.UpdateProfilePicture(it))
        }
    }
    
    LaunchedEffect(Unit) {
        viewModel.onEvent(ProfileUiEvent.LoadProfile)
    }
    
    // Handle logout navigation
    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogout()
        }
    }
    
    if (uiState.isLoading) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = SakuinBlue)
        }
        return
    }
    
    if (uiState.errorMessage != null) {
        Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Error: ${uiState.errorMessage}",
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = { viewModel.onEvent(ProfileUiEvent.RefreshProfile) }
                ) {
                    Text("Retry")
                }
            }
        }
        return
    }
    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            Spacer(modifier = Modifier.height(70.dp))
            
            // Settings icon with bottom sheet - top right
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(onClick = { showBottomSheet = true }) {
                    Image(
                        painter = painterResource(id = R.drawable.settings),
                        contentDescription = "Settings",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            // User Avatar (memoji style)
            Box(
                modifier = Modifier
                    .size(103.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFEDF0F4))
            ) {
                if (!uiState.user?.profilePictureUrl.isNullOrEmpty()) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(uiState.user?.profilePictureUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = "Profile Picture",
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    // Placeholder for user avatar
                    Text(
                        text = "👤",
                        fontSize = 48.sp,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            // Username
            Text(
                text = uiState.user?.fullName ?: "User Name",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = SakuinDarkText,
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            // Social handle (username)
            Text(
                text = uiState.user?.username ?: "username",
                fontSize = 12.sp,
                color = Color(0xFF8A8A8A),
                textAlign = TextAlign.Center
            )
            
            Spacer(modifier = Modifier.height(20.dp))
        }
        
        item {
            // Points section - same as CuancademyScreen
            Row(
                modifier = Modifier
                    .background(
                        Color(0xFFCAEB78),
                        RoundedCornerShape(10.dp)
                    )
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Star icon
                Canvas(
                    modifier = Modifier.size(22.dp)
                ) {
                    drawStar(
                        center = center,
                        radius = size.minDimension / 2f,
                        color = Color(0xFFF197E1),
                        cornerRadius = 2.dp.toPx()
                    )
                }
                
                Spacer(modifier = Modifier.width(4.dp))
                
                Text(
                    text = uiState.points.toString(),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1D3DA0)
                )
                
                Spacer(modifier = Modifier.width(4.dp))
                
                Text(
                    text = "Poin",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF95ABFE)
                )
            }
            
            Spacer(modifier = Modifier.height(20.dp))
        }
        
        item {
            // Progress indicator with green background
            // Calculate progress based on actual points
            val milestones = listOf(0, 1000, 3000, 5000, 7000, 10000)
            val currentPoints = uiState.points
            
            // Find which milestone range the user is in
            var progressFraction = 1f // Default to 100% if beyond all milestones
            var completedMarkers = 5 // Default to all markers completed
            
            for (i in 0 until milestones.size - 1) {
                if (currentPoints >= milestones[i] && currentPoints < milestones[i + 1]) {
                    // User is between milestone i and i+1
                    val rangeStart = milestones[i]
                    val rangeEnd = milestones[i + 1]
                    val rangeProgress = (currentPoints - rangeStart).toFloat() / (rangeEnd - rangeStart).toFloat()
                    
                    // Convert to overall progress (each segment is 25% of the bar)
                    progressFraction = (i.toFloat() / (milestones.size - 1)) + (rangeProgress / (milestones.size - 1))
                    completedMarkers = i
                    break
                }
            }
            
            // If points exceed the last milestone
            if (currentPoints >= milestones.last()) {
                progressFraction = 1f
                completedMarkers = milestones.size - 1
            }
            
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SakuinGreen) // Same green as the removed game card
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Character positioned above progress line
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .offset(y = 8.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.character),
                            contentDescription = "Progress Character",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Progress line with markers
                    Box(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Main progress line
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .background(Color.Black, RoundedCornerShape(3.dp))
                        )
                        
                        // Progress fill (magenta/purple) - now dynamic
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(progressFraction.coerceIn(0f, 1f))
                                .height(6.dp)
                                .background(Color(0xFFE54CCB), RoundedCornerShape(3.dp))
                        )
                        
                        // Progress markers
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            repeat(5) { index ->
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .offset(y = (-3).dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (index <= completedMarkers) Color(0xFFE54CCB) // Completed markers are magenta
                                            else Color.Black
                                        )
                                )
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    // Labels below markers
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "+1000",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SakuinBlue
                        )
                        Text(
                            text = "+3000",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SakuinBlue
                        )
                        Text(
                            text = "+5000",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SakuinBlue
                        )
                        Text(
                            text = "+7000",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SakuinBlue
                        )
                        Text(
                            text = "+10000",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = SakuinBlue
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
        
        item {
            // Top Up Poin section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Top Up Poin",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            // Top Up Poin Table Card
            TopUpPoinCard()
            
            Spacer(modifier = Modifier.height(32.dp))
        }
        
        
        item {
            // Hadiahmu section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Hadiahmu",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            // Rewards/Vouchers row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(3) { index ->
                    RewardCard()
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
        
        item {
            // Tukar Poin section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Tukar Poin",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = SakuinDarkText
                )
            }
            
            Spacer(modifier = Modifier.height(16.dp))
        }
        
        item {
            // Exchange cards grid (3 columns)
            val exchangeData = listOf(
                "350 Poin", "200 Poin", "500 Poin",
                "1200 Poin", "550 Poin", "2500 Poin"
            )
            
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.height(200.dp) // Fixed height to enable scrolling
            ) {
                items(exchangeData.size) { index ->
                    ExchangeCard(points = exchangeData[index])
                }
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
        
        item {
            Spacer(modifier = Modifier.height(100.dp)) // Bottom padding for navigation
        }
    }
    
    // Bottom Sheet for Settings
    if (showBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBottomSheet = false },
            sheetState = sheetState,
            containerColor = SakuinWhite,
            dragHandle = {
                // Custom drag handle matching Figma design
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 22.dp, bottom = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(94.dp)
                            .height(6.dp)
                            .background(
                                color = Color(0xFFEAEAEA),
                                shape = RoundedCornerShape(20.dp)
                            )
                    )
                }
            },
            shape = RoundedCornerShape(topStart = 50.dp, topEnd = 50.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 32.dp)
            ) {
                // Edit Profile option
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .clickable {
                            showBottomSheet = false
                            onNavigateToEditProfile()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Edit Profil",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinDarkText,
                        textAlign = TextAlign.Center
                    )
                }
                
                // Divider
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth(),
                    thickness = 1.dp,
                    color = Color(0xFFEAEAEA)
                )
                
                // Logout option
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(62.dp)
                        .clickable {
                            showBottomSheet = false
                            viewModel.onEvent(ProfileUiEvent.OnLogoutClicked)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Keluar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFF6B6B).copy(alpha = 0.9f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun RewardCard() {
    Card(
        modifier = Modifier
            .width(112.dp)
            .height(90.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SakuinBlue)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Voucher Kopi Jaya",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinLightGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "50%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinLightGray,
                        textAlign = TextAlign.Center
                    )
                }
                
                // Claim button
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(23.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFE54CCB))
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Claim",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF0FFC6),
                            textAlign = TextAlign.Center,
                            lineHeight = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExchangeCard(points: String) {
    Card(
        modifier = Modifier
            .width(112.dp)
            .height(90.dp),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = SakuinBlue)
    ) {
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Voucher Kopi Jaya",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinLightGray,
                        textAlign = TextAlign.Center,
                        lineHeight = 14.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "50%",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = SakuinLightGray,
                        textAlign = TextAlign.Center
                    )
                }
                
                // Points requirement card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(23.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = SakuinGreen)
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = points,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE54CCB),
                            textAlign = TextAlign.Center,
                            lineHeight = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TopUpPoinCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp)
        ) {
            // Header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 21.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Harga",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    color = SakuinDarkText
                )
                Text(
                    text = "Poin",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    color = SakuinDarkText
                )
                Text(
                    text = "Dapatkan Poinmu!",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light,
                    color = SakuinDarkText
                )
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            // Price rows
            val priceData = listOf(
                Triple("Rp5.000 ", "20 Poin", true),
                Triple("Rp10.000 ", "50 Poin", true),
                Triple("Rp15.000 ", "80 Poin", true),
                Triple("Rp20.000 ", "110 Poin", true),
                Triple("Rp25.000 ", "150 Poin", true)
            )
            
            priceData.forEach { (price, points, _) ->
                HorizontalDivider(
                    color = Color(0xFFEAEAEA),
                    thickness = 1.dp
                )
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 21.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Price
                    Text(
                        text = price,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SakuinDarkText,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Points
                    Text(
                        text = points,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = SakuinDarkText,
                        modifier = Modifier.weight(1f)
                    )
                    
                    // Buy button
                    Button(
                        onClick = { /* TODO: Handle purchase */ },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = SakuinBlue
                        ),
                        shape = RoundedCornerShape(5.dp),
                        modifier = Modifier
                            .width(109.dp)
                            .height(23.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = "Beli",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = SakuinGreen,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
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
