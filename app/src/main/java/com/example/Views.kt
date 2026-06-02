package com.example

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import coil.compose.AsyncImage
import com.example.ui.theme.AlertRed
import com.example.ui.theme.DarkSteel
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryTeal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: MainViewModel,
    onNavigateToSettings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val examConfigs by viewModel.examConfigs.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val spreadsheetUrl by viewModel.spreadsheetUrl.collectAsState()
    
    var tokenInput by remember { mutableStateOf("") }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var adminPinInput by remember { mutableStateOf("") }
    var adminPinError by remember { mutableStateOf(false) }
    var logoTapCount by remember { mutableStateOf(0) }

    val activeExamsCount = remember(examConfigs) {
        examConfigs.count { it.isActive }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                logoTapCount++
                                if (logoTapCount >= 5) {
                                    showAdminDialog = true
                                    logoTapCount = 0
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Shield",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "ExamBro SMK",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.background,
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        )
                    )
                )
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Welcome / Title Banner
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Platform Ujian Mandiri & Aman",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Gunakan Token unik yang diberikan oleh Pengawas Ujian untuk memulai pengujian CBT Anda.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                item {
                    // Main Token Form Card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "Token",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier
                                    .size(64.dp)
                                    .background(
                                        MaterialTheme.colorScheme.secondaryContainer,
                                        CircleShape
                                    )
                                    .padding(16.dp)
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))
                            
                            Text(
                                text = "MASUKKAN TOKEN UJIAN",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            
                            Spacer(modifier = Modifier.height(16.dp))

                            OutlinedTextField(
                                value = tokenInput,
                                onValueChange = { tokenInput = it.uppercase() },
                                label = { Text("Token Ujian") },
                                placeholder = { Text("CONTOH: TOKENMTK") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = "Token Key"
                                    )
                                },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    if (tokenInput.isBlank()) {
                                        snackbarMessage = "Masukkan Token terlebih dahulu!"
                                    } else {
                                        val error = viewModel.startExam(tokenInput)
                                        if (error != null) {
                                            snackbarMessage = error
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(54.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Start"
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "MULAI UJIAN SEKARANG",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }

                item {
                    // Status Widget
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(12.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (spreadsheetUrl.isNotEmpty() && activeExamsCount > 0) {
                                            Color(0xFF10B981) // Active Green
                                        } else {
                                            Color(0xFFF59E0B) // Amber Warning
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (spreadsheetUrl.isNotEmpty()) "Database Sinkron Terpusat" else "Butuh Konfigurasi Awal",
                                    fontWeight = FontWeight.Bold,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (spreadsheetUrl.isNotEmpty()) {
                                        "Terbaca $activeExamsCount token aktif dari spreadsheet."
                                    } else {
                                        "Ketuk ikon Settings di kanan atas untuk menghubungkan spreadsheet pengawas."
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
                
                item {
                    Spacer(modifier = Modifier.height(20.dp))
                }
            }

            // Snackbar Notification Overlay
            snackbarMessage?.let { msg ->
                Snackbar(
                    action = {
                        TextButton(onClick = { snackbarMessage = null }) {
                            Text("OK", color = MaterialTheme.colorScheme.inversePrimary)
                        }
                    },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(16.dp)
                ) {
                    Text(msg)
                }
            }
        }
    }

    // Admin Pin Request Dialog
    if (showAdminDialog) {
        Dialog(onDismissRequest = {
            showAdminDialog = false
            adminPinInput = ""
            adminPinError = false
        }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Admin Lock",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Akses Superadmin",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Silakan masukkan PIN Superadmin untuk mengatur spreadsheet token pusat.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    OutlinedTextField(
                        value = adminPinInput,
                        onValueChange = {
                            adminPinInput = it
                            adminPinError = false
                        },
                        label = { Text("PIN Superadmin") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = adminPinError,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (adminPinError) {
                        Text(
                            text = "PIN salah! Hubungi teknisi sekolah.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = {
                            showAdminDialog = false
                            adminPinInput = ""
                            adminPinError = false
                        }) {
                            Text("Batal")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            if (viewModel.verifyAdminPin(adminPinInput)) {
                                showAdminDialog = false
                                adminPinInput = ""
                                onNavigateToSettings()
                            } else {
                                adminPinError = true
                            }
                        }) {
                            Text("Masuk")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: MainViewModel,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val spreadsheetUrl by viewModel.spreadsheetUrl.collectAsState()
    val adminPin by viewModel.adminPin.collectAsState()
    val supervisorPin by viewModel.supervisorPin.collectAsState()
    val syncStatus by viewModel.syncStatus.collectAsState()
    val syncErrorMessage by viewModel.syncErrorMessage.collectAsState()
    val examConfigs by viewModel.examConfigs.collectAsState()

    var tempUrl by remember { mutableStateOf(spreadsheetUrl) }
    var tempAdmin by remember { mutableStateOf(adminPin) }
    var tempSupervisor by remember { mutableStateOf(supervisorPin) }
    var showUnsavedDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konfigurasi Superadmin", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = {
                        if (tempUrl.trim() != spreadsheetUrl.trim() ||
                            tempAdmin.trim() != adminPin.trim() ||
                            tempSupervisor.trim() != supervisorPin.trim()
                        ) {
                            showUnsavedDialog = true
                        } else {
                            onNavigateBack()
                        }
                    }) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                
                // Instructions
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.secondary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "Cara Sinkronisasi Google Sheets:", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "1. Buat Spreadsheet dengan kolom header: Token, SchoolName, ExamName, ExamUrl, LogoUrl, Active\n" +
                                   "2. Bagikan url dengan opsi 'Siapa saja dengan link dapat melihat'\n" +
                                   "3. Atau klik File -> Bagikan -> Publikasikan ke web -> Pilih Comma Separated (.csv)\n" +
                                   "4. Salin tautan dan tempel di bawah ini.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item {
                // Settings Form
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(text = "Parameter Sistem", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)

                        OutlinedTextField(
                            value = tempUrl,
                            onValueChange = { tempUrl = it },
                            label = { Text("Google Spreadsheet URL / ID") },
                            placeholder = { Text("https://docs.google.com/spreadsheets/d/...") },
                            leadingIcon = { Icon(imageVector = Icons.Default.Share, contentDescription = "Link") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            OutlinedTextField(
                                value = tempAdmin,
                                onValueChange = { tempAdmin = it },
                                label = { Text("PIN Superadmin") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = tempSupervisor,
                                onValueChange = { tempSupervisor = it },
                                label = { Text("PIN Pengawas") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.updateSettings(tempUrl, tempAdmin, tempSupervisor)
                                viewModel.syncFromSpreadsheet()
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Sync")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "SIMPAN & SINKRONKAN SEKARANG", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            item {
                // Sync Status Indicator
                if (syncStatus != SyncStatus.IDLE) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = when (syncStatus) {
                                SyncStatus.LOADING -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                SyncStatus.SUCCESS -> Color(0xFFD1FAE5) // Soft green
                                else -> Color(0xFFFEE2E2) // Soft red
                            }
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when (syncStatus) {
                                SyncStatus.LOADING -> {
                                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Sedang menyinkronkan spreadsheet...", style = MaterialTheme.typography.bodyMedium)
                                }
                                SyncStatus.SUCCESS -> {
                                    Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Success", tint = Color(0xFF10B981))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text("Sinkronisasi Selesai! Terbaca ${examConfigs.size} konfigurasi.", color = Color(0xFF065F46), style = MaterialTheme.typography.bodyMedium)
                                }
                                else -> {
                                    Icon(imageVector = Icons.Default.Warning, contentDescription = "Error", tint = Color(0xFFEF4444))
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(text = syncErrorMessage ?: "Gagal memuat URL!", color = Color(0xFF991B1B), style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                    }
                }
            }

            item {
                // Active Configs Detail List
                Text(text = "Daftar Token Terdaftar (${examConfigs.size})", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
            }

            if (examConfigs.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Belum ada token ujian yang dimuat.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(examConfigs) { exam ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (exam.isActive) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (exam.isActive) MaterialTheme.colorScheme.outlineVariant else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                        )
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(16.dp)
                                .fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (exam.logoUrl.isNotEmpty()) {
                                AsyncImage(
                                    model = exam.logoUrl,
                                    contentDescription = "Logo Sekolah",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.secondaryContainer)
                                )
                            } else {
                                        Icon(
                                            imageVector = Icons.Default.Home,
                                            contentDescription = "Logo",
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp))
                                        .padding(12.dp),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }

                            Spacer(modifier = Modifier.width(16.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = exam.examName, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)
                                Text(text = exam.schoolName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "URL: ${exam.examUrl}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = exam.token,
                                    fontWeight = FontWeight.Black,
                                    color = MaterialTheme.colorScheme.secondary,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Badge(
                                    containerColor = if (exam.isActive) Color(0xFFD1FAE5) else Color(0xFFF3F4F6)
                                ) {
                                    Text(
                                        text = if (exam.isActive) "AKTIF" else "NONAKTIF",
                                        color = if (exam.isActive) Color(0xFF065F46) else Color(0xFF374151),
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(horizontal = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        viewModel.resetCheatCount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = "Reset Logs", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "RESET COUNTER PELANGGARAN SISWA", color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showUnsavedDialog) {
        Dialog(onDismissRequest = { showUnsavedDialog = false }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Warning, contentDescription = "Unsaved", tint = Color(0xFFF59E0B), modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Simpan Perubahan?", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(text = "Konfigurasi yang Anda ubah belum disimpan.", textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(24.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = {
                            showUnsavedDialog = false
                            onNavigateBack()
                        }) {
                            Text("Abaikan")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(onClick = {
                            showUnsavedDialog = false
                            viewModel.updateSettings(tempUrl, tempAdmin, tempSupervisor)
                            viewModel.syncFromSpreadsheet()
                            onNavigateBack()
                        }) {
                            Text("Simpan")
                        }
                    }
                }
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun SecureWebView(
    url: String,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    var webViewInstance by remember { mutableStateOf<WebView?>(null) }
    var showExitDialog by remember { mutableStateOf(false) }
    var pinExitInput by remember { mutableStateOf("") }
    var pinExitError by remember { mutableStateOf(false) }

    // Intercept Back Pressed to Block Exit
    BackHandler(enabled = true) {
        showExitDialog = true
    }

    Box(modifier = modifier.fillMaxSize().background(Color.White)) {
        AndroidView(
            factory = { context ->
                WebView(context).apply {
                    webViewInstance = this
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                    
                    // Force Security Layer & Allow Cookie Persistences
                    val cookieManager = CookieManager.getInstance()
                    cookieManager.setAcceptCookie(true)
                    cookieManager.setAcceptThirdPartyCookies(this, true)

                    val webSettings = settings
                    webSettings.javaScriptEnabled = true
                    webSettings.domStorageEnabled = true
                    webSettings.useWideViewPort = true
                    webSettings.loadWithOverviewMode = true
                    webSettings.databaseEnabled = true
                    webSettings.mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
                    
                    // Secure custom user agent suffix so server side tests verify official app origin
                    val originalUA = webSettings.userAgentString
                    webSettings.userAgentString = "$originalUA ExamBroSMK-SecureBrowser"

                    webViewClient = object : WebViewClient() {
                        override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                            super.onPageStarted(view, url, favicon)
                        }

                        override fun onPageFinished(view: WebView?, url: String?) {
                            super.onPageFinished(view, url)
                        }
                    }
                    
                    loadUrl(url)
                }
            },
            update = { },
            modifier = Modifier.fillMaxSize()
        )

        // Minimal semi-transparent Float button to request supervisor unlock exit in corner
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            FloatingActionButton(
                onClick = { showExitDialog = true },
                containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f),
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.size(48.dp),
                shape = CircleShape
            ) {
                Icon(imageVector = Icons.Default.Close, contentDescription = "Exit Exam", modifier = Modifier.size(20.dp))
            }
        }
    }

    if (showExitDialog) {
        Dialog(onDismissRequest = {
            showExitDialog = false
            pinExitInput = ""
            pinExitError = false
        }) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().padding(16.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.Lock, contentDescription = "Lock", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = "Konfirmasi Pengawas", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "Memerlukan PIN Pengawas untuk keluar dari ujian ini secara paksa.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )

                    OutlinedTextField(
                        value = pinExitInput,
                        onValueChange = {
                            pinExitInput = it
                            pinExitError = false
                        },
                        label = { Text("PIN Pengawas") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        isError = pinExitError,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (pinExitError) {
                        Text(
                            text = "PIN Pengawas salah!",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                            textAlign = TextAlign.Start
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = {
                            showExitDialog = false
                            pinExitInput = ""
                            pinExitError = false
                        }) {
                            Text("Lanjutkan Ujian")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (viewModel.supervisorForceExit(pinExitInput)) {
                                    showExitDialog = false
                                    pinExitInput = ""
                                } else {
                                    pinExitError = true
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Text("Keluar Paksa")
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CheatLockedScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val cheatCount by viewModel.cheatCount.collectAsState()
    val lockReason by viewModel.lockReason.collectAsState()
    val activeExam by viewModel.activeExam.collectAsState()

    var supervisorUnlockInput by remember { mutableStateOf("") }
    var supervisorUnlockError by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(AlertRed)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = "Cheat Warning",
                    tint = AlertRed,
                    modifier = Modifier.size(80.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "UJIAN TERKUNCI!",
                    fontWeight = FontWeight.Black,
                    style = MaterialTheme.typography.headlineSmall,
                    color = AlertRed
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Sistem mendeteksi aktivitas ilegal atau perpindahan layar aplikasi.",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Offense Dashboard Box
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.2f)),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Detail Pelanggaran",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Kategori: $lockReason",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Jumlah Pelanggaran: $cheatCount kali",
                            fontWeight = FontWeight.Black,
                            style = MaterialTheme.typography.bodyLarge,
                            color = AlertRed
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Minta bantuan Pengawas Ujian untuk membuka kunci menggunakan PIN Pengawas.",
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = supervisorUnlockInput,
                    onValueChange = {
                        supervisorUnlockInput = it
                        supervisorUnlockError = false
                    },
                    label = { Text("PIN Pengawas") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    isError = supervisorUnlockError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (supervisorUnlockError) {
                    Text(
                        text = "PIN Pengawas salah! Coba lagi.",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        textAlign = TextAlign.Start
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left button - Supervisor cancels exit and forces student home (Requires PIN as well for safety)
                    OutlinedButton(
                        onClick = {
                            if (viewModel.supervisorForceExit(supervisorUnlockInput)) {
                                supervisorUnlockInput = ""
                            } else {
                                supervisorUnlockError = true
                            }
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text("Keluar Ujian", fontWeight = FontWeight.Bold)
                    }

                    // Right button - Supervisor unlocks student to directly resume test
                    Button(
                        onClick = {
                            if (viewModel.verifySupervisorPin(supervisorUnlockInput)) {
                                supervisorUnlockInput = ""
                            } else {
                                supervisorUnlockError = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Lock, contentDescription = "Unlock")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Buka Kunci", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
