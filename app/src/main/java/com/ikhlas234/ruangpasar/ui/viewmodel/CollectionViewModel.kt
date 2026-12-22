package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.KoleksiDto
import com.ikhlas234.ruangpasar.data.repository.BookmarkRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SaringanKoleksi(val q: String = "", val jenis: JenisKonten? = null)

// Detail koleksi (REQ-40) yang terbuka sebagai BottomSheet di tab Koleksi.
data class DetailKoleksiState(
    val koleksi: KoleksiDto,
    val memuat: Boolean = true,
    // Terisi = catatan sedang diedit (REQ-41)
    val draf: String? = null,
    val sedangProses: Boolean = false,
    val pesan: Teks? = null,
)

// Koleksi - Tersimpan (REQ-38 sampai REQ-43)
class CollectionViewModel(
    private val bookmarks: BookmarkRepository,
    news: NewsRepository,
    journals: JournalRepository,
) : DaftarKontenViewModel<KoleksiDto>(bookmarks.dihapus) {

    private val _saringan = MutableStateFlow(SaringanKoleksi())
    val saringan: StateFlow<SaringanKoleksi> = _saringan.asStateFlow()

    private val _detail = MutableStateFlow<DetailKoleksiState?>(null)
    val detail: StateFlow<DetailKoleksiState?> = _detail.asStateFlow()

    init {
        muatUlang()
        // Bookmark baru, catatan berubah, atau konten asal dihapus ADMIN (bookmark ikut terhapus, CASCADE).
        viewModelScope.launch { merge(bookmarks.berubah, news.dihapus, journals.dihapus).collect { segarkan() } }
        viewModelScope.launch { bookmarks.dihapus.collect { id -> if (_detail.value?.koleksi?.idBookmark == id) tutupDetail() } }
    }

    fun cari(q: String) {
        val sama = q.trim() == _saringan.value.q.trim()
        _saringan.update { it.copy(q = q) }
        if (!sama) muatUlang(tunda = 300)
    }

    // null = chip Semua
    fun pilihJenis(j: JenisKonten?) {
        _saringan.update { it.copy(jenis = j) }
        muatUlang()
    }

    fun resetFilter() {
        _saringan.value = SaringanKoleksi()
        muatUlang()
    }

    fun bukaDetail(k: KoleksiDto) {
        _detail.value = DetailKoleksiState(k)
        viewModelScope.launch {
            when (val hasil = bookmarks.detail(k.idBookmark)) {
                is Hasil.Berhasil -> ubahDetail(k.idBookmark) { it.copy(koleksi = hasil.data, memuat = false) }
                else -> ubahDetail(k.idBookmark) { it.copy(memuat = false, pesan = pesan(hasil)) }
            }
        }
    }

    fun tutupDetail() {
        _detail.value = null
    }

    fun mulaiEdit() = _detail.update { it?.copy(draf = it.koleksi.personalNote.orEmpty(), pesan = null) }
    fun isiDraf(v: String) = _detail.update { it?.copy(draf = v, pesan = null) }
    fun batalEdit() = _detail.update { it?.copy(draf = null, pesan = null) }

    fun simpanCatatan() {
        val d = _detail.value ?: return
        val draf = d.draf ?: return
        if (d.sedangProses || draf.trim().length > MAKS_CATATAN) return
        val id = d.koleksi.idBookmark
        _detail.update { it?.copy(sedangProses = true, pesan = null) }
        viewModelScope.launch {
            when (val hasil = bookmarks.ubahCatatan(id, draf)) {
                is Hasil.Berhasil -> ubahDetail(id) { it.copy(koleksi = hasil.data, draf = null, sedangProses = false) }
                else -> ubahDetail(id) { it.copy(sedangProses = false, pesan = pesan(hasil)) }
            }
        }
    }

    private fun ubahDetail(id: Long, aksi: (DetailKoleksiState) -> DetailKoleksiState) =
        _detail.update { if (it?.koleksi?.idBookmark == id) aksi(it) else it }

    private fun pesan(hasil: Hasil<*>): Teks =
        if (hasil is Hasil.Gagal) Teks.Isi(hasil.pesan) else Teks.Sumber(R.string.galat_jaringan)

    override suspend fun ambil(halaman: Int) = _saringan.value.let { bookmarks.halaman(it.q.trim(), it.jenis, halaman) }
    override fun idDari(item: KoleksiDto) = item.idBookmark
    override fun pilihUnggulan(halamanPertama: List<KoleksiDto>): KoleksiDto? = null
}
