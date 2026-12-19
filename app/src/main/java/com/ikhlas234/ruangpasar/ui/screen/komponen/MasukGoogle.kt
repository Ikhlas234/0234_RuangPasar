package com.ikhlas234.ruangpasar.ui.screen.komponen

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.GoogleSignIn
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthViewModel
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// REQ-8: aksi tombol Google yang sama untuk Splash, Login, dialog Lupa Sandi, dan Daftar Akun.
// Pemilihan akun butuh Activity, jadi dijalankan dari Composable; hasilnya diteruskan ke ViewModel.
@Composable
fun aksiMasukGoogle(vm: AuthViewModel): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    return {
        if (vm.mulaiGoogle()) {
            scope.launch {
                try {
                    vm.masukDenganGoogle(GoogleSignIn.ambilIdToken(context))
                } catch (e: GoogleSignIn.GagalGoogle) {
                    vm.gagalGoogle(Teks.Sumber(e.pesan))
                } catch (e: CancellationException) {
                    vm.gagalGoogle(Teks.Sumber(R.string.google_dibatalkan))
                    throw e
                }
            }
        }
    }
}
