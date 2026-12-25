package com.ikhlas234.ruangpasar.data.remote

import com.ikhlas234.ruangpasar.BuildConfig
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.HTTP
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

// Endpoint autentikasi dan profil (Tabel 4.2). Endpoint lain ditambahkan per fitur.
interface AuthApi {
    @POST("auth/register")
    suspend fun register(@Body body: RegisterRequest): Response<ApiResponse<UserDto>>

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/google")
    suspend fun loginGoogle(@Body body: GoogleLoginRequest): Response<ApiResponse<AuthData>>

    @POST("auth/refresh")
    suspend fun refresh(@Body body: RefreshRequest): Response<ApiResponse<TokenBaru>>

    @POST("auth/logout")
    suspend fun logout(): Response<ApiResponse<JsonElement>>

    @GET("users/me")
    suspend fun profil(): Response<ApiResponse<UserDto>>

    @PUT("users/me/password")
    suspend fun ubahSandi(@Body body: UbahSandiRequest): Response<ApiResponse<TokenBaru>>

    @HTTP(method = "DELETE", path = "users/me", hasBody = true)
    suspend fun hapusAkun(@Body body: HapusAkunRequest): Response<ApiResponse<JsonElement>>

    @PUT("users/me")
    suspend fun ubahProfil(@Body body: UbahProfilRequest): Response<ApiResponse<UserDto>>
}

// Endpoint berita dan ringkasan Beranda (Tabel 4.2)
interface NewsApi {
    @GET("dashboard")
    suspend fun dashboard(): Response<ApiResponse<DashboardDto>>

    @GET("news")
    suspend fun daftar(
        @Query("q") q: String? = null,
        @Query("category") category: String? = null,
        @Query("sort") sort: String? = null,
        @Query("for_you") forYou: Boolean? = null,
        @Query("since") since: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null,
    ): Response<ApiResponse<List<BeritaDto>>>

    @GET("news/{id}")
    suspend fun detail(@Path("id") id: Long): Response<ApiResponse<BeritaDto>>

    @POST("news")
    suspend fun buat(@Body body: BeritaForm): Response<ApiResponse<BeritaDto>>

    @PUT("news/{id}")
    suspend fun ubah(@Path("id") id: Long, @Body body: BeritaForm): Response<ApiResponse<BeritaDto>>

    @DELETE("news/{id}")
    suspend fun hapus(@Path("id") id: Long): Response<ApiResponse<JsonElement>>
}

// Endpoint jurnal (Tabel 4.2)
interface JournalApi {
    @GET("journals")
    suspend fun daftar(
        @Query("q") q: String? = null,
        @Query("category") category: String? = null,
        @Query("page") page: Int? = null,
        @Query("limit") limit: Int? = null,
    ): Response<ApiResponse<List<JurnalDto>>>

    @GET("journals/{id}")
    suspend fun detail(@Path("id") id: Long): Response<ApiResponse<JurnalDto>>

    @POST("journals")
    suspend fun buat(@Body body: JurnalForm): Response<ApiResponse<JurnalDto>>

    @PUT("journals/{id}")
    suspend fun ubah(@Path("id") id: Long, @Body body: JurnalForm): Response<ApiResponse<JurnalDto>>

    @DELETE("journals/{id}")
    suspend fun hapus(@Path("id") id: Long): Response<ApiResponse<JsonElement>>
}

// Endpoint Alya AI (Tabel 4.2)
interface AiApi {
    @POST("ai/discussions")
    suspend fun tanya(@Body body: TanyaRequest): Response<ApiResponse<RiwayatDto>>

    @GET("ai/discussions")
    suspend fun daftar(@Query("q") q: String?, @Query("page") page: Int): Response<ApiResponse<List<RiwayatDto>>>

    @GET("ai/discussions/{id}")
    suspend fun detail(@Path("id") id: Long): Response<ApiResponse<RiwayatDto>>

    @PUT("ai/discussions/{id}")
    suspend fun ubah(@Path("id") id: Long, @Body body: UbahRiwayatRequest): Response<ApiResponse<RiwayatDto>>

    @DELETE("ai/discussions/{id}")
    suspend fun hapus(@Path("id") id: Long): Response<ApiResponse<JsonElement>>
}

// Endpoint koleksi (Tabel 4.2)
interface BookmarkApi {
    @GET("bookmarks")
    suspend fun daftar(@Query("q") q: String?, @Query("type") type: String?, @Query("page") page: Int): Response<ApiResponse<List<KoleksiDto>>>

    @GET("bookmarks/{id}")
    suspend fun detail(@Path("id") id: Long): Response<ApiResponse<KoleksiDto>>

    @POST("bookmarks")
    suspend fun simpan(@Body body: SimpanBookmarkRequest): Response<ApiResponse<KoleksiDto>>

    @PUT("bookmarks/{id}")
    suspend fun ubahCatatan(@Path("id") id: Long, @Body body: CatatanRequest): Response<ApiResponse<KoleksiDto>>

    @DELETE("bookmarks/{id}")
    suspend fun hapus(@Path("id") id: Long): Response<ApiResponse<JsonElement>>
}

class ApiClient(simpanan: SimpananToken) {

    // REQ-10: header Authorization disisipkan pada request terproteksi. Endpoint /auth publik
    // (register, login, google, refresh) tidak membawa token (SRS 4.3 A).
    private val penyisipToken = Interceptor { rantai ->
        val permintaan = rantai.request()
        val token = if (permintaan.publik()) null else runBlocking { simpanan.accessToken() }
        rantai.proceed(if (token == null) permintaan else permintaan.denganToken(token))
    }

    // SRS 4.4: batas waktu 15 detik untuk endpoint umum.
    private val okHttpDasar = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    // SRS 4.4: khusus pertanyaan ke Alya AI 35 detik. Server memutus panggilan Claude pada 30 detik,
    // jadi balasan 503 masih sempat diterima (REQ-49).
    private val waktuTungguAlya = Interceptor { rantai ->
        val permintaan = rantai.request()
        val tanyaAlya = permintaan.method == "POST" && permintaan.url.encodedPath.endsWith("/ai/discussions")
        (if (tanyaAlya) rantai.withReadTimeout(35, TimeUnit.SECONDS) else rantai).proceed(permintaan)
    }

    // Pembaruan token memakai klien tanpa Authenticator supaya tidak memanggil dirinya sendiri.
    private val authTanpaToken = retrofit(okHttpDasar).create(AuthApi::class.java)
    val pembaru = PembaruToken(simpanan) { authTanpaToken.refresh(RefreshRequest(it)) }

    // REQ-10: saat dibalas 401, token diperbarui satu kali lalu request diulang satu kali.
    private val pembaruOtomatis = Authenticator { _, respons ->
        val tokenGagal = respons.request.header(HEADER)?.removePrefix(AWALAN)
        if (respons.request.publik() || respons.priorResponse != null || tokenGagal == null) {
            return@Authenticator null
        }
        when (val hasil = runBlocking { pembaru.perbarui(tokenGagal) }) {
            is HasilPembaruan.Berhasil -> respons.request.denganToken(hasil.accessToken)
            else -> null
        }
    }

    private val klienUtama = okHttpDasar.newBuilder()
        .addInterceptor(waktuTungguAlya)
        .addInterceptor(penyisipToken)
        .authenticator(pembaruOtomatis)
        .build()
    private val utama = retrofit(klienUtama)

    // REQ-75, REQ-77: WebSocket /ws memakai klien yang sama, jadi header Authorization ikut terpasang dan
    // penolakan 401 saat handshake memperbarui token lebih dulu (REQ-79). Ping dari aplikasi dipakai untuk
    // mengetahui koneksi yang mati tanpa kabar, misalnya saat Wi-Fi hilang.
    private val klienRealtime = klienUtama.newBuilder().pingInterval(30, TimeUnit.SECONDS).build()

    fun bukaRealtime(pendengar: WebSocketListener): WebSocket =
        klienRealtime.newWebSocket(Request.Builder().url(BuildConfig.BASE_URL.removeSuffix("api/") + "ws").build(), pendengar)

    val auth: AuthApi = utama.create(AuthApi::class.java)
    val news: NewsApi = utama.create(NewsApi::class.java)
    val journals: JournalApi = utama.create(JournalApi::class.java)
    val ai: AiApi = utama.create(AiApi::class.java)
    val bookmarks: BookmarkApi = utama.create(BookmarkApi::class.java)

    private fun retrofit(klien: OkHttpClient) = Retrofit.Builder()
        .baseUrl(BuildConfig.BASE_URL)
        .client(klien)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private fun Request.publik() = PUBLIK.any { url.encodedPath.endsWith(it) }
    private fun Request.denganToken(token: String) = newBuilder().header(HEADER, AWALAN + token).build()

    companion object {
        // Kolom yang belum dipakai aplikasi diabaikan, bukan membuat aplikasi gagal.
        val json = Json { ignoreUnknownKeys = true }

        private const val HEADER = "Authorization"
        private const val AWALAN = "Bearer "
        private val PUBLIK = listOf("/auth/register", "/auth/login", "/auth/google", "/auth/refresh")
    }
}
