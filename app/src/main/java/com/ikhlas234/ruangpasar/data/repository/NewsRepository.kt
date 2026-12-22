package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.BeritaForm
import com.ikhlas234.ruangpasar.data.remote.DashboardDto
import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.NewsApi
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

// Urutan berita (REQ-15). Nilai kode sama dengan parameter sort di backend.
enum class UrutanBerita(val kode: String) { TERBARU("terbaru"), TERLAMA("terlama"), TERSINGKAT("tersingkat") }

interface NewsRepository {
    // REQ-69: waktu terakhir riwayat Notifikasi dilihat (epoch milidetik).
    val notifikasiDilihat: Flow<Long?>

    // id berita yang baru dihapus ADMIN, supaya daftar yang sedang terbuka ikut diperbarui.
    val dihapus: SharedFlow<Long>

    // Berita yang baru ditulis atau diedit ADMIN.
    val disimpan: SharedFlow<BeritaDto>

    suspend fun dashboard(): Hasil<DashboardDto>

    suspend fun daftar(
        q: String = "",
        kategori: String? = null,
        urutan: UrutanBerita = UrutanBerita.TERBARU,
        untukmu: Boolean = false,
        sejak: Instant? = null,
        batas: Int = 20,
    ): Hasil<List<BeritaDto>>

    suspend fun halaman(
        q: String = "",
        kategori: String? = null,
        urutan: UrutanBerita = UrutanBerita.TERBARU,
        halaman: Int = 1,
        batas: Int = 20,
    ): Hasil<Halaman<BeritaDto>>

    suspend fun detail(id: Long): Hasil<BeritaDto>

    // id null = berita baru (REQ-22), selain itu memperbarui (REQ-24)
    suspend fun simpan(id: Long?, form: BeritaForm): Hasil<BeritaDto>
    suspend fun hapus(id: Long): Hasil<String>
}

// REQ-26: berita selalu diambil dari REST API, tidak disimpan di perangkat.
class NewsRepositoryImpl(
    private val api: NewsApi,
    sesi: SesiStore,
    private val status: StatusBookmark,
) : NewsRepository {

    // REQ-44: status bookmark dari setiap berita yang dimuat dicatat ke status bersama.
    private fun catat(berita: List<BeritaDto>) =
        status.catat(berita.associate { KunciKonten(JenisKonten.BERITA, it.idNews) to it.bookmarkId })

    override val notifikasiDilihat = sesi.notifikasiDilihat

    private val _dihapus = MutableSharedFlow<Long>(extraBufferCapacity = 8)
    override val dihapus = _dihapus.asSharedFlow()
    private val _disimpan = MutableSharedFlow<BeritaDto>(extraBufferCapacity = 8)
    override val disimpan = _disimpan.asSharedFlow()

    override suspend fun simpan(id: Long?, form: BeritaForm) = panggil { if (id == null) api.buat(form) else api.ubah(id, form) }
        .also { if (it is Hasil.Berhasil) { catat(listOf(it.data)); _disimpan.tryEmit(it.data) } }

    override suspend fun halaman(q: String, kategori: String?, urutan: UrutanBerita, halaman: Int, batas: Int) =
        panggilHalaman { api.daftar(q = q.ifBlank { null }, category = kategori, sort = urutan.kode, page = halaman, limit = batas) }
            .also { if (it is Hasil.Berhasil) catat(it.data.isi) }

    override suspend fun detail(id: Long) = panggil { api.detail(id) }
        .also { if (it is Hasil.Berhasil) catat(listOf(it.data)) }

    override suspend fun hapus(id: Long) = panggilPesan { api.hapus(id) }
        .also { if (it is Hasil.Berhasil) _dihapus.tryEmit(id) }

    override suspend fun dashboard() = panggil { api.dashboard() }
        .also { if (it is Hasil.Berhasil) catat(it.data.latestNews) }

    override suspend fun daftar(
        q: String,
        kategori: String?,
        urutan: UrutanBerita,
        untukmu: Boolean,
        sejak: Instant?,
        batas: Int,
    ) = panggil {
        api.daftar(
            q = q.ifBlank { null },
            category = kategori,
            sort = urutan.kode,
            forYou = true.takeIf { untukmu },
            since = sejak?.toString(),
            limit = batas,
        )
    }.also { if (it is Hasil.Berhasil) catat(it.data) }
}
