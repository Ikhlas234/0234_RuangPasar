package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.local.AkunTersimpan
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.UserDto
import com.ikhlas234.ruangpasar.data.repository.AuthRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.data.repository.ProfileRepository
import com.ikhlas234.ruangpasar.data.repository.UrutanBerita
import com.ikhlas234.ruangpasar.util.KategoriBerita
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.lang.reflect.Proxy

// Penerapan event ke setiap layar (REQ-78, REQ-79)
@OptIn(ExperimentalCoroutinesApi::class)
class PembaruanRealtimeTest {
    private val waktu = TestCoroutineScheduler()

    @Before
    fun siapkan() = Dispatchers.setMain(UnconfinedTestDispatcher(waktu))

    @After
    fun bereskan() = Dispatchers.resetMain()

    private val realtime = RealtimeTiruan()
    private fun kirim(isi: BeritaDto, baru: Boolean = false) { realtime.berita.tryEmit(Perubahan.Disimpan(isi.idNews, isi, baru)) }
    private fun hapus(id: Long) { realtime.berita.tryEmit(Perubahan.Dihapus(id)) }
    private fun DaftarKontenViewModel<BeritaDto>.id() = daftar.value.isi.map { it.idNews }

    // Isi event dari server: tanpa tag, penulis, dan isi lengkap
    private fun BeritaDto.sepertiEvent() = copy(tagLabel = null, content = null, penulis = null, sourceUrl = null)

    @Test
    fun jelajahi_menambah_mengganti_dan_menghapus_kartu() {
        val news = BeritaTiruan(List(3) { berita(it + 1L) })
        val vm = ExploreViewModel(news, realtime)
        assertEquals(listOf(3L, 2L, 1L), vm.id())
        val permintaan = news.permintaan.size
        kirim(berita(9), baru = true)
        kirim(berita(9), baru = true) // event diikuti data lengkap: tidak menjadi dua kartu
        assertEquals(listOf(9L, 3L, 2L, 1L), vm.id())
        assertEquals(4, vm.daftar.value.total)
        kirim(berita(2, judul = "Judul baru").sepertiEvent())
        assertEquals("Judul baru", vm.daftar.value.isi[2].title)
        assertEquals("Tag", vm.daftar.value.isi[2].tagLabel) // tidak ada di event, jadi dipertahankan
        hapus(3)
        assertEquals(listOf(9L, 2L, 1L), vm.id())
        assertEquals(3, vm.daftar.value.total)
        assertFalse(vm.daftar.value.memuat || vm.daftar.value.menyegarkan)
        assertEquals(permintaan, news.permintaan.size) // tanpa memuat ulang layar
    }

    @Test
    fun kartu_mengikuti_filter_aktif() {
        val vm = ExploreViewModel(BeritaTiruan(List(3) { berita(it + 1L) }), realtime)
        vm.pilihKategori(KategoriBerita.SAHAM_IDX)
        kirim(berita(9, "REGULASI"), baru = true)
        assertEquals(listOf(3L, 2L, 1L), vm.id())
        kirim(berita(2, "REGULASI")) // kategorinya diubah ADMIN
        assertEquals(listOf(3L, 1L), vm.id())
        kirim(berita(7)) // disunting tetapi belum pernah dimuat: diabaikan
        assertEquals(listOf(3L, 1L), vm.id())
    }

    @Test
    fun pencarian_hanya_menerima_berita_yang_cocok() {
        val vm = ExploreViewModel(BeritaTiruan(listOf(berita(1, judul = "Inflasi naik"))), realtime)
        vm.cari("inflasi")
        waktu.advanceTimeBy(400)
        kirim(berita(8, judul = "Rupiah menguat").sepertiEvent(), baru = true)
        assertEquals(listOf(1L), vm.id())
        kirim(berita(8, judul = "Rupiah menguat").copy(content = "Didorong data INFLASI"), baru = true) // cocok di isi lengkap
        assertEquals(listOf(8L, 1L), vm.id())
    }

    @Test
    fun urutan_terlama_menyerahkan_letak_ke_server() {
        val news = BeritaTiruan(List(3) { berita(it + 1L) })
        val vm = ExploreViewModel(news, realtime)
        vm.pilihUrutan(UrutanBerita.TERLAMA)
        news.semua += berita(9)
        kirim(berita(9), baru = true)
        assertEquals(listOf(1L, 2L, 3L, 9L), vm.id())
    }

    @Test
    fun kartu_unggulan_ikut_berubah() {
        val vm = ExploreViewModel(BeritaTiruan(listOf(berita(1, unggulan = true), berita(2))), realtime)
        assertEquals(1L, vm.daftar.value.unggulan?.idNews)
        kirim(berita(9, unggulan = true), baru = true)
        assertEquals(9L, vm.daftar.value.unggulan?.idNews)
        assertEquals(listOf(2L, 1L), vm.id())
        hapus(9)
        assertEquals(1L, vm.daftar.value.unggulan?.idNews)
    }

    @Test
    fun kartu_tidak_terlewat_setelah_ada_yang_dihapus() {
        val news = BeritaTiruan(List(45) { berita(it + 1L, terbit = "2026-12-01T00:00:00Z".replace("00:00:00", "00:%02d:00".format(it))) })
        val vm = ExploreViewModel(news, realtime)
        news.semua = news.semua.filterNot { it.idNews == 45L }
        hapus(45)
        assertEquals(19, vm.id().size)
        repeat(4) { vm.muatLagi() }
        assertEquals((44L downTo 1L).toList(), vm.id())
        assertFalse(vm.daftar.value.adaLagi)
    }

    @Test
    fun cadangan_memuat_ulang_diam_diam() {
        val news = BeritaTiruan(List(25) { berita(it + 1L) })
        val vm = ExploreViewModel(news, realtime)
        vm.muatLagi()
        news.semua += berita(30)
        realtime.muatUlang.tryEmit(Unit)
        assertEquals(26, vm.id().size)
        assertEquals(30L, vm.id().first())
        news.jaringanMati = true
        realtime.muatUlang.tryEmit(Unit)
        assertEquals(26, vm.id().size)
        assertNull(vm.daftar.value.pesan) // gagal di latar belakang tidak memunculkan Snackbar
    }

    @Test
    fun gagal_ganti_filter_lalu_coba_lagi_memuat_halaman_pertama() {
        val news = BeritaTiruan(List(25) { berita(it + 1L) })
        val vm = ExploreViewModel(news, realtime)
        news.jaringanMati = true
        vm.pilihKategori(KategoriBerita.SAHAM_IDX)
        assertTrue(vm.daftar.value.gagal)
        news.jaringanMati = false
        vm.cobaLagi()
        assertEquals("halaman 1", news.permintaan.last())
        assertEquals(20, vm.id().size)
    }

    // ---------- Beranda
    private class Profil(minat: List<String>) : ProfileRepository {
        val akun = UserDto(1, "Sinta Dewi", "sinta@mail.com", "USER", minat)
        override val profil = MutableStateFlow<UserDto?>(akun)
        override val pengguna = flowOf<PenggunaSesi?>(null)
        override val diubah = kotlinx.coroutines.flow.MutableSharedFlow<Unit>()
        override suspend fun muat() = Hasil.Berhasil(akun)
        override suspend fun ubah(nama: String, minat: List<String>) = Hasil.Berhasil(akun)
        override suspend fun ubahSandi(lama: String, baru: String): Hasil<Unit> = Hasil.TidakTerhubung
        override suspend fun hapusAkun(kataSandi: String?): Hasil<String> = Hasil.TidakTerhubung
    }

    private val auth = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(AuthRepository::class.java)) { _, f, _ ->
        if (f.name == "getPengguna") flowOf<PenggunaSesi?>(null) else flowOf<AkunTersimpan?>(null)
    } as AuthRepository

    @Test
    fun beranda_untukmu_lonceng_dan_jumlah_hari_ini() {
        val news = BeritaTiruan(List(6) { berita(it + 1L) }).apply { notifikasiDilihat.value = Long.MAX_VALUE / 4 }
        val vm = HomeViewModel(news, auth, Profil(listOf("SAHAM_IDX")), realtime)
        fun id() = vm.state.value.berita.map { it.idNews }
        assertEquals(listOf(6L, 5L, 4L, 3L, 2L), id())
        assertFalse(vm.state.value.adaBeritaBaru)

        // Bukan minat pengguna: kartu dan lonceng tetap, jumlah hari ini bertambah.
        news.semua += berita(7, "REGULASI")
        kirim(berita(7, "REGULASI"), baru = true)
        assertEquals(listOf(6L, 5L, 4L, 3L, 2L), id())
        assertFalse(vm.state.value.adaBeritaBaru)
        waktu.advanceTimeBy(400)
        assertEquals(7, vm.state.value.beritaHariIni)

        // Sesuai minat: langsung di urutan teratas, tetap 5 kartu.
        news.notifikasiDilihat.value = 0
        news.semua += berita(8)
        kirim(berita(8).sepertiEvent(), baru = true)
        assertEquals(listOf(8L, 6L, 5L, 4L, 3L), id())
        assertTrue(vm.state.value.adaBeritaBaru)
        assertFalse(vm.state.value.memuat || vm.state.value.menyegarkan)

        // Dihapus: kartunya hilang, lalu tempatnya terisi dari server.
        news.semua = news.semua.filterNot { it.idNews == 8L }
        hapus(8)
        assertEquals(listOf(6L, 5L, 4L, 3L), id())
        waktu.advanceTimeBy(400)
        assertEquals(listOf(6L, 5L, 4L, 3L, 2L), id())
        assertEquals(7, vm.state.value.beritaHariIni)
    }

    // ---------- Detail
    @Test
    fun detail_berganti_isi_dan_menutup_saat_dihapus() {
        val lengkap = berita(5).copy(content = "Isi lama", penulis = "Nadia Putri")
        val vm = NewsDetailViewModel(5, BeritaTiruan(listOf(lengkap)), realtime)
        kirim(lengkap.copy(title = "Judul dari event").sepertiEvent())
        assertEquals("Judul dari event", vm.state.value.isi?.title)
        assertEquals("Isi lama", vm.state.value.isi?.content) // menunggu data lengkap
        kirim(lengkap.copy(title = "Judul dari event", content = "Isi baru"))
        assertEquals("Isi baru", vm.state.value.isi?.content)
        hapus(6) // konten lain
        assertNull(vm.state.value.selesaiDihapus)
        hapus(5)
        assertEquals(Teks.Sumber(R.string.konten_dihapus), vm.state.value.selesaiDihapus)
    }

    @Test
    fun hapus_dari_layar_sendiri_memakai_pesan_server() {
        val news = BeritaTiruan(listOf(berita(5)))
        val vm = NewsDetailViewModel(5, news, RealtimeTiruan(berita = news.perubahan))
        vm.hapus()
        news.perubahan.tryEmit(Perubahan.Dihapus(5)) // event dari server datang belakangan
        assertEquals(Teks.Isi("Berita berhasil dihapus"), vm.state.value.selesaiDihapus)
    }

    @Test
    fun terhapus_selama_koneksi_putus() {
        val news = BeritaTiruan(listOf(berita(5)))
        val vm = NewsDetailViewModel(5, news, realtime)
        news.semua = emptyList()
        realtime.muatUlang.tryEmit(Unit)
        assertEquals(Teks.Sumber(R.string.konten_dihapus), vm.state.value.selesaiDihapus)
    }

    // ---------- REQ-77
    @Test
    fun koneksi_hanya_selama_login() = runTest(UnconfinedTestDispatcher(waktu)) {
        val pengguna = MutableStateFlow<PenggunaSesi?>(null)
        val vm = RealtimeViewModel(realtime, pengguna)
        val foreground = launch { vm.jalankan() }
        assertFalse(realtime.berjalan)
        pengguna.value = PenggunaSesi("Sinta", "sinta@mail.com", "USER")
        assertTrue(realtime.berjalan)
        pengguna.value = null
        assertFalse(realtime.berjalan)
        pengguna.value = PenggunaSesi("Dimas", "dimas@mail.com", "USER")
        assertTrue(realtime.berjalan)
        foreground.cancel() // aplikasi ke background
        assertFalse(realtime.berjalan)
    }
}
