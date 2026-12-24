package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.FileLokal
import com.ikhlas234.ruangpasar.data.repository.HasilEkspor
import com.ikhlas234.ruangpasar.data.repository.HasilGanti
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
    // File yang baru dibuat, untuk aksi 'Buka' pada Snackbar (3.6.2)
    val fileBaru: String? = null,
) {
    val namaValid get() = NamaFile.valid(nama)
}

data class GantiNama(val file: FileLokal, val nama: String, val sedangProses: Boolean = false, val galat: Teks? = null) {
    val valid get() = NamaFile.valid(nama)
}

data class FileUiState(
    val semua: List<FileLokal> = emptyList(),
    val memuat: Boolean = true,
    val q: String = "",
    val ganti: GantiNama? = null,
    val akanDihapus: FileLokal? = null,
    val pesan: PesanAuth? = null,
) {
    // REQ-60: pencarian nama tanpa membedakan huruf besar dan kecil, langsung saat mengetik
    val tampil get() = semua.filter { it.nama.contains(q.trim(), ignoreCase = true) }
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
                is HasilEkspor.Berhasil -> {
                    _ekspor.value = EksporUiState(
                        pesan = PesanAuth(Teks.Sumber(R.string.ekspor_tersimpan, teks = hasil.nama), aksi = R.string.buka),
                        fileBaru = hasil.nama,
                    )
                    muat()
                }
                HasilEkspor.RuangPenuh -> _ekspor.update { it.copy(sedangProses = false, galat = Teks.Sumber(R.string.galat_ruang)) }
                HasilEkspor.Gagal -> _ekspor.update { it.copy(sedangProses = false, galat = Teks.Sumber(R.string.galat_ekspor)) }
            }
        }
    }

    fun pesanSudahTampil() = _ekspor.update { it.copy(pesan = null) }

    // ---------- Sub-tab File Lokal (REQ-60, REQ-62)
    private val _daftar = MutableStateFlow(FileUiState())
    val daftar: StateFlow<FileUiState> = _daftar.asStateFlow()

    fun muat() {
        viewModelScope.launch {
            val semua = file.daftar()
            _daftar.update { it.copy(semua = semua, memuat = false) }
        }
    }

    fun cari(v: String) = _daftar.update { it.copy(q = v) }

    fun mulaiGanti(f: FileLokal) = _daftar.update { it.copy(ganti = GantiNama(f, f.nama.substringBeforeLast('.'))) }
    fun isiNamaBaru(v: String) = _daftar.update { it.copy(ganti = it.ganti?.copy(nama = v, galat = null)) }
    fun batalGanti() = _daftar.update { it.copy(ganti = null) }

    fun gantiNama() {
        val g = _daftar.value.ganti ?: return
        if (g.sedangProses || !g.valid) return
        _daftar.update { it.copy(ganti = g.copy(sedangProses = true, galat = null)) }
        viewModelScope.launch {
            val galat = when (file.gantiNama(g.file.nama, g.nama)) {
                is HasilGanti.Berhasil -> null
                HasilGanti.SudahDipakai -> R.string.galat_nama_dipakai
                HasilGanti.Gagal -> R.string.galat_ganti_nama
            }
            _daftar.update { it.copy(ganti = if (galat == null) null else g.copy(galat = Teks.Sumber(galat))) }
            muat()
        }
    }

    fun mintaHapus(f: FileLokal?) = _daftar.update { it.copy(akanDihapus = f) }

    fun hapus() {
        val f = _daftar.value.akanDihapus ?: return
        _daftar.update { it.copy(akanDihapus = null) }
        viewModelScope.launch {
            val pesan = if (file.hapus(f.nama)) R.string.file_dihapus else R.string.galat_hapus_file
            _daftar.update { it.copy(pesan = PesanAuth(Teks.Sumber(pesan))) }
            muat()
        }
    }

    fun pesanDaftarSudahTampil() = _daftar.update { it.copy(pesan = null) }
}
