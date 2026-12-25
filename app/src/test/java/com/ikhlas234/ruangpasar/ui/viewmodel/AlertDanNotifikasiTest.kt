package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.repository.batasWaktu
import com.ikhlas234.ruangpasar.util.Waktu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant

// Alert Berita (REQ-68, REQ-12) dan riwayat Notifikasi (REQ-69)
@OptIn(ExperimentalCoroutinesApi::class)
class AlertDanNotifikasiTest {
    @Before
    fun siapkan() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun bereskan() = Dispatchers.resetMain()

    private val sinta = PenggunaSesi("Sinta Dewi", "sinta@mail.com", "USER")

    @Test
    fun menyala_bawaan_setelah_masuk_dan_batal_saat_logout() {
        val pengaturan = PengaturanTiruan()
        val pengguna = MutableStateFlow<PenggunaSesi?>(null)
        val vm = SettingsViewModel(pengaturan, pengguna)
        assertEquals(listOf(false), pengaturan.jadwal) // belum masuk
        pengguna.value = sinta
        assertTrue(vm.alertBerita.value)
        assertEquals(listOf(false, true), pengaturan.jadwal)
        pengguna.value = sinta.copy(nama = "Sinta Baru") // ganti nama tidak menjadwalkan ulang
        assertEquals(2, pengaturan.jadwal.size)
        pengguna.value = null
        assertEquals(listOf(false, true, false), pengaturan.jadwal)
    }

    @Test
    fun sakelar_dimatikan_pengguna() = runTest {
        val pengaturan = PengaturanTiruan().apply { diizinkan = false }
        val vm = SettingsViewModel(pengaturan, MutableStateFlow(sinta))
        vm.aturAlert(false)
        assertFalse(pengaturan.alertBerita.value)
        // Sudah dimatikan sendiri, jadi dialog izin tidak diminta.
        assertFalse(vm.perluMintaIzin())
    }

    @Test
    fun izin_ditolak_atau_dicabut_membuat_sakelar_mati() = runTest {
        val pengaturan = PengaturanTiruan().apply { diizinkan = false }
        val vm = SettingsViewModel(pengaturan, MutableStateFlow(sinta))
        assertFalse(vm.alertBerita.value)
        assertTrue(vm.perluMintaIzin())
        assertFalse(vm.perluMintaIzin()) // otomatis hanya satu kali
        pengaturan.diizinkan = true
        vm.periksaIzin()
        assertTrue(vm.alertBerita.value)
        pengaturan.diizinkan = false // dimatikan lewat pengaturan Android
        vm.periksaIzin()
        assertFalse(vm.alertBerita.value)
        assertEquals(listOf(false, true, false), pengaturan.jadwal)
        assertTrue(pengaturan.alertBerita.value) // pilihan pengguna tidak ikut berubah
    }

    @Test
    fun label_baru_tetap_selama_layar_terbuka() {
        val terbaru = Instant.now().minusSeconds(60).toString()
        val news = BeritaTiruan(listOf(berita(1, terbit = terbaru), berita(2, terbit = Instant.now().minusSeconds(7200).toString()), berita(3, "REGULASI", terbit = terbaru), berita(4, terbit = "2026-01-01T00:00:00Z")))
        news.notifikasiDilihat.value = Instant.now().minusSeconds(3600).toEpochMilli()
        val vm = NotificationViewModel(news, RealtimeTiruan())
        assertEquals(listOf(1L, 2L), vm.daftar.value.isi.map { it.idNews }) // sesuai minat, 7 hari terakhir
        fun baru() = vm.daftar.value.isi.filter { Waktu.milidetik(it.createdAt) > vm.batasBaru.value!! }.map { it.idNews }
        assertEquals(listOf(1L), baru())
        assertTrue(news.notifikasiDilihat.value!! > Waktu.milidetik(terbaru))
        vm.segarkan()
        assertEquals(listOf(1L), baru())
        assertFalse(vm.daftar.value.adaLagi)
    }

    @Test
    fun batas_waktu_aman_bila_jam_hp_tertinggal() {
        val terbit = "2026-12-25T10:00:00.123Z"
        val ms = Instant.parse(terbit).toEpochMilli()
        assertEquals(ms + 1, batasWaktu(listOf(berita(1, terbit = terbit)), sekarang = ms - 300_000))
        assertEquals(ms + 9, batasWaktu(listOf(berita(1, terbit = terbit)), sekarang = ms + 9))
        assertEquals(5L, batasWaktu(emptyList(), sekarang = 5))
    }
}
