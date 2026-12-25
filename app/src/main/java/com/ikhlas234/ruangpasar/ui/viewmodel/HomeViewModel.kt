package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.repository.AuthRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.data.repository.UMUR_RIWAYAT
import com.ikhlas234.ruangpasar.data.repository.UrutanBerita
import com.ikhlas234.ruangpasar.util.KategoriBerita
import com.ikhlas234.ruangpasar.util.Teks
import java.time.Instant
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Pencarian, chip, dan urutan di Beranda. untukmu dan kategori tidak pernah aktif bersamaan.
data class SaringanBeranda(
    val q: String = "",
    val untukmu: Boolean = true,
    val kategori: KategoriBerita? = null,
    val urutan: UrutanBerita = UrutanBerita.TERBARU,
) {
    // Tanpa saringan apa pun, daftarnya sama dengan latest_news dari dashboard.
    val kosong get() = q.isBlank() && !untukmu && kategori == null && urutan == UrutanBerita.TERBARU
}

data class HomeUiState(
    val saringan: SaringanBeranda = SaringanBeranda(),
    val beritaHariIni: Int? = null,
    val jurnalHariIni: Int? = null,
    val berita: List<BeritaDto> = emptyList(),
    val adaBeritaBaru: Boolean = false,
    val memuat: Boolean = true,
    val menyegarkan: Boolean = false,
    val gagalMemuat: Boolean = false,
    val pesan: PesanAuth? = null,
)

// Beranda (SRS 3.2, REQ-14 sampai REQ-17, REQ-25, REQ-26)
class HomeViewModel(private val news: NewsRepository, auth: AuthRepository, profilDiubah: Flow<Unit>) : ViewModel() {

    val pengguna: StateFlow<PenggunaSesi?> =
        auth.pengguna.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _state = MutableStateFlow(HomeUiState())
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private var pekerjaan: Job? = null

    init {
        muat()
        viewModelScope.launch { merge(news.disimpan, profilDiubah).collect { segarkan() } }
        // REQ-69: titik hijau hilang begitu riwayat Notifikasi dibuka.
        viewModelScope.launch { news.notifikasiDilihat.drop(1).collect { _state.update { it.copy(adaBeritaBaru = false) } } }
        viewModelScope.launch {
            news.dihapus.collect { id -> _state.update { s -> s.copy(berita = s.berita.filterNot { it.idNews == id }) } }
        }
    }

    // Skenario Read & Search: request dikirim setelah berhenti mengetik 300 ms.
    fun cari(q: String) {
        val sama = q.trim() == _state.value.saringan.q.trim()
        _state.update { it.copy(saringan = it.saringan.copy(q = q)) }
        if (!sama) muat(tunda = 300)
    }

    // Menekan chip yang sedang aktif melepas saringannya.
    fun pilihUntukmu() = saring { it.copy(untukmu = !it.untukmu, kategori = null) }
    fun pilihKategori(k: KategoriBerita) =
        saring { it.copy(untukmu = false, kategori = if (it.kategori == k) null else k) }

    fun pilihUrutan(u: UrutanBerita) = saring { it.copy(urutan = u) }

    // REQ-25: tombol pada Empty State
    fun resetFilter() = saring { SaringanBeranda(untukmu = false) }

    fun segarkan() = muat(segarkan = true)
    fun cobaLagi() = muat()
    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }

    private fun saring(aksi: (SaringanBeranda) -> SaringanBeranda) {
        _state.update { it.copy(saringan = aksi(it.saringan)) }
        muat()
    }

    // Permintaan lama dibatalkan supaya hasilnya tidak menimpa hasil yang lebih baru.
    private fun muat(tunda: Long = 0, segarkan: Boolean = false) {
        pekerjaan?.cancel()
        pekerjaan = viewModelScope.launch {
            delay(tunda)
            _state.update { it.copy(memuat = !segarkan, menyegarkan = segarkan, gagalMemuat = false, pesan = null) }
            val s = _state.value.saringan
            val ringkasanTunda = async { news.dashboard() }
            val daftarTunda = async { if (s.kosong) null else ambilDaftar(s) }
            val baruTunda = async { adaBeritaBaru() }

            val ringkasan = ringkasanTunda.await()
            val daftar = daftarTunda.await() ?: when (ringkasan) {
                is Hasil.Berhasil -> Hasil.Berhasil(ringkasan.data.latestNews)
                is Hasil.Gagal -> ringkasan
                Hasil.TidakTerhubung -> Hasil.TidakTerhubung
            }
            val baru = baruTunda.await()
            _state.update {
                val r = (ringkasan as? Hasil.Berhasil)?.data
                it.copy(
                    beritaHariIni = r?.newsToday ?: it.beritaHariIni,
                    jurnalHariIni = r?.journalsToday ?: it.jurnalHariIni,
                    berita = (daftar as? Hasil.Berhasil)?.data ?: if (segarkan) it.berita else emptyList(),
                    adaBeritaBaru = baru ?: it.adaBeritaBaru,
                    memuat = false,
                    menyegarkan = false,
                    gagalMemuat = daftar !is Hasil.Berhasil,
                    pesan = pesanGagal(daftar) ?: pesanGagal(ringkasan),
                )
            }
        }
    }

    // REQ-16: bagian ini berisi 5 berita. Hasil pencarian ditampilkan sampai 20.
    private suspend fun ambilDaftar(s: SaringanBeranda) = news.daftar(
        q = s.q.trim(),
        kategori = s.kategori?.name,
        urutan = s.urutan,
        untukmu = s.untukmu,
        batas = if (s.q.isBlank()) 5 else 20,
    )

    // REQ-14, REQ-69: ada berita sesuai minat dalam 7 hari terakhir yang terbit setelah riwayat dilihat.
    private suspend fun adaBeritaBaru(): Boolean? {
        val batas = Instant.now().minus(UMUR_RIWAYAT)
        val dilihat = news.notifikasiDilihat.first()?.let(Instant::ofEpochMilli)
        val sejak = if (dilihat != null && dilihat > batas) dilihat else batas
        return (news.daftar(untukmu = true, sejak = sejak, batas = 1) as? Hasil.Berhasil)?.data?.isNotEmpty()
    }

    private fun pesanGagal(hasil: Hasil<*>): PesanAuth? = when (hasil) {
        is Hasil.Berhasil -> null
        // 401 berarti sesi berakhir; pesannya ditampilkan oleh alur sesi (REQ-11).
        is Hasil.Gagal -> if (hasil.kode == 401) null else PesanAuth(Teks.Isi(hasil.pesan), bisaCobaLagi = true)
        Hasil.TidakTerhubung -> PesanAuth(Teks.Sumber(R.string.galat_jaringan), bisaCobaLagi = true)
    }
}
