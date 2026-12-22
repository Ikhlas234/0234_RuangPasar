package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.util.KategoriJurnal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SaringanJurnal(val q: String = "", val kategori: KategoriJurnal? = null)

// Jurnal Analisis & Intel Pasar (REQ-27 sampai REQ-30, REQ-35)
class JournalViewModel(private val journals: JournalRepository) : DaftarKontenViewModel<JurnalDto>(journals.dihapus) {

    private val _saringan = MutableStateFlow(SaringanJurnal())
    val saringan: StateFlow<SaringanJurnal> = _saringan.asStateFlow()

    // REQ-27: edisi dan tanggal jurnal terbaru, diambil saat daftar tidak disaring.
    private val _terbaru = MutableStateFlow<JurnalDto?>(null)
    val terbaru: StateFlow<JurnalDto?> = _terbaru.asStateFlow()

    init {
        muatUlang()
        viewModelScope.launch { journals.disimpan.collect { segarkan() } }
        // Bila jurnal terbaru dihapus, label edisi diambil ulang dari daftar terbaru.
        viewModelScope.launch {
            journals.dihapus.collect { id ->
                if (_terbaru.value?.idJournal == id) {
                    _terbaru.value = null
                    if (_saringan.value == SaringanJurnal()) muatUlang()
                }
            }
        }
    }

    fun cari(q: String) {
        val sama = q.trim() == _saringan.value.q.trim()
        _saringan.update { it.copy(q = q) }
        if (!sama) muatUlang(tunda = 300)
    }

    // null = chip Semua Jurnal
    fun pilihKategori(k: KategoriJurnal?) {
        _saringan.update { it.copy(kategori = k) }
        muatUlang()
    }

    // 3.3.2: 'Lihat Arsip' menampilkan seluruh jurnal tanpa filter, terurut dari terbaru.
    fun lihatArsip() {
        _saringan.value = SaringanJurnal()
        muatUlang()
    }

    override suspend fun ambil(halaman: Int): Hasil<com.ikhlas234.ruangpasar.data.remote.Halaman<JurnalDto>> {
        val s = _saringan.value
        val hasil = journals.halaman(q = s.q.trim(), kategori = s.kategori?.name, halaman = halaman)
        if (halaman == 1 && s == SaringanJurnal() && hasil is Hasil.Berhasil) _terbaru.value = hasil.data.isi.firstOrNull()
        return hasil
    }

    override fun idDari(item: JurnalDto) = item.idJournal

    override fun pilihUnggulan(halamanPertama: List<JurnalDto>) =
        if (_saringan.value.q.isBlank()) halamanPertama.firstOrNull { it.isFeatured } else null
}
