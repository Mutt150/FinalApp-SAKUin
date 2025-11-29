package com.litegral.sakuin.ui.coinch

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.litegral.sakuin.R
import com.litegral.sakuin.ui.theme.SakuinBlue
import com.litegral.sakuin.ui.theme.SakuinDarkText
import com.litegral.sakuin.ui.theme.SakuinGreen
import com.litegral.sakuin.ui.theme.SakuinLightGray
import com.litegral.sakuin.ui.theme.SakuinMediumGray
import com.litegral.sakuin.ui.theme.SakuinTheme
import com.litegral.sakuin.ui.theme.SakuinWhite
import com.litegral.sakuin.domain.repository.UserRepository
import com.litegral.sakuin.ui.viewmodel.ViewModelFactory
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import com.litegral.sakuin.data.repository.UserRepositoryImpl
import com.google.firebase.firestore.FirebaseFirestore

private val sfProRoundedFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

private val plusJakartaSansFont = FontFamily(
    Font(R.font.sf_pro_rounded, FontWeight.Normal)
)

@Composable
fun CoinchPlanCreationScreen(
    onBack: () -> Unit,
    onProceedToPaymentMethodSelection: (planId: String, title: String, amountFormatted: String, duration: String, members: List<String>, bank: String) -> Unit = { _, _, _, _, _, _ -> },
    onSearchUsers: suspend (String) -> List<String> = { query ->
        // Default to Firebase via repository if available
        val repo: UserRepository = ViewModelFactory.run {
            // Using the same Firestore instance as other modules via factory
            // Not ideal DI, but keeps compatibility without refactor
            com.litegral.sakuin.data.repository.UserRepositoryImpl(
                com.google.firebase.firestore.FirebaseFirestore.getInstance()
            )
        }
        when (val res = repo.searchUsernames(query)) {
            is com.litegral.sakuin.domain.model.AuthResult.Success -> res.data
            else -> emptyList()
        }
    },
    viewModel: com.litegral.sakuin.presentation.coinch.CoinchViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
        factory = com.litegral.sakuin.ui.viewmodel.ViewModelFactory.createCoinchViewModel()
    )
) {
    var title by remember { mutableStateOf("") }
    var monthlyFee by remember { mutableStateOf(TextFieldValue("Rp0", TextRange(3))) }
    var months by remember { mutableStateOf("") }
    var memberLookup by remember { mutableStateOf("") }
    var members by remember { mutableStateOf(listOf<String>()) }
    var suggestions by remember { mutableStateOf(listOf<String>()) }
    var selectedBank by remember { mutableStateOf("") }
    var bankDropdownExpanded by remember { mutableStateOf(false) }
    var isSearching by remember { mutableStateOf(false) }
    var showSuggestions by remember { mutableStateOf(false) }
    var isTermsAccepted by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var currentUsername by remember { mutableStateOf("") }
    
    // Get current user's username
    LaunchedEffect(Unit) {
        currentUsername = viewModel.getCurrentUsername() ?: ""
    }

    val isFormValid = title.isNotBlank() &&
        parseCurrencyToNumber(monthlyFee.text).toLongOrNull()?.let { it > 0 } == true &&
        (months.toIntOrNull() ?: 0) > 0 &&
        isTermsAccepted &&
        !isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SakuinWhite)
            .verticalScroll(rememberScrollState())
    ) {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(47.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .padding(start = 16.dp)
                    .size(48.dp)
                    .clickable { onBack() },
                contentAlignment = Alignment.CenterStart
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = SakuinBlue,
                    modifier = Modifier.size(24.dp)
                )
            }

            Text(
                text = "Buka Tabungan",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                lineHeight = 23.sp,
                color = SakuinBlue,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 64.dp)
            )
        }

        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .padding(top = 32.dp)
        ) {
            FormField(
                label = "Judul Tabungan",
                value = title,
                placeholder = "Contoh: Liburan ke Bali",
                onValueChange = { title = it }
            )

            Spacer(modifier = Modifier.height(16.dp))

            CurrencyFormField(
                label = "Goals Tabungan",
                value = monthlyFee,
                placeholder = "Rp0",
                onValueChange = { newValue ->
                    val clean = parseCurrencyToNumber(newValue.text)
                    val formatted = if (clean.isEmpty()) "Rp0" else formatToIndonesianCurrency(clean)
                    val cursorPosition = formatted.length
                    monthlyFee = TextFieldValue(formatted, TextRange(cursorPosition))
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            FormField(
                label = "Masa Menabung (bulan)",
                value = months,
                placeholder = "12",
                onValueChange = { value ->
                    if (value.all { it.isDigit() }) months = value
                },
                keyboardType = KeyboardType.Number
            )

            Spacer(modifier = Modifier.height(16.dp))

            BankSelectorField(
                label = "Pilih Bank",
                value = selectedBank,
                expanded = bankDropdownExpanded,
                onClick = { bankDropdownExpanded = true },
                onDismiss = { bankDropdownExpanded = false },
                onSelected = { bank ->
                    selectedBank = bank
                    bankDropdownExpanded = false
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Members lookup
            Text(
                text = "Tambah Anggota",
                fontFamily = plusJakartaSansFont,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                lineHeight = 24.sp,
                color = Color(0xFF1A1A1A),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = memberLookup,
                        onValueChange = { memberLookup = it },
                        placeholder = {
                            Text(
                                text = "Cari nama/username",
                                fontFamily = sfProRoundedFont,
                                fontSize = 16.sp,
                                lineHeight = 24.sp,
                                color = SakuinLightGray
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = SakuinLightGray,
                            unfocusedBorderColor = SakuinLightGray,
                            cursorColor = SakuinBlue,
                            focusedTextColor = SakuinDarkText,
                            unfocusedTextColor = SakuinDarkText
                        ),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    DropdownMenu(
                        expanded = showSuggestions && (suggestions.isNotEmpty() || isSearching),
                        onDismissRequest = { showSuggestions = false },
                    ) {
                        if (isSearching) {
                            DropdownMenuItem(
                                text = { Text("Mencari...") },
                                onClick = { }
                            )
                        }
                        suggestions.forEach { username ->
                            DropdownMenuItem(
                                text = { Text(username) },
                                onClick = {
                                    if (!members.contains(username)) {
                                        members = members + username
                                    }
                                    memberLookup = ""
                                    suggestions = emptyList()
                                    showSuggestions = false
                                }
                            )
                        }
                        if (!isSearching && suggestions.isEmpty() && memberLookup.length >= 2) {
                            DropdownMenuItem(
                                text = { Text("Tidak ada hasil") },
                                onClick = { }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = {
                        val value = memberLookup.trim()
                        if (value.isNotEmpty() && !members.contains(value)) {
                            members = members + value
                            memberLookup = ""
                            suggestions = emptyList()
                            showSuggestions = false
                        }
                    },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFCAEB78)
                    )
                ) {
                    Text(
                        text = "Tambah",
                        fontFamily = sfProRoundedFont,
                        fontSize = 14.sp,
                        color = SakuinDarkText
                    )
                }
            }

            val searchCache = remember { mutableMapOf<String, List<String>>() }

            LaunchedEffect(Unit) {
                snapshotFlow { memberLookup.trim() }
                    .debounce(400)
                    .distinctUntilChanged()
                    .collectLatest { query ->
                        if (query.length < 3) {
                            suggestions = emptyList()
                            showSuggestions = false
                            return@collectLatest
                        }

                        showSuggestions = true

                        // Serve from cache immediately if present
                        searchCache[query]?.let { cached ->
                            suggestions = cached
                        }

                        isSearching = true
                        try {
                            val result = onSearchUsers(query)
                                .filter { username ->
                                    // Filter out current user and already added members
                                    username.isNotEmpty() && username != currentUsername && username !in members
                                }
                            searchCache[query] = result
                            // Only apply if input hasn't changed during the request
                            if (memberLookup.trim() == query) {
                                suggestions = result
                            }
                        } catch (_: Exception) {
                            if (memberLookup.trim() == query) {
                                suggestions = emptyList()
                            }
                        } finally {
                            if (memberLookup.trim() == query) {
                                isSearching = false
                            }
                        }
                    }
            }

            if (members.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    members.forEach { name ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFF5F5F5),
                            tonalElevation = 0.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = name,
                                    fontFamily = sfProRoundedFont,
                                    fontSize = 14.sp,
                                    color = SakuinDarkText
                                )
                                TextButton(onClick = { members = members - name }) {
                                    Text(
                                        text = "Hapus",
                                        fontFamily = sfProRoundedFont,
                                        fontSize = 14.sp,
                                        color = SakuinBlue
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Terms and conditions
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = isTermsAccepted,
                    onCheckedChange = { isTermsAccepted = it },
                    modifier = Modifier.size(20.dp),
                    colors = CheckboxDefaults.colors(
                        uncheckedColor = SakuinLightGray,
                        checkedColor = SakuinBlue
                    )
                )

                Spacer(modifier = Modifier.width(12.dp))

                Text(
                    text = "Saya menyetujui Ketentuan dan Layanan",
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = SakuinDarkText
                )
            }
            
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = errorMessage ?: "",
                    fontFamily = sfProRoundedFont,
                    fontSize = 13.sp,
                    color = Color.Red,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    // Format duration string
                    val monthsInt = months.toIntOrNull() ?: 0
                    val durationText = if (monthsInt > 0) {
                        "$monthsInt Bulan"
                    } else {
                        ""
                    }
                    
                    // Parse goal amount
                    val goalAmount = parseCurrencyToNumber(monthlyFee.text).toLongOrNull() ?: 0L
                    
                    // Calculate monthly contribution per member
                    // Formula: goalAmount / memberCount / months (admin fee collected separately on first payment only)
                    val totalMembers = if (members.isNotEmpty()) members.size + 1 else 1 // +1 for creator
                    val adminFee = 5000L
                    // Round down to ensure we don't exceed goal (last payment will be adjusted)
                    val monthlyContribution = (goalAmount / totalMembers / monthsInt)
                    val monthlyContributionFormatted = formatToIndonesianCurrency(monthlyContribution.toString())
                    
                    // DON'T save to Firebase yet - just pass data to next screen
                    // Plan will be saved after payment method selection or surat kuasa upload
                    onProceedToPaymentMethodSelection(
                        "", // No planId yet since we haven't saved
                        title,
                        monthlyContributionFormatted,  // Pass monthly contribution, not total goal
                        durationText,
                        members,
                        selectedBank
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SakuinGreen,
                    disabledContainerColor = SakuinLightGray
                ),
                shape = RoundedCornerShape(10.dp),
                enabled = isFormValid && !isLoading
            ) {
                Text(
                    text = "Buat Tabungan",
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 19.sp,
                    color = SakuinDarkText,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun BankSelectorField(
    label: String,
    value: String,
    expanded: Boolean,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    onSelected: (String) -> Unit
) {
    val banks = listOf(
        "BRI",
        "BCA",
        "Mandiri",
        "BNI",
        "BSI",
        "Permata",
        "Danamon",
        "Mega",
    )

    Column {
        Text(
            text = label,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        Box {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onClick() }
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    placeholder = {
                        Text(
                            text = "Pilih bank",
                            fontFamily = sfProRoundedFont,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            color = SakuinLightGray
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        disabledBorderColor = SakuinLightGray,
                        disabledTextColor = SakuinDarkText,
                        disabledPlaceholderColor = SakuinLightGray
                    ),
                    shape = RoundedCornerShape(12.dp),
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Filled.ArrowDropDown,
                            contentDescription = null,
                            tint = SakuinMediumGray
                        )
                    },
                    singleLine = true
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = onDismiss,
            ) {
                banks.forEach { bank ->
                    DropdownMenuItem(
                        text = { Text(bank) },
                        onClick = { onSelected(bank) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FormField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column {
        Text(
            text = label,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = SakuinLightGray
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SakuinLightGray,
                unfocusedBorderColor = SakuinLightGray,
                cursorColor = SakuinBlue,
                focusedTextColor = SakuinDarkText,
                unfocusedTextColor = SakuinDarkText
            ),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            singleLine = true
        )
    }
}

@Composable
private fun CurrencyFormField(
    label: String,
    value: TextFieldValue,
    placeholder: String,
    onValueChange: (TextFieldValue) -> Unit
) {
    Column {
        Text(
            text = label,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = SakuinLightGray
                )
            },
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SakuinLightGray,
                unfocusedBorderColor = SakuinLightGray,
                cursorColor = SakuinBlue,
                focusedTextColor = SakuinDarkText,
                unfocusedTextColor = SakuinDarkText
            ),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true
        )
    }
}

@Composable
private fun MultilineField(
    label: String,
    value: String,
    placeholder: String,
    onValueChange: (String) -> Unit
) {
    Column {
        Text(
            text = label,
            fontFamily = plusJakartaSansFont,
            fontWeight = FontWeight.Medium,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            color = Color(0xFF1A1A1A),
            modifier = Modifier.padding(bottom = 8.dp)
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontFamily = sfProRoundedFont,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    color = SakuinLightGray
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 112.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = SakuinLightGray,
                unfocusedBorderColor = SakuinLightGray,
                cursorColor = SakuinBlue,
                focusedTextColor = SakuinDarkText,
                unfocusedTextColor = SakuinDarkText
            ),
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = false,
            minLines = 4
        )
    }
}

// Currency formatting helpers (IDR)
private fun formatToIndonesianCurrency(value: String): String {
    return try {
        val cleanValue = value.replace(Regex("[^0-9]"), "")
        if (cleanValue.isEmpty()) return "Rp0"
        val number = cleanValue.toLong()
        val formatter = java.text.NumberFormat.getNumberInstance(java.util.Locale.forLanguageTag("id-ID"))
        "Rp${formatter.format(number)}"
    } catch (_: Exception) {
        "Rp0"
    }
}

private fun parseCurrencyToNumber(value: String): String {
    return value.replace(Regex("[^0-9]"), "")
}

@Preview(showBackground = true)
@Composable
private fun CoinchPlanCreationScreenPreview() {
    SakuinTheme {
        CoinchPlanCreationScreen(onBack = {})
    }
}
