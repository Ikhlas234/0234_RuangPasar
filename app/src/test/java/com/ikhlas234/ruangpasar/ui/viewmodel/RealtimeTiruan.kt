package com.ikhlas234.ruangpasar.ui.viewmodel

import com.ikhlas234.ruangpasar.data.remote.BeritaDto
import com.ikhlas234.ruangpasar.data.remote.JurnalDto
import com.ikhlas234.ruangpasar.data.repository.Perubahan
import com.ikhlas234.ruangpasar.data.repository.RealtimeRepository
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.MutableSharedFlow

// Pengganti WebSocket: event dikirim langsung dari uji.
class RealtimeTiruan(
    override val berita: MutableSharedFlow<Perubahan<BeritaDto>> = MutableSharedFlow(extraBufferCapacity = 8),
    override val jurnal: MutableSharedFlow<Perubahan<JurnalDto>> = MutableSharedFlow(extraBufferCapacity = 8),
) : RealtimeRepository {
    override val muatUlang = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    var berjalan = false
    override suspend fun jalankan() {
        berjalan = true
        try {
            awaitCancellation()
        } finally {
            berjalan = false
        }
    }
}
