package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.local.AkunTersimpan
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.data.remote.ApiClient
import com.ikhlas234.ruangpasar.data.remote.ApiResponse
import com.ikhlas234.ruangpasar.data.remote.AuthApi
import com.ikhlas234.ruangpasar.data.remote.AuthData
import com.ikhlas234.ruangpasar.data.remote.GoogleLoginRequest
import com.ikhlas234.ruangpasar.data.remote.LoginRequest
import com.ikhlas234.ruangpasar.data.remote.RegisterRequest
import com.ikhlas234.ruangpasar.data.remote.UbahProfilRequest
import com.ikhlas234.ruangpasar.data.remote.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.JsonElement
import retrofit2.Response
import java.io.IOException

sealed interface Hasil<out T> {
    data class Berhasil<T>(val data: T) : Hasil<T>

    // kode = status HTTP; galat = pesan per field dari backend (SRS 4.4).
    data class Gagal(val kode: Int, val pesan: String, val galat: Map<String, String> = emptyMap()) : Hasil<Nothing>

    // Server mati atau tidak ada jaringan: Snackbar dengan aksi 'Coba Lagi' (SRS 4.1).
    data object TidakTerhubung : Hasil<Nothing>
}

interface AuthRepository {
    val akunTersimpan: Flow<AkunTersimpan?>
    val pengguna: Flow<PenggunaSesi?>
    suspend fun register(nama: String, email: String, kataSandi: String, minat: List<String>): Hasil<UserDto>
    suspend fun login(email: String, kataSandi: String): Hasil<AuthData>
    suspend fun loginGoogle(idToken: String): Hasil<AuthData>
    suspend fun simpanMinat(nama: String, minat: List<String>): Hasil<UserDto>
}

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val sesi: SesiStore,
) : AuthRepository {

    override val akunTersimpan = sesi.akunTersimpan
    override val pengguna = sesi.pengguna

    override suspend fun register(nama: String, email: String, kataSandi: String, minat: List<String>) =
        panggil { api.register(RegisterRequest(nama, email, kataSandi, minat)) }

    override suspend fun login(email: String, kataSandi: String) =
        panggil { api.login(LoginRequest(email, kataSandi)) }.simpanSesi()

    override suspend fun loginGoogle(idToken: String) =
        panggil { api.loginGoogle(GoogleLoginRequest(idToken)) }.simpanSesi()

    override suspend fun simpanMinat(nama: String, minat: List<String>) =
        panggil { api.ubahProfil(UbahProfilRequest(nama, minat)) }

    private suspend fun Hasil<AuthData>.simpanSesi(): Hasil<AuthData> {
        if (this is Hasil.Berhasil) sesi.simpan(data)
        return this
    }

    private suspend fun <T> panggil(permintaan: suspend () -> Response<ApiResponse<T>>): Hasil<T> = try {
        val respons = permintaan()
        val isi = respons.body()?.data
        if (respons.isSuccessful && isi != null) Hasil.Berhasil(isi)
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

    private companion object {
        const val PESAN_UMUM = "Terjadi kesalahan pada server"
    }
}
