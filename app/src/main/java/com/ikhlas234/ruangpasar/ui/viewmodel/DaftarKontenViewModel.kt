package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DaftarUiState<T>(
    val unggulan: T? = null,
    val isi: List<T> = emptyList(),
    val total: Int = 0,
    val halaman: Int = 0,
    val memuat: Boolean = true,
    val memuatLagi: Boolean = false,
    val menyegarkan: Boolean = false,
    val gagal: Boolean = false,
    val pesan: PesanAuth? = null,
) {
    val adaLagi get() = isi.size + (if (unggulan != null) 1 else 0) < total
}

// Daftar konten bertahap 20 item per halaman (REQ-18, REQ-29) dengan shimmer, pull-to-refresh,
// Empty State, dan Snackbar galat (REQ-25, REQ-35). Dipakai Jelajahi dan Jurnal.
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
                    if ((s.isi + listOfNotNull(s.unggulan)).none { idDari(it) == id }) return@update s
                    s.copy(
                        unggulan = s.unggulan?.takeIf { idDari(it) != id },
                        isi = s.isi.filterNot { idDari(it) == id },
                        total = s.total - 1,
                    )
                }
            }
        }
    }

    // tunda: debounce 300 ms saat mengetik (3.2.2)
    protected fun muatUlang(tunda: Long = 0, segarkan: Boolean = false) {
        pekerjaan?.cancel()
        pekerjaan = viewModelScope.launch {
            delay(tunda)
            _daftar.update { it.copy(memuat = !segarkan, menyegarkan = segarkan, gagal = false, pesan = null) }
            when (val hasil = ambil(1)) {
                is Hasil.Berhasil -> {
                    val unggulan = pilihUnggulan(hasil.data.isi)
                    _daftar.value = DaftarUiState(
                        unggulan = unggulan,
                        isi = hasil.data.isi.filterNot { it == unggulan },
                        total = hasil.data.total,
                        halaman = 1,
                        memuat = false,
                    )
                }
                else -> _daftar.update {
                    it.copy(
                        isi = if (segarkan) it.isi else emptyList(),
                        unggulan = if (segarkan) it.unggulan else null,
                        memuat = false,
                        menyegarkan = false,
                        gagal = true,
                        pesan = pesanGagal(hasil),
                    )
                }
            }
        }
    }

    // Dipanggil saat kartu terakhir terlihat (infinite scroll).
    fun muatLagi() {
        val s = _daftar.value
        if (s.memuat || s.memuatLagi || s.menyegarkan || !s.adaLagi) return
        _daftar.update { it.copy(memuatLagi = true) }
        pekerjaan = viewModelScope.launch {
            when (val hasil = ambil(s.halaman + 1)) {
                is Hasil.Berhasil -> _daftar.update { lama ->
                    val ada = (lama.isi + listOfNotNull(lama.unggulan)).map(::idDari).toSet()
                    lama.copy(
                        isi = lama.isi + hasil.data.isi.filterNot { idDari(it) in ada },
                        total = hasil.data.total,
                        halaman = s.halaman + 1,
                        memuatLagi = false,
                    )
                }
                else -> _daftar.update { it.copy(memuatLagi = false, pesan = pesanGagal(hasil)) }
            }
        }
    }

    fun segarkan() = muatUlang(segarkan = true)

    fun cobaLagi() = if (_daftar.value.halaman == 0) muatUlang() else muatLagi()

    fun pesanSudahTampil() = _daftar.update { it.copy(pesan = null) }

    private fun pesanGagal(hasil: Hasil<*>): PesanAuth? = when (hasil) {
        is Hasil.Berhasil -> null
        is Hasil.Gagal -> if (hasil.kode == 401) null else PesanAuth(Teks.Isi(hasil.pesan), bisaCobaLagi = true)
        Hasil.TidakTerhubung -> PesanAuth(Teks.Sumber(R.string.galat_jaringan), bisaCobaLagi = true)
    }
}
