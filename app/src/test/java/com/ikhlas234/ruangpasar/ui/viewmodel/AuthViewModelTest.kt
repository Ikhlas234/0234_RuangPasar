package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.local.AkunTersimpan
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.remote.AuthData
import com.ikhlas234.ruangpasar.data.remote.UserDto
import com.ikhlas234.ruangpasar.data.repository.AuthRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.SesiAwal
import com.ikhlas234.ruangpasar.util.KategoriBerita
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Alur akun tanpa jaringan: Repository diganti tiruan yang mencatat setiap permintaan.
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @Before
    fun siapkan() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun bereskan() = Dispatchers.resetMain()

    private class RepoTiruan(
        var hasilLogin: Hasil<AuthData> = Hasil.TidakTerhubung,
        var hasilDaftar: Hasil<UserDto> = Hasil.TidakTerhubung,
        var hasilMinat: Hasil<UserDto> = Hasil.TidakTerhubung,
    ) : AuthRepository {
        val permintaan = mutableListOf<String>()
        val kiriman get() = permintaan.filter { it != "sesi" }
        override val sesiBerakhir = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
        var sesiAwal: SesiAwal = SesiAwal.TidakAda
        override suspend fun periksaSesi() = sesiAwal.also { permintaan += "sesi" }
        override suspend fun keluar() { permintaan += "keluar" }
        override val akunTersimpan = flowOf<AkunTersimpan?>(null)
        override val pengguna = flowOf<PenggunaSesi?>(null)
        override suspend fun register(nama: String, email: String, kataSandi: String, minat: List<String>) =
            hasilDaftar.also { permintaan += "register $nama $email $minat" }
        override suspend fun login(email: String, kataSandi: String) = hasilLogin.also { permintaan += "login $email" }
        override suspend fun loginGoogle(idToken: String) = hasilLogin.also { permintaan += "google" }
        override suspend fun simpanMinat(nama: String, minat: List<String>) =
            hasilMinat.also { permintaan += "minat $nama $minat" }
    }

    private fun user(vararg minat: String) = UserDto(7, "Sinta Dewi", "sinta@mail.com", "USER", minat.toList())
    private fun masuk(user: UserDto, baru: Boolean = false) = Hasil.Berhasil(AuthData("a", "r", user, baru))

    private fun AuthViewModel.tunggu(syarat: (AuthUiState) -> Boolean) =
        runBlocking { withTimeout(5_000) { state.first { !it.sedangProses && syarat(it) } } }

    private fun AuthViewModel.isiForm() {
        isiNama(" Sinta Dewi "); isiEmail("sinta@mail.com"); isiSandi("abcd1234"); isiKonfirmasi("abcd1234"); isiSetuju(true)
    }

    @Test
    fun form_salah_tidak_mengirim_permintaan() {
        val repo = RepoTiruan()
        val vm = AuthViewModel(repo)
        vm.isiLoginEmail("081234567890")
        vm.login()
        vm.lanjutKeMinat()
        vm.daftarSekarang()
        assertTrue(repo.kiriman.isEmpty())
        assertNull(vm.state.value.tujuan)
    }

    @Test
    fun login_401_menampilkan_pesan_umum_backend() {
        val vm = AuthViewModel(RepoTiruan(hasilLogin = Hasil.Gagal(401, "Email atau kata sandi salah")))
        vm.isiLoginEmail("sinta@mail.com"); vm.isiLoginSandi("x")
        vm.login()
        val s = vm.tunggu { it.galat.isNotEmpty() }
        assertEquals(Teks.Isi("Email atau kata sandi salah"), s.galat[FieldAkun.LOGIN_SANDI])
        assertNull(s.tujuan)
    }

    @Test
    fun jaringan_mati_bisa_coba_lagi() {
        val repo = RepoTiruan()
        val vm = AuthViewModel(repo)
        vm.isiLoginEmail("sinta@mail.com"); vm.isiLoginSandi("abcd1234")
        vm.login()
        assertTrue(vm.tunggu { it.pesan != null }.pesan!!.bisaCobaLagi)
        repo.hasilLogin = masuk(user("REGULASI"))
        vm.pesanSudahTampil()
        vm.cobaLagi()
        val s = vm.tunggu { it.tujuan == TujuanAuth.BERANDA }
        assertEquals("", s.loginSandi)
        assertEquals(2, repo.kiriman.size)
    }

    @Test
    fun daftar_berhasil_membuka_login_dengan_email_terisi() {
        val repo = RepoTiruan(hasilDaftar = Hasil.Berhasil(user("EDUKASI")))
        val vm = AuthViewModel(repo)
        vm.isiForm()
        vm.lanjutKeMinat()
        assertEquals(TujuanAuth.PILIH_MINAT, vm.state.value.tujuan)
        vm.pilihMinat(KategoriBerita.EDUKASI)
        vm.daftarSekarang()
        val s = vm.tunggu { it.tujuan == TujuanAuth.LOGIN }
        assertEquals("sinta@mail.com", s.loginEmail)
        assertEquals("", s.sandi)
        assertEquals(listOf("register Sinta Dewi sinta@mail.com [EDUKASI]"), repo.kiriman)
    }

    @Test
    fun email_terdaftar_409_kembali_ke_langkah_1() {
        val vm = AuthViewModel(RepoTiruan(hasilDaftar = Hasil.Gagal(409, "Email sudah terdaftar")))
        vm.isiForm()
        vm.pilihMinat(KategoriBerita.REGULASI)
        vm.daftarSekarang()
        val s = vm.tunggu { it.tujuan == TujuanAuth.REGISTER }
        assertEquals(Teks.Isi("Email sudah terdaftar"), s.galat[FieldAkun.EMAIL])
        assertEquals("sinta@mail.com", s.email)
    }

    @Test
    fun google_baru_memilih_minat_lalu_beranda() {
        val repo = RepoTiruan(hasilLogin = masuk(user(), baru = true), hasilMinat = Hasil.Berhasil(user("KRIPTO_WEB3")))
        val vm = AuthViewModel(repo)
        assertTrue(vm.mulaiGoogle())
        vm.masukDenganGoogle("token")
        vm.tunggu { it.tujuan == TujuanAuth.PILIH_MINAT }
        vm.tujuanDicapai()
        vm.pilihMinat(KategoriBerita.KRIPTO_WEB3)
        vm.daftarSekarang()
        vm.tunggu { it.tujuan == TujuanAuth.BERANDA }
        assertEquals(listOf("google", "minat Sinta Dewi [KRIPTO_WEB3]"), repo.kiriman)
    }

    @Test
    fun google_lama_langsung_ke_beranda() {
        val vm = AuthViewModel(RepoTiruan(hasilLogin = masuk(user("REKSADANA"))))
        vm.mulaiGoogle()
        vm.masukDenganGoogle("token")
        vm.tunggu { it.tujuan == TujuanAuth.BERANDA }
    }

    @Test
    fun sesi_tersimpan_membuka_beranda() {
        val repo = RepoTiruan().apply { sesiAwal = SesiAwal.Lanjut(PenggunaSesi("Sinta", "s@mail.com", "USER")) }
        assertEquals(TujuanAuth.BERANDA, AuthViewModel(repo).state.value.tujuan)
    }

    @Test
    fun google_yang_belum_memilih_minat_dibawa_ke_pilih_minat() {
        val repo = RepoTiruan().apply { sesiAwal = SesiAwal.Lanjut(PenggunaSesi("Sinta", "s@mail.com", "USER", perluMinat = true)) }
        val s = AuthViewModel(repo).state.value
        assertEquals(TujuanAuth.PILIH_MINAT, s.tujuan)
        assertEquals("Sinta", s.namaGoogleBaru)
    }

    @Test
    fun server_mati_saat_dibuka_tidak_menghapus_sesi() {
        val repo = RepoTiruan().apply { sesiAwal = SesiAwal.TidakTerhubung }
        val vm = AuthViewModel(repo)
        assertTrue(vm.state.value.pesan!!.bisaCobaLagi)
        assertNull(vm.state.value.tujuan)
        repo.sesiAwal = SesiAwal.Lanjut(PenggunaSesi("Sinta", "s@mail.com", "USER"))
        vm.cobaLagi()
        assertEquals(TujuanAuth.BERANDA, vm.state.value.tujuan)
    }

    @Test
    fun sesi_berakhir_dan_logout_membuka_login_bersih() {
        val repo = RepoTiruan()
        val vm = AuthViewModel(repo)
        repo.sesiBerakhir.tryEmit(Unit)
        assertEquals(TujuanAuth.LOGIN_BERSIH, vm.state.value.tujuan)
        assertTrue(vm.state.value.pesan != null)
        vm.tujuanDicapai()
        vm.keluar()
        assertEquals(TujuanAuth.LOGIN_BERSIH, vm.state.value.tujuan)
        assertEquals(listOf("keluar"), repo.kiriman)
    }
}
