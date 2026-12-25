package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.MAKS_RIWAYAT
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.data.repository.RealtimeRepository
import com.ikhlas234.ruangpasar.data.repository.UMUR_RIWAYAT
import com.ikhlas234.ruangpasar.data.repository.batasWaktu
import java.time.Instant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first

// Riwayat Notifikasi, rute notifications (REQ-69). Dihitung dari berita di server, jadi tetap terisi
// walaupun Alert Berita dimatikan.
class NotificationViewModel(private val news: NewsRepository, realtime: RealtimeRepository) :
    DaftarKontenViewModel<BeritaDto>(realtime.berita.yangDihapus()) {

    // Berita yang terbit setelah waktu ini berlabel 'Baru'. Nilainya tetap selama layar terbuka,
    // walaupun waktu terakhir dilihat yang tersimpan sudah diperbarui.
    private val _batasBaru = MutableStateFlow<Long?>(null)
    val batasBaru: StateFlow<Long?> = _batasBaru.asStateFlow()

    init {
        muatUlang()
    }

    override suspend fun ambil(halaman: Int): Hasil<Halaman<BeritaDto>> {
        if (_batasBaru.value == null) _batasBaru.value = news.notifikasiDilihat.first() ?: 0
        val mulai = System.currentTimeMillis()
        val hasil = news.daftar(untukmu = true, sejak = Instant.ofEpochMilli(mulai).minus(UMUR_RIWAYAT), batas = MAKS_RIWAYAT)
        return when (hasil) {
            is Hasil.Berhasil -> {
                // Titik hijau pada lonceng hilang karena waktu terakhir dilihat ikut maju.
                news.tandaiDilihat(batasWaktu(hasil.data, mulai))
                Hasil.Berhasil(Halaman(hasil.data, hasil.data.size))
            }
            is Hasil.Gagal -> hasil
            Hasil.TidakTerhubung -> Hasil.TidakTerhubung
        }
    }

    override fun idDari(item: BeritaDto) = item.idNews
    override fun pilihUnggulan(halamanPertama: List<BeritaDto>): BeritaDto? = null
}
