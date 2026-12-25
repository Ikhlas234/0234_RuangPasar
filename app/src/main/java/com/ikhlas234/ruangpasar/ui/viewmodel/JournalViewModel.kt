package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.remote.gabungDengan
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.data.repository.RealtimeRepository
import com.ikhlas234.ruangpasar.util.KategoriJurnal
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SaringanJurnal(val q: String = "", val kategori: KategoriJurnal? = null)

// Jurnal Analisis & Intel Pasar (REQ-27 sampai REQ-30, REQ-35, REQ-78)
class JournalViewModel(private val journals: JournalRepository, realtime: RealtimeRepository) :
    DaftarKontenViewModel<JurnalDto>(realtime.jurnal.yangDihapus()) {

    private val _saringan = MutableStateFlow(SaringanJurnal())
    val saringan: StateFlow<SaringanJurnal> = _saringan.asStateFlow()

    // REQ-27: edisi dan tanggal jurnal terbaru, diambil saat daftar tidak disaring.
    private val _terbaru = MutableStateFlow<JurnalDto?>(null)
    val terbaru: StateFlow<JurnalDto?> = _terbaru.asStateFlow()

    init {
        muatUlang()
        viewModelScope.launch {
            realtime.jurnal.collect { p ->
                if (p is Perubahan.Disimpan) pasang(p)
                perbaruiLabelEdisi(p)
            }
        }
        viewModelScope.launch { realtime.muatUlang.collect { muatDiam() } }
    }

    // Label edisi mengikuti jurnal terbaru, apa pun saringan yang sedang aktif.
    private suspend fun perbaruiLabelEdisi(p: Perubahan<JurnalDto>) {
        val sekarang = _terbaru.value
        when {
            p is Perubahan.Dihapus -> if (p.id == sekarang?.idJournal) {
                _terbaru.value = (journals.halaman(batas = 1) as? Hasil.Berhasil)?.data?.isi?.firstOrNull()
            }
            // Edisi tidak ada di event, jadi label diganti setelah data lengkapnya diterima.
            p is Perubahan.Disimpan && p.isi.edition.isNotEmpty() ->
                if (sekarang == null || p.id == sekarang.idJournal || p.isi.createdAt > sekarang.createdAt) _terbaru.value = p.isi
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

    override suspend fun ambil(halaman: Int): Hasil<Halaman<JurnalDto>> {
        val s = _saringan.value
        val hasil = journals.halaman(q = s.q.trim(), kategori = s.kategori?.name, halaman = halaman)
        if (halaman == 1 && s == SaringanJurnal() && hasil is Hasil.Berhasil) _terbaru.value = hasil.data.isi.firstOrNull()
        return hasil
    }

    override fun idDari(item: JurnalDto) = item.idJournal
    override fun gabung(lama: JurnalDto, baru: JurnalDto) = baru.gabungDengan(lama)
    override fun cocok(item: JurnalDto, baru: Boolean) = _saringan.value.let { s ->
        (s.kategori == null || s.kategori.name == item.category) && (!baru || cocokKata(s.q, item.title, item.summary, item.content))
    }

    override fun pilihUnggulan(halamanPertama: List<JurnalDto>) =
        if (_saringan.value.q.isBlank()) halamanPertama.firstOrNull { it.isFeatured } else null
}
