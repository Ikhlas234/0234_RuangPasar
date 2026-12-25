package com.ikhlas234.ruangpasar.data.remote

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.SerializationException
import retrofit2.Response
import java.io.IOException

// Penyimpanan token (dipenuhi SesiStore), dipisah supaya pembaruan token bisa diuji tanpa perangkat.
interface SimpananToken {
    suspend fun accessToken(): String?
    suspend fun refreshToken(): String?
    suspend fun simpanToken(access: String, refresh: String)

    // beriTahuNanti = pesan sesi berakhir ditampilkan saat aplikasi dibuka lagi.
    suspend fun hapusSesi(beriTahuNanti: Boolean)
}

sealed interface HasilPembaruan {
    data class Berhasil(val accessToken: String) : HasilPembaruan

    // Refresh token kedaluwarsa atau dicabut (REQ-11).
    data object Ditolak : HasilPembaruan

    // Jaringan atau server bermasalah: sesi tidak dihapus.
    data object TidakTerhubung : HasilPembaruan
}

// REQ-10: pembaruan token yang dijaga Mutex. Refresh token hanya bisa dipakai sekali (REQ-7),
// jadi beberapa request yang mendapat 401 bersamaan harus berbagi satu pembaruan.
class PembaruToken(
    private val simpanan: SimpananToken,
    private val mintaBaru: suspend (String) -> Response<ApiResponse<TokenBaru>>,
) {
    private val kunci = Mutex()
    private val _sesiBerakhir = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sesiBerakhir: SharedFlow<Unit> = _sesiBerakhir.asSharedFlow()

    // tokenGagal = access token yang baru ditolak server; null untuk memperbarui tanpa syarat (REQ-1).
    suspend fun perbarui(tokenGagal: String?): HasilPembaruan = kunci.withLock {
        if (tokenGagal != null) {
            val sekarang = simpanan.accessToken() ?: return@withLock HasilPembaruan.Ditolak
            // Sudah diperbarui oleh request lain selama menunggu giliran.
            if (sekarang != tokenGagal) return@withLock HasilPembaruan.Berhasil(sekarang)
        }
        val refresh = simpanan.refreshToken() ?: return@withLock akhiri()
        try {
            val respons = mintaBaru(refresh)
            val baru = respons.body()?.data
            when {
                respons.isSuccessful && baru != null -> {
                    simpanan.simpanToken(baru.accessToken, baru.refreshToken)
                    HasilPembaruan.Berhasil(baru.accessToken)
                }
                respons.code() == 400 || respons.code() == 401 -> akhiri()
                else -> HasilPembaruan.TidakTerhubung
            }
        } catch (e: IOException) {
            HasilPembaruan.TidakTerhubung
        } catch (e: SerializationException) {
            HasilPembaruan.TidakTerhubung
        }
    }

    // Logout: menunggu pembaruan yang sedang berjalan supaya token baru tidak tersimpan lagi sesudahnya.
    suspend fun hapusSesi() = kunci.withLock { simpanan.hapusSesi(beriTahuNanti = false) }

    // Untuk perubahan sesi lain (ganti kata sandi, hapus akun) yang tidak boleh bersamaan dengan pembaruan token.
    suspend fun denganKunci(aksi: suspend () -> Unit) = kunci.withLock { aksi() }

    private suspend fun akhiri(): HasilPembaruan {
        // Tanpa pendengar berarti aplikasi sedang ditutup dan yang meminta adalah pengecekan berkala (REQ-68).
        simpanan.hapusSesi(beriTahuNanti = _sesiBerakhir.subscriptionCount.value == 0)
        umumkanBerakhir()
        return HasilPembaruan.Ditolak
    }

    fun umumkanBerakhir() {
        _sesiBerakhir.tryEmit(Unit)
    }
}
