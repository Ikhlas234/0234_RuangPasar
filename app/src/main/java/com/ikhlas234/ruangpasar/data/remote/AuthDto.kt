package com.ikhlas234.ruangpasar.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Amplop respons backend (SRS 4.4): { success, message, data, meta?, errors? }
@Serializable
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null,
)

// POST /api/auth/google (Tabel 4.2): { id_token }
@Serializable
data class GoogleLoginRequest(
    @SerialName("id_token") val idToken: String,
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

// Balasan login Google (REQ-8): token, user, dan is_new
@Serializable
data class AuthData(
    @SerialName("access_token") val accessToken: String,
    @SerialName("refresh_token") val refreshToken: String,
    val user: UserDto,
    @SerialName("is_new") val isNew: Boolean = false,
)
