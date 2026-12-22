package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.BookmarkRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

const val MAKS_CATATAN = 2000

data class BookmarkUiState(
    // Terisi = BottomSheet 'Simpan ke Koleksi' terbuka
    val akanDisimpan: KunciKonten? = null,
    val catatan: String = "",
    // Terisi = AlertDialog konfirmasi hapus terbuka
    val akanDihapus: KunciKonten? = null,
    val sedangProses: Boolean = false,
    val pesan: PesanAuth? = null,
)

// Ikon bookmark di semua kartu dan detail (REQ-36, REQ-42, REQ-44). Satu ViewModel untuk seluruh layar.
class BookmarkViewModel(
    private val bookmarks: BookmarkRepository,
    private val news: NewsRepository,
    private val journals: JournalRepository,
) : ViewModel() {

    val status: StateFlow<Map<KunciKonten, Long?>> = bookmarks.status

    private val _state = MutableStateFlow(BookmarkUiState())
    val state: StateFlow<BookmarkUiState> = _state.asStateFlow()

    // Ikon kosong membuka BottomSheet, ikon aktif membuka konfirmasi hapus.
    fun ketuk(konten: KunciKonten) {
        if (_state.value.sedangProses) return
        _state.value = if (status.value[konten] == null) BookmarkUiState(akanDisimpan = konten) else BookmarkUiState(akanDihapus = konten)
    }

    fun isiCatatan(v: String) = _state.update { it.copy(catatan = v) }

    fun batal() {
        if (!_state.value.sedangProses) _state.value = BookmarkUiState()
    }

    fun simpan() {
        val s = _state.value
        val konten = s.akanDisimpan ?: return
        if (s.sedangProses || s.catatan.trim().length > MAKS_CATATAN) return
        _state.update { it.copy(sedangProses = true) }
        viewModelScope.launch {
            when (val hasil = bookmarks.simpan(konten, s.catatan)) {
                is Hasil.Berhasil -> selesai(PesanAuth(Teks.Sumber(R.string.bookmark_disimpan)))
                // 409: sudah disimpan dari perangkat lain. Statusnya diambil ulang supaya ikon ikut benar.
                is Hasil.Gagal if hasil.kode == 409 -> {
                    if (konten.jenis == JenisKonten.BERITA) news.detail(konten.id) else journals.detail(konten.id)
                    selesai(PesanAuth(Teks.Isi(hasil.pesan)))
                }
                is Hasil.Gagal -> selesai(PesanAuth(Teks.Isi(hasil.pesan)).takeIf { hasil.kode != 401 })
                // BottomSheet tetap terbuka supaya catatan yang sudah ditulis tidak hilang.
                Hasil.TidakTerhubung -> _state.update {
                    it.copy(sedangProses = false, pesan = PesanAuth(Teks.Sumber(R.string.galat_jaringan)))
                }
            }
        }
    }

    fun hapus() {
        val konten = _state.value.akanDihapus ?: return
        val id = status.value[konten] ?: return batal()
        if (_state.value.sedangProses) return
        _state.update { it.copy(sedangProses = true) }
        viewModelScope.launch {
            when (val hasil = bookmarks.hapus(id, konten)) {
                is Hasil.Berhasil -> selesai(PesanAuth(Teks.Isi(hasil.data)))
                is Hasil.Gagal -> selesai(PesanAuth(Teks.Isi(hasil.pesan)).takeIf { hasil.kode != 401 && hasil.kode != 404 })
                Hasil.TidakTerhubung -> selesai(PesanAuth(Teks.Sumber(R.string.galat_jaringan)))
            }
        }
    }

    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }

    fun pindahAkun() {
        bookmarks.bersihkanStatus()
        _state.value = BookmarkUiState()
    }

    private fun selesai(pesan: PesanAuth?) {
        _state.value = BookmarkUiState(pesan = pesan)
    }
}
