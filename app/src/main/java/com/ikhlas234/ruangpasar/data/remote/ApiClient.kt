package com.ikhlas234.ruangpasar.data.remote

import com.ikhlas234.ruangpasar.BuildConfig
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import java.util.concurrent.TimeUnit

// Endpoint autentikasi (Tabel 4.2). Endpoint lain ditambahkan per fitur.
interface AuthApi {
    @POST("auth/google")
    suspend fun loginGoogle(@Body body: GoogleLoginRequest): Response<ApiResponse<AuthData>>
}

object ApiClient {
    // Kolom yang belum dipakai aplikasi (misalnya errors) diabaikan, bukan membuat aplikasi gagal.
    val json = Json { ignoreUnknownKeys = true }

    private val okHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(okHttp)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    val auth: AuthApi = retrofit.create(AuthApi::class.java)
}
