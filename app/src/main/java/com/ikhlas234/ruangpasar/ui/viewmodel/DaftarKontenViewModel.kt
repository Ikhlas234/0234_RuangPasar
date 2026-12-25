package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val UKURAN_HALAMAN = 20

data class DaftarUiState<T>(
    // Semua kartu yang sudah dimuat, dengan urutan dari server
    val semua: List<T> = emptyList(),
    val unggulan: T? = null,
    val total: Int = 0,
    val memuat: Boolean = true,
    val memuatLagi: Boolean = false,
    val menyegarkan: Boolean = false,
    val gagal: Boolean = false,
    val pesan: PesanAuth? = null,
) {
    // Kartu biasa, tanpa kartu unggulan
    val isi: List<T> = if (unggulan == null) semua else semua.filterNot { it == unggulan }
    val adaLagi get() = semua.size < total
}

// id dari event deleted (REQ-78)
fun Flow<Perubahan<*>>.yangDihapus(): Flow<Long> = filterIsInstance<Perubahan.Dihapus>().map { it.id }

// Daftar konten bertahap 20 item per halaman (REQ-18, REQ-29) dengan shimmer, pull-to-refresh,
// Empty State, dan Snackbar galat (REQ-25, REQ-35). Dipakai Jelajahi, Jurnal, Koleksi, Riwayat AI, dan Notifikasi.
abstract class DaftarKontenViewModel<T>(dihapus: Flow<Long>) : ViewModel() {

    private val _daftar = MutableStateFlow(DaftarUiState<T>())
    val daftar: StateFlow<DaftarUiState<T>> = _daftar.asStateFlow()

    private var pekerjaan: Job? = null

    protected abstract suspend fun ambil(halaman: Int): Hasil<Halaman<T>>
    protected abstract fun idDari(item: T): Long

    // Kartu unggulan diambil dari halaman pertama (is_featured terbaru), hanya saat tidak mencari.
    protected abstract fun pilihUnggulan(halamanPertama: List<T>): T?

    init {
        viewModelScope.launch {
            dihapus.collect { id ->
                _daftar.update { s ->
                    val sisa = s.semua.filterNot { idDari(it) == id }
                    if (sisa.size == s.semua.size) s else s.dengan(sisa, s.total - 1)
                }
            }
        }
    }

    private fun DaftarUiState<T>.dengan(semua: List<T>, total: Int) =
        copy(semua = semua, total = total, unggulan = pilihUnggulan(semua.take(UKURAN_HALAMAN)))

    // tunda: debounce 300 ms saat mengetik (3.2.2)
    protected fun muatUlang(tunda: Long = 0, segarkan: Boolean = false) {
        pekerjaan?.cancel()
        pekerjaan = viewModelScope.launch {
            delay(tunda)
            _daftar.update { it.copy(memuat = !segarkan, menyegarkan = segarkan, memuatLagi = false, gagal = false, pesan = null) }
            when (val hasil = ambil(1)) {
                is Hasil.Berhasil -> _daftar.value = DaftarUiState<T>(memuat = false).dengan(hasil.data.isi, hasil.data.total)
                else -> _daftar.update {
                    (if (segarkan) it else it.dengan(emptyList(), 0))
                        .copy(memuat = false, menyegarkan = false, gagal = true, pesan = pesanGagal(hasil))
                }
            }
        }
    }

    // Dipanggil saat kartu terakhir terlihat (infinite scroll). Nomor halaman dihitung dari jumlah kartu, karena
    // kartu bisa bertambah atau berkurang lewat event. Kartu yang sudah ada di daftar tidak dimasukkan dua kali.
    fun muatLagi() {
        val s = _daftar.value
        if (s.memuat || s.memuatLagi || s.menyegarkan || !s.adaLagi) return
        pekerjaan?.cancel()
        _daftar.update { it.copy(memuatLagi = true) }
        pekerjaan = viewModelScope.launch {
            when (val hasil = ambil(s.semua.size / UKURAN_HALAMAN + 1)) {
                is Hasil.Berhasil -> _daftar.update {
                    it.dengan((it.semua + hasil.data.isi).distinctBy(::idDari), hasil.data.total).copy(memuatLagi = false)
                }
                else -> _daftar.update { it.copy(memuatLagi = false, pesan = pesanGagal(hasil)) }
            }
        }
    }

    // REQ-79: memuat ulang semua halaman yang sudah terbuka lewat REST API, tanpa shimmer dan tanpa pesan galat.
    protected fun muatDiam() {
        val s = _daftar.value
        if (s.memuat || s.memuatLagi || s.menyegarkan) return
        pekerjaan?.cancel()
        pekerjaan = viewModelScope.launch {
            var semua = emptyList<T>()
            var total = 0
            for (halaman in 1..maxOf(1, (s.semua.size + UKURAN_HALAMAN - 1) / UKURAN_HALAMAN)) {
                val hasil = ambil(halaman) as? Hasil.Berhasil ?: return@launch
                semua = (semua + hasil.data.isi).distinctBy(::idDari)
                total = hasil.data.total
            }
            _daftar.update { it.dengan(semua, total).copy(gagal = false, pesan = null) }
        }
    }

    // REQ-78: konten baru ditambahkan di urutan teratas bila sesuai filter aktif, dan konten yang disunting
    // mengganti isi kartunya. Kartu yang tidak lagi sesuai filter (misalnya kategorinya diubah) dibuang.
    protected fun pasang(p: Perubahan.Disimpan<T>) {
        val s = _daftar.value
        if (s.memuat) return // hasil yang sedang dimuat sudah berisi perubahan ini
        val lama = s.semua.find { idDari(it) == p.id }
        val isi = if (lama == null) p.isi else gabung(lama, p.isi)
        when {
            lama != null && cocok(isi, baru = false) -> _daftar.value = s.dengan(s.semua.map { if (it === lama) isi else it }, s.total)
            lama != null -> _daftar.value = s.dengan(s.semua - lama, s.total - 1)
            !p.baru || !cocok(isi, baru = true) -> Unit
            terbaruDiAtas -> _daftar.value = s.dengan(listOf(isi) + s.semua, s.total + 1)
            else -> muatDiam() // urutan lain: letaknya ditentukan server
        }
    }

    protected open fun gabung(lama: T, baru: T): T = baru
    protected open fun cocok(item: T, baru: Boolean): Boolean = true
    protected open val terbaruDiAtas: Boolean get() = true

    fun segarkan() = muatUlang(segarkan = true)

    fun cobaLagi() = if (_daftar.value.gagal) muatUlang(segarkan = _daftar.value.semua.isNotEmpty()) else muatLagi()

    fun pesanSudahTampil() = _daftar.update { it.copy(pesan = null) }

    private fun pesanGagal(hasil: Hasil<*>): PesanAuth? = when (hasil) {
        is Hasil.Berhasil -> null
        is Hasil.Gagal -> if (hasil.kode == 401) null else PesanAuth(Teks.Isi(hasil.pesan), bisaCobaLagi = true)
        Hasil.TidakTerhubung -> PesanAuth(Teks.Sumber(R.string.galat_jaringan), bisaCobaLagi = true)
    }
}

// Pencarian yang sama dengan di server: judul, ringkasan, atau isi (REQ-19, REQ-30).
fun cocokKata(q: String, vararg teks: String?): Boolean = teks.any { it?.contains(q.trim(), ignoreCase = true) == true }
