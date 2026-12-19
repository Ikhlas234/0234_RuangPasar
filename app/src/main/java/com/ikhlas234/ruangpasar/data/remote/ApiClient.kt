package com.ikhlas234.ruangpasar.data.remote

import com.ikhlas234.ruangpasar.BuildConfig
import com.ikhlas234.ruangpasar.data.local.SesiStore
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT
import java.util.concurrent.TimeUnit

// Endpoint autentikasi dan profil (Tabel 4.2). Endpoint lain ditambahkan per fitur.
interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/google")
    suspend fun loginGoogle(@Body body: GoogleLoginRequest): Response<ApiResponse<AuthData>>

    @PUT("users/me")
    suspend fun ubahProfil(@Body body: UbahProfilRequest): Response<ApiResponse<UserDto>>
}

class ApiClient(private val sesi: SesiStore) {

    // REQ-10: header Authorization disisipkan pada request terproteksi. Endpoint /auth publik
    // (register, login, google, refresh) tidak membawa token (SRS 4.3 A).
    private val penyisipToken = Interceptor { rantai ->
        val permintaan = rantai.request()
        val publik = PUBLIK.any { permintaan.url.encodedPath.endsWith(it) }
        val token = if (publik) null else runBlocking { sesi.accessToken() }
        rantai.proceed(
            if (token == null) permintaan
            else permintaan.newBuilder().header("Authorization", "Bearer $token").build()
        )
    }

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .addInterceptor(penyisipToken)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttp)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val auth: AuthApi = retrofit.create(AuthApi::class.java)

    companion object {
        // Kolom yang belum dipakai aplikasi diabaikan, bukan membuat aplikasi gagal.
        val json = Json { ignoreUnknownKeys = true }

        private val PUBLIK = listOf("/auth/register", "/auth/login", "/auth/google", "/auth/refresh")
    }
}
