package com.example

import android.os.Bundle
import android.view.Window
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.ViewModelProvider
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Anti-Cheat: Prevent screenshots, screen recordings, and secret background app previews
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )

        // Initialize ViewModel safely
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        enableEdgeToEdge()

        setContent {
            MyApplicationTheme {
                val currentScreen by viewModel.currentScreen.collectAsState()
                val activeExam by viewModel.activeExam.collectAsState()

                // Dynamically control full immersive mode based on active exam state
                LaunchedEffect(currentScreen) {
                    toggleImmersiveFullscreen(window, currentScreen == AppScreen.EXAM_WEBVIEW || currentScreen == AppScreen.CHEAT_LOCKED)
                }

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    when (currentScreen) {
                        AppScreen.HOME -> {
                            HomeScreen(
                                viewModel = viewModel,
                                onNavigateToSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        AppScreen.SETTINGS -> {
                            SettingsScreen(
                                viewModel = viewModel,
                                onNavigateBack = { viewModel.navigateTo(AppScreen.HOME) },
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                        AppScreen.EXAM_WEBVIEW -> {
                            activeExam?.let { exam ->
                                SecureWebView(
                                    url = exam.examUrl,
                                    viewModel = viewModel,
                                    modifier = Modifier.padding(innerPadding)
                                )
                            }
                        }
                        AppScreen.CHEAT_LOCKED -> {
                            CheatLockedScreen(
                                viewModel = viewModel,
                                modifier = Modifier.padding(innerPadding)
                            )
                        }
                    }
                }
            }
        }
    }

    // Anti-Cheat Check: When the window loses focus, lock exam instantly
    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (!hasFocus) {
            viewModel.triggerCheatLock("Tarikan Status Bar / Navigasi Mengambang Terdeteksi")
        }
    }

    // Anti-Cheat Check: When the app is minimized, minimized to multitasking panel, or lock overlay shown
    override fun onPause() {
        super.onPause()
        viewModel.triggerCheatLock("Keluar dari Layar Utama / Membuka Aplikasi Lain")
    }

    /**
     * Toggles true immersive full screen mode (hiding status bar and soft keys)
     * so that students are fully locked into the testing browser template on screen.
     */
    private fun toggleImmersiveFullscreen(window: Window, enable: Boolean) {
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView) ?: return
        if (enable) {
            windowInsetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())
        } else {
            windowInsetsController.show(WindowInsetsCompat.Type.systemBars())
        }
    }
}
