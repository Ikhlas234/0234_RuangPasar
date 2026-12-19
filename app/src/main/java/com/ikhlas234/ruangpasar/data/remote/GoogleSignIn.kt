package com.ikhlas234.ruangpasar.data.remote

import android.content.Context
import androidx.annotation.StringRes
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.credentials.exceptions.NoCredentialException
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException
import com.ikhlas234.ruangpasar.BuildConfig
import com.ikhlas234.ruangpasar.R

// REQ-8: Masuk/Daftar dengan Google melalui Credential Manager.
// Hasilnya Google ID token dengan audience = Web Client ID, lalu dikirim ke POST /api/auth/google.
object GoogleSignIn {

    class GagalGoogle(@StringRes val pesan: Int) : Exception()

    suspend fun ambilIdToken(context: Context): String {
        val opsi = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false) // tampilkan semua akun Google di perangkat
            .setServerClientId(BuildConfig.GOOGLE_WEB_CLIENT_ID)
            .setAutoSelectEnabled(false)
            .build()
        val permintaan = GetCredentialRequest.Builder().addCredentialOption(opsi).build()

        val kredensial = try {
            CredentialManager.create(context).getCredential(context, permintaan).credential
        } catch (e: GetCredentialCancellationException) {
            throw GagalGoogle(R.string.google_dibatalkan)
        } catch (e: NoCredentialException) {
            // Belum ada akun Google di perangkat, atau Google belum mengenali aplikasi
            // (package name dan SHA-1 di Android Client ID).
            throw GagalGoogle(R.string.google_tidak_ada_akun)
        } catch (e: GetCredentialException) {
            throw GagalGoogle(R.string.google_gagal)
        }

        if (kredensial is CustomCredential &&
            kredensial.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            try {
                return GoogleIdTokenCredential.createFrom(kredensial.data).idToken
            } catch (e: GoogleIdTokenParsingException) {
                throw GagalGoogle(R.string.google_gagal)
            }
        }
        throw GagalGoogle(R.string.google_gagal)
    }
}
