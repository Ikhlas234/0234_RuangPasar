package com.ikhlas234.ruangpasar.ui.screen.komponen

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup

// Kerangka Detail Berita dan Detail Jurnal: tombol kembali, bookmark, menu ADMIN (Edit/Hapus), dan isi yang bisa digulir.
@Composable
fun KerangkaDetail(
    memuat: Boolean,
    tidakAda: Boolean,
    teksTidakAda: String,
    tersimpan: Boolean,
    admin: Boolean,
    menghapus: Boolean,
    judulHapus: String,
    kembali: () -> Unit,
    tekanBookmark: () -> Unit,
    edit: () -> Unit,
    hapus: () -> Unit,
    isi: @Composable ColumnScope.() -> Unit,
) {
    var menu by rememberSaveable { mutableStateOf(false) }
    var tanyaHapus by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = kembali) {
                Icon(painterResource(R.drawable.ic_kembali), stringResource(R.string.kembali), tint = MaterialTheme.colorScheme.onBackground)
            }
            Box(Modifier.weight(1f))
            if (!tidakAda && !memuat) {
                IconButton(onClick = tekanBookmark) {
                    Icon(
                        painterResource(if (tersimpan) R.drawable.ic_bookmark_isi else R.drawable.ic_bookmark),
                        stringResource(if (tersimpan) R.string.sudah_disimpan else R.string.belum_disimpan),
                        tint = if (tersimpan) HijauLime else MaterialTheme.colorScheme.onBackground,
                    )
                }
                // REQ-21, REQ-34: menu Edit dan Hapus hanya dirender untuk ADMIN.
                if (admin) Box {
                    IconButton(onClick = { menu = true }, enabled = !menghapus) {
                        Icon(painterResource(R.drawable.ic_menu_lain), stringResource(R.string.menu_admin), tint = MaterialTheme.colorScheme.onBackground)
                    }
                    DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.edit)) },
                            leadingIcon = { Icon(painterResource(R.drawable.ic_pena), null) },
                            onClick = { menu = false; edit() },
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error) },
                            leadingIcon = { Icon(painterResource(R.drawable.ic_hapus), null, tint = MaterialTheme.colorScheme.error) },
                            onClick = { menu = false; tanyaHapus = true },
                        )
                    }
                }
            }
        }
        when {
            memuat -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            tidakAda -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(teksTidakAda, color = TeksRedup) }
            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier.widthIn(max = 720.dp).fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
                    content = isi,
                )
            }
        }
    }

    // SRS 4.1: operasi destruktif didahului AlertDialog (REQ-24, REQ-33).
    if (tanyaHapus) {
        AlertDialog(
            onDismissRequest = { tanyaHapus = false },
            title = { Text(judulHapus) },
            text = { Text(stringResource(R.string.hapus_isi)) },
            confirmButton = {
                TextButton(onClick = { tanyaHapus = false; hapus() }) {
                    Text(stringResource(R.string.hapus), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = { TextButton(onClick = { tanyaHapus = false }) { Text(stringResource(R.string.batal)) } },
        )
    }
}

// Isi berita/jurnal: paragraf dipisah baris kosong.
@Composable
fun IsiArtikel(teks: String) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        teks.split(Regex("\\n\\s*\\n|\\n")).map(String::trim).filter(String::isNotEmpty).forEach {
            Text(it, fontSize = 15.sp, lineHeight = 24.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun BarisMeta(teks: String) {
    Text(teks, fontSize = 12.sp, color = TeksRedup, modifier = Modifier.padding(top = 6.dp, bottom = 16.dp))
}

@Composable
fun JudulArtikel(teks: String) {
    Text(
        teks,
        fontSize = 22.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(top = 10.dp),
    )
}

// REQ-20: tautan sumber dibuka di browser. Hanya alamat http/https yang dibuka.
fun bukaTautan(context: android.content.Context, url: String, gagal: () -> Unit) {
    val alamat = Uri.parse(url)
    if (alamat.scheme !in setOf("http", "https")) return gagal()
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, alamat).addCategory(Intent.CATEGORY_BROWSABLE))
    } catch (e: ActivityNotFoundException) {
        gagal()
    }
}

@Composable
fun konteks() = LocalContext.current
