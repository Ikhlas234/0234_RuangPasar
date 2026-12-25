package com.ikhlas234.ruangpasar

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.toArgb
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.data.repository.TemaAplikasi
import com.ikhlas234.ruangpasar.ui.navigation.RuangPasarNavHost
import com.ikhlas234.ruangpasar.ui.screen.lock.PintuKunci
import com.ikhlas234.ruangpasar.ui.theme.PaletGelap
import com.ikhlas234.ruangpasar.ui.theme.PaletTerang
import com.ikhlas234.ruangpasar.ui.theme.RuangPasarTheme
import com.ikhlas234.ruangpasar.ui.viewmodel.PabrikViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.SettingsViewModel

class MainActivity : AppCompatActivity() {
    private val pengaturan: SettingsViewModel by viewModels { PabrikViewModel }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        sesuaikanBarSistem(gelap = true)
        setContent {
            val tema by pengaturan.tema.collectAsStateWithLifecycle()
            val pilihan = tema ?: return@setContent
            // REQ-70: Gelap, Terang, atau Ikuti Sistem
            val gelap = if (pilihan == TemaAplikasi.SISTEM) isSystemInDarkTheme() else pilihan == TemaAplikasi.GELAP
            LaunchedEffect(gelap) { sesuaikanBarSistem(gelap) }
            RuangPasarTheme(gelap) { PintuKunci { RuangPasarNavHost(pengaturan) } }
        }
    }

    // Ikon status bar dan navigasi dibuat terang di tema Gelap, dan gelap di tema Terang.
    private fun sesuaikanBarSistem(gelap: Boolean) {
        val gaya = if (gelap) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
        window.setBackgroundDrawable(ColorDrawable((if (gelap) PaletGelap else PaletTerang).latar.toArgb()))
    }
}
