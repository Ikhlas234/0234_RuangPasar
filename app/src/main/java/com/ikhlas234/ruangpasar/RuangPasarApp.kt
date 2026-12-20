package com.ikhlas234.ruangpasar

import android.app.Application
import com.ikhlas234.ruangpasar.data.local.SesiStore
import com.ikhlas234.ruangpasar.data.remote.ApiClient
import com.ikhlas234.ruangpasar.data.repository.AuthRepository
import com.ikhlas234.ruangpasar.data.repository.AuthRepositoryImpl

// Menyediakan satu objek Repository untuk seluruh aplikasi.
class RuangPasarApp : Application() {
    private val sesi by lazy { SesiStore(this) }
    private val api by lazy { ApiClient(sesi) }
    val authRepository: AuthRepository by lazy { AuthRepositoryImpl(api.auth, sesi, api.pembaru) }
}
