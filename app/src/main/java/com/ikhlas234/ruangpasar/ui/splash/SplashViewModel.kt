package com.ikhlas234.ruangpasar.ui.splash

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SplashUiState(
    val sedangMasuk: Boolean = false,
    val pesan: String? = null,
)

class SplashViewModel(
    private val repo: AuthRepository = AuthRepository(),
) : ViewModel() {

    private val _state = MutableStateFlow(SplashUiState())
    val state: StateFlow<SplashUiState> = _state.asStateFlow()

    fun mulaiMasuk() = _state.update { it.copy(sedangMasuk = true, pesan = null) }

    fun gagalMasuk(pesan: String) = _state.update { it.copy(sedangMasuk = false, pesan = pesan) }

    fun masukDenganGoogle(idToken: String) {
        viewModelScope.launch {
            repo.loginGoogle(idToken)
                .onSuccess { data ->
                    // SEMENTARA (disetujui 15 Des 2026): layar Pilih Minat dan Beranda belum ada, jadi hasil
                    // login hanya ditampilkan sebagai pesan. Nanti diganti: is_new -> Pilih Minat, selain itu
                    // -> Beranda (SRS 3.1.2), dan token disimpan terenkripsi di DataStore (REQ-10).
                    val jenis = if (data.isNew) "akun baru" else "akun lama"
                    _state.update {
                        it.copy(sedangMasuk = false, pesan = "Login Google berhasil: ${data.user.namaLengkap} ($jenis)")
                    }
                }
                .onFailure { e -> gagalMasuk(e.message ?: "Login Google gagal") }
        }
    }

    fun pesanSudahTampil() = _state.update { it.copy(pesan = null) }
}
