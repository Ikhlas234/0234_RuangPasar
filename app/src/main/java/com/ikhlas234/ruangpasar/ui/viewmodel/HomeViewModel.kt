package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.repository.AuthRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

// Beranda (SRS 3.2). Baru memuat nama pengguna; berita dan jumlah hari ini menyusul.
class HomeViewModel(repo: AuthRepository) : ViewModel() {
    val pengguna: StateFlow<PenggunaSesi?> =
        repo.pengguna.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
