package com.example

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.lang.StringBuilder
import java.util.concurrent.TimeUnit

enum class AppScreen {
    HOME,
    EXAM_WEBVIEW,
    SETTINGS,
    CHEAT_LOCKED
}

enum class SyncStatus {
    IDLE,
    LOADING,
    SUCCESS,
    ERROR
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = PreferencesManager(application)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val _currentScreen = MutableStateFlow(AppScreen.HOME)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _examConfigs = MutableStateFlow<List<ExamConfig>>(emptyList())
    val examConfigs: StateFlow<List<ExamConfig>> = _examConfigs.asStateFlow()

    private val _activeExam = MutableStateFlow<ExamConfig?>(null)
    val activeExam: StateFlow<ExamConfig?> = _activeExam.asStateFlow()

    private val _syncStatus = MutableStateFlow(SyncStatus.IDLE)
    val syncStatus: StateFlow<SyncStatus> = _syncStatus.asStateFlow()

    private val _syncErrorMessage = MutableStateFlow<String?>(null)
    val syncErrorMessage: StateFlow<String?> = _syncErrorMessage.asStateFlow()

    // Preferences accessors exposed to UI
    private val _spreadsheetUrl = MutableStateFlow(prefs.spreadsheetUrl)
    val spreadsheetUrl: StateFlow<String> = _spreadsheetUrl.asStateFlow()

    private val _adminPin = MutableStateFlow(prefs.adminPin)
    val adminPin: StateFlow<String> = _adminPin.asStateFlow()

    private val _supervisorPin = MutableStateFlow(prefs.supervisorPin)
    val supervisorPin: StateFlow<String> = _supervisorPin.asStateFlow()

    private val _cheatCount = MutableStateFlow(prefs.cheatCount)
    val cheatCount: StateFlow<Int> = _cheatCount.asStateFlow()

    private val _lockReason = MutableStateFlow("Pindah Aplikasi / Keluar Layar Utama")
    val lockReason: StateFlow<String> = _lockReason.asStateFlow()

    init {
        // Load cached exams from local storage safely
        val cached = prefs.cachedExams
        _examConfigs.value = cached

        // Check lock state first
        if (prefs.isCheatLocked) {
            _currentScreen.value = AppScreen.CHEAT_LOCKED
            // Restore active exam if it existed
            val token = prefs.activeExamToken
            if (token.isNotEmpty()) {
                val found = cached.find { it.token.equals(token, ignoreCase = true) }
                _activeExam.value = found
            }
        } else {
            // Restore active exam straight back if not locked but token was active
            val token = prefs.activeExamToken
            if (token.isNotEmpty()) {
                val found = cached.find { it.token.equals(token, ignoreCase = true) }
                if (found != null) {
                    _activeExam.value = found
                    _currentScreen.value = AppScreen.EXAM_WEBVIEW
                }
            }
        }

        // Auto sync on first-time launch if local cache is empty and real Google Spreadsheet is specified
        if (cached.isEmpty() && _spreadsheetUrl.value.isNotEmpty() && !_spreadsheetUrl.value.contains("_YOUR_SPREADSHEET_ID_HERE")) {
            syncFromSpreadsheet()
        }
    }

    fun navigateTo(screen: AppScreen) {
        // Prevent bypassing lock screen via navigation
        if (prefs.isCheatLocked && screen != AppScreen.CHEAT_LOCKED) {
            _currentScreen.value = AppScreen.CHEAT_LOCKED
            return
        }
        _currentScreen.value = screen
    }

    fun updateSettings(sheetUrl: String, admin: String, supervisor: String) {
        prefs.spreadsheetUrl = sheetUrl.trim()
        prefs.adminPin = admin.trim()
        prefs.supervisorPin = supervisor.trim()
        
        _spreadsheetUrl.value = sheetUrl.trim()
        _adminPin.value = admin.trim()
        _supervisorPin.value = supervisor.trim()
    }

    fun resetCheatCount() {
        prefs.cheatCount = 0
        _cheatCount.value = 0
    }

    fun syncFromSpreadsheet() {
        val url = _spreadsheetUrl.value
        if (url.isEmpty()) {
            _syncStatus.value = SyncStatus.ERROR
            _syncErrorMessage.value = "URL Spreadsheet masih kosong!"
            return
        }

        _syncStatus.value = SyncStatus.LOADING
        _syncErrorMessage.value = null

        viewModelScope.launch {
            try {
                val fetchedConfigs = fetchSpreadsheet(url)
                if (fetchedConfigs.isEmpty()) {
                    _syncStatus.value = SyncStatus.ERROR
                    _syncErrorMessage.value = "Data spreadsheet kosong atau format kolom tidak dikenali!"
                } else {
                    prefs.cachedExams = fetchedConfigs
                    _examConfigs.value = fetchedConfigs
                    _syncStatus.value = SyncStatus.SUCCESS
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Sync failed", e)
                _syncStatus.value = SyncStatus.ERROR
                _syncErrorMessage.value = "Gagal memuat spreadsheet: ${e.localizedMessage ?: "Koneksi Bermasalah"}"
            }
        }
    }

    private suspend fun fetchSpreadsheet(url: String): List<ExamConfig> = withContext(Dispatchers.IO) {
        val csvUrl = convertToCsvUrl(url)
        val request = Request.Builder()
            .header("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64)")
            .url(csvUrl)
            .build()
        
        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) throw IOException("Respon server gagal: ${response.code}")
            val bodyString = response.body?.string() ?: ""
            parseCsv(bodyString)
        }
    }

    private fun convertToCsvUrl(url: String): String {
        val trimmed = url.trim()
        if (trimmed.isEmpty()) return ""
        if (trimmed.contains("export?format=csv") || trimmed.endsWith(".csv")) {
            return trimmed
        }
        val pattern = "docs\\.google\\.com/spreadsheets/d/([^/]+)".toRegex()
        val matchResult = pattern.find(trimmed)
        if (matchResult != null) {
            val spreadsheetId = matchResult.groupValues[1]
            return "https://docs.google.com/spreadsheets/d/$spreadsheetId/export?format=csv"
        }
        return trimmed
    }

    private fun parseCsv(csvString: String): List<ExamConfig> {
        val lines = csvString.lines().filter { it.isNotBlank() }
        if (lines.isEmpty()) return emptyList()

        val headers = parseCsvLine(lines[0]).map { it.lowercase() }

        // Resilient column matching for Indonesian or English spreadsheet layouts
        val tokenIdx = findBestHeaderIndex(headers, listOf("token", "kode", "kunci", "id"))
        val schoolIdx = findBestHeaderIndex(headers, listOf("nama sekolah", "nama_sekolah", "schoolname", "sekolah", "school"))
        val examIdx = findBestHeaderIndex(headers, listOf("nama ujian", "nama_ujian", "examname", "ujian", "exam", "test"))
        val urlIdx = findBestHeaderIndex(headers, listOf("exam_url", "url_ujian", "url ujian", "url", "link", "examurl"))
        val logoIdx = findBestHeaderIndex(headers, listOf("logo_url", "url_logo", "logo", "logourl", "url logo"))
        val activeIdx = findBestHeaderIndex(headers, listOf("active", "aktif", "status", "is_active", "isactive"))

        val results = mutableListOf<ExamConfig>()
        for (i in 1 until lines.size) {
            val row = parseCsvLine(lines[i])
            if (row.size <= maxOf(tokenIdx, urlIdx)) continue

            val token = if (tokenIdx != -1 && tokenIdx < row.size) row[tokenIdx] else ""
            if (token.isEmpty()) continue

            val schoolName = if (schoolIdx != -1 && schoolIdx < row.size) row[schoolIdx] else "SMK"
            val examName = if (examIdx != -1 && examIdx < row.size) row[examIdx] else "Ujian Semester"
            val examUrl = if (urlIdx != -1 && urlIdx < row.size) row[urlIdx] else ""
            val logoUrl = if (logoIdx != -1 && logoIdx < row.size) row[logoIdx] else ""
            val activeStr = if (activeIdx != -1 && activeIdx < row.size) row[activeIdx].lowercase() else "1"

            val isActive = !(activeStr == "0" || activeStr == "false" || activeStr == "tidak" || activeStr == "non-aktif" || activeStr == "nonactive")

            results.add(ExamConfig(token, schoolName, examName, examUrl, logoUrl, isActive))
        }
        return results
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val c = line[i]
            if (c == '"') {
                inQuotes = !inQuotes
            } else if (c == ',' && !inQuotes) {
                result.add(current.toString().trim())
                current.setLength(0)
            } else {
                current.append(c)
            }
            i++
        }
        result.add(current.toString().trim())
        return result
    }

    private fun findBestHeaderIndex(headers: List<String>, options: List<String>): Int {
        // Direct equal match first
        for (option in options) {
            val idx = headers.indexOf(option)
            if (idx != -1) return idx
        }
        // Substring match secondary
        for (option in options) {
            for (i in headers.indices) {
                if (headers[i].contains(option)) return i
            }
        }
        return -1
    }

    // Anti cheat: Trigger Lock Mode
    fun triggerCheatLock(reason: String) {
        if (_currentScreen.value == AppScreen.EXAM_WEBVIEW) {
            Log.w("MainViewModel", "Anti-Cheat Triggered: $reason")
            val nextCheatCount = prefs.cheatCount + 1
            prefs.cheatCount = nextCheatCount
            _cheatCount.value = nextCheatCount
            
            prefs.isCheatLocked = true
            _lockReason.value = reason
            _currentScreen.value = AppScreen.CHEAT_LOCKED
        }
    }

    fun verifySupervisorPin(pin: String): Boolean {
        if (pin.trim() == _supervisorPin.value) {
            prefs.isCheatLocked = false
            _currentScreen.value = AppScreen.EXAM_WEBVIEW // Return back into exam
            return true
        }
        return false
    }

    fun supervisorForceExit(pin: String): Boolean {
        if (pin.trim() == _supervisorPin.value) {
            prefs.clearActiveExam()
            _activeExam.value = null
            _currentScreen.value = AppScreen.HOME
            return true
        }
        return false
    }

    fun startExam(token: String): String? {
        val found = _examConfigs.value.find { it.token.equals(token.trim(), ignoreCase = true) }
        return when {
            found == null -> "Token ujian tidak ditemukan dalam database/spreadsheet!"
            !found.isActive -> "Ujian ini sedang di-nonaktifkan oleh Admin!"
            found.examUrl.isEmpty() -> "URL Ujian untuk token ini tidak valid atau kosong!"
            else -> {
                prefs.activeExamToken = found.token
                _activeExam.value = found
                _currentScreen.value = AppScreen.EXAM_WEBVIEW
                null
            }
        }
    }

    fun verifyAdminPin(pin: String): Boolean {
        return pin.trim() == _adminPin.value
    }
}
