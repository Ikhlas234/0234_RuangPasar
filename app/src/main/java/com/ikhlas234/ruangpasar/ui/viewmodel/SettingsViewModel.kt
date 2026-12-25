package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.repository.BahasaAplikasi
import com.ikhlas234.ruangpasar.data.repository.SettingsRepository
import com.ikhlas234.ruangpasar.data.repository.TemaAplikasi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Preferensi aplikasi (3.7.2, Gambar 29): menyimpan pilihan ke DataStore, lalu menerapkannya.
// Dibuat di tingkat Activity karena tema dan bahasa berlaku untuk semua layar.
class SettingsViewModel(private val settings: SettingsRepository, pengguna: Flow<PenggunaSesi?>) : ViewModel() {

    // null selama DataStore dibaca, supaya layar tidak sempat tampil dengan tema yang salah.
    val tema: StateFlow<TemaAplikasi?> = settings.tema.sebagaiState(null)
    val bahasa: StateFlow<BahasaAplikasi?> = settings.bahasa.sebagaiState(null)
    val gayaJawaban: StateFlow<String?> = settings.gayaJawaban.sebagaiState(null)
    val kunciBiometrik: StateFlow<Boolean> = settings.kunciBiometrik.sebagaiState(false)

    // REQ-68: sakelar mati bila pengguna mematikannya, atau bila Android tidak mengizinkan notifikasi.
    private val _notifikasiDiizinkan = MutableStateFlow(settings.notifikasiDiizinkan())
    val notifikasiDiizinkan: StateFlow<Boolean> = _notifikasiDiizinkan.asStateFlow()
    private val alertMenyala = combine(settings.alertBerita, _notifikasiDiizinkan) { pilihan, izin -> pilihan && izin }
    val alertBerita: StateFlow<Boolean> = alertMenyala.sebagaiState(false)

    init {
        // REQ-70: Bahasa Indonesia tetap menjadi bawaan walaupun bahasa HP berbeda.
        viewModelScope.launch { settings.bahasa.collect(settings::terapkanBahasa) }
        // REQ-68, REQ-12: dijadwalkan setelah pengguna masuk; dibatalkan saat sakelar dimatikan, logout,
        // sesi berakhir, atau akun dihapus, karena data pengguna di perangkat sudah kosong.
        viewModelScope.launch {
            combine(pengguna, alertMenyala) { p, menyala -> p != null && menyala }
                .distinctUntilChanged().collect(settings::jadwalkanAlert)
        }
    }

    fun aturAlert(nyala: Boolean) = simpan { settings.aturAlertBerita(nyala) }

    // Dipanggil setiap aplikasi tampil lagi, karena izin bisa diubah dari pengaturan Android.
    fun periksaIzin() {
        _notifikasiDiizinkan.value = settings.notifikasiDiizinkan()
    }

    // REQ-68: dialog izin muncul otomatis satu kali, dan tidak muncul bila Alert Berita sudah dimatikan.
    suspend fun perluMintaIzin(): Boolean =
        !settings.notifikasiDiizinkan() && settings.alertBerita.first() && settings.tandaiIzinDiminta()

    fun pilihTema(tema: TemaAplikasi) = simpan { settings.aturTema(tema) }
    fun pilihBahasa(bahasa: BahasaAplikasi) = simpan { settings.aturBahasa(bahasa) }

    // REQ-71
    fun pilihGaya(gaya: String) = simpan { settings.aturGayaJawaban(gaya) }

    // REQ-67. Dipanggil setelah pengguna membuktikan diri lewat BiometricPrompt.
    fun aturKunci(aktif: Boolean) = simpan { settings.aturKunciBiometrik(aktif) }

    private fun simpan(aksi: suspend () -> Unit) {
        viewModelScope.launch { aksi() }
    }

    private fun <T> Flow<T>.sebagaiState(awal: T) = stateIn(viewModelScope, SharingStarted.Eagerly, awal)
}
