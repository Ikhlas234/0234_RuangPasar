package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.JournalApi
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

interface JournalRepository {
    // id jurnal yang baru dihapus ADMIN, supaya daftar yang sedang terbuka ikut diperbarui.
    val dihapus: SharedFlow<Long>

    suspend fun halaman(q: String = "", kategori: String? = null, halaman: Int = 1, batas: Int = 20): Hasil<Halaman<JurnalDto>>
    suspend fun detail(id: Long): Hasil<JurnalDto>
    suspend fun hapus(id: Long): Hasil<String>
}

// SRS 3.3: jurnal selalu diambil dari REST API, sama seperti Berita (REQ-35).
class JournalRepositoryImpl(private val api: JournalApi) : JournalRepository {

    private val _dihapus = MutableSharedFlow<Long>(extraBufferCapacity = 8)
    override val dihapus = _dihapus.asSharedFlow()

    override suspend fun halaman(q: String, kategori: String?, halaman: Int, batas: Int) =
        panggilHalaman { api.daftar(q.ifBlank { null }, kategori, halaman, batas) }

    override suspend fun detail(id: Long) = panggil { api.detail(id) }

    override suspend fun hapus(id: Long) = panggilPesan { api.hapus(id) }
        .also { if (it is Hasil.Berhasil) _dihapus.tryEmit(id) }
}
