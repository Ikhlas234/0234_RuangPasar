package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.RiwayatDto
import com.ikhlas234.ruangpasar.data.repository.AiRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Koleksi - Riwayat AI (REQ-51)
class HistoryViewModel(private val ai: AiRepository) : DaftarKontenViewModel<RiwayatDto>(ai.dihapus) {

    private val _q = MutableStateFlow("")
    val q: StateFlow<String> = _q.asStateFlow()

    init {
        muatUlang()
        viewModelScope.launch { ai.berubah.collect { segarkan() } }
    }

    fun cari(v: String) {
        val sama = v.trim() == _q.value.trim()
        _q.value = v
        if (!sama) muatUlang(tunda = 300)
    }

    fun resetFilter() {
        _q.value = ""
        muatUlang()
    }

    override suspend fun ambil(halaman: Int) = ai.halaman(_q.value.trim(), halaman)
    override fun idDari(item: RiwayatDto) = item.id
    override fun pilihUnggulan(halamanPertama: List<RiwayatDto>): RiwayatDto? = null
}

// Judul dan catatan yang sedang diedit (REQ-53)
data class EditRiwayat(val judul: String, val catatan: String, val sedangProses: Boolean = false, val galat: Teks? = null) {
    val judulValid get() = judul.trim().length in 3..120
    val sah get() = judulValid && catatan.trim().length <= MAKS_CATATAN
}

data class DetailRiwayatState(
    val isi: RiwayatDto? = null,
    val memuat: Boolean = true,
    val tidakAda: Boolean = false,
    val edit: EditRiwayat? = null,
    val menghapus: Boolean = false,
    val selesaiDihapus: Teks? = null,
    val pesan: PesanAuth? = null,
)

// Detail Riwayat AI, rute ai_detail/{id} (REQ-52, REQ-53)
class AiDetailViewModel(private val id: Long, private val ai: AiRepository) : ViewModel() {

    private val _state = MutableStateFlow(DetailRiwayatState())
    val state: StateFlow<DetailRiwayatState> = _state.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.update { it.copy(memuat = true, pesan = null) }
        viewModelScope.launch {
            when (val hasil = ai.detail(id)) {
                is Hasil.Berhasil -> _state.update { it.copy(isi = hasil.data, memuat = false) }
                // 403 (milik pengguna lain) dan 404 sama-sama tidak menampilkan isi apa pun (REQ-54).
                is Hasil.Gagal if hasil.kode == 404 || hasil.kode == 403 -> _state.update { it.copy(memuat = false, tidakAda = true) }
                else -> _state.update { it.copy(memuat = false, pesan = PesanAuth(pesan(hasil), bisaCobaLagi = true)) }
            }
        }
    }

    fun mulaiEdit() = _state.update { s -> s.copy(edit = s.isi?.let { EditRiwayat(it.title, it.personalNote.orEmpty()) }) }
    fun isiJudul(v: String) = _state.update { it.copy(edit = it.edit?.copy(judul = v, galat = null)) }
    fun isiCatatan(v: String) = _state.update { it.copy(edit = it.edit?.copy(catatan = v, galat = null)) }
    fun batalEdit() = _state.update { if (it.edit?.sedangProses == true) it else it.copy(edit = null) }

    fun simpan() {
        val e = _state.value.edit ?: return
        if (e.sedangProses || !e.sah) return
        _state.update { it.copy(edit = e.copy(sedangProses = true, galat = null)) }
        viewModelScope.launch {
            when (val hasil = ai.ubah(id, e.judul, e.catatan)) {
                is Hasil.Berhasil -> _state.update { it.copy(isi = hasil.data, edit = null) }
                else -> _state.update { it.copy(edit = e.copy(sedangProses = false, galat = pesan(hasil))) }
            }
        }
    }

    fun hapus() {
        if (_state.value.menghapus) return
        _state.update { it.copy(menghapus = true) }
        viewModelScope.launch {
            when (val hasil = ai.hapus(id)) {
                is Hasil.Berhasil -> _state.update { it.copy(menghapus = false, selesaiDihapus = Teks.Isi(hasil.data)) }
                else -> _state.update { it.copy(menghapus = false, pesan = PesanAuth(pesan(hasil))) }
            }
        }
    }

    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }

    private fun pesan(hasil: Hasil<*>): Teks =
        if (hasil is Hasil.Gagal) Teks.Isi(hasil.pesan) else Teks.Sumber(R.string.galat_jaringan)
}
