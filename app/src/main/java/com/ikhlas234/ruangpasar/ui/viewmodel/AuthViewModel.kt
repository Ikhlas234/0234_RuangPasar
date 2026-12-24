package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.local.AkunTersimpan
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.repository.AuthRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.SesiAwal
import com.ikhlas234.ruangpasar.util.KategoriBerita
import com.ikhlas234.ruangpasar.util.Teks
import com.ikhlas234.ruangpasar.util.ValidasiAkun
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class FieldAkun { LOGIN_EMAIL, LOGIN_SANDI, NAMA, EMAIL, SANDI, KONFIRMASI, SETUJU, MINAT }

// LOGIN_BERSIH = Login dengan back stack dibersihkan (REQ-11, REQ-12)
enum class TujuanAuth { LOGIN, LOGIN_BERSIH, REGISTER, PILIH_MINAT, BERANDA }

// aksi = label tombol Snackbar selain 'Coba Lagi'
data class PesanAuth(val teks: Teks, val bisaCobaLagi: Boolean = false, @StringRes val aksi: Int? = null)

data class AuthUiState(
    val loginEmail: String = "",
    val loginSandi: String = "",
    val nama: String = "",
    val email: String = "",
    val sandi: String = "",
    val konfirmasi: String = "",
    val setuju: Boolean = false,
    val minat: Set<KategoriBerita> = emptySet(),
    // Terisi bila Pilih Minat dibuka oleh pengguna Google baru (REQ-8), bukan dari Daftar Akun.
    val namaGoogleBaru: String? = null,
    val galat: Map<FieldAkun, Teks> = emptyMap(),
    val sedangProses: Boolean = false,
    // Splash sedang memeriksa refresh token tersimpan (REQ-1).
    val memeriksaSesi: Boolean = false,
    val pesan: PesanAuth? = null,
    val tujuan: TujuanAuth? = null,
)

// Alur autentikasi (SRS 3.1): Splash, Login, Daftar Akun 1/2, dan Pilih Minat 2/2 berbagi satu ViewModel
// karena registrasi dua langkah memakai data yang sama.
class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(AuthUiState(memeriksaSesi = true))
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    val akunTersimpan: StateFlow<AkunTersimpan?> =
        repo.akunTersimpan.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    // REQ-13, REQ-21, REQ-34: elemen khusus ADMIN dirender dari role sesi.
    val pengguna: StateFlow<PenggunaSesi?> =
        repo.pengguna.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    private var aksiTerakhir: (() -> Unit)? = null

    init {
        viewModelScope.launch {
            repo.sesiBerakhir.collect {
                _state.value = AuthUiState(
                    pesan = PesanAuth(teks(R.string.sesi_berakhir)),
                    tujuan = TujuanAuth.LOGIN_BERSIH,
                )
            }
        }
        periksaSesi()
    }

    // ---------- Sesi tersimpan (REQ-1) dan Logout (REQ-12)
    private fun periksaSesi() {
        aksiTerakhir = ::periksaSesi
        _state.update { it.copy(memeriksaSesi = true, pesan = null) }
        viewModelScope.launch {
            when (val sesi = repo.periksaSesi()) {
                is SesiAwal.Lanjut -> _state.value =
                    if (sesi.pengguna.perluMinat) {
                        AuthUiState(namaGoogleBaru = sesi.pengguna.nama, tujuan = TujuanAuth.PILIH_MINAT)
                    } else {
                        AuthUiState(tujuan = TujuanAuth.BERANDA)
                    }
                SesiAwal.TidakAda -> _state.update { it.copy(memeriksaSesi = false) }
                SesiAwal.Berakhir -> Unit // pesan dan pindah layar lewat sesiBerakhir
                SesiAwal.TidakTerhubung -> _state.update {
                    it.copy(memeriksaSesi = false, pesan = PesanAuth(teks(R.string.galat_jaringan), bisaCobaLagi = true))
                }
            }
        }
    }

    fun keluar(): Unit = jalankan(::keluar) {
        repo.keluar()
        _state.value = AuthUiState(tujuan = TujuanAuth.LOGIN_BERSIH)
    }

    // ---------- Isian form. Galat sebuah field hilang begitu isinya diubah.
    fun isiLoginEmail(v: String) = ubah(FieldAkun.LOGIN_EMAIL) { it.copy(loginEmail = v) }
    fun isiLoginSandi(v: String) = ubah(FieldAkun.LOGIN_SANDI) { it.copy(loginSandi = v) }
    fun isiNama(v: String) = ubah(FieldAkun.NAMA) { it.copy(nama = v) }
    fun isiEmail(v: String) = ubah(FieldAkun.EMAIL) { it.copy(email = v) }
    fun isiSandi(v: String) = ubah(FieldAkun.SANDI, FieldAkun.KONFIRMASI) { it.copy(sandi = v) }
    fun isiKonfirmasi(v: String) = ubah(FieldAkun.KONFIRMASI) { it.copy(konfirmasi = v) }
    fun isiSetuju(v: Boolean) = ubah(FieldAkun.SETUJU) { it.copy(setuju = v) }
    fun pilihMinat(k: KategoriBerita) = ubah(FieldAkun.MINAT) {
        it.copy(minat = if (k in it.minat) it.minat - k else it.minat + k)
    }

    private fun ubah(vararg field: FieldAkun, aksi: (AuthUiState) -> AuthUiState) =
        _state.update { aksi(it).copy(galat = it.galat - field.toSet()) }

    // REQ-73: data di perangkat sudah dihapus oleh ProfileRepository.
    fun akunDihapus() {
        _state.value = AuthUiState(pesan = PesanAuth(teks(R.string.akun_dihapus)), tujuan = TujuanAuth.LOGIN_BERSIH)
    }

    // ---------- Login email (REQ-5, REQ-9)
    fun login() {
        val s = _state.value
        val galat = buildMap {
            if (!ValidasiAkun.emailValid(s.loginEmail)) put(FieldAkun.LOGIN_EMAIL, teks(R.string.galat_email))
            if (s.loginSandi.isEmpty()) put(FieldAkun.LOGIN_SANDI, teks(R.string.galat_sandi_kosong))
        }
        if (tampilkanGalat(galat)) return
        jalankan(::login) {
            when (val hasil = repo.login(s.loginEmail.trim(), s.loginSandi)) {
                is Hasil.Berhasil -> masuk()
                // 401: pesan umum yang tidak membedakan email atau kata sandi (REQ-5).
                is Hasil.Gagal if hasil.kode == 401 -> gagalField(FieldAkun.LOGIN_SANDI to Teks.Isi(hasil.pesan))
                else -> gagal(hasil, mapOf("email" to FieldAkun.LOGIN_EMAIL, "password" to FieldAkun.LOGIN_SANDI))
            }
        }
    }

    // ---------- Google (REQ-8)
    fun mulaiGoogle(): Boolean {
        if (_state.value.sedangProses) return false
        _state.update { it.copy(sedangProses = true, pesan = null) }
        return true
    }

    fun gagalGoogle(pesan: Teks) = _state.update { it.copy(sedangProses = false, pesan = PesanAuth(pesan)) }

    fun masukDenganGoogle(idToken: String) {
        _state.update { it.copy(sedangProses = false) }
        jalankan({ masukDenganGoogle(idToken) }) {
            when (val hasil = repo.loginGoogle(idToken)) {
                is Hasil.Berhasil -> {
                    val user = hasil.data.user
                    // Pengguna baru ke Pilih Minat. Minat kosong berarti pendaftaran Google sebelumnya
                    // belum selesai, jadi diarahkan ke layar yang sama.
                    if (hasil.data.isNew || user.interests.isEmpty()) {
                        _state.value = AuthUiState(namaGoogleBaru = user.namaLengkap, tujuan = TujuanAuth.PILIH_MINAT)
                    } else {
                        masuk()
                    }
                }
                else -> gagal(hasil)
            }
        }
    }

    // ---------- Daftar Akun langkah 1 (REQ-2): diperiksa sebelum request dikirim.
    fun lanjutKeMinat() {
        val s = _state.value
        val galat = buildMap {
            if (!ValidasiAkun.namaValid(s.nama)) put(FieldAkun.NAMA, teks(R.string.galat_nama))
            if (!ValidasiAkun.emailValid(s.email)) put(FieldAkun.EMAIL, teks(R.string.galat_email))
            if (!ValidasiAkun.sandiValid(s.sandi)) put(FieldAkun.SANDI, teks(R.string.galat_sandi_aturan))
            if (s.konfirmasi.isEmpty() || s.konfirmasi != s.sandi) put(FieldAkun.KONFIRMASI, teks(R.string.galat_konfirmasi))
            if (!s.setuju) put(FieldAkun.SETUJU, teks(R.string.galat_setuju))
        }
        if (tampilkanGalat(galat)) return
        _state.update { it.copy(namaGoogleBaru = null, tujuan = TujuanAuth.PILIH_MINAT) }
    }

    // ---------- Pilih Minat langkah 2 (REQ-3, REQ-4)
    fun daftarSekarang() {
        val s = _state.value
        if (s.minat.isEmpty()) {
            tampilkanGalat(mapOf(FieldAkun.MINAT to teks(R.string.galat_minat)))
            return
        }
        val minat = KategoriBerita.entries.filter { it in s.minat }.map { it.name }
        jalankan(::daftarSekarang) {
            if (s.namaGoogleBaru != null) {
                when (val hasil = repo.simpanMinat(s.namaGoogleBaru, minat)) {
                    is Hasil.Berhasil -> _state.value = AuthUiState(tujuan = TujuanAuth.BERANDA)
                    else -> gagal(hasil)
                }
                return@jalankan
            }
            when (val hasil = repo.register(s.nama.trim(), s.email.trim(), s.sandi, minat)) {
                // SRS 3.1.2: Snackbar sukses, lalu Login dengan email terisi.
                is Hasil.Berhasil -> _state.value = AuthUiState(
                    loginEmail = hasil.data.email,
                    pesan = PesanAuth(teks(R.string.daftar_berhasil)),
                    tujuan = TujuanAuth.LOGIN,
                )
                is Hasil.Gagal -> {
                    val perField = galatDariServer(hasil, FIELD_DAFTAR).toMutableMap()
                    if (hasil.kode == 409) perField[FieldAkun.EMAIL] = Teks.Isi(hasil.pesan)
                    if (perField.keys.any { it != FieldAkun.MINAT }) {
                        // Field yang salah ada di langkah 1, jadi pengguna dikembalikan ke sana.
                        _state.update { it.copy(sedangProses = false, galat = perField, tujuan = TujuanAuth.REGISTER) }
                    } else {
                        gagal(hasil, FIELD_DAFTAR)
                    }
                }
                Hasil.TidakTerhubung -> gagal(hasil)
            }
        }
    }

    // ---------- Kejadian layar
    fun tujuanDicapai() = _state.update { it.copy(tujuan = null) }
    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }
    fun cobaLagi() { aksiTerakhir?.invoke() }

    // Meninggalkan form: kata sandi dan galat tidak dibawa ke layar lain.
    fun tinggalkanForm() = _state.update { AuthUiState(pesan = it.pesan, loginEmail = it.loginEmail) }

    private fun masuk() {
        _state.value = AuthUiState(
            pesan = PesanAuth(teks(R.string.masuk_berhasil)),
            tujuan = TujuanAuth.BERANDA,
        )
    }

    private fun jalankan(ulang: () -> Unit, blok: suspend () -> Unit) {
        if (_state.value.sedangProses) return
        aksiTerakhir = ulang
        _state.update { it.copy(sedangProses = true, galat = emptyMap(), pesan = null) }
        viewModelScope.launch { blok() }
    }

    private fun gagal(hasil: Hasil<*>, field: Map<String, FieldAkun> = emptyMap()) {
        val perField = (hasil as? Hasil.Gagal)?.let { galatDariServer(it, field) }.orEmpty()
        val pesan = when {
            perField.isNotEmpty() -> null
            hasil is Hasil.Gagal -> PesanAuth(Teks.Isi(hasil.pesan))
            else -> PesanAuth(teks(R.string.galat_jaringan), bisaCobaLagi = true)
        }
        _state.update { it.copy(sedangProses = false, galat = perField, pesan = pesan) }
    }

    private fun galatDariServer(hasil: Hasil.Gagal, field: Map<String, FieldAkun>): Map<FieldAkun, Teks> =
        hasil.galat.mapNotNull { (nama, pesan) -> field[nama.substringBefore('[')]?.let { it to Teks.Isi(pesan) } }.toMap()

    private fun gagalField(galat: Pair<FieldAkun, Teks>) =
        _state.update { it.copy(sedangProses = false, galat = mapOf(galat)) }

    private fun tampilkanGalat(galat: Map<FieldAkun, Teks>): Boolean {
        _state.update { it.copy(galat = galat) }
        return galat.isNotEmpty()
    }

    private fun teks(@StringRes id: Int) = Teks.Sumber(id)

    private companion object {
        val FIELD_DAFTAR = mapOf(
            "nama_lengkap" to FieldAkun.NAMA,
            "email" to FieldAkun.EMAIL,
            "password" to FieldAkun.SANDI,
            "interests" to FieldAkun.MINAT,
        )
    }
}
