package com.ikhlas234.ruangpasar.data.repository

import com.ikhlas234.ruangpasar.data.local.AkunTersimpan
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.data.remote.AuthApi
import com.ikhlas234.ruangpasar.data.remote.AuthData
import com.ikhlas234.ruangpasar.data.remote.GoogleLoginRequest
import com.ikhlas234.ruangpasar.data.remote.HasilPembaruan
import com.ikhlas234.ruangpasar.data.remote.LoginRequest
import com.ikhlas234.ruangpasar.data.remote.PembaruToken
import com.ikhlas234.ruangpasar.data.remote.RegisterRequest
import com.ikhlas234.ruangpasar.data.remote.UbahProfilRequest
import com.ikhlas234.ruangpasar.data.remote.UserDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withTimeoutOrNull

// Hasil pemeriksaan sesi tersimpan saat aplikasi dibuka (REQ-1)
sealed interface SesiAwal {
    data object TidakAda : SesiAwal
    data class Lanjut(val pengguna: PenggunaSesi) : SesiAwal
    data object Berakhir : SesiAwal
    data object TidakTerhubung : SesiAwal
}

interface AuthRepository {
    // REQ-11: terkirim saat refresh token kedaluwarsa atau dicabut dan sesi lokal sudah dihapus.
    val sesiBerakhir: SharedFlow<Unit>
    val akunTersimpan: Flow<AkunTersimpan?>
    val pengguna: Flow<PenggunaSesi?>
    suspend fun register(nama: String, email: String, kataSandi: String, minat: List<String>): Hasil<UserDto>
    suspend fun login(email: String, kataSandi: String): Hasil<AuthData>
    suspend fun loginGoogle(idToken: String): Hasil<AuthData>
    suspend fun simpanMinat(nama: String, minat: List<String>): Hasil<UserDto>
    suspend fun periksaSesi(): SesiAwal
    suspend fun keluar()
}

class AuthRepositoryImpl(
    private val api: AuthApi,
    private val sesi: SesiStore,
    private val pembaru: PembaruToken,
) : AuthRepository {

    override val akunTersimpan = sesi.akunTersimpan
    override val pengguna = sesi.pengguna
    override val sesiBerakhir = pembaru.sesiBerakhir

    override suspend fun register(nama: String, email: String, kataSandi: String, minat: List<String>) =
        panggil { api.register(RegisterRequest(nama, email, kataSandi, minat)) }

    override suspend fun login(email: String, kataSandi: String) =
        panggil { api.login(LoginRequest(email, kataSandi)) }.simpanSesi()

    override suspend fun loginGoogle(idToken: String) =
        panggil { api.loginGoogle(GoogleLoginRequest(idToken)) }.simpanSesi()

    override suspend fun simpanMinat(nama: String, minat: List<String>) =
        panggil { api.ubahProfil(UbahProfilRequest(nama, minat)) }
            .also { if (it is Hasil.Berhasil) sesi.minatSelesai() }

    // REQ-1: refresh token tersimpan ditukar dengan token baru sebelum Beranda dibuka.
    override suspend fun periksaSesi(): SesiAwal {
        if (!sesi.adaRefreshToken()) {
            if (!sesi.ambilTandaBerakhir()) return SesiAwal.TidakAda
            pembaru.umumkanBerakhir()
            return SesiAwal.Berakhir
        }
        return when (pembaru.perbarui(null)) {
            is HasilPembaruan.Berhasil -> sesi.pengguna.first()?.let { SesiAwal.Lanjut(it) } ?: SesiAwal.TidakAda
            HasilPembaruan.Ditolak -> SesiAwal.Berakhir
            HasilPembaruan.TidakTerhubung -> SesiAwal.TidakTerhubung
        }
    }

    // REQ-12: sesi lokal tetap dihapus walaupun request logout gagal atau terlalu lama.
    override suspend fun keluar() {
        withTimeoutOrNull(BATAS_LOGOUT_MS) { panggil { api.logout() } }
        pembaru.hapusSesi()
    }

    private suspend fun Hasil<AuthData>.simpanSesi(): Hasil<AuthData> {
        if (this is Hasil.Berhasil) sesi.simpan(data)
        return this
    }

    private companion object {
        const val BATAS_LOGOUT_MS = 5_000L
    }
}
