package com.ikhlas234.ruangpasar.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.data.repository.RealtimeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

// REQ-77: koneksi WebSocket hanya dibuka selama ada pengguna yang login, dan ditutup saat logout.
class RealtimeViewModel(private val realtime: RealtimeRepository, private val pengguna: Flow<PenggunaSesi?>) : ViewModel() {

    // Dijalankan RuangPasarNavHost selama aplikasi di foreground, dan dibatalkan saat ke background.
    suspend fun jalankan() = pengguna.map { it != null }.distinctUntilChanged().collectLatest { masuk ->
        if (masuk) realtime.jalankan()
    }
}
