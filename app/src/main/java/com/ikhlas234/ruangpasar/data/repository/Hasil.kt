package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.remote.ApiClient
import com.ikhlas234.ruangpasar.data.remote.ApiResponse
import com.ikhlas234.ruangpasar.data.remote.Halaman
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import java.io.IOException

// Hasil panggilan REST API yang dipakai semua Repository.
sealed interface Hasil<out T> {
    data class Berhasil<T>(val data: T) : Hasil<T>

    // kode = status HTTP; galat = pesan per field dari backend (SRS 4.4).
    data class Gagal(val kode: Int, val pesan: String, val galat: Map<String, String> = emptyMap()) : Hasil<Nothing>

    // Server mati atau tidak ada jaringan: Snackbar dengan aksi 'Coba Lagi' (SRS 4.1).
    data object TidakTerhubung : Hasil<Nothing>
}

private const val PESAN_UMUM = "Terjadi kesalahan pada server"

internal suspend fun <T> panggil(permintaan: suspend () -> Response<ApiResponse<T>>): Hasil<T> = try {
    val respons = permintaan()
    val isi = respons.body()?.data
    if (respons.isSuccessful && isi != null) Hasil.Berhasil(isi)
    else bacaGalat(respons.code(), respons.errorBody()?.string())
} catch (e: IOException) {
    Hasil.TidakTerhubung
} catch (e: SerializationException) {
    Hasil.Gagal(0, PESAN_UMUM)
}

// Daftar dengan meta paging (REQ-18, REQ-29)
internal suspend fun <T> panggilHalaman(permintaan: suspend () -> Response<ApiResponse<List<T>>>): Hasil<Halaman<T>> = try {
    val respons = permintaan()
    val isi = respons.body()
    if (respons.isSuccessful && isi?.data != null) Hasil.Berhasil(Halaman(isi.data, isi.meta?.total ?: isi.data.size))
    else bacaGalat(respons.code(), respons.errorBody()?.string())
} catch (e: IOException) {
    Hasil.TidakTerhubung
} catch (e: SerializationException) {
    Hasil.Gagal(0, PESAN_UMUM)
}

// Permintaan yang hanya membalas pesan, misalnya DELETE.
internal suspend fun panggilPesan(permintaan: suspend () -> Response<ApiResponse<JsonElement>>): Hasil<String> = try {
    val respons = permintaan()
    val isi = respons.body()
    if (respons.isSuccessful && isi != null) Hasil.Berhasil(isi.message)
    else bacaGalat(respons.code(), respons.errorBody()?.string())
} catch (e: IOException) {
    Hasil.TidakTerhubung
} catch (e: SerializationException) {
    Hasil.Gagal(0, PESAN_UMUM)
}

private fun bacaGalat(kode: Int, teks: String?): Hasil.Gagal = try {
    val isi = ApiClient.json.decodeFromString<ApiResponse<JsonElement>>(teks.orEmpty())
    Hasil.Gagal(kode, isi.message, isi.errors.associate { it.field to it.message })
} catch (e: SerializationException) {
    Hasil.Gagal(kode, PESAN_UMUM)
}
