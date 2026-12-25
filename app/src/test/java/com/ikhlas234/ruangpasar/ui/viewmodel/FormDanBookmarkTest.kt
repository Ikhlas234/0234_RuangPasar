package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.remote.Halaman
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.remote.JurnalForm
import com.ikhlas234.ruangpasar.data.repository.Hasil
import com.ikhlas234.ruangpasar.data.repository.JournalRepository
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.data.repository.StatusBookmark
import com.ikhlas234.ruangpasar.util.Teks
import com.ikhlas234.ruangpasar.util.ValidasiKonten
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

@OptIn(ExperimentalCoroutinesApi::class)
class FormDanBookmarkTest {
    @Before
    fun siapkan() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun bereskan() = Dispatchers.resetMain()

    private val lama = JurnalDto(7, "Judul jurnal lama", "PASAR_MODAL", "SORE", "Ringkasan jurnal yang lama", null, 2, false, "Nadia", "2026-12-08T00:00:00Z", content = "a".repeat(200))

    private inner class Repo(var hasil: Hasil<JurnalDto> = Hasil.Berhasil(lama)) : JournalRepository {
        val kiriman = mutableListOf<Pair<Long?, JurnalForm>>()
        override val perubahan = MutableSharedFlow<Perubahan<JurnalDto>>()
        override suspend fun halaman(q: String, kategori: String?, halaman: Int, batas: Int) = Hasil.Berhasil(Halaman(listOf(lama), 1))
        override suspend fun detail(id: Long) = Hasil.Berhasil(lama)
        override suspend fun simpan(id: Long?, form: JurnalForm) = hasil.also { kiriman += id to form }
        override suspend fun hapus(id: Long) = Hasil.Berhasil("")
    }

    @Test
    fun batas_isian_sesuai_REQ_22_dan_REQ_32() {
        val sah = IsianKonten(judul = "a".repeat(10), kategori = "REGULASI", ringkasan = "a".repeat(20), isi = "a".repeat(100))
        assertTrue(ValidasiKonten.periksa(sah, 100).isEmpty())
        assertEquals(setOf(FieldKonten.ISI), ValidasiKonten.periksa(sah, 200).keys)
        assertEquals(setOf(FieldKonten.JUDUL), ValidasiKonten.periksa(sah.copy(judul = "  123456789  "), 100).keys)
        assertEquals(setOf(FieldKonten.JUDUL), ValidasiKonten.periksa(sah.copy(judul = "a".repeat(201)), 100).keys)
        assertEquals(setOf(FieldKonten.RINGKASAN), ValidasiKonten.periksa(sah.copy(ringkasan = "a".repeat(301)), 100).keys)
        assertEquals(setOf(FieldKonten.TAG), ValidasiKonten.periksa(sah.copy(tag = "#" + "a".repeat(51)), 100).keys)
        assertEquals(setOf(FieldKonten.KATEGORI), ValidasiKonten.periksa(sah.copy(kategori = null), 100).keys)
    }

    @Test
    fun url_hanya_http_atau_https() {
        listOf("", "https://www.bi.go.id", "http://a.id/x.jpg?y=1").forEach { assertTrue(it, ValidasiKonten.urlKosongAtauValid(it)) }
        listOf("abc", "javascript:alert(1)", "file:///data", "ftp://a.id/x", "https://", "https://a b.id", "https://a.id/" + "x".repeat(500))
            .forEach { assertFalse(it, ValidasiKonten.urlKosongAtauValid(it)) }
    }

    @Test
    fun form_kosong_tidak_dikirim() {
        val repo = Repo()
        val vm = JournalFormViewModel(null, repo)
        vm.kirim()
        assertEquals(setOf(FieldKonten.JUDUL, FieldKonten.KATEGORI, FieldKonten.RINGKASAN, FieldKonten.ISI), vm.state.value.galat.keys)
        assertTrue(repo.kiriman.isEmpty())
    }

    @Test
    fun edit_mengisi_data_lama_dan_mengirim_perubahan() {
        val repo = Repo()
        val vm = JournalFormViewModel(7, repo)
        assertEquals("Judul jurnal lama", vm.state.value.isian.judul)
        vm.ubah(FieldKonten.JUDUL) { it.copy(judul = " Judul jurnal baru ") }
        vm.kirim()
        val (id, form) = repo.kiriman.single()
        assertEquals(7L, id)
        assertEquals("Judul jurnal baru", form.title)
        assertEquals("SORE", form.edition)
        assertNull(form.coverImageUrl)
        assertEquals(7L, vm.state.value.tersimpan)
    }

    @Test
    fun galat_400_dari_server_ditempatkan_di_field() {
        val repo = Repo(Hasil.Gagal(400, "Data yang dikirim tidak valid", mapOf("cover_image_url" to "URL sampul harus berformat URL")))
        val vm = JournalFormViewModel(7, repo)
        vm.kirim()
        assertEquals(Teks.Isi("URL sampul harus berformat URL"), vm.state.value.galat[FieldKonten.GAMBAR])
        assertNull(vm.state.value.tersimpan)
    }

    @Test
    fun status_bookmark_dibersihkan_saat_pindah_akun() {
        val status = StatusBookmark()
        val k = KunciKonten(JenisKonten.BERITA, 1)
        status.catat(mapOf(k to 5L))
        assertEquals(5L, status.peta.value[k])
        assertNull(status.peta.value[KunciKonten(JenisKonten.JURNAL, 1)])
        status.bersihkan()
        assertTrue(status.peta.value.isEmpty())
    }
}
