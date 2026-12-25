package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.ui.viewmodel.BeritaTiruan
import com.ikhlas234.ruangpasar.ui.viewmodel.berita
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException
import java.lang.reflect.Proxy

// Menjaga koneksi WebSocket (REQ-77, REQ-79) dan mengubah pesan menjadi perubahan (REQ-76)
@OptIn(ExperimentalCoroutinesApi::class)
class RealtimeRepositoryTest {

    private class Soket(val pendengar: WebSocketListener) : WebSocket {
        var ditutup = false
        override fun request() = Request.Builder().url("http://localhost/ws").build()
        override fun queueSize() = 0L
        override fun send(text: String) = true
        override fun send(bytes: okio.ByteString) = true
        override fun close(code: Int, reason: String?) = true.also { ditutup = true }
        override fun cancel() { ditutup = true }
        fun tersambung() = pendengar.onOpen(this, Response.Builder().request(request()).protocol(Protocol.HTTP_1_1).code(101).message("").build())
        fun putus() = pendengar.onFailure(this, IOException(), null)
        fun pesan(teks: String) = pendengar.onMessage(this, teks)
    }

    private val soket = mutableListOf<Soket>()
    private val waktuBuka = mutableListOf<Long>()
    private val news = BeritaTiruan(listOf(berita(5).copy(content = "Lengkap")))
    private val journals = Proxy.newProxyInstance(javaClass.classLoader, arrayOf(JournalRepository::class.java)) { _, f, _ ->
        if (f.name == "getPerubahan") kotlinx.coroutines.flow.MutableSharedFlow<Any>() else Hasil.TidakTerhubung
    } as JournalRepository

    private fun TestScope.repo() = RealtimeRepositoryImpl({ p -> Soket(p).also { soket += it; waktuBuka += currentTime } }, news, journals)

    @Test
    fun jeda_sambung_ulang_1_2_4_sampai_30_detik() = runTest(UnconfinedTestDispatcher()) {
        val pekerjaan = launch { repo().jalankan() }
        val jeda = List(7) {
            val mulai = currentTime
            soket.last().putus()
            val jumlah = soket.size
            while (soket.size == jumlah) advanceTimeBy(100)
            waktuBuka.last() - mulai
        }
        assertEquals(listOf(1L, 2L, 4L, 8L, 16L, 30L, 30L).map { it * 1000 }, jeda)
        // Setelah tersambung, jedanya kembali ke 1 detik.
        soket.last().tersambung()
        val mulai = currentTime
        soket.last().putus()
        advanceTimeBy(1_001)
        assertEquals(1000L, waktuBuka.last() - mulai)
        pekerjaan.cancel()
    }

    @Test
    fun cadangan_60_detik_hanya_selama_terputus() = runTest(UnconfinedTestDispatcher()) {
        val repo = repo()
        val tanda = mutableListOf<Long>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { repo.muatUlang.collect { tanda += currentTime } }
        val pekerjaan = launch { repo.jalankan() }
        soket.last().tersambung()
        advanceTimeBy(300_000)
        assertTrue(tanda.isEmpty()) // sambungan pertama: daftar baru saja dimuat, tidak perlu diulang
        soket.last().putus()
        // Selama terputus: percobaan sambung terus gagal.
        repeat(1300) { if (!soket.last().ditutup) soket.last().putus(); advanceTimeBy(100) }
        assertEquals(2, tanda.size)
        assertEquals(60_000L, tanda[1] - tanda[0])
        while (soket.last().ditutup) advanceTimeBy(100)
        soket.last().tersambung()
        assertEquals(3, tanda.size) // sekali setelah tersambung lagi, untuk event yang terlewat
        advanceTimeBy(300_000)
        assertEquals(3, tanda.size)
        pekerjaan.cancel()
        assertTrue(soket.last().ditutup)
    }

    @Test
    fun pesan_menjadi_perubahan_dan_yang_rusak_diabaikan() = runTest(UnconfinedTestDispatcher()) {
        val repo = repo()
        val hasil = mutableListOf<Perubahan<*>>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { repo.berita.toList(hasil) }
        val pekerjaan = launch { repo.jalankan() }
        soket.last().tersambung()
        listOf("bukan json", "{}", """{"event":"news.created","data":{}}""", """{"event":"lain","data":{"id":1}}""", """[1,2]""").forEach(soket.last()::pesan)
        assertTrue(hasil.isEmpty())
        soket.last().pesan("""{"event":"news.created","data":{"id":5,"title":"Judul","category":"SAHAM_IDX","summary":"R","image_url":null,"read_minutes":1,"is_featured":false,"created_at":"2026-12-25T00:00:00Z"},"at":"2026-12-25T00:00:00Z"}""")
        soket.last().pesan("""{"event":"news.deleted","data":{"id":5},"at":"x"}""")
        assertEquals(3, hasil.size)
        val (event, lengkap, dihapus) = hasil
        assertTrue(event is Perubahan.Disimpan && event.baru)
        assertEquals("Lengkap", ((lengkap as Perubahan.Disimpan).isi as com.ikhlas234.ruangpasar.data.remote.BeritaDto).content)
        assertEquals(Perubahan.Dihapus(5), dihapus)
        assertFalse(soket.last().ditutup)
        pekerjaan.cancel()
    }
}
