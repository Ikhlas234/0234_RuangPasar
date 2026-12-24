package com.ikhlas234.ruangpasar.ui.screen.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.FileLokal
import com.ikhlas234.ruangpasar.ui.screen.komponen.KolomPencarian
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.LatarBadge
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksAbuTerang
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.FileViewModel
import com.ikhlas234.ruangpasar.util.FormatEkspor
import com.ikhlas234.ruangpasar.util.Waktu
import com.ikhlas234.ruangpasar.util.ukuranFile
import java.time.Instant

// Layar 11 mockup USER: sub-tab File Lokal (REQ-60, REQ-62)
@Composable
fun TabFileLokal(vm: FileViewModel, buka: (String) -> Unit) {
    val s by vm.daftar.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { vm.muat() }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            Modifier.widthIn(max = 720.dp).fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 12.dp, 16.dp, 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "cari") { KolomPencarian(s.q, vm::cari, null, {}, {}, petunjukKosong = R.string.cari_file) }
            item(key = "ket") { Text(stringResource(R.string.file_keterangan), fontSize = 12.sp, color = TeksRedup) }
            items(s.tampil, key = { it.nama }) { f -> KartuFile(f, vm, buka = { buka(f.nama) }) }
            if (!s.memuat && s.tampil.isEmpty()) item(key = "kosong") {
                Text(
                    stringResource(if (s.semua.isEmpty()) R.string.file_kosong else R.string.file_tidak_cocok),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                )
            }
        }
    }

    s.akanDihapus?.let { f ->
        AlertDialog(
            onDismissRequest = { vm.mintaHapus(null) },
            title = { Text(stringResource(R.string.hapus_file_tanya)) },
            text = { Text(stringResource(R.string.hapus_file_isi, f.nama)) },
            confirmButton = { TextButton(onClick = vm::hapus) { Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error) } },
            dismissButton = { TextButton(onClick = { vm.mintaHapus(null) }) { Text(stringResource(R.string.batal)) } },
        )
    }
    s.ganti?.let { g ->
        AlertDialog(
            onDismissRequest = vm::batalGanti,
            title = { Text(stringResource(R.string.ganti_nama)) },
            text = {
                OutlinedTextField(
                    value = g.nama,
                    onValueChange = vm::isiNamaBaru,
                    label = { Text(stringResource(R.string.nama_file)) },
                    suffix = { Text(".${g.file.ekstensi}") },
                    isError = !g.valid || g.galat != null,
                    supportingText = {
                        Text(g.galat?.baca(LocalContext.current) ?: stringResource(if (g.valid) R.string.petunjuk_nama_file else R.string.galat_nama_file))
                    },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
            },
            confirmButton = { TextButton(onClick = vm::gantiNama, enabled = g.valid && !g.sedangProses) { Text(stringResource(R.string.simpan)) } },
            dismissButton = { TextButton(onClick = vm::batalGanti) { Text(stringResource(R.string.batal)) } },
        )
    }
}

@Composable
private fun KartuFile(f: FileLokal, vm: FileViewModel, buka: () -> Unit) {
    var menu by remember { mutableStateOf(false) }
    val pdf = f.ekstensi == FormatEkspor.PDF.ekstensi
    Row(
        Modifier.fillMaxWidth().background(PermukaanKartu, RoundedCornerShape(12.dp)).clickable(onClick = buka).padding(start = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp).background(if (pdf) ChipAktif else LatarBadge, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
            Text(f.ekstensi.uppercase(), fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (pdf) DiAtasChipAktif else TeksAbuTerang)
        }
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(f.nama, fontSize = 14.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium, maxLines = 2, overflow = TextOverflow.Ellipsis, color = MaterialTheme.colorScheme.onSurface)
            Text(
                "${ukuranFile(f.ukuran)} · ${Waktu.tanggal(Instant.ofEpochMilli(f.diubah).toString())}",
                fontSize = 12.sp,
                color = TeksRedup,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        IconButton(onClick = { vm.mintaHapus(f) }) {
            Icon(painterResource(R.drawable.ic_hapus), stringResource(R.string.hapus), Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Box {
            IconButton(onClick = { menu = true }) {
                Icon(painterResource(R.drawable.ic_menu_lain), stringResource(R.string.menu_file), Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.ganti_nama)) },
                    leadingIcon = { Icon(painterResource(R.drawable.ic_pena), null) },
                    onClick = { menu = false; vm.mulaiGanti(f) },
                )
            }
        }
    }
}
