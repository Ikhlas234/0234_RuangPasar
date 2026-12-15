package com.ikhlas234.ruangpasar.data

import com.ikhlas234.ruangpasar.data.remote.ApiClient
import com.ikhlas234.ruangpasar.data.remote.ApiResponse
import com.ikhlas234.ruangpasar.data.remote.AuthData
import com.ikhlas234.ruangpasar.data.remote.GoogleLoginRequest
import kotlinx.serialization.json.JsonElement
import java.io.IOException

class AuthRepository {

    // REQ-8: kirim ID token Google ke backend. Pesan galat diambil dari amplop respons backend,
    // misalnya 403 "Akun ADMIN hanya dapat masuk dengan email dan kata sandi".
    suspend fun loginGoogle(idToken: String): Result<AuthData> = try {
        val respons = ApiClient.auth.loginGoogle(GoogleLoginRequest(idToken))
        val isi = respons.body()?.data
        if (respons.isSuccessful && isi != null) {
            Result.success(isi)
        } else {
            Result.failure(Exception(pesanGalat(respons.errorBody()?.string())))
        }
    } catch (e: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server. Periksa koneksi lalu coba lagi."))
    }

    private fun pesanGalat(teks: String?): String = try {
        ApiClient.json.decodeFromString<ApiResponse<JsonElement>>(teks.orEmpty()).message
    } catch (e: Exception) {
        "Terjadi kesalahan pada server"
    }
}
