package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.remote.ApiClient
import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.EventDto
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.SerializationException
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

// REQ-78: konten yang diterbitkan, disunting, atau dihapus ADMIN.
sealed interface Perubahan<out T> {
    val id: Long

    data class Disimpan<T>(override val id: Long, val isi: T, val baru: Boolean) : Perubahan<T>
    data class Dihapus(override val id: Long) : Perubahan<Nothing>
}

interface RealtimeRepository {
    val berita: Flow<Perubahan<BeritaDto>>
    val jurnal: Flow<Perubahan<JurnalDto>>

    // Tanda bahwa daftar perlu dimuat ulang lewat REST API (REQ-79).
    val muatUlang: Flow<Unit>

    // Membuka koneksi dan menjaganya tetap tersambung sampai dibatalkan.
    suspend fun jalankan()
}

// Pembaruan real-time (SRS 3.8). Data event hanya diteruskan sebagai Flow, tidak disimpan (REQ-80).
class RealtimeRepositoryImpl(
    private val buka: (WebSocketListener) -> WebSocket,
    private val news: NewsRepository,
    private val journals: JournalRepository,
) : RealtimeRepository {

    private val beritaServer = MutableSharedFlow<Perubahan<BeritaDto>>(extraBufferCapacity = 16)
    private val jurnalServer = MutableSharedFlow<Perubahan<JurnalDto>>(extraBufferCapacity = 16)

    // Perubahan yang dibuat ADMIN di perangkat ini sendiri ikut digabung, supaya tetap tampil
    // walaupun WebSocket sedang terputus.
    override val berita = merge(news.perubahan, beritaServer)
    override val jurnal = merge(journals.perubahan, jurnalServer)

    private val _muatUlang = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val muatUlang = _muatUlang.asSharedFlow()

    private var pernahTersambung = false

    // REQ-79: bila putus, menyambung ulang dengan jeda 1, 2, 4, ... maksimal 30 detik. Selama terputus,
    // daftar dimuat ulang lewat REST API setiap 60 detik.
    override suspend fun jalankan() = coroutineScope {
        var jeda = JEDA_AWAL_MS
        var cadangan: Job? = null
        while (true) {
            if (cadangan == null) cadangan = launch {
                while (true) {
                    delay(JEDA_CADANGAN_MS)
                    _muatUlang.emit(Unit)
                }
            }
            koneksi().collect { sinyal ->
                if (sinyal is Sinyal.Pesan) return@collect terima(sinyal.teks)
                jeda = JEDA_AWAL_MS
                cadangan?.cancel()
                cadangan = null
                // Event yang terbit selama terputus atau di latar belakang tidak dikirim ulang server.
                if (pernahTersambung) _muatUlang.emit(Unit)
                pernahTersambung = true
            }
            delay(jeda)
            jeda = (jeda * 2).coerceAtMost(JEDA_MAKS_MS)
        }
    }

    private sealed interface Sinyal {
        data object Tersambung : Sinyal
        data class Pesan(val teks: String) : Sinyal
    }

    // Satu koneksi WebSocket. Flow selesai saat koneksi putus, dan koneksi ditutup saat Flow dibatalkan.
    private fun koneksi(): Flow<Sinyal> = callbackFlow {
        val soket = buka(object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                trySend(Sinyal.Tersambung)
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                trySend(Sinyal.Pesan(text))
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                close()
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                close()
            }
        })
        awaitClose { soket.close(TUTUP_NORMAL, null) }
    }.buffer(Channel.UNLIMITED)

    private suspend fun terima(teks: String) {
        val e = try {
            ApiClient.json.decodeFromString<EventDto>(teks)
        } catch (e: SerializationException) {
            return
        }
        val baru = e.event.endsWith(".created")
        when (e.event) {
            "news.created", "news.updated" -> {
                // Isi event langsung ditampilkan, lalu tag, penulis, dan isi lengkapnya dilengkapi lewat REST API.
                beritaServer.emit(Perubahan.Disimpan(e.data.id, e.data.keBerita(), baru))
                lengkapi { news.detail(e.data.id) }?.let { beritaServer.emit(Perubahan.Disimpan(e.data.id, it, baru)) }
            }
            "journal.created", "journal.updated" -> {
                jurnalServer.emit(Perubahan.Disimpan(e.data.id, e.data.keJurnal(), baru))
                lengkapi { journals.detail(e.data.id) }?.let { jurnalServer.emit(Perubahan.Disimpan(e.data.id, it, baru)) }
            }
            "news.deleted" -> beritaServer.emit(Perubahan.Dihapus(e.data.id))
            "journal.deleted" -> jurnalServer.emit(Perubahan.Dihapus(e.data.id))
        }
    }

    // Dibatasi waktunya supaya event berikutnya tidak tertahan saat server lambat.
    private suspend fun <T> lengkapi(ambil: suspend () -> Hasil<T>): T? =
        withTimeoutOrNull(BATAS_LENGKAPI_MS) { (ambil() as? Hasil.Berhasil)?.data }

    private companion object {
        const val BATAS_LENGKAPI_MS = 3_000L
        const val JEDA_AWAL_MS = 1_000L
        const val JEDA_MAKS_MS = 30_000L
        const val JEDA_CADANGAN_MS = 60_000L
        const val TUTUP_NORMAL = 1000
    }
}
