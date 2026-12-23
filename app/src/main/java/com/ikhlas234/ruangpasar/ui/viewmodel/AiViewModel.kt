package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.RiwayatDto
import com.ikhlas234.ruangpasar.data.repository.AiRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.ModeAlya
import com.ikhlas234.ruangpasar.data.repository.NewsRepository
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Catatan pribadi yang sedang ditulis untuk sebuah jawaban
data class DrafCatatan(val riwayat: RiwayatDto, val isi: String, val sedangProses: Boolean = false, val galat: Teks? = null)

data class AiUiState(
    val konten: KunciKonten? = null,
    val judulKonten: String? = null,
    val input: String = "",
    val mode: ModeAlya = ModeAlya.TANYA,
    // Tanya jawab selama layar ini terbuka, terlama di atas
    val percakapan: List<RiwayatDto> = emptyList(),
    // Pertanyaan yang sedang menunggu jawaban atau yang gagal dijawab
    val menunggu: String? = null,
    val gagal: String? = null,
    val galat: Teks? = null,
    val catatan: DrafCatatan? = null,
) {
    // REQ-46: tombol Kirim nonaktif saat input di luar 5–500 karakter.
    val bisaKirim get() = menunggu == null && input.trim().length in 5..500
}

// Layar Alya AI (REQ-45, REQ-46, REQ-49)
class AiViewModel(
    konten: KunciKonten?,
    modeAwal: ModeAlya,
    promptRingkas: String,
    private val ai: AiRepository,
    private val news: NewsRepository,
    private val journals: JournalRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(
        // 'Ringkas dengan AI' dan 'TL;DR AI Ready': isian sudah siap, pengguna tinggal menekan Kirim.
        if (modeAwal == ModeAlya.RINGKAS && konten != null) AiUiState(konten, input = promptRingkas, mode = ModeAlya.RINGKAS)
        else AiUiState(konten)
    )
    val state: StateFlow<AiUiState> = _state.asStateFlow()
    private var modeTerakhir = ModeAlya.TANYA

    init {
        if (konten != null) viewModelScope.launch { muatKonteks(konten) }
    }

    private suspend fun muatKonteks(konten: KunciKonten) {
        val judul = when (konten.jenis) {
            JenisKonten.BERITA -> (news.detail(konten.id) as? Hasil.Berhasil)?.data?.title
            JenisKonten.JURNAL -> (journals.detail(konten.id) as? Hasil.Berhasil)?.data?.title
        }
        _state.update { it.copy(judulKonten = judul) }
    }

    // Teks yang diubah sendiri selalu dikirim sebagai pertanyaan biasa.
    fun ketik(v: String) = _state.update { it.copy(input = v, mode = if (v == it.input) it.mode else ModeAlya.TANYA) }

    fun pilihSaran(teks: String, mode: ModeAlya) = _state.update { it.copy(input = teks, mode = mode) }

    fun kirim() {
        val s = _state.value
        if (s.bisaKirim) tanya(s.input.trim(), s.mode)
    }

    fun cobaLagi() {
        val s = _state.value
        if (s.menunggu == null && s.gagal != null) tanya(s.gagal, modeTerakhir)
    }

    private fun tanya(pertanyaan: String, mode: ModeAlya) {
        modeTerakhir = mode
        _state.update { it.copy(input = "", mode = ModeAlya.TANYA, menunggu = pertanyaan, gagal = null, galat = null) }
        viewModelScope.launch {
            when (val hasil = ai.tanya(_state.value.konten, mode, pertanyaan)) {
                is Hasil.Berhasil -> _state.update { it.copy(menunggu = null, percakapan = it.percakapan + hasil.data) }
                else -> _state.update { it.copy(menunggu = null, gagal = pertanyaan, galat = pesan(hasil)) }
            }
        }
    }

    // ---------- 'Simpan Catatan' pada sebuah jawaban
    fun bukaCatatan(r: RiwayatDto) = _state.update { it.copy(catatan = DrafCatatan(r, r.personalNote.orEmpty())) }
    fun isiCatatan(v: String) = _state.update { it.copy(catatan = it.catatan?.copy(isi = v, galat = null)) }
    fun tutupCatatan() = _state.update { if (it.catatan?.sedangProses == true) it else it.copy(catatan = null) }

    fun simpanCatatan() {
        val c = _state.value.catatan ?: return
        if (c.sedangProses || c.isi.trim().length > MAKS_CATATAN) return
        _state.update { it.copy(catatan = c.copy(sedangProses = true, galat = null)) }
        viewModelScope.launch {
            when (val hasil = ai.ubah(c.riwayat.id, c.riwayat.title, c.isi)) {
                is Hasil.Berhasil -> _state.update { s ->
                    s.copy(catatan = null, percakapan = s.percakapan.map { if (it.id == hasil.data.id) hasil.data else it })
                }
                else -> _state.update { it.copy(catatan = c.copy(sedangProses = false, galat = pesan(hasil))) }
            }
        }
    }

    private fun pesan(hasil: Hasil<*>): Teks =
        if (hasil is Hasil.Gagal) Teks.Isi(hasil.pesan) else Teks.Sumber(R.string.galat_jaringan)
}
