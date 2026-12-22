package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.JournalApi
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.remote.JurnalForm
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

interface JournalRepository {
    // id jurnal yang baru dihapus ADMIN, supaya daftar yang sedang terbuka ikut diperbarui.
    val dihapus: SharedFlow<Long>

    // Jurnal yang baru ditulis atau diedit ADMIN.
    val disimpan: SharedFlow<JurnalDto>

    suspend fun halaman(q: String = "", kategori: String? = null, halaman: Int = 1, batas: Int = 20): Hasil<Halaman<JurnalDto>>
    suspend fun detail(id: Long): Hasil<JurnalDto>

    // id null = jurnal baru (REQ-32), selain itu memperbarui (REQ-33)
    suspend fun simpan(id: Long?, form: JurnalForm): Hasil<JurnalDto>
    suspend fun hapus(id: Long): Hasil<String>
}

// SRS 3.3: jurnal selalu diambil dari REST API, sama seperti Berita (REQ-35).
class JournalRepositoryImpl(private val api: JournalApi, private val status: StatusBookmark) : JournalRepository {

    // REQ-44: status bookmark dari setiap jurnal yang dimuat dicatat ke status bersama.
    private fun catat(jurnal: List<JurnalDto>) =
        status.catat(jurnal.associate { KunciKonten(JenisKonten.JURNAL, it.idJournal) to it.bookmarkId })

    private val _dihapus = MutableSharedFlow<Long>(extraBufferCapacity = 8)
    override val dihapus = _dihapus.asSharedFlow()
    private val _disimpan = MutableSharedFlow<JurnalDto>(extraBufferCapacity = 8)
    override val disimpan = _disimpan.asSharedFlow()

    override suspend fun simpan(id: Long?, form: JurnalForm) = panggil { if (id == null) api.buat(form) else api.ubah(id, form) }
        .also { if (it is Hasil.Berhasil) { catat(listOf(it.data)); _disimpan.tryEmit(it.data) } }

    override suspend fun halaman(q: String, kategori: String?, halaman: Int, batas: Int) =
        panggilHalaman { api.daftar(q.ifBlank { null }, kategori, halaman, batas) }
            .also { if (it is Hasil.Berhasil) catat(it.data.isi) }

    override suspend fun detail(id: Long) = panggil { api.detail(id) }
        .also { if (it is Hasil.Berhasil) catat(listOf(it.data)) }

    override suspend fun hapus(id: Long) = panggilPesan { api.hapus(id) }
        .also { if (it is Hasil.Berhasil) _dihapus.tryEmit(id) }
}
