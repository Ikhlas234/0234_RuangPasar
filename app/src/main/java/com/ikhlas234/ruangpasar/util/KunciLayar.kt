package com.ikhlas234.ruangpasar.util

import android.content.Context
import android.content.ContextWrapper
import android.os.Build
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import com.ikhlas234.ruangpasar.R

// REQ-67: BiometricPrompt dengan biometrik kuat atau kredensial perangkat (PIN, pola, kata sandi).
object KunciLayar {
    // Android 9 dan 10 (API 28-29) tidak mendukung gabungan keduanya, jadi hanya biometrik yang dipakai.
    private val JENIS = if (Build.VERSION.SDK_INT in 28..29) BIOMETRIC_STRONG else BIOMETRIC_STRONG or DEVICE_CREDENTIAL

    fun didukung(context: Context) =
        BiometricManager.from(context).canAuthenticate(JENIS) == BiometricManager.BIOMETRIC_SUCCESS

    fun minta(context: Context, berhasil: () -> Unit) {
        val layar = context.fragmentActivity() ?: return
        val prompt = BiometricPrompt(layar, ContextCompat.getMainExecutor(layar), object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) = berhasil()
        })
        prompt.authenticate(
            BiometricPrompt.PromptInfo.Builder()
                .setTitle(layar.getString(R.string.kunci_judul))
                .setSubtitle(layar.getString(R.string.kunci_subjudul))
                .setAllowedAuthenticators(JENIS)
                .apply { if (JENIS and DEVICE_CREDENTIAL == 0) setNegativeButtonText(layar.getString(R.string.batal)) }
                .build()
        )
    }

    private tailrec fun Context.fragmentActivity(): FragmentActivity? = when (this) {
        is FragmentActivity -> this
        is ContextWrapper -> baseContext.fragmentActivity()
        else -> null
    }
}
