package com.ikhlas234.ruangpasar

import android.content.Intent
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
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.data.repository.TemaAplikasi
import com.ikhlas234.ruangpasar.ui.navigation.RuangPasarNavHost
import com.ikhlas234.ruangpasar.ui.screen.lock.PintuKunci
import com.ikhlas234.ruangpasar.ui.theme.PaletGelap
import com.ikhlas234.ruangpasar.ui.theme.PaletTerang
import com.ikhlas234.ruangpasar.ui.theme.RuangPasarTheme
import com.ikhlas234.ruangpasar.ui.viewmodel.PabrikViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.SettingsViewModel
import com.ikhlas234.ruangpasar.util.AlertBerita
import kotlinx.coroutines.flow.MutableStateFlow

class MainActivity : AppCompatActivity() {
    private val pengaturan: SettingsViewModel by viewModels { PabrikViewModel }

    // true setelah notifikasi HP diketuk, sampai layar Notifikasi terbuka (REQ-68).
    private val mintaNotifikasi = MutableStateFlow(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Saat layar dibuat ulang (misalnya bahasa diganti), temanya sudah diketahui.
        sesuaikanBarSistem(gelap = pengaturan.tema.value != TemaAplikasi.TERANG)
        AlertBerita.siapkanKanal(this)
        if (savedInstanceState == null) periksaNiat(intent)
        setContent {
            val tema by pengaturan.tema.collectAsStateWithLifecycle()
            val pilihan = tema ?: return@setContent
            // REQ-70: Gelap, Terang, atau Ikuti Sistem
            val gelap = if (pilihan == TemaAplikasi.SISTEM) isSystemInDarkTheme() else pilihan == TemaAplikasi.GELAP
            LaunchedEffect(gelap) { sesuaikanBarSistem(gelap) }
            // Izin notifikasi bisa berubah selama aplikasi di latar belakang.
            LifecycleResumeEffect(Unit) {
                pengaturan.periksaIzin()
                onPauseOrDispose {}
            }
            val bukaNotifikasi by mintaNotifikasi.collectAsStateWithLifecycle()
            RuangPasarTheme(gelap) {
                PintuKunci { RuangPasarNavHost(pengaturan, bukaNotifikasi, { mintaNotifikasi.value = false }) }
            }
        }
    }

    // Notifikasi diketuk saat aplikasi masih terbuka di latar belakang.
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        periksaNiat(intent)
    }

    // Dibuka ulang dari daftar aplikasi terakhir tidak dihitung, karena Android mengirim Intent lama.
    private fun periksaNiat(intent: Intent) {
        val dariRiwayat = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (!dariRiwayat && intent.getBooleanExtra(AlertBerita.BUKA_NOTIFIKASI, false)) mintaNotifikasi.value = true
    }

    // Ikon status bar dan navigasi dibuat terang di tema Gelap, dan gelap di tema Terang.
    private fun sesuaikanBarSistem(gelap: Boolean) {
        val gaya = if (gelap) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = gaya, navigationBarStyle = gaya)
        window.setBackgroundDrawable(ColorDrawable((if (gelap) PaletGelap else PaletTerang).latar.toArgb()))
    }
}
