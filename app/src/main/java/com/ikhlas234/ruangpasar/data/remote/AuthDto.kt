package com.ikhlas234.ruangpasar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Amplop respons backend (SRS 4.4): { success, message, data, meta?, errors? }
@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
    val errors: List<GalatField> = emptyList(),
    val meta: MetaHalaman? = null,
)

@Serializable
data class GalatField(val field: String, val message: String)

// POST /api/auth/register (Tabel 4.2)
@Serializable
data class RegisterRequest(
    @SerialName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val password: String,
    val interests: List<String>,
)

// POST /api/auth/login (Tabel 4.2)
@Serializable
data class LoginRequest(val email: String, val password: String)

// POST /api/auth/google (Tabel 4.2)
@Serializable
data class GoogleLoginRequest(@SerialName("id_token") val idToken: String)

// POST /api/auth/refresh (REQ-7): refresh token lama ditukar dengan pasangan baru
@Serializable
data class RefreshRequest(@SerialName("refresh_token") val refreshToken: String)

@Serializable
data class TokenBaru(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
)

// PUT /api/users/me (REQ-65), dipakai pengguna Google baru setelah memilih minat
@Serializable
data class UbahProfilRequest(
    @SerialName("nama_lengkap") val namaLengkap: String,
    val interests: List<String>,
)

// Objek user (REQ-5)
@Serializable
data class UserDto(
    @SerialName("id_user") val idUser: Long,
    @SerialName("nama_lengkap") val namaLengkap: String,
    val email: String,
    val role: String,
    val interests: List<String> = emptyList(),
)

// Balasan login (REQ-5) dan login Google (REQ-8, dengan is_new)
@Serializable
data class AuthData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: UserDto,
    @SerialName("is_new") val isNew: Boolean = false,
)
