package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.data.remote.AiApi
import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.RiwayatDto
import com.ikhlas234.ruangpasar.data.remote.TanyaRequest
import com.ikhlas234.ruangpasar.data.remote.UbahRiwayatRequest
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.first

enum class ModeAlya { TANYA, RINGKAS }

interface AiRepository {
    // id riwayat yang dihapus, dan tanda bahwa riwayat bertambah atau berubah.
    val dihapus: SharedFlow<Long>
    val berubah: SharedFlow<Unit>

    suspend fun tanya(konten: KunciKonten?, mode: ModeAlya, pertanyaan: String): Hasil<RiwayatDto>
    suspend fun halaman(q: String, halaman: Int): Hasil<Halaman<RiwayatDto>>
    suspend fun detail(id: Long): Hasil<RiwayatDto>
    suspend fun ubah(id: Long, judul: String, catatan: String): Hasil<RiwayatDto>
    suspend fun hapus(id: Long): Hasil<String>
}

// SRS 3.5. Kunci Claude hanya ada di server; aplikasi cukup memanggil backend (REQ-47).
class AiRepositoryImpl(private val api: AiApi, private val sesi: SesiStore) : AiRepository {

    private val _dihapus = MutableSharedFlow<Long>(extraBufferCapacity = 8)
    override val dihapus = _dihapus.asSharedFlow()
    private val _berubah = MutableSharedFlow<Unit>(extraBufferCapacity = 8)
    override val berubah = _berubah.asSharedFlow()

    override suspend fun tanya(konten: KunciKonten?, mode: ModeAlya, pertanyaan: String): Hasil<RiwayatDto> {
        val gaya = sesi.gayaJawaban.first() // REQ-55
        return panggil {
            api.tanya(
                TanyaRequest(
                    newsId = konten?.id?.takeIf { konten.jenis == JenisKonten.BERITA },
                    journalId = konten?.id?.takeIf { konten.jenis == JenisKonten.JURNAL },
                    mode = mode.name,
                    userPrompt = pertanyaan.trim(),
                    style = gaya,
                )
            )
        }.also { if (it is Hasil.Berhasil) _berubah.tryEmit(Unit) }
    }

    override suspend fun halaman(q: String, halaman: Int) = panggilHalaman { api.daftar(q.ifBlank { null }, halaman) }

    override suspend fun detail(id: Long) = panggil { api.detail(id) }

    override suspend fun ubah(id: Long, judul: String, catatan: String) =
        panggil { api.ubah(id, UbahRiwayatRequest(judul.trim(), catatan.trim())) }
            .also { if (it is Hasil.Berhasil) _berubah.tryEmit(Unit) }

    override suspend fun hapus(id: Long) = panggilPesan { api.hapus(id) }
        .also { if (it is Hasil.Berhasil) _dihapus.tryEmit(id) }
}
