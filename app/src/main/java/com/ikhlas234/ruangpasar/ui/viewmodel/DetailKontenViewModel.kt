package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.remote.gabungDengan
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.data.repository.RealtimeRepository
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DetailUiState<T>(
    val isi: T? = null,
    val memuat: Boolean = true,
    val tidakAda: Boolean = false,
    val menghapus: Boolean = false,
    // Terisi setelah kontennya dihapus: pesan Snackbar lalu kembali ke daftar (3.2.2, REQ-78).
    val selesaiDihapus: Teks? = null,
    val pesan: PesanAuth? = null,
)

// Detail Berita (REQ-20) dan Detail Jurnal (REQ-31), dengan Hapus khusus ADMIN (REQ-24, REQ-33).
abstract class DetailKontenViewModel<T>(
    private val ambil: suspend () -> Hasil<T>,
    private val hapusDiServer: suspend () -> Hasil<String>,
    private val gabung: (lama: T, baru: T) -> T,
    // Perubahan pada konten ini saja
    perubahan: Flow<Perubahan<T>>,
    muatUlang: Flow<Unit>,
) : ViewModel() {

    private val _state = MutableStateFlow(DetailUiState<T>())
    val state: StateFlow<DetailUiState<T>> = _state.asStateFlow()

    init {
        muat()
        // REQ-78: disunting ADMIN, isinya langsung berganti; dihapus, layar ditutup dengan pesan.
        viewModelScope.launch {
            perubahan.collect { p ->
                when (p) {
                    is Perubahan.Disimpan -> _state.update { s -> s.copy(isi = s.isi?.let { gabung(it, p.isi) }) }
                    is Perubahan.Dihapus -> dihapusAdmin()
                }
            }
        }
        viewModelScope.launch { muatUlang.collect { muatDiam() } }
    }

    // Tidak berlaku bila penghapusannya dilakukan dari layar ini sendiri, karena pesannya dari server.
    private fun dihapusAdmin() = _state.update {
        if (it.menghapus || it.selesaiDihapus != null) it else it.copy(selesaiDihapus = Teks.Sumber(R.string.konten_dihapus))
    }

    // Setelah WebSocket sempat terputus: perubahan yang terlewat diambil lewat REST API.
    private suspend fun muatDiam() {
        val s = _state.value
        if (s.isi == null) {
            if (!s.memuat && !s.tidakAda) muat()
            return
        }
        when (val hasil = ambil()) {
            is Hasil.Berhasil -> _state.update { it.copy(isi = hasil.data) }
            is Hasil.Gagal -> if (hasil.kode == 404) dihapusAdmin()
            Hasil.TidakTerhubung -> Unit
        }
    }

    fun muat() {
        _state.update { it.copy(memuat = true, pesan = null) }
        viewModelScope.launch {
            when (val hasil = ambil()) {
                is Hasil.Berhasil -> _state.update { it.copy(isi = hasil.data, memuat = false) }
                // 404 (atau id yang tidak valid) ditampilkan sebagai konten tidak ditemukan.
                is Hasil.Gagal if hasil.kode == 404 -> _state.update { it.copy(memuat = false, tidakAda = true) }
                else -> _state.update { it.copy(memuat = false, pesan = pesanGagal(hasil, ::muat)) }
            }
        }
    }

    fun hapus() {
        if (_state.value.menghapus) return
        _state.update { it.copy(menghapus = true, pesan = null) }
        viewModelScope.launch {
            when (val hasil = hapusDiServer()) {
                is Hasil.Berhasil -> _state.update { it.copy(menghapus = false, selesaiDihapus = Teks.Isi(hasil.data)) }
                else -> _state.update { it.copy(menghapus = false, pesan = pesanGagal(hasil, ::hapus)) }
            }
        }
    }

    private var ulangi: () -> Unit = ::muat
    fun cobaLagi() = ulangi()
    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }

    private fun pesanGagal(hasil: Hasil<*>, aksi: () -> Unit): PesanAuth? {
        ulangi = aksi
        return when (hasil) {
            is Hasil.Berhasil -> null
            is Hasil.Gagal -> if (hasil.kode == 401) null else PesanAuth(Teks.Isi(hasil.pesan), bisaCobaLagi = hasil.kode >= 500)
            Hasil.TidakTerhubung -> PesanAuth(Teks.Sumber(R.string.galat_jaringan), bisaCobaLagi = true)
        }
    }
}

class NewsDetailViewModel(id: Long, news: NewsRepository, realtime: RealtimeRepository) : DetailKontenViewModel<BeritaDto>(
    { news.detail(id) }, { news.hapus(id) }, { lama, baru -> baru.gabungDengan(lama) }, realtime.berita.filter { it.id == id }, realtime.muatUlang,
)

class JournalDetailViewModel(id: Long, journals: JournalRepository, realtime: RealtimeRepository) : DetailKontenViewModel<JurnalDto>(
    { journals.detail(id) }, { journals.hapus(id) }, { lama, baru -> baru.gabungDengan(lama) }, realtime.jurnal.filter { it.id == id }, realtime.muatUlang,
)
