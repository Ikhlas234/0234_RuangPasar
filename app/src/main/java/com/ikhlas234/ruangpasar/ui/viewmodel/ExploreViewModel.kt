package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.gabungDengan
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.data.repository.RealtimeRepository
import com.ikhlas234.ruangpasar.data.repository.UrutanBerita
import com.ikhlas234.ruangpasar.util.KategoriBerita
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SaringanJelajahi(
    val q: String = "",
    val kategori: KategoriBerita? = null,
    val urutan: UrutanBerita = UrutanBerita.TERBARU,
)

// Jelajahi Berita Pasar (REQ-18, REQ-19, REQ-25, REQ-78)
class ExploreViewModel(private val news: NewsRepository, realtime: RealtimeRepository) :
    DaftarKontenViewModel<BeritaDto>(realtime.berita.yangDihapus()) {

    private val _saringan = MutableStateFlow(SaringanJelajahi())
    val saringan: StateFlow<SaringanJelajahi> = _saringan.asStateFlow()

    init {
        muatUlang()
        viewModelScope.launch { realtime.berita.filterIsInstance<Perubahan.Disimpan<BeritaDto>>().collect(::pasang) }
        viewModelScope.launch { realtime.muatUlang.collect { muatDiam() } }
    }

    fun cari(q: String) {
        val sama = q.trim() == _saringan.value.q.trim()
        _saringan.update { it.copy(q = q) }
        if (!sama) muatUlang(tunda = 300)
    }

    // null = chip Semua
    fun pilihKategori(k: KategoriBerita?) {
        _saringan.update { it.copy(kategori = k) }
        muatUlang()
    }

    fun pilihUrutan(u: UrutanBerita) {
        _saringan.update { it.copy(urutan = u) }
        muatUlang()
    }

    fun resetFilter() {
        _saringan.value = SaringanJelajahi()
        muatUlang()
    }

    override suspend fun ambil(halaman: Int) = _saringan.value.let { s ->
        news.halaman(q = s.q.trim(), kategori = s.kategori?.name, urutan = s.urutan, halaman = halaman)
    }

    override fun idDari(item: BeritaDto) = item.idNews
    override fun gabung(lama: BeritaDto, baru: BeritaDto) = baru.gabungDengan(lama)
    override val terbaruDiAtas get() = _saringan.value.urutan == UrutanBerita.TERBARU
    override fun cocok(item: BeritaDto, baru: Boolean) = _saringan.value.let { s ->
        (s.kategori == null || s.kategori.name == item.category) && (!baru || cocokKata(s.q, item.title, item.summary, item.content))
    }

    override fun pilihUnggulan(halamanPertama: List<BeritaDto>) =
        if (_saringan.value.q.isBlank()) halamanPertama.firstOrNull { it.isFeatured } else null
}
