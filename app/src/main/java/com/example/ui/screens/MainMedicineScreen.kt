package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.database.MedicineEntity
import com.example.data.network.MedicineDetails
import com.example.data.network.PriceComparisonItem
import com.example.ui.theme.HealingGreen
import com.example.ui.theme.MedicalBlue
import com.example.ui.viewmodel.MedicineViewModel
import com.example.ui.viewmodel.Screen
import com.example.ui.viewmodel.UiState

@Composable
fun MedicalLogo(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MedicalBlue.copy(alpha = 0.15f),
                        HealingGreen.copy(alpha = 0.15f)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Compose layered drawing: Shield Cross, Leaf, and Magnifying Glass Icon representations
        Box(
            modifier = Modifier
                .size(72.dp)
                .border(2.dp, MedicalBlue, RoundedCornerShape(16.dp))
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                tint = MedicalBlue,
                modifier = Modifier.size(44.dp)
            )
            Icon(
                imageVector = Icons.Default.Eco,
                contentDescription = null,
                tint = HealingGreen,
                modifier = Modifier
                    .size(24.dp)
                    .align(Alignment.BottomEnd)
            )
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MedicalBlue,
                modifier = Modifier
                    .size(20.dp)
                    .align(Alignment.TopStart)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainMedicineScreen(
    viewModel: MedicineViewModel,
    modifier: Modifier = Modifier
) {
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val userName by viewModel.userName.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val history by viewModel.history.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            if (currentScreen != Screen.LOGIN) {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .background(
                                        Brush.linearGradient(listOf(MedicalBlue, HealingGreen)),
                                        RoundedCornerShape(8.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HealthAndSafety,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "MedIntel",
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    navigationIcon = {
                        if (currentScreen == Screen.DETAILS || currentScreen == Screen.ADMIN) {
                            IconButton(onClick = { 
                                viewModel.resetToIdle()
                            }) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back"
                                )
                            }
                        }
                    },
                    actions = {
                        // User Name display top-right
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .clickable { viewModel.logout() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profile",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = userName.ifEmpty { "Guest" },
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("user_name_display")
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = "Logout",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentScreen) {
                Screen.LOGIN -> LoginScreenContent(
                    onLoginSuccess = { email, name ->
                        viewModel.login(email, name)
                    }
                )
                Screen.HOME -> SearchPageContent(
                    searchQuery = searchQuery,
                    onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                    onSearch = { viewModel.searchMedicine(searchQuery) },
                    history = history,
                    bookmarks = bookmarks,
                    viewModel = viewModel
                )
                Screen.DETAILS -> SearchResultPageContent(
                    uiState = uiState,
                    bookmarks = bookmarks,
                    onToggleBookmark = { name, active -> viewModel.toggleBookmark(name, active) },
                    onBack = { viewModel.resetToIdle() }
                )
                Screen.ADMIN -> AdminDashboardContent(
                    onSave = { name, systemTitle, genericName, formula, purposes, howToTake, modeOfAction, sideEffects, priceItems, disclaimer ->
                        val success = viewModel.saveCustomMedicine(
                            name, systemTitle, genericName, formula, purposes, howToTake, modeOfAction, sideEffects, priceItems, disclaimer
                        )
                        if (success) {
                            viewModel.resetToIdle()
                        }
                        success
                    }
                )
            }
        }
    }
}

// ==================== SCREEN 1: LOGIN PAGE ====================
@Composable
fun LoginScreenContent(
    onLoginSuccess: (email: String, name: String) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        
        MedicalLogo()

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Medical Intelligence Assistant",
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.Bold,
                color = MedicalBlue
            ),
            textAlign = TextAlign.Center
        )

        Text(
            text = "Accurate drug information & instant price comparison",
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant
            ),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Sign In",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Your Name") },
                    placeholder = { Text("Enter your full name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("login_name_input"),
                    singleLine = true
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    placeholder = { Text("name@example.com") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
                )

                if (errorMsg.isNotEmpty()) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                Button(
                    onClick = {
                        if (email.isEmpty() || !email.contains("@")) {
                            errorMsg = "Please enter a valid email address."
                        } else if (password.length < 4) {
                            errorMsg = "Password must be at least 4 characters."
                        } else {
                            onLoginSuccess(email, name.ifEmpty { "Guest User" })
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("login_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Text("Secure Log In", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HorizontalDivider(modifier = Modifier.weight(1f))
                    Text(
                        text = "OR",
                        modifier = Modifier.padding(horizontal = 12.dp),
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    HorizontalDivider(modifier = Modifier.weight(1f))
                }

                OutlinedButton(
                    onClick = {
                        onLoginSuccess("google.user@gmail.com", "Google Account")
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("google_login_button"),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GppGood,
                            contentDescription = "Google Icon",
                            tint = HealingGreen
                        )
                        Text("Continue with Google", color = MaterialTheme.colorScheme.onSurface)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// ==================== SCREEN 2: MAIN SEARCH PAGE ====================
@Composable
fun SearchPageContent(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    onSearch: () -> Unit,
    history: List<MedicineEntity>,
    bookmarks: List<MedicineEntity>,
    viewModel: MedicineViewModel
) {
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Welcoming & Brand Logo Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Welcome to MedIntel",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MedicalBlue
                    )
                )
                Text(
                    text = "Search across global medical systems",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                )
            }

            // Quick access to Admin Dashboard Button
            Button(
                onClick = { viewModel.navigateTo(Screen.ADMIN) },
                colors = ButtonDefaults.buttonColors(containerColor = HealingGreen),
                modifier = Modifier.testTag("admin_dashboard_button"),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Dashboard,
                    contentDescription = "Admin",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Admin Panel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Center prominent Search Bar
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChanged,
                    placeholder = {
                        Text(
                            text = "Search for Allopathic, Ayurvedic, Homeopathic medicines...",
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = MedicalBlue
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChanged("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear text"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onSearch()
                        }
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("medicine_search_input")
                )

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onSearch()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("search_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Icon(imageVector = Icons.Default.Search, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Analyze Medicine & Compare Prices", fontWeight = FontWeight.SemiBold)
                }

                // Quick Chips
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Try searching:",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    listOf("Aspirin", "Ashwagandha", "Arnica").forEach { sample ->
                        SuggestionChip(
                            onClick = {
                                onSearchQueryChanged(sample)
                                focusManager.clearFocus()
                                viewModel.searchMedicine(sample)
                            },
                            label = { Text(sample) }
                        )
                    }
                }
            }
        }

        // Search History Section (if present)
        if (history.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recently Searched",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    TextButton(onClick = { viewModel.clearHistory() }) {
                        Text("Clear All", color = MaterialTheme.colorScheme.error)
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(history) { med ->
                        Card(
                            modifier = Modifier
                                .width(160.dp)
                                .clickable { viewModel.selectLocalMedicine(med) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = med.medicineName,
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = med.systemOfMedicine.uppercase(),
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (med.systemOfMedicine.contains("Ayur", ignoreCase = true)) HealingGreen else MedicalBlue,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Bottom section: Scrollable Informational Cards
        Text(
            text = "Health & Clinical Insights",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(top = 4.dp)
        )

        // CARD BLOCK A: Health Tips of the Day
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = HealingGreen.copy(alpha = 0.08f)),
            border = BorderStroke(1.dp, HealingGreen.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(imageVector = Icons.Default.Lightbulb, contentDescription = null, tint = HealingGreen)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Health Tip of the Day",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = HealingGreen)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = viewModel.healthTips.random(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // CARD BLOCK B: New Drug Approvals
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.NewReleases, contentDescription = null, tint = MedicalBlue)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "New Drug Approvals (2024)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = MedicalBlue)
                )
            }
            
            viewModel.newDrugApprovals.forEach { approval ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = approval.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                            Text(text = approval.extra, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = approval.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        // CARD BLOCK C: Basic First Aid Info
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.MedicalServices, contentDescription = null, tint = Color(0xFFD32F2F))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Basic Emergency First Aid",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                )
            }

            viewModel.basicFirstAid.forEach { aid ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = aid.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD32F2F))
                            Text(text = aid.extra, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = aid.detail, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

// ==================== SCREEN 3: SEARCH RESULT PAGE ====================
@Composable
fun SearchResultPageContent(
    uiState: UiState,
    bookmarks: List<MedicineEntity>,
    onToggleBookmark: (String, Boolean) -> Unit,
    onBack: () -> Unit
) {
    when (uiState) {
        is UiState.Loading -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator(color = MedicalBlue)
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = "Analyzing Medicine Compound...",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Medical Fact:",
                            fontWeight = FontWeight.Bold,
                            color = MedicalBlue,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = uiState.tip, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
        is UiState.Error -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Analysis Failed",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.message,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(
                    onClick = onBack,
                    colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                ) {
                    Text("Return to Search")
                }
            }
        }
        is UiState.Success -> {
            val details = uiState.details
            val isBookmarked = uiState.isBookmarked
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
            ) {
                // Top Content: SYSTEM OF MEDICINE LOGIC IN BOLD TITLE format
                val systemTitle = details.medicineSystemTitle ?: "**ALLOPATHIC MEDICINE**"
                val systemBgColor = if (systemTitle.contains("AYURVEDIC", ignoreCase = true)) HealingGreen else MedicalBlue

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(systemBgColor)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = systemTitle.uppercase(),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = 2.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("system_of_medicine_banner")
                        )
                    }
                }

                // Core details container
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Medicine Name and Bookmark Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = details.medicineName ?: "N/A",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MedicalBlue
                            )
                            if (!details.genericName.isNullOrEmpty()) {
                                Text(
                                    text = "Generic: ${details.genericName}",
                                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        IconButton(
                            onClick = { onToggleBookmark(details.medicineName ?: "", isBookmarked) },
                            modifier = Modifier.testTag("bookmark_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark",
                                tint = if (isBookmarked) HealingGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }

                    HorizontalDivider()

                    // Formulas & Compounds info
                    if (!details.chemicalStructureOrFormula.isNullOrEmpty()) {
                        DetailSection(
                            title = "Chemical Compound / Active Ingredients",
                            icon = Icons.Default.Science,
                            content = details.chemicalStructureOrFormula
                        )
                    }

                    // Purpose of Use / Indications
                    if (!details.purposeOfUse.isNullOrEmpty()) {
                        DetailListSection(
                            title = "Indications & Purpose of Use",
                            icon = Icons.Default.DoneAll,
                            items = details.purposeOfUse
                        )
                    }

                    // Administration Guidelines
                    if (!details.howToTake.isNullOrEmpty()) {
                        DetailSection(
                            title = "How To Administer / Usage Guidelines",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            content = details.howToTake
                        )
                    }

                    // Mode of Action
                    if (!details.modeOfAction.isNullOrEmpty()) {
                        DetailSection(
                            title = "Mechanism / Mode of Action",
                            icon = Icons.Default.SettingsSuggest,
                            content = details.modeOfAction
                        )
                    }

                    // Side Effects
                    if (!details.sideEffects.isNullOrEmpty()) {
                        DetailListSection(
                            title = "Potential Side Effects",
                            icon = Icons.Default.Warning,
                            items = details.sideEffects,
                            iconColor = Color(0xFFD32F2F)
                        )
                    }

                    // Lower Content: Dedicated Price Comparison Table
                    Text(
                        text = "Price Comparison Table (Estimated Market Prices)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = MedicalBlue),
                        modifier = Modifier.padding(top = 8.dp)
                    )

                    val comparisonList = details.priceComparison ?: listOf(
                        PriceComparisonItem("Generic/Standard Option", "Jan Aushadhi / Local Chemist", "₹30 - ₹50 (10 Tablets)"),
                        PriceComparisonItem("Brand Alpha Option", "Leading Pharmaceutical Co.", "₹120 (10 Tablets)"),
                        PriceComparisonItem("Brand Beta Option", "Premium Healthcare Brands", "₹140 (10 Tablets)")
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column {
                            // Table Header
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .padding(12.dp)
                            ) {
                                Text(text = "Brand / Option", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.2f), fontSize = 12.sp)
                                Text(text = "Manufacturer", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 12.sp)
                                Text(text = "Avg Price (INR)", fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f), fontSize = 12.sp, textAlign = TextAlign.End)
                            }

                            comparisonList.forEach { item ->
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                ) {
                                    Text(text = item.brandName, modifier = Modifier.weight(1.2f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    Text(text = item.manufacturer, modifier = Modifier.weight(1f), fontSize = 12.sp)
                                    Text(text = item.avgPriceInr, modifier = Modifier.weight(1f), fontSize = 12.sp, textAlign = TextAlign.End, color = HealingGreen, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Footer: Prominent medical disclaimer text
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Column {
                                Text(
                                    text = "DISCLAIMER",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.error
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = details.medicalDisclaimer ?: "Ye information sirf educational purpose ke liye hai, koi bhi dawa lene se pehle doctor se salah lein.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = onBack,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
                    ) {
                        Text("Search Another Medicine")
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }
        }
        else -> {}
    }
}

// ==================== SCREEN 4: ADMIN DASHBOARD (DATA ENTRY) ====================
@Composable
fun AdminDashboardContent(
    onSave: (
        name: String,
        systemTitle: String,
        genericName: String,
        formula: String,
        purposes: List<String>,
        howToTake: String,
        modeOfAction: String,
        sideEffects: List<String>,
        brands: List<PriceComparisonItem>,
        disclaimer: String
    ) -> Boolean
) {
    var medName by remember { mutableStateOf("") }
    var systemTitle by remember { mutableStateOf("**ALLOPATHIC MEDICINE**") }
    var genericName by remember { mutableStateOf("") }
    var chemicalFormula by remember { mutableStateOf("") }
    var purposeInput by remember { mutableStateOf("") }
    var howToTake by remember { mutableStateOf("") }
    var modeOfAction by remember { mutableStateOf("") }
    var sideEffectsInput by remember { mutableStateOf("") }
    var disclaimerInput by remember { mutableStateOf("") }

    // Brand Price Entries
    var b1Name by remember { mutableStateOf("Brand Alpha") }
    var b1Man by remember { mutableStateOf("Company A") }
    var b1Price by remember { mutableStateOf("₹120 (10 Tablets)") }

    var b2Name by remember { mutableStateOf("Brand Beta") }
    var b2Man by remember { mutableStateOf("Company B") }
    var b2Price by remember { mutableStateOf("₹105 (10 Tablets)") }

    var errorMsg by remember { mutableStateOf("") }
    val systemOptions = listOf("**ALLOPATHIC MEDICINE**", "**AYURVEDIC MEDICINE**", "**HOMEOPATHIC MEDICINE**", "**UNANI MEDICINE**")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AdminPanelSettings,
                contentDescription = null,
                tint = MedicalBlue,
                modifier = Modifier.size(32.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = "Admin Database Dashboard",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold, color = MedicalBlue)
                )
                Text(
                    text = "Add and update medicine entries locally",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Medicine Primary Metadata", fontWeight = FontWeight.Bold, color = MedicalBlue)

                OutlinedTextField(
                    value = medName,
                    onValueChange = { medName = it },
                    label = { Text("Medicine Name (e.g. Paracetamol)") },
                    modifier = Modifier.fillMaxWidth().testTag("admin_med_name_input"),
                    singleLine = true
                )

                // Dropdown or list selection for Medicine System Title
                Text(text = "System of Medicine Title", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    systemOptions.forEach { opt ->
                        val isSelected = systemTitle == opt
                        FilterChip(
                            selected = isSelected,
                            onClick = { systemTitle = opt },
                            label = { Text(opt.replace("**", ""), fontSize = 10.sp) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = genericName,
                    onValueChange = { genericName = it },
                    label = { Text("Generic Name") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                OutlinedTextField(
                    value = chemicalFormula,
                    onValueChange = { chemicalFormula = it },
                    label = { Text("Chemical formula or active compounds") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Clinical & Usage Details", fontWeight = FontWeight.Bold, color = HealingGreen)

                OutlinedTextField(
                    value = purposeInput,
                    onValueChange = { purposeInput = it },
                    label = { Text("Purposes (comma separated indications)") },
                    placeholder = { Text("Pain relief, Fever reduction") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = howToTake,
                    onValueChange = { howToTake = it },
                    label = { Text("Guidelines on administration") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = modeOfAction,
                    onValueChange = { modeOfAction = it },
                    label = { Text("Mechanism of action") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = sideEffectsInput,
                    onValueChange = { sideEffectsInput = it },
                    label = { Text("Side Effects (comma separated list)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Price Comparison Setup", fontWeight = FontWeight.Bold, color = MedicalBlue)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = b1Name,
                        onValueChange = { b1Name = it },
                        label = { Text("Brand 1") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = b1Man,
                        onValueChange = { b1Man = it },
                        label = { Text("Mfg 1") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = b1Price,
                        onValueChange = { b1Price = it },
                        label = { Text("Price 1") },
                        modifier = Modifier.weight(1.2f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = b2Name,
                        onValueChange = { b2Name = it },
                        label = { Text("Brand 2") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = b2Man,
                        onValueChange = { b2Man = it },
                        label = { Text("Mfg 2") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = b2Price,
                        onValueChange = { b2Price = it },
                        label = { Text("Price 2") },
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(text = "Legal Disclaimer", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                OutlinedTextField(
                    value = disclaimerInput,
                    onValueChange = { disclaimerInput = it },
                    label = { Text("Custom disclaimer (Leave blank for default)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (errorMsg.isNotEmpty()) {
            Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Button(
            onClick = {
                if (medName.trim().isEmpty()) {
                    errorMsg = "Medicine name is required."
                } else {
                    val purposesList = purposeInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val sideEffectsList = sideEffectsInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    val priceItems = listOf(
                        PriceComparisonItem(b1Name, b1Man, b1Price),
                        PriceComparisonItem(b2Name, b2Man, b2Price)
                    )

                    val saved = onSave(
                        medName,
                        systemTitle,
                        genericName,
                        chemicalFormula,
                        purposesList,
                        howToTake,
                        modeOfAction,
                        sideEffectsList,
                        priceItems,
                        disclaimerInput
                    )

                    if (!saved) {
                        errorMsg = "Failed to save medicine."
                    }
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("admin_save_button"),
            colors = ButtonDefaults.buttonColors(containerColor = MedicalBlue)
        ) {
            Icon(imageVector = Icons.Default.Save, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Save Entry to Local Database", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(40.dp))
    }
}

// Helper sections for Details
@Composable
fun DetailSection(
    title: String,
    icon: ImageVector,
    content: String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = MedicalBlue)
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MedicalBlue)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = content, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun DetailListSection(
    title: String,
    icon: ImageVector,
    items: List<String>,
    iconColor: Color = MedicalBlue
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = iconColor)
            Column {
                Text(text = title, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = MedicalBlue)
                Spacer(modifier = Modifier.height(6.dp))
                items.forEach { bullet ->
                    Row(
                        modifier = Modifier.padding(vertical = 2.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(text = "• ", fontWeight = FontWeight.Bold)
                        Text(text = bullet, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}
