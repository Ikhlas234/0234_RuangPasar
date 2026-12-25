package com.ikhlas234.ruangpasar.ui.screen.help

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.ButirBantuan
import com.ikhlas234.ruangpasar.ui.screen.komponen.BannerPeringatan
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.KeadaanKosong
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomPencarian
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.HelpViewModel

// Pusat Bantuan & Edukasi Pasar, rute help_center (REQ-72)
@Composable
fun HelpCenterScreen(vm: HelpViewModel, kembali: () -> Unit) {
    val s by vm.state.collectAsStateWithLifecycle()
    val fokus = LocalFocusManager.current
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 720.dp).fillMaxSize().padding(horizontal = 16.dp)) {
            BarisAtas(kembali, stringResource(R.string.pusat_bantuan))
            // SRS 5.2: disclaimer tampil permanen, jadi diletakkan di luar daftar yang bisa digulir.
            s.isi?.let { BannerPeringatan(it.disclaimer) }
            LazyColumn(contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item(key = "cari") { KolomPencarian(s.q, vm::cari, null, {}, {}, petunjukKosong = R.string.cari_bantuan) }
                val buka: (ButirBantuan) -> Unit = { fokus.clearFocus(); vm.buka(it) }
                bagian(R.string.bantuan_faq, s.faq, buka)
                bagian(R.string.bantuan_istilah, s.istilah, buka)
                if (s.gagal) item(key = "gagal") {
                    Text(stringResource(R.string.bantuan_gagal), color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(vertical = 24.dp))
                } else if (s.isi != null && s.faq.isEmpty() && s.istilah.isEmpty()) item(key = "kosong") {
                    KeadaanKosong(stringResource(R.string.bantuan_kosong), stringResource(R.string.hapus_pencarian), { vm.cari("") })
                }
            }
        }
    }
    val terbuka = s.terbuka
    if (terbuka != null) LembarJawaban(terbuka, s.isi?.disclaimer.orEmpty(), vm::tutup)
}

private fun LazyListScope.bagian(@StringRes judul: Int, butir: List<ButirBantuan>, buka: (ButirBantuan) -> Unit) {
    if (butir.isEmpty()) return
    item(key = judul) {
        Text(stringResource(judul), fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 12.dp))
    }
    items(butir, key = { "$judul ${it.judul}" }) { b ->
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp).background(PermukaanKartu, RoundedCornerShape(12.dp)).clickable { buka(b) }.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(b.judul, Modifier.weight(1f), fontSize = 14.sp, lineHeight = 20.sp, color = MaterialTheme.colorScheme.onSurface)
            Icon(painterResource(R.drawable.ic_lanjut), null, Modifier.padding(start = 8.dp).size(20.dp), tint = TeksRedup)
        }
    }
}

// Gambar 32: jawaban lengkap beserta disclaimer edukasi.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LembarJawaban(butir: ButirBantuan, disclaimer: String, tutup: () -> Unit) {
    ModalBottomSheet(onDismissRequest = tutup, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = PermukaanKartu) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(butir.judul, fontSize = 18.sp, lineHeight = 25.sp, fontWeight = FontWeight.SemiBold)
            Text(butir.isi, fontSize = 15.sp, lineHeight = 23.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            BannerPeringatan(disclaimer)
        }
    }
}
