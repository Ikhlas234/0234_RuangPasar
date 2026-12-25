package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

enum class StatusKunci { MEMERIKSA, TERKUNCI, TERBUKA }

// REQ-67: konten tidak ditampilkan sebelum autentikasi berhasil. Terkunci saat aplikasi dibuka,
// dan saat dibuka lagi setelah lebih dari satu menit di latar belakang.
class LockViewModel(private val settings: SettingsRepository, private val pengguna: Flow<PenggunaSesi?>) : ViewModel() {

    private val _status = MutableStateFlow(StatusKunci.MEMERIKSA)
    val status: StateFlow<StatusKunci> = _status.asStateFlow()
    private var keLatarSejak: Long? = null
    private var kunciHilang = false

    init {
        viewModelScope.launch {
            _status.value = if (perluKunci()) StatusKunci.TERKUNCI else StatusKunci.TERBUKA
            // Sesi berakhir atau logout: tidak ada lagi yang perlu dilindungi.
            pengguna.collect {
                if (it != null) return@collect
                // Sakelar baru dimatikan setelah sesi benar-benar terhapus, supaya kunci tidak bisa dilewati.
                if (kunciHilang) settings.aturKunciBiometrik(false)
                kunciHilang = false
                _status.value = StatusKunci.TERBUKA
            }
        }
    }

    private suspend fun perluKunci() = settings.kunciBiometrik.first() && pengguna.first() != null

    fun berhasil() {
        _status.value = StatusKunci.TERBUKA
    }

    // PIN perangkat sudah dihapus dan pengguna memilih keluar dari akun.
    fun keluarKarenaKunciHilang() {
        kunciHilang = true
    }

    // waktu = SystemClock.elapsedRealtime()
    fun keLatar(waktu: Long) {
        keLatarSejak = waktu
    }

    fun keDepan(waktu: Long) {
        val lama = waktu - (keLatarSejak ?: return)
        keLatarSejak = null
        if (lama < BATAS_LATAR_MS || _status.value != StatusKunci.TERBUKA) return
        _status.value = StatusKunci.MEMERIKSA
        viewModelScope.launch { _status.value = if (perluKunci()) StatusKunci.TERKUNCI else StatusKunci.TERBUKA }
    }

    private companion object {
        const val BATAS_LATAR_MS = 60_000L
    }
}
