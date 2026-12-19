package com.ikhlas234.ruangpasar.util

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.GeneralSecurityException
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

// REQ-10, SRS 5.3: token dienkripsi AES-GCM dengan kunci Android Keystore sebelum disimpan di DataStore.
// Kuncinya tidak pernah keluar dari Keystore, jadi isi DataStore tidak bisa dibaca di perangkat lain.
object KriptoToken {
    private const val PENYEDIA = "AndroidKeyStore"
    private const val ALIAS = "ruangpasar_token"
    private const val MODE = "AES/GCM/NoPadding"
    private const val PANJANG_IV = 12

    @Synchronized
    private fun kunci(): SecretKey {
        val keystore = KeyStore.getInstance(PENYEDIA).apply { load(null) }
        (keystore.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PENYEDIA).run {
            init(
                KeyGenParameterSpec.Builder(
                    ALIAS,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
            )
            generateKey()
        }
    }

    // Hasil: Base64 dari IV (12 byte, selalu baru) diikuti teks tersandi.
    fun enkripsi(teks: String): String {
        val cipher = Cipher.getInstance(MODE).apply { init(Cipher.ENCRYPT_MODE, kunci()) }
        return Base64.encodeToString(cipher.iv + cipher.doFinal(teks.toByteArray()), Base64.NO_WRAP)
    }

    // null bila data rusak atau kuncinya sudah tidak ada, sehingga pengguna cukup login ulang.
    fun dekripsi(tersandi: String): String? = try {
        val data = Base64.decode(tersandi, Base64.NO_WRAP)
        val cipher = Cipher.getInstance(MODE)
        cipher.init(Cipher.DECRYPT_MODE, kunci(), GCMParameterSpec(128, data, 0, PANJANG_IV))
        String(cipher.doFinal(data, PANJANG_IV, data.size - PANJANG_IV))
    } catch (e: GeneralSecurityException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }
}
