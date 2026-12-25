package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.repository.BahasaAplikasi
import com.ikhlas234.ruangpasar.data.repository.HelpRepository
import com.ikhlas234.ruangpasar.data.repository.HelpRepositoryImpl
import com.ikhlas234.ruangpasar.data.repository.IsiBantuan
import com.ikhlas234.ruangpasar.data.repository.TemaAplikasi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File

// Tema dan Bahasa (REQ-70), gaya jawaban (REQ-71), dan Pusat Bantuan (REQ-72)
@OptIn(ExperimentalCoroutinesApi::class)
class PreferensiDanBantuanTest {
    @Before
    fun siapkan() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun bereskan() = Dispatchers.resetMain()

    private val berkas = HelpRepositoryImpl.urai(File("src/main/assets/help_center.json").readText())

    private class Bantuan(val isi: Map<String, IsiBantuan>) : HelpRepository {
        override suspend fun muat(bahasa: BahasaAplikasi) = isi[bahasa.kode]
    }

    @Test
    fun bawaan_gelap_dan_bahasa_indonesia() {
        val pengaturan = PengaturanTiruan()
        val vm = SettingsViewModel(pengaturan, flowOf(null))
        assertEquals(TemaAplikasi.GELAP, vm.tema.value)
        // Tetap diterapkan saat pertama dibuka, supaya HP berbahasa English tidak menampilkan English.
        assertEquals(listOf(BahasaAplikasi.INDONESIA), pengaturan.bahasaDiterapkan)
    }

    @Test
    fun pilihan_disimpan_lalu_diterapkan() {
        val pengaturan = PengaturanTiruan()
        val vm = SettingsViewModel(pengaturan, flowOf(null))
        vm.pilihTema(TemaAplikasi.TERANG)
        vm.pilihBahasa(BahasaAplikasi.ENGLISH)
        vm.pilihGaya("DETAIL")
        assertEquals(TemaAplikasi.TERANG, pengaturan.tema.value)
        assertEquals(TemaAplikasi.TERANG, vm.tema.value)
        assertEquals(listOf(BahasaAplikasi.INDONESIA, BahasaAplikasi.ENGLISH), pengaturan.bahasaDiterapkan)
        assertEquals("DETAIL", vm.gayaJawaban.value)
    }

    @Test
    fun berkas_bantuan_lengkap_di_kedua_bahasa() {
        assertEquals(setOf("id", "en"), berkas.keys)
        val (id, en) = berkas.getValue("id") to berkas.getValue("en")
        assertEquals(id.faq.size, en.faq.size)
        assertEquals(id.istilah.size, en.istilah.size)
        berkas.values.forEach { b ->
            val judul = (b.faq + b.istilah).map { it.judul }
            assertEquals(judul.size, judul.toSet().size) // dipakai sebagai kunci daftar
            assertTrue((b.faq + b.istilah).all { it.judul.isNotBlank() && it.isi.isNotBlank() })
            assertTrue("DYOR" in b.disclaimer)
        }
    }

    @Test
    fun pencarian_bantuan() {
        val vm = HelpViewModel(Bantuan(berkas), MutableStateFlow(BahasaAplikasi.INDONESIA))
        assertEquals(13, vm.state.value.faq.size)
        vm.cari("  SIDIK jari ")
        assertEquals("Bagaimana cara mengunci aplikasi dengan sidik jari?", vm.state.value.faq.single().judul)
        assertTrue(vm.state.value.istilah.isEmpty())
        // Kata yang ada di judul didahulukan daripada yang hanya ada di isi.
        vm.cari("obligasi")
        assertEquals("Obligasi", vm.state.value.istilah.first().judul)
        assertTrue(vm.state.value.istilah.size > 1)
        vm.cari("zzz")
        assertTrue(vm.state.value.faq.isEmpty() && vm.state.value.istilah.isEmpty())
        vm.cari("(*")
        assertTrue(vm.state.value.faq.isEmpty())
    }

    @Test
    fun bantuan_mengikuti_bahasa_dan_galat_berkas() {
        val bahasa = MutableStateFlow(BahasaAplikasi.INDONESIA)
        val vm = HelpViewModel(Bantuan(berkas - "en"), bahasa)
        vm.buka(vm.state.value.faq.first())
        bahasa.value = BahasaAplikasi.ENGLISH
        assertTrue(vm.state.value.gagal)
        assertNull(vm.state.value.terbuka)
    }
}
