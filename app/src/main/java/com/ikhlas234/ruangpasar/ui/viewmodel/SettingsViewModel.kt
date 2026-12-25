package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.repository.BahasaAplikasi
import com.ikhlas234.ruangpasar.data.repository.SettingsRepository
import com.ikhlas234.ruangpasar.data.repository.TemaAplikasi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Preferensi aplikasi (3.7.2, Gambar 29): menyimpan pilihan ke DataStore, lalu menerapkannya.
// Dibuat di tingkat Activity karena tema dan bahasa berlaku untuk semua layar.
class SettingsViewModel(private val settings: SettingsRepository) : ViewModel() {

    // null selama DataStore dibaca, supaya layar tidak sempat tampil dengan tema yang salah.
    val tema: StateFlow<TemaAplikasi?> = settings.tema.sebagaiState(null)
    val bahasa: StateFlow<BahasaAplikasi?> = settings.bahasa.sebagaiState(null)
    val gayaJawaban: StateFlow<String?> = settings.gayaJawaban.sebagaiState(null)
    val kunciBiometrik: StateFlow<Boolean> = settings.kunciBiometrik.sebagaiState(false)

    init {
        // REQ-70: Bahasa Indonesia tetap menjadi bawaan walaupun bahasa HP berbeda.
        viewModelScope.launch { settings.bahasa.collect(settings::terapkanBahasa) }
    }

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
