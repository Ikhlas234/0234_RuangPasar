package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.DashboardDto
import com.ikhlas234.ruangpasar.data.remote.NewsApi
import kotlinx.coroutines.flow.Flow
import java.time.Instant

// Urutan berita (REQ-15). Nilai kode sama dengan parameter sort di backend.
enum class UrutanBerita(val kode: String) { TERBARU("terbaru"), TERLAMA("terlama"), TERSINGKAT("tersingkat") }

interface NewsRepository {
    // REQ-69: waktu terakhir riwayat Notifikasi dilihat (epoch milidetik).
    val notifikasiDilihat: Flow<Long?>

    suspend fun dashboard(): Hasil<DashboardDto>

    suspend fun daftar(
        q: String = "",
        kategori: String? = null,
        urutan: UrutanBerita = UrutanBerita.TERBARU,
        untukmu: Boolean = false,
        sejak: Instant? = null,
        batas: Int = 20,
    ): Hasil<List<BeritaDto>>
}

// REQ-26: berita selalu diambil dari REST API, tidak disimpan di perangkat.
class NewsRepositoryImpl(private val api: NewsApi, sesi: SesiStore) : NewsRepository {

    override val notifikasiDilihat = sesi.notifikasiDilihat

    override suspend fun dashboard() = panggil { api.dashboard() }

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
    }
}
