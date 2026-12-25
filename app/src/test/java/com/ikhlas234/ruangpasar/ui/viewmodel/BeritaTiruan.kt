package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.BeritaForm
import com.ikhlas234.ruangpasar.data.remote.DashboardDto
import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.data.repository.UrutanBerita
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import java.time.Instant

fun berita(id: Long, kategori: String = "SAHAM_IDX", judul: String = "Berita $id", unggulan: Boolean = false, terbit: String = "2026-12-25T00:00:${"%02d".format(id % 60)}Z") =
    BeritaDto(id, judul, kategori, "Tag", "Ringkasan $id", null, 2, unggulan, terbit)

// Pengganti server berita: menyaring kategori, urut terbaru, dan mencatat permintaan.
class BeritaTiruan(var semua: List<BeritaDto> = emptyList(), private val minat: Set<String> = setOf("SAHAM_IDX")) : NewsRepository {
    var jaringanMati = false
    val permintaan = mutableListOf<String>()
    override val notifikasiDilihat = MutableStateFlow<Long?>(null)
    override suspend fun tandaiDilihat(waktu: Long) { notifikasiDilihat.value = waktu }
    override suspend fun periksaBeritaBaru() = emptyList<BeritaDto>()
    override val perubahan = MutableSharedFlow<Perubahan<BeritaDto>>(extraBufferCapacity = 8)

    private fun cocok(kategori: String?, untukmu: Boolean, sejak: Instant?) = semua
        .filter { (kategori == null || it.category == kategori) && (!untukmu || it.category in minat) && (sejak == null || Instant.parse(it.createdAt) > sejak) }
        .sortedByDescending { it.createdAt }

    private fun <T> jawab(nama: String, isi: () -> T): Hasil<T> {
        permintaan += nama
        return if (jaringanMati) Hasil.TidakTerhubung else Hasil.Berhasil(isi())
    }

    override suspend fun dashboard() = jawab("dashboard") { DashboardDto(semua.size, 0, cocok(null, false, null).take(5)) }
    override suspend fun daftar(q: String, kategori: String?, urutan: UrutanBerita, untukmu: Boolean, sejak: Instant?, batas: Int) =
        jawab("daftar") { cocok(kategori, untukmu, sejak).take(batas) }
    override suspend fun halaman(q: String, kategori: String?, urutan: UrutanBerita, halaman: Int, batas: Int) =
        jawab("halaman $halaman") { cocok(kategori, false, null).let { d -> if (urutan == UrutanBerita.TERLAMA) d.reversed() else d }.let { Halaman(it.drop((halaman - 1) * batas).take(batas), it.size) } }
    override suspend fun detail(id: Long): Hasil<BeritaDto> =
        if (jaringanMati) Hasil.TidakTerhubung else semua.find { it.idNews == id }?.let { Hasil.Berhasil(it) } ?: Hasil.Gagal(404, "Berita tidak ditemukan")
    override suspend fun simpan(id: Long?, form: BeritaForm): Hasil<BeritaDto> = Hasil.TidakTerhubung
    override suspend fun hapus(id: Long): Hasil<String> = Hasil.Berhasil("Berita berhasil dihapus").also { perubahan.tryEmit(Perubahan.Dihapus(id)) }
}
