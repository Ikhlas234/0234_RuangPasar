package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.remote.JurnalForm
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.util.KategoriJurnal
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

// Daftar bertahap (REQ-29), kartu unggulan (REQ-28), Lihat Arsip, dan detail (REQ-31, REQ-33) tanpa server.
@OptIn(ExperimentalCoroutinesApi::class)
class KontenViewModelTest {

    @Before
    fun siapkan() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun bereskan() = Dispatchers.resetMain()

    private fun jurnal(id: Long, unggulan: Boolean = false) =
        JurnalDto(id, "Jurnal $id", "PASAR_MODAL", "PAGI", "Ringkasan", null, 3, unggulan, "Nadia", "2026-12-0${(id % 9) + 1}T00:00:00Z")

    private class RepoTiruan(awal: List<JurnalDto>) : JournalRepository {
        var semua = awal
        override val perubahan = MutableSharedFlow<Perubahan<JurnalDto>>(extraBufferCapacity = 8)
        val realtime = RealtimeTiruan(jurnal = perubahan)
        override suspend fun simpan(id: Long?, form: JurnalForm): Hasil<JurnalDto> = Hasil.TidakTerhubung
        val permintaan = mutableListOf<String>()
        var jaringanMati = false
        override suspend fun halaman(q: String, kategori: String?, halaman: Int, batas: Int): Hasil<Halaman<JurnalDto>> {
            permintaan += "q=$q kategori=$kategori halaman=$halaman"
            if (jaringanMati) return Hasil.TidakTerhubung
            val cocok = semua.filter { kategori == null || it.category == kategori }
            return Hasil.Berhasil(Halaman(cocok.drop((halaman - 1) * batas).take(batas), cocok.size))
        }
        override suspend fun detail(id: Long) = semua.find { it.idJournal == id }?.let { Hasil.Berhasil(it) } ?: Hasil.Gagal(404, "Jurnal tidak ditemukan")
        override suspend fun hapus(id: Long): Hasil<String> = Hasil.Berhasil("Jurnal berhasil dihapus").also {
            semua = semua.filterNot { j -> j.idJournal == id }
            perubahan.tryEmit(Perubahan.Dihapus(id))
        }
    }

    @Test
    fun halaman_berikutnya_dan_kartu_unggulan() {
        val repo = RepoTiruan(List(45) { jurnal(it + 1L, unggulan = it == 3) })
        val vm = JournalViewModel(repo, repo.realtime)
        assertEquals(4L, vm.daftar.value.unggulan?.idJournal)
        assertEquals(19, vm.daftar.value.isi.size)
        assertEquals(1L, vm.terbaru.value?.idJournal)
        vm.muatLagi()
        vm.muatLagi()
        assertEquals(44, vm.daftar.value.isi.size)
        assertFalse(vm.daftar.value.adaLagi)
        vm.muatLagi()
        assertEquals(3, repo.permintaan.size)
    }

    @Test
    fun lihat_arsip_menghapus_saringan() {
        val repo = RepoTiruan(List(3) { jurnal(it + 1L) })
        val vm = JournalViewModel(repo, repo.realtime)
        vm.pilihKategori(KategoriJurnal.SAHAM_IDX)
        assertTrue(vm.daftar.value.isi.isEmpty())
        vm.lihatArsip()
        assertEquals(SaringanJurnal(), vm.saringan.value)
        assertEquals(3, vm.daftar.value.isi.size)
    }

    @Test
    fun jaringan_mati_menampilkan_coba_lagi() {
        val repo = RepoTiruan(List(3) { jurnal(it + 1L) }).apply { jaringanMati = true }
        val vm = JournalViewModel(repo, repo.realtime)
        assertTrue(vm.daftar.value.gagal)
        assertTrue(vm.daftar.value.pesan!!.bisaCobaLagi)
        repo.jaringanMati = false
        vm.cobaLagi()
        assertEquals(3, vm.daftar.value.isi.size)
    }

    @Test
    fun hapus_dari_detail_memperbarui_daftar_dan_label_edisi() {
        val repo = RepoTiruan(List(3) { jurnal(it + 1L) })
        val daftar = JournalViewModel(repo, repo.realtime)
        val detail = JournalDetailViewModel(1, repo, repo.realtime)
        detail.hapus()
        assertEquals(Teks.Isi("Jurnal berhasil dihapus"), detail.state.value.selesaiDihapus)
        assertTrue(daftar.daftar.value.isi.none { it.idJournal == 1L })
        assertEquals(2, daftar.daftar.value.total)
        assertEquals(2L, daftar.terbaru.value?.idJournal)
    }

    @Test
    fun detail_yang_tidak_ada_ditandai_404() {
        val vm = JournalDetailViewModel(99, RepoTiruan(emptyList()), RealtimeTiruan())
        assertTrue(vm.state.value.tidakAda)
        assertNull(vm.state.value.isi)
        assertNull(vm.state.value.pesan)
    }
}
