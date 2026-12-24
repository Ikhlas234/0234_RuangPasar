package com.ikhlas234.ruangpasar

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.ikhlas234.ruangpasar.ui.navigation.RuangPasarNavHost
import com.ikhlas234.ruangpasar.ui.screen.lock.PintuKunci
import com.ikhlas234.ruangpasar.ui.theme.RuangPasarTheme

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Tema gelap (SRS 4.1): ikon status bar dan navigasi dibuat terang.
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            RuangPasarTheme { PintuKunci { RuangPasarNavHost() } }
        }
    }
}
