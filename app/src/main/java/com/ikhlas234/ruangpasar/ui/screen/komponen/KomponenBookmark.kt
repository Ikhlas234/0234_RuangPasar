package com.ikhlas234.ruangpasar.ui.screen.komponen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.viewmodel.BookmarkViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.MAKS_CATATAN

// REQ-44: status bookmark bersama, disediakan RuangPasarNavHost untuk semua layar.
val LocalStatusBookmark = compositionLocalOf<Map<KunciKonten, Long?>> { emptyMap() }

@Composable
fun sudahDisimpan(konten: KunciKonten): Boolean = LocalStatusBookmark.current[konten] != null

@Composable
fun IkonBookmark(konten: KunciKonten, tekan: (KunciKonten) -> Unit, modifier: Modifier = Modifier) {
    val aktif = sudahDisimpan(konten)
    IconButton(onClick = { tekan(konten) }, modifier = modifier) {
        Icon(
            painterResource(if (aktif) R.drawable.ic_bookmark_isi else R.drawable.ic_bookmark),
            stringResource(if (aktif) R.string.sudah_disimpan else R.string.belum_disimpan),
            Modifier.size(20.dp),
            tint = if (aktif) HijauLime else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

// Catatan belajar 0–2000 karakter (REQ-36, REQ-41)
@Composable
fun KolomCatatan(nilai: String, ubah: (String) -> Unit, aktif: Boolean) {
    val lebih = nilai.trim().length > MAKS_CATATAN
    OutlinedTextField(
        value = nilai,
        onValueChange = ubah,
        label = { Text(stringResource(R.string.catatan_opsional)) },
        minLines = 3,
        maxLines = 8,
        enabled = aktif,
        isError = lebih,
        supportingText = {
            Row {
                Text(if (lebih) stringResource(R.string.galat_catatan) else "", Modifier.weight(1f))
                Text("${nilai.trim().length}/$MAKS_CATATAN")
            }
        },
        shape = RoundedCornerShape(8.dp),
        modifier = Modifier.fillMaxWidth(),
    )
}

// BottomSheet 'Simpan ke Koleksi' (REQ-36) dan dialog hapus (REQ-42), dipakai dari layar mana pun.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LembarBookmark(vm: BookmarkViewModel) {
    val s by vm.state.collectAsStateWithLifecycle()

    if (s.akanDisimpan != null) {
        ModalBottomSheet(
            onDismissRequest = vm::batal,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = PermukaanKartu,
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
                Text(stringResource(R.string.belum_disimpan), fontSize = 18.sp, fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(12.dp))
                KolomCatatan(s.catatan, vm::isiCatatan, aktif = !s.sedangProses)
                // Snackbar tertutup BottomSheet, jadi galat jaringan ditampilkan di sini.
                s.pesan?.let {
                    Text(stringResource(R.string.galat_jaringan), color = MaterialTheme.colorScheme.error, fontSize = 13.sp, modifier = Modifier.padding(vertical = 8.dp))
                }
                TombolUtama(stringResource(R.string.simpan), vm::simpan, sedangProses = s.sedangProses)
            }
        }
    }

    if (s.akanDihapus != null) {
        AlertDialog(
            onDismissRequest = vm::batal,
            title = { Text(stringResource(R.string.hapus_koleksi_tanya)) },
            text = { Text(stringResource(R.string.hapus_koleksi_isi)) },
            confirmButton = {
                TextButton(onClick = vm::hapus, enabled = !s.sedangProses) {
                    Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = vm::batal) { Text(stringResource(R.string.batal)) } },
        )
    }
}
