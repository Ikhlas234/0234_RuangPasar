package com.ikhlas234.ruangpasar

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ikhlas234.ruangpasar.ui.splash.SplashScreen
import com.ikhlas234.ruangpasar.ui.theme.RuangPasarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tema gelap (SRS 4.1): ikon status bar dan navigasi dibuat terang.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            RuangPasarTheme {
                // Navigation Compose (Tabel 4.1) ditambahkan saat layar Login dan Daftar Akun dibuat.
                SplashScreen()
            }
        }
    }
}
