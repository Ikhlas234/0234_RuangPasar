package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.remote.BookmarkApi
import com.ikhlas234.ruangpasar.data.remote.CatatanRequest
import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.KoleksiDto
import com.ikhlas234.ruangpasar.data.remote.SimpanBookmarkRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class JenisKonten(val kode: String) { BERITA("news"), JURNAL("journal") }

// Satu berita atau satu jurnal
data class KunciKonten(val jenis: JenisKonten, val id: Long)

// Konten asal sebuah koleksi: tepat satu dari berita atau jurnal (REQ-37)
val KoleksiDto.konten: KunciKonten
    get() = if (newsId != null) KunciKonten(JenisKonten.BERITA, newsId) else KunciKonten(JenisKonten.JURNAL, journalId ?: 0)

// REQ-44: status bookmark bersama untuk Beranda, Jelajahi, Jurnal, dan detail.
// Nilainya id bookmark, atau null bila konten tidak disimpan. Diisi setiap kali konten dimuat dari server.
class StatusBookmark {
    private val _peta = MutableStateFlow<Map<KunciKonten, Long?>>(emptyMap())
    val peta: StateFlow<Map<KunciKonten, Long?>> = _peta.asStateFlow()

    fun catat(status: Map<KunciKonten, Long?>) = _peta.update { it + status }

    // Pindah akun: status milik pengguna sebelumnya tidak boleh terbawa.
    fun bersihkan() {
        _peta.value = emptyMap()
    }
}

interface BookmarkRepository {
    val status: StateFlow<Map<KunciKonten, Long?>>

    // id bookmark yang dihapus, dan tanda bahwa koleksi bertambah atau catatannya berubah.
    val dihapus: SharedFlow<Long>
    val berubah: SharedFlow<Unit>

    suspend fun halaman(q: String, jenis: JenisKonten?, halaman: Int): Hasil<Halaman<KoleksiDto>>
    suspend fun detail(id: Long): Hasil<KoleksiDto>
    suspend fun simpan(konten: KunciKonten, catatan: String): Hasil<KoleksiDto>
    suspend fun ubahCatatan(id: Long, catatan: String): Hasil<KoleksiDto>
    suspend fun hapus(id: Long, konten: KunciKonten): Hasil<String>
    fun bersihkanStatus()
}

class BookmarkRepositoryImpl(private val api: BookmarkApi, private val bersama: StatusBookmark) : BookmarkRepository {

    override val status = bersama.peta
    private val _dihapus = MutableSharedFlow<Long>(extraBufferCapacity = 8)
    override val dihapus = _dihapus.asSharedFlow()
    private val _berubah = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    override val berubah = _berubah.asSharedFlow()

    override suspend fun halaman(q: String, jenis: JenisKonten?, halaman: Int) =
        panggilHalaman { api.daftar(q.ifBlank { null }, jenis?.kode, halaman) }
            .also { if (it is Hasil.Berhasil) bersama.catat(it.data.isi.associate { k -> k.konten to k.idBookmark }) }

    override suspend fun detail(id: Long) = panggil { api.detail(id) }

    override suspend fun simpan(konten: KunciKonten, catatan: String): Hasil<KoleksiDto> {
        val hasil = panggil {
            api.simpan(
                SimpanBookmarkRequest(
                    newsId = konten.id.takeIf { konten.jenis == JenisKonten.BERITA },
                    journalId = konten.id.takeIf { konten.jenis == JenisKonten.JURNAL },
                    personalNote = catatan.trim().ifEmpty { null },
                )
            )
        }
        if (hasil is Hasil.Berhasil) {
            bersama.catat(mapOf(konten to hasil.data.idBookmark))
            _berubah.tryEmit(Unit)
        }
        return hasil
    }

    override suspend fun ubahCatatan(id: Long, catatan: String) = panggil { api.ubahCatatan(id, CatatanRequest(catatan.trim())) }
        .also { if (it is Hasil.Berhasil) _berubah.tryEmit(Unit) }

    override suspend fun hapus(id: Long, konten: KunciKonten): Hasil<String> {
        val hasil = panggilPesan { api.hapus(id) }
        // 404: sudah terhapus dari perangkat lain, jadi status lokal tetap dikosongkan.
        if (hasil is Hasil.Berhasil || (hasil is Hasil.Gagal && hasil.kode == 404)) {
            bersama.catat(mapOf(konten to null))
            _dihapus.tryEmit(id)
        }
        return hasil
    }

    override fun bersihkanStatus() = bersama.bersihkan()
}
