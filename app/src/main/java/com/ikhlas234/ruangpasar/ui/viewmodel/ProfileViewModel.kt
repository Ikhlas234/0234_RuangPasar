package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.remote.UserDto
import com.ikhlas234.ruangpasar.data.repository.AiRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.ProfileRepository
import com.ikhlas234.ruangpasar.util.KategoriBerita
import com.ikhlas234.ruangpasar.util.Teks
import com.ikhlas234.ruangpasar.util.ValidasiAkun
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// Tidak menampilkan pesan 401: sesi yang berakhir sudah ditangani alur REQ-11.
internal fun pesanGagal(hasil: Hasil<*>, cobaLagi: Boolean = true): PesanAuth? = when (hasil) {
    is Hasil.Berhasil -> null
    is Hasil.Gagal -> if (hasil.kode == 401) null else PesanAuth(Teks.Isi(hasil.pesan), bisaCobaLagi = cobaLagi && hasil.kode >= 500)
    Hasil.TidakTerhubung -> PesanAuth(Teks.Sumber(R.string.galat_jaringan), bisaCobaLagi = cobaLagi)
}

// Layar Profil (REQ-64, REQ-71)
class ProfileViewModel(private val profile: ProfileRepository, private val ai: AiRepository) : ViewModel() {

    val profil: StateFlow<UserDto?> = profile.profil.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // Nama dan email dari sesi tampil lebih dulu selama profil dimuat.
    val pengguna: StateFlow<PenggunaSesi?> = profile.pengguna.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val gayaJawaban: StateFlow<String?> = profile.gayaJawaban.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private val _jumlahAnalisis = MutableStateFlow<Int?>(null)
    val jumlahAnalisis: StateFlow<Int?> = _jumlahAnalisis.asStateFlow()
    private val _pesan = MutableStateFlow<PesanAuth?>(null)
    val pesan: StateFlow<PesanAuth?> = _pesan.asStateFlow()

    fun muat() {
        viewModelScope.launch { pesanGagal(profile.muat())?.let { _pesan.value = it } }
        // REQ-51: jumlah analisis diambil dari meta.total
        viewModelScope.launch { (ai.halaman("", 1) as? Hasil.Berhasil)?.let { _jumlahAnalisis.value = it.data.total } }
    }

    fun pilihGaya(gaya: String) {
        viewModelScope.launch { profile.aturGayaJawaban(gaya) }
    }

    fun pesanSudahTampil() {
        _pesan.value = null
    }
}

data class EditProfilState(
    val nama: String = "",
    val email: String = "",
    val minat: Set<KategoriBerita> = emptySet(),
    val memuat: Boolean = true,
    val menyimpan: Boolean = false,
    val galatNama: Teks? = null,
    val galatMinat: Teks? = null,
    val selesai: Boolean = false,
    val pesan: PesanAuth? = null,
)

// Edit Profil, rute edit_profile (REQ-65)
class EditProfileViewModel(private val profile: ProfileRepository) : ViewModel() {

    private val _state = MutableStateFlow(EditProfilState())
    val state: StateFlow<EditProfilState> = _state.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        _state.update { it.copy(memuat = true, pesan = null) }
        viewModelScope.launch {
            when (val hasil = profile.muat()) {
                is Hasil.Berhasil -> _state.value = EditProfilState(
                    nama = hasil.data.namaLengkap,
                    email = hasil.data.email,
                    minat = KategoriBerita.entries.filter { it.name in hasil.data.interests }.toSet(),
                    memuat = false,
                )
                else -> _state.update { it.copy(pesan = pesanGagal(hasil)) }
            }
        }
    }

    fun isiNama(v: String) = _state.update { it.copy(nama = v, galatNama = null) }
    fun pilihMinat(k: KategoriBerita) = _state.update { it.copy(minat = if (k in it.minat) it.minat - k else it.minat + k, galatMinat = null) }

    fun simpan() {
        val s = _state.value
        if (s.memuat || s.menyimpan) return
        val galatNama = Teks.Sumber(R.string.galat_nama).takeIf { !ValidasiAkun.namaValid(s.nama) }
        val galatMinat = Teks.Sumber(R.string.galat_minat).takeIf { s.minat.isEmpty() }
        if (galatNama != null || galatMinat != null) {
            _state.update { it.copy(galatNama = galatNama, galatMinat = galatMinat) }
            return
        }
        _state.update { it.copy(menyimpan = true, pesan = null) }
        viewModelScope.launch {
            when (val hasil = profile.ubah(s.nama, KategoriBerita.entries.filter { it in s.minat }.map { it.name })) {
                is Hasil.Berhasil -> _state.update { it.copy(menyimpan = false, selesai = true) }
                else -> {
                    val field = (hasil as? Hasil.Gagal)?.galat.orEmpty()
                    val nama = field["nama_lengkap"]?.let(Teks::Isi)
                    _state.update { it.copy(menyimpan = false, galatNama = nama, pesan = if (nama == null) pesanGagal(hasil, cobaLagi = false) else null) }
                }
            }
        }
    }

    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }
}

data class UbahSandi(
    val lama: String = "",
    val baru: String = "",
    val konfirmasi: String = "",
    val galatLama: Teks? = null,
    val galatBaru: Teks? = null,
    val galatKonfirmasi: Teks? = null,
    val galat: Teks? = null,
    val sedangProses: Boolean = false,
)

data class HapusAkun(val kataSandi: String = "", val galat: Teks? = null, val sedangProses: Boolean = false)

data class KeamananState(
    val ubahSandi: UbahSandi? = null,
    val hapusAkun: HapusAkun? = null,
    val akunTerhapus: Boolean = false,
    val pesan: PesanAuth? = null,
)

// Keamanan Akun, rute security (REQ-66, REQ-67, REQ-73)
class SecurityViewModel(private val profile: ProfileRepository) : ViewModel() {

    val profil: StateFlow<UserDto?> = profile.profil.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
    val kunciBiometrik: StateFlow<Boolean> = profile.kunciBiometrik.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), false)

    private val _state = MutableStateFlow(KeamananState())
    val state: StateFlow<KeamananState> = _state.asStateFlow()

    init {
        muat()
    }

    fun muat() {
        viewModelScope.launch { if (profile.profil.first() == null) _state.update { s -> s.copy(pesan = pesanGagal(profile.muat())) } }
    }

    // Dipanggil setelah pengguna membuktikan diri lewat BiometricPrompt.
    fun aturKunci(aktif: Boolean) {
        viewModelScope.launch { profile.aturKunciBiometrik(aktif) }
    }

    // ---------- Ubah Kata Sandi (REQ-66)
    fun bukaUbahSandi() = _state.update { it.copy(ubahSandi = UbahSandi()) }
    fun tutupUbahSandi() = _state.update { if (it.ubahSandi?.sedangProses == true) it else it.copy(ubahSandi = null) }
    fun isiSandi(aksi: (UbahSandi) -> UbahSandi) = _state.update { it.copy(ubahSandi = it.ubahSandi?.let(aksi)) }

    fun simpanSandi() {
        val u = _state.value.ubahSandi ?: return
        if (u.sedangProses) return
        val periksa = u.copy(
            galatLama = Teks.Sumber(R.string.galat_sandi_kosong).takeIf { u.lama.isEmpty() },
            galatBaru = Teks.Sumber(R.string.galat_sandi_aturan).takeIf { !ValidasiAkun.sandiValid(u.baru) },
            galatKonfirmasi = Teks.Sumber(R.string.galat_konfirmasi).takeIf { u.konfirmasi.isEmpty() || u.konfirmasi != u.baru },
            galat = null,
        )
        val sah = periksa.galatLama == null && periksa.galatBaru == null && periksa.galatKonfirmasi == null
        _state.update { it.copy(ubahSandi = periksa.copy(sedangProses = sah)) }
        if (!sah) return
        viewModelScope.launch {
            when (val hasil = profile.ubahSandi(u.lama, u.baru)) {
                is Hasil.Berhasil -> _state.update { it.copy(ubahSandi = null, pesan = PesanAuth(Teks.Sumber(R.string.sandi_diubah))) }
                // 401: kata sandi lama salah
                is Hasil.Gagal if hasil.kode == 401 -> isiSandi { it.copy(sedangProses = false, galatLama = Teks.Isi(hasil.pesan)) }
                is Hasil.Gagal -> isiSandi {
                    it.copy(sedangProses = false, galatBaru = hasil.galat["new_password"]?.let(Teks::Isi), galat = Teks.Isi(hasil.pesan).takeIf { "new_password" !in hasil.galat })
                }
                Hasil.TidakTerhubung -> isiSandi { it.copy(sedangProses = false, galat = Teks.Sumber(R.string.galat_jaringan)) }
            }
        }
    }

    // ---------- Hapus Akun (REQ-73)
    fun bukaHapusAkun() = _state.update { it.copy(hapusAkun = HapusAkun()) }
    fun tutupHapusAkun() = _state.update { if (it.hapusAkun?.sedangProses == true) it else it.copy(hapusAkun = null) }
    fun isiSandiHapus(v: String) = _state.update { it.copy(hapusAkun = it.hapusAkun?.copy(kataSandi = v, galat = null)) }

    fun hapusAkun() {
        val h = _state.value.hapusAkun ?: return
        if (h.sedangProses) return
        val pakaiSandi = profil.value?.authProvider != "GOOGLE"
        if (pakaiSandi && h.kataSandi.isEmpty()) {
            _state.update { it.copy(hapusAkun = h.copy(galat = Teks.Sumber(R.string.galat_sandi_kosong))) }
            return
        }
        _state.update { it.copy(hapusAkun = h.copy(sedangProses = true, galat = null)) }
        viewModelScope.launch {
            when (val hasil = profile.hapusAkun(h.kataSandi.takeIf { pakaiSandi })) {
                is Hasil.Berhasil -> _state.update { it.copy(hapusAkun = null, akunTerhapus = true) }
                is Hasil.Gagal -> _state.update { it.copy(hapusAkun = h.copy(galat = Teks.Isi(hasil.pesan))) }
                Hasil.TidakTerhubung -> _state.update { it.copy(hapusAkun = h.copy(galat = Teks.Sumber(R.string.galat_jaringan))) }
            }
        }
    }

    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }
}
