package com.ikhlas234.ruangpasar.data.google

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.ikhlas234.ruangpasar.BuildConfig

// REQ-8: Masuk/Daftar dengan Google melalui Credential Manager.
// Hasilnya Google ID token dengan audience = Web Client ID, lalu dikirim ke POST /api/auth/google.
object GoogleSignIn {

    class GagalGoogle(pesan: String) : Exception(pesan)

    suspend fun ambilIdToken(context: Context): String {
        val opsi = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false) // tampilkan semua akun Google di perangkat
            .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .setAutoSelectEnabled(false)
            .build()
        val permintaan = GetCredentialRequest.Builder()
            .addCredentialOption(opsi)
            .build()

        val hasil = try {
            CredentialManager.create(context).getCredential(context, permintaan)
        } catch (e: GetCredentialCancellationException) {
            throw GagalGoogle("Masuk dengan Google dibatalkan")
        } catch (e: NoCredentialException) {
            // Muncul bila belum ada akun Google di perangkat, atau Google belum mengenali aplikasi
            // (package name dan SHA-1 di Android Client ID).
            throw GagalGoogle("Akun Google belum bisa dipakai di aplikasi ini. Pastikan akun Google sudah ada di perangkat, lalu coba lagi.")
        } catch (e: GetCredentialException) {
            throw GagalGoogle("Masuk dengan Google gagal: ${e.message}")
        }

        val kredensial = hasil.credential
        if (kredensial is CustomCredential &&
            kredensial.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            return GoogleIdTokenCredential.createFrom(kredensial.data).idToken
        }
        throw GagalGoogle("Jenis akun tidak dikenali")
    }
}
