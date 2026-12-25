package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.repository.BahasaAplikasi
import com.ikhlas234.ruangpasar.data.repository.ButirBantuan
import com.ikhlas234.ruangpasar.data.repository.HelpRepository
import com.ikhlas234.ruangpasar.data.repository.IsiBantuan
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class BantuanUiState(
    val isi: IsiBantuan? = null,
    val gagal: Boolean = false,
    val q: String = "",
    // Terisi = jawaban lengkap sedang dibuka
    val terbuka: ButirBantuan? = null,
) {
    val faq = saring(isi?.faq.orEmpty())
    val istilah = saring(isi?.istilah.orEmpty())

    // Semua kata harus ada di judul atau isinya. Yang cocok di judul tampil lebih dulu.
    private fun saring(butir: List<ButirBantuan>): List<ButirBantuan> {
        val kata = q.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        fun cocok(teks: String) = kata.all { teks.contains(it, ignoreCase = true) }
        return butir.filter { cocok(it.judul + " " + it.isi) }.sortedByDescending { cocok(it.judul) }
    }
}

// Pusat Bantuan & Edukasi Pasar (REQ-72, Gambar 32)
class HelpViewModel(private val help: HelpRepository, bahasa: Flow<BahasaAplikasi>) : ViewModel() {

    private val _state = MutableStateFlow(BantuanUiState())
    val state: StateFlow<BantuanUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            bahasa.collect { b ->
                val isi = help.muat(b)
                _state.update { it.copy(isi = isi, gagal = isi == null, terbuka = null) }
            }
        }
    }

    fun cari(q: String) = _state.update { it.copy(q = q) }
    fun buka(butir: ButirBantuan) = _state.update { it.copy(terbuka = butir) }
    fun tutup() = _state.update { it.copy(terbuka = null) }
}
