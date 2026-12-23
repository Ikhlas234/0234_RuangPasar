package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.RiwayatDto
import com.ikhlas234.ruangpasar.data.repository.AiRepository
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.ModeAlya
import com.ikhlas234.ruangpasar.util.NamaFile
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
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class AlyaDanEksporTest {
    @Before
    fun siapkan() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun bereskan() = Dispatchers.resetMain()

    private class Repo : AiRepository {
        val kiriman = mutableListOf<Pair<ModeAlya, String>>()
        var gagal: Hasil.Gagal? = null
        var simpanan = RiwayatDto(9, "Judul", "TANYA", createdAt = "2026-12-23T00:00:00Z", aiAnswer = "Jawaban")
        override val dihapus = MutableSharedFlow<Long>()
        override val berubah = MutableSharedFlow<Unit>()
        override suspend fun tanya(konten: KunciKonten?, mode: ModeAlya, pertanyaan: String): Hasil<RiwayatDto> {
            kiriman += mode to pertanyaan
            return gagal ?: Hasil.Berhasil(simpanan.copy(userPrompt = pertanyaan))
        }
        override suspend fun halaman(q: String, halaman: Int) = Hasil.Berhasil(Halaman(listOf(simpanan), 1))
        override suspend fun detail(id: Long): Hasil<RiwayatDto> = gagal ?: Hasil.Berhasil(simpanan)
        override suspend fun ubah(id: Long, judul: String, catatan: String): Hasil<RiwayatDto> {
            simpanan = simpanan.copy(title = judul, personalNote = catatan)
            return Hasil.Berhasil(simpanan)
        }
        override suspend fun hapus(id: Long) = Hasil.Berhasil("Riwayat berhasil dihapus")
    }

    private fun vm(repo: Repo) = NewsRepoKosong.let { AiViewModel(null, ModeAlya.TANYA, "Ringkas (TL;DR)", repo, it.news, it.journals) }

    @Test
    fun pertanyaan_di_luar_5_sampai_500_tidak_dikirim() {
        val repo = Repo()
        val vm = vm(repo)
        for (teks in listOf("", "abcd", "  ab  ", "a".repeat(501))) {
            vm.ketik(teks)
            assertFalse(vm.state.value.bisaKirim)
            vm.kirim()
        }
        assertTrue(repo.kiriman.isEmpty())
        vm.ketik("a".repeat(500))
        assertTrue(vm.state.value.bisaKirim)
    }

    @Test
    fun saran_ringkas_memakai_mode_ringkas_kecuali_teksnya_diubah() {
        val repo = Repo()
        val vm = vm(repo)
        vm.pilihSaran("Ringkas (TL;DR)", ModeAlya.RINGKAS)
        vm.kirim()
        vm.pilihSaran("Ringkas (TL;DR)", ModeAlya.RINGKAS)
        vm.ketik("Ringkas (TL;DR) dong")
        vm.kirim()
        assertEquals(listOf(ModeAlya.RINGKAS, ModeAlya.TANYA), repo.kiriman.map { it.first })
        assertEquals("", vm.state.value.input)
    }

    @Test
    fun galat_503_bisa_dicoba_lagi_dengan_pertanyaan_yang_sama() {
        val repo = Repo().apply { gagal = Hasil.Gagal(503, "Alya AI sedang tidak tersedia. Silakan coba lagi.") }
        val vm = vm(repo)
        vm.ketik("Apa itu IHSG?")
        vm.kirim()
        assertEquals("Apa itu IHSG?", vm.state.value.gagal)
        assertEquals(Teks.Isi("Alya AI sedang tidak tersedia. Silakan coba lagi."), vm.state.value.galat)
        repo.gagal = null
        vm.cobaLagi()
        assertEquals(2, repo.kiriman.size)
        assertEquals("Apa itu IHSG?", vm.state.value.percakapan.single().userPrompt)
        assertNull(vm.state.value.gagal)
    }

    @Test
    fun riwayat_milik_orang_lain_tidak_ditampilkan() {
        val vm = AiDetailViewModel(9, Repo().apply { gagal = Hasil.Gagal(403, "Anda tidak memiliki akses ke riwayat ini") })
        assertTrue(vm.state.value.tidakAda)
        assertNull(vm.state.value.isi)
    }

    @Test
    fun edit_riwayat_menolak_judul_di_bawah_3_karakter() {
        val repo = Repo()
        val vm = AiDetailViewModel(9, repo)
        vm.mulaiEdit()
        vm.isiJudul(" ab ")
        vm.simpan()
        assertEquals("Judul", repo.simpanan.title)
        vm.isiJudul("Judul baru")
        vm.isiCatatan("Catatan")
        vm.simpan()
        assertEquals("Judul baru", vm.state.value.isi?.title)
        assertNull(vm.state.value.edit)
    }

    @Test
    fun nama_file_sesuai_REQ_56_dan_REQ_57() {
        val waktu = Instant.parse("2026-12-23T02:15:00Z")
        assertEquals("Apa_itu_P_E_20261223-0915", NamaFile.bawaan("Apa itu: P/E?", waktu))
        assertEquals("Ekspor_20261223-0915", NamaFile.bawaan("???", waktu))
        val panjang = NamaFile.bawaan("a".repeat(200), waktu)
        assertEquals(60, panjang.length)
        assertTrue(NamaFile.valid(panjang))
        listOf("", "   ", "a".repeat(61), "../rahasia", "a/b", "a\\b", "a:b", "a*b", "a?b", "a\"b", "a<b", "a>b", "a|b", "a\nb")
            .forEach { assertFalse(it, NamaFile.valid(it)) }
    }

    @Test
    fun nama_yang_sudah_ada_diberi_sufiks() {
        val ada = setOf("catatan.pdf", "catatan (1).pdf")
        assertEquals("catatan (2).pdf", NamaFile.belumDipakai("catatan", "pdf", ada::contains))
        assertEquals("catatan.txt", NamaFile.belumDipakai("catatan", "txt", ada::contains))
    }
}
