package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.remote.UserDto
import com.ikhlas234.ruangpasar.data.repository.FileLokal
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.ProfileRepository
import com.ikhlas234.ruangpasar.util.KategoriBerita
import com.ikhlas234.ruangpasar.util.Teks
import com.ikhlas234.ruangpasar.util.ukuranFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfilDanKunciTest {
    @Before
    fun siapkan() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun bereskan() = Dispatchers.resetMain()

    private class Repo(provider: String = "EMAIL") : ProfileRepository {
        val akun = UserDto(1, "Sinta Dewi", "sinta@mail.com", "USER", listOf("REGULASI"), provider)
        override val profil = MutableStateFlow<UserDto?>(akun)
        override val pengguna = MutableStateFlow<PenggunaSesi?>(PenggunaSesi("Sinta Dewi", "sinta@mail.com", "USER"))
        override val diubah = MutableSharedFlow<Unit>()
        override val gayaJawaban = MutableStateFlow("RINGKAS")
        override val kunciBiometrik = MutableStateFlow(false)
        val kiriman = mutableListOf<String>()
        var hasilSandi: Hasil<Unit> = Hasil.Berhasil(Unit)
        var hasilHapus: Hasil<String> = Hasil.Berhasil("Akun berhasil dihapus")
        override suspend fun muat() = Hasil.Berhasil(akun)
        override suspend fun ubah(nama: String, minat: List<String>) = Hasil.Berhasil(akun).also { kiriman += "ubah $nama $minat" }
        override suspend fun ubahSandi(lama: String, baru: String) = hasilSandi.also { kiriman += "sandi $lama $baru" }
        override suspend fun hapusAkun(kataSandi: String?) = hasilHapus.also { kiriman += "hapus $kataSandi" }
        override suspend fun aturGayaJawaban(gaya: String) { gayaJawaban.value = gaya }
        override suspend fun aturKunciBiometrik(aktif: Boolean) { kunciBiometrik.value = aktif }
    }

    @Test
    fun edit_profil_memeriksa_nama_dan_minat() {
        val repo = Repo()
        val vm = EditProfileViewModel(repo)
        assertEquals(setOf(KategoriBerita.REGULASI), vm.state.value.minat)
        vm.isiNama("Si")
        vm.pilihMinat(KategoriBerita.REGULASI)
        vm.simpan()
        assertTrue(vm.state.value.galatNama != null && vm.state.value.galatMinat != null)
        assertTrue(repo.kiriman.isEmpty())
        vm.isiNama("Sinta Baru")
        vm.pilihMinat(KategoriBerita.EDUKASI)
        vm.simpan()
        assertEquals(listOf("ubah Sinta Baru [EDUKASI]"), repo.kiriman)
        assertTrue(vm.state.value.selesai)
    }

    @Test
    fun ubah_sandi_memeriksa_aturan_sebelum_mengirim() {
        val repo = Repo()
        val vm = SecurityViewModel(repo)
        vm.bukaUbahSandi()
        vm.isiSandi { it.copy(lama = "", baru = "pendek1", konfirmasi = "beda") }
        vm.simpanSandi()
        val u = vm.state.value.ubahSandi!!
        assertTrue(u.galatLama != null && u.galatBaru != null && u.galatKonfirmasi != null)
        assertTrue(repo.kiriman.isEmpty())
        vm.isiSandi { UbahSandi("lama1234", "baru1234", "baru1234") }
        vm.simpanSandi()
        assertEquals(listOf("sandi lama1234 baru1234"), repo.kiriman)
        assertNull(vm.state.value.ubahSandi)
    }

    @Test
    fun sandi_lama_salah_tampil_di_fieldnya() {
        val vm = SecurityViewModel(Repo().apply { hasilSandi = Hasil.Gagal(401, "Kata sandi lama salah") })
        vm.bukaUbahSandi()
        vm.isiSandi { UbahSandi("salah", "baru1234", "baru1234") }
        vm.simpanSandi()
        assertEquals(Teks.Isi("Kata sandi lama salah"), vm.state.value.ubahSandi?.galatLama)
    }

    @Test
    fun hapus_akun_email_wajib_sandi_dan_google_tidak() = runTest(UnconfinedTestDispatcher()) {
        val email = Repo()
        val vm = SecurityViewModel(email)
        vm.profil.launchIn(backgroundScope)
        vm.bukaHapusAkun()
        vm.hapusAkun()
        assertTrue(email.kiriman.isEmpty())
        vm.isiSandiHapus("abcd1234")
        vm.hapusAkun()
        assertEquals(listOf("hapus abcd1234"), email.kiriman)
        assertTrue(vm.state.value.akunTerhapus)

        val google = Repo("GOOGLE")
        val vmGoogle = SecurityViewModel(google)
        vmGoogle.profil.launchIn(backgroundScope)
        vmGoogle.bukaHapusAkun()
        vmGoogle.hapusAkun()
        assertEquals(listOf("hapus null"), google.kiriman)
    }

    @Test
    fun hapus_akun_admin_ditolak_server() {
        val vm = SecurityViewModel(Repo().apply { hasilHapus = Hasil.Gagal(403, "Akun ADMIN tidak dapat dihapus dari aplikasi") })
        vm.bukaHapusAkun()
        vm.isiSandiHapus("abcd1234")
        vm.hapusAkun()
        assertEquals(Teks.Isi("Akun ADMIN tidak dapat dihapus dari aplikasi"), vm.state.value.hapusAkun?.galat)
        assertEquals(false, vm.state.value.akunTerhapus)
    }

    @Test
    fun kunci_hanya_aktif_bila_dinyalakan_dan_ada_sesi() {
        assertEquals(StatusKunci.TERBUKA, LockViewModel(Repo()).status.value)
        assertEquals(StatusKunci.TERKUNCI, LockViewModel(Repo().apply { kunciBiometrik.value = true }).status.value)
        val tanpaSesi = Repo().apply { kunciBiometrik.value = true; pengguna.value = null }
        assertEquals(StatusKunci.TERBUKA, LockViewModel(tanpaSesi).status.value)
    }

    @Test
    fun kunci_kembali_setelah_satu_menit_di_latar() {
        val repo = Repo().apply { kunciBiometrik.value = true }
        val vm = LockViewModel(repo)
        vm.berhasil()
        vm.keLatar(1_000)
        vm.keDepan(30_000)
        assertEquals(StatusKunci.TERBUKA, vm.status.value)
        vm.keLatar(40_000)
        vm.keDepan(100_000)
        assertEquals(StatusKunci.TERKUNCI, vm.status.value)
        vm.keluarKarenaKunciHilang()
        assertEquals(true, repo.kunciBiometrik.value) // belum mati selama sesi masih ada
        repo.pengguna.value = null
        assertEquals(StatusKunci.TERBUKA, vm.status.value)
        assertEquals(false, repo.kunciBiometrik.value)
    }

    @Test
    fun daftar_file_disaring_tanpa_membedakan_huruf() {
        val s = FileUiState(semua = listOf(FileLokal("IHSG_Naik.pdf", 1, 2), FileLokal("catatan.txt", 1, 1)), q = " ihsg ")
        assertEquals(listOf("IHSG_Naik.pdf"), s.tampil.map { it.nama })
        assertEquals(listOf("512 B", "48 KB", "1,5 MB"), listOf(512L, 48L * 1024, 1536L * 1024).map(::ukuranFile))
    }
}
