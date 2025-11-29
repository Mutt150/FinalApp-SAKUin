package com.litegral.sakuin.ui.spense

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litegral.sakuin.R
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.google.firebase.auth.FirebaseAuth
import java.text.NumberFormat
import java.util.*

// Currency formatting functions
private fun formatToIndonesianCurrency(value: String): String {
    return try {
        val cleanValue = value.replace(Regex("[^0-9]"), "")
        if (cleanValue.isEmpty()) return "Rp0"
        val number = cleanValue.toLong()
        val formatter = NumberFormat.getNumberInstance(Locale.forLanguageTag("id-ID"))
        "Rp${formatter.format(number)}"
    } catch (e: Exception) {
        "Rp0"
    }
}

private fun parseCurrencyToNumber(value: String): String {
    return value.replace(Regex("[^0-9]"), "")
}

@Composable
fun SpensePostCreationScreen(
    onNavigateBack: () -> Unit,
    onPostCreated: () -> Unit,
    onCreatePost: (com.litegral.sakuin.domain.model.SpensePost) -> Unit = {},
    viewModel: com.litegral.sakuin.presentation.spense.SpenseViewModel? = null,
    remainingQuota: Int = 0,
    modifier: Modifier = Modifier
) {
    var itemName by remember { mutableStateOf("") }
    var itemPrice by remember { mutableStateOf(TextFieldValue("Rp0", TextRange(3))) }
    var urgency by remember { mutableStateOf("") }
    var currentBalance by remember { mutableStateOf(TextFieldValue("Rp0", TextRange(3))) }
    var minApproved by remember { mutableStateOf("20") }
    
    val focusManager = LocalFocusManager.current
    val hasQuota = remainingQuota > 0

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SakuinWhite)
            .verticalScroll(rememberScrollState())
    ) {
        // Status bar space
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )
        
        // Header with back button and title
        SpensePostCreationHeader(
            onNavigateBack = onNavigateBack
        )
        
        // Form content
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp)
                .padding(top = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Quota Warning Card
            if (!hasQuota) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF3CD)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "⚠️ Kuota Habis",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF856404)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Anda tidak memiliki kuota posting. Silakan beli kuota terlebih dahulu.",
                            fontSize = 12.sp,
                            color = Color(0xFF856404)
                        )
                    }
                }
            } else {
                // Quota Info Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFD1ECF1)
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Sisa kuota posting: $remainingQuota",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF0C5460)
                        )
                    }
                }
            }
            
            // Item Name Field
            FormField(
                label = "Nama Barang",
                value = itemName,
                onValueChange = { itemName = it },
                placeholder = "Headphone",
                imeAction = ImeAction.Next,
                focusManager = focusManager
            )
            
            // Item Price Field
            CurrencyFormField(
                label = "Harga Barang",
                value = itemPrice,
                onValueChange = { newValue ->
                    val clean = parseCurrencyToNumber(newValue.text)
                    val formatted = if (clean.isEmpty()) "Rp0" else formatToIndonesianCurrency(clean)
                    val cursorPosition = formatted.length
                    itemPrice = TextFieldValue(formatted, TextRange(cursorPosition))
                },
                placeholder = "Rp0",
                imeAction = ImeAction.Next,
                focusManager = focusManager
            )
            
            // Urgency Field
            FormField(
                label = "Urgensi Pembelian",
                value = urgency,
                onValueChange = { urgency = it },
                placeholder = "Soalnya yang lama rusak dan kalo kerja pakai itu",
                maxLines = 3,
                imeAction = ImeAction.Next,
                focusManager = focusManager
            )
            
            // Current Balance Field (Editable)
            CurrencyFormField(
                label = "Saldo Saat Ini",
                value = currentBalance,
                onValueChange = { newValue ->
                    val clean = parseCurrencyToNumber(newValue.text)
                    val formatted = if (clean.isEmpty()) "Rp0" else formatToIndonesianCurrency(clean)
                    val cursorPosition = formatted.length
                    currentBalance = TextFieldValue(formatted, TextRange(cursorPosition))
                },
                placeholder = "Rp0",
                imeAction = ImeAction.Next,
                focusManager = focusManager
            )
            
            // Min Approved Field (Editable)
            FormField(
                label = "Minimal Disetujui",
                value = minApproved,
                onValueChange = { minApproved = it },
                placeholder = "20",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                focusManager = focusManager
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            // Upload Button
            Button(
                onClick = {
                    if (itemName.isNotBlank() && itemPrice.text.isNotBlank() && urgency.isNotBlank()) {
                        focusManager.clearFocus()
                        val currentUser = FirebaseAuth.getInstance().currentUser
                        val post = com.litegral.sakuin.domain.model.SpensePost(
                            id = "", // Will be set by Firestore
                            title = itemName,
                            description = urgency,
                            price = itemPrice.text,
                            balance = "Saldo: ${currentBalance.text}",
                            minParticipants = minApproved.toIntOrNull() ?: 20,
                            interactions = com.litegral.sakuin.domain.model.SpenseInteractions(),
                            authorId = currentUser?.uid ?: "anonymous"
                        )
                        onCreatePost(post)
                        onPostCreated()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen,
                    disabledContainerColor = Color(0xFFCCCCCC)
                ),
                shape = RoundedCornerShape(10.dp),
                enabled = hasQuota && itemName.isNotBlank() && itemPrice.text.isNotBlank() && urgency.isNotBlank()
            ) {
                Text(
                    text = if (hasQuota) "Unggah" else "Kuota Habis",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Normal,
                    color = if (hasQuota) SakuinDarkText else Color.Gray
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun SpensePostCreationHeader(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Back button - aligned with form fields (no extra padding)
        Box(
            modifier = Modifier
                .padding(start = 16.dp) // Only 16dp from screen edge
                .size(48.dp)
                .clickable { onNavigateBack() },
            contentAlignment = Alignment.CenterStart
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = SakuinBlue,
                modifier = Modifier.size(24.dp)
            )
        }
        
        // Title
        Text(
            text = "Posting Spense",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = SakuinBlue,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .weight(1f)
                .padding(end = 64.dp) // Balance the back button + padding
        )
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    maxLines: Int = 1,
    imeAction: ImeAction = ImeAction.Next,
    focusManager: androidx.compose.ui.focus.FocusManager? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Label
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = SakuinDarkText
        )
        
        // Input field
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color.Gray
                )
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager?.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) },
                onDone = { focusManager?.clearFocus() }
            ),
            maxLines = maxLines,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFEAEAEA),
                unfocusedBorderColor = Color(0xFFEAEAEA),
                focusedTextColor = SakuinDarkText,
                unfocusedTextColor = SakuinDarkText
            )
        )
    }
}

@Composable
private fun CurrencyFormField(
    label: String,
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    placeholder: String,
    imeAction: ImeAction = ImeAction.Next,
    focusManager: androidx.compose.ui.focus.FocusManager? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Label
        Text(
            text = label,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            color = SakuinDarkText
        )
        
        // Input field
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    color = Color.Gray
                )
            },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = imeAction
            ),
            keyboardActions = KeyboardActions(
                onNext = { focusManager?.moveFocus(androidx.compose.ui.focus.FocusDirection.Down) },
                onDone = { focusManager?.clearFocus() }
            ),
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color(0xFFEAEAEA),
                unfocusedBorderColor = Color(0xFFEAEAEA),
                focusedTextColor = SakuinDarkText,
                unfocusedTextColor = SakuinDarkText
            )
        )
    }
}
