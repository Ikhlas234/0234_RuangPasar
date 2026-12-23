package com.ikhlas234.ruangpasar.ui.screen.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.remote.RiwayatDto
import com.ikhlas234.ruangpasar.ui.screen.komponen.DaftarBertahap
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomPencarian
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.HistoryViewModel
import com.ikhlas234.ruangpasar.util.Waktu

// Sub-tab Riwayat AI (REQ-51)
@Composable
fun TabRiwayat(vm: HistoryViewModel, buka: (Long) -> Unit) {
    val state by vm.daftar.collectAsStateWithLifecycle()
    val q by vm.q.collectAsStateWithLifecycle()
    DaftarBertahap(
        state = state,
        kunci = RiwayatDto::id,
        segarkan = vm::segarkan,
        muatLagi = vm::muatLagi,
        teksKosong = stringResource(if (q.isBlank()) R.string.riwayat_kosong else R.string.riwayat_tidak_cocok),
        teksGagal = stringResource(R.string.riwayat_gagal),
        tombolKosong = stringResource(if (state.gagal) R.string.coba_lagi else if (q.isBlank()) R.string.muat_ulang else R.string.reset_filter),
        tekanKosong = vm::resetFilter,
        tekanCobaLagi = vm::cobaLagi,
        kepala = {
            item(key = "cari") {
                Spacer(Modifier.height(12.dp))
                KolomPencarian(q, vm::cari, null, {}, {}, petunjukKosong = R.string.cari_riwayat)
            }
        },
    ) { r ->
        Column(Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).clickable { buka(r.id) }.padding(12.dp)) {
            Text(r.title, fontSize = 15.sp, lineHeight = 21.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
            r.kontenTitle?.let {
                Text(it, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }
            Text(Waktu.tanggal(r.createdAt), fontSize = 12.sp, color = TeksRedup, modifier = Modifier.padding(top = 6.dp))
        }
    }
}
