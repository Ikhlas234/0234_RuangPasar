package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.HasilEkspor
import com.ikhlas234.ruangpasar.data.repository.LocalFileRepository
import com.ikhlas234.ruangpasar.util.DokumenEkspor
import com.ikhlas234.ruangpasar.util.FormatEkspor
import com.ikhlas234.ruangpasar.util.NamaFile
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EksporUiState(
    // Terisi = dialog ekspor terbuka
    val dokumen: DokumenEkspor? = null,
    val nama: String = "",
    val format: FormatEkspor = FormatEkspor.PDF,
    val sedangProses: Boolean = false,
    val galat: Teks? = null,
    val pesan: PesanAuth? = null,
) {
    val namaValid get() = NamaFile.valid(nama)
}

// Ekspor ke file lokal (REQ-56 sampai REQ-59, REQ-63), dipakai dari Alya AI, Detail Riwayat, dan Koleksi.
class FileViewModel(private val file: LocalFileRepository) : ViewModel() {

    private val _ekspor = MutableStateFlow(EksporUiState())
    val ekspor: StateFlow<EksporUiState> = _ekspor.asStateFlow()

    fun mintaEkspor(d: DokumenEkspor) {
        _ekspor.value = EksporUiState(dokumen = d, nama = NamaFile.bawaan(d.judul))
    }

    fun isiNama(v: String) = _ekspor.update { it.copy(nama = v, galat = null) }
    fun pilihFormat(f: FormatEkspor) = _ekspor.update { it.copy(format = f) }

    fun batal() {
        if (!_ekspor.value.sedangProses) _ekspor.value = EksporUiState()
    }

    fun jalankan() {
        val s = _ekspor.value
        val dokumen = s.dokumen ?: return
        if (s.sedangProses || !s.namaValid) return
        _ekspor.update { it.copy(sedangProses = true, galat = null) }
        viewModelScope.launch {
            when (val hasil = file.ekspor(dokumen, s.nama, s.format)) {
                is HasilEkspor.Berhasil -> _ekspor.value = EksporUiState(pesan = PesanAuth(Teks.Sumber(R.string.ekspor_tersimpan, teks = hasil.nama)))
                HasilEkspor.RuangPenuh -> _ekspor.update { it.copy(sedangProses = false, galat = Teks.Sumber(R.string.galat_ruang)) }
                HasilEkspor.Gagal -> _ekspor.update { it.copy(sedangProses = false, galat = Teks.Sumber(R.string.galat_ekspor)) }
            }
        }
    }

    fun pesanSudahTampil() = _ekspor.update { it.copy(pesan = null) }
}
