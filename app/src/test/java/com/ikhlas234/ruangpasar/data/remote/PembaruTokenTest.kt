package com.ikhlas234.ruangpasar.data.remote

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import retrofit2.Response
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class PembaruTokenTest {
    private class Simpanan(var access: String? = "lama", var refresh: String? = "r0") : SimpananToken {
        override suspend fun accessToken() = access
        override suspend fun refreshToken() = refresh
        override suspend fun simpanToken(access: String, refresh: String) { this.access = access; this.refresh = refresh }
        var beriTahuNanti: Boolean? = null
        override suspend fun hapusSesi(beriTahuNanti: Boolean) { access = null; refresh = null; this.beriTahuNanti = beriTahuNanti }
    }

    private fun ok(n: Int) = Response.success(ApiResponse(true, "", TokenBaru("baru$n", "r$n")))
    private fun galat(kode: Int) = Response.error<ApiResponse<TokenBaru>>(kode, "{}".toResponseBody())

    @Test
    fun sepuluh_401_bersamaan_hanya_satu_pembaruan() = runTest {
        val simpanan = Simpanan()
        var jumlah = 0
        val pembaru = PembaruToken(simpanan) { delay(100); ok(++jumlah) }
        val hasil = List(10) { async { pembaru.perbarui("lama") } }.awaitAll()
        assertEquals(1, jumlah)
        assertEquals(setOf(HasilPembaruan.Berhasil("baru1")), hasil.toSet())
        assertEquals("r1", simpanan.refresh)
    }

    @Test
    fun refresh_ditolak_menghapus_sesi_dan_memberi_tahu_sekali() = runTest {
        val simpanan = Simpanan()
        val pembaru = PembaruToken(simpanan) { galat(401) }
        var pemberitahuan = 0
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { pembaru.sesiBerakhir.collect { pemberitahuan++ } }
        List(3) { async { pembaru.perbarui("lama") } }.awaitAll().forEach { assertEquals(HasilPembaruan.Ditolak, it) }
        assertNull(simpanan.access)
        assertNull(simpanan.refresh)
        assertEquals(1, pemberitahuan)
        assertEquals(false, simpanan.beriTahuNanti)
    }

    // Pengecekan berkala saat aplikasi ditutup: pesannya disimpan untuk pembukaan berikutnya (REQ-11, REQ-68).
    @Test
    fun sesi_berakhir_tanpa_layar_diberitahukan_nanti() = runTest {
        val simpanan = Simpanan()
        assertEquals(HasilPembaruan.Ditolak, PembaruToken(simpanan) { galat(401) }.perbarui("lama"))
        assertEquals(true, simpanan.beriTahuNanti)
    }

    @Test
    fun jaringan_atau_server_bermasalah_tidak_menghapus_sesi() = runTest {
        val simpanan = Simpanan()
        assertEquals(HasilPembaruan.TidakTerhubung, PembaruToken(simpanan) { throw IOException() }.perbarui("lama"))
        assertEquals(HasilPembaruan.TidakTerhubung, PembaruToken(simpanan) { galat(500) }.perbarui("lama"))
        assertEquals("r0", simpanan.refresh)
    }
}
