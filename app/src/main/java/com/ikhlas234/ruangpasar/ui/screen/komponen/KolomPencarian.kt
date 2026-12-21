package com.ikhlas234.ruangpasar.ui.screen.komponen

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.UrutanBerita
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.GarisChip
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup

private val UrutanBerita.label: Int
    @StringRes get() = when (this) {
        UrutanBerita.TERBARU -> R.string.urutan_terbaru
        UrutanBerita.TERLAMA -> R.string.urutan_terlama
        UrutanBerita.TERSINGKAT -> R.string.urutan_tersingkat
    }

// REQ-15: input teks, pencarian suara id-ID, dan BottomSheet urutan.
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KolomPencarian(
    nilai: String,
    ubah: (String) -> Unit,
    // null: tanpa tombol urutan dan mikrofon (kolom pencarian Jurnal pada mockup).
    urutan: UrutanBerita?,
    pilihUrutan: (UrutanBerita) -> Unit,
    suaraTidakAda: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes petunjukKosong: Int = R.string.cari_berita,
) {
    var bukaUrutan by rememberSaveable { mutableStateOf(false) }
    val fokus = LocalFocusManager.current
    val petunjuk = stringResource(R.string.cari_suara_petunjuk)
    val suara = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { hasil ->
        val ucapan = hasil.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (hasil.resultCode == Activity.RESULT_OK && !ucapan.isNullOrBlank()) ubah(ucapan)
    }

    TextField(
        value = nilai,
        onValueChange = ubah,
        placeholder = {
            Text(stringResource(petunjukKosong), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        leadingIcon = { Icon(painterResource(R.drawable.ic_cari), null, Modifier.size(20.dp)) },
        trailingIcon = {
            Row {
                if (nilai.isEmpty() && urutan != null) {
                    IconButton(onClick = {
                        val niat = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                            .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                            .putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID")
                            .putExtra(RecognizerIntent.EXTRA_PROMPT, petunjuk)
                        try {
                            suara.launch(niat)
                        } catch (e: ActivityNotFoundException) {
                            suaraTidakAda()
                        }
                    }) { Icon(painterResource(R.drawable.ic_mikrofon), stringResource(R.string.cari_suara), Modifier.size(20.dp)) }
                } else if (nilai.isNotEmpty()) {
                    IconButton(onClick = { ubah("") }) {
                        Icon(painterResource(R.drawable.ic_tutup), stringResource(R.string.hapus_pencarian), Modifier.size(20.dp))
                    }
                }
                if (urutan != null) IconButton(onClick = {
                    fokus.clearFocus()
                    bukaUrutan = true
                }) {
                    Icon(
                        painterResource(R.drawable.ic_saring),
                        stringResource(R.string.urutkan),
                        Modifier.size(20.dp),
                        tint = if (urutan == UrutanBerita.TERBARU) MaterialTheme.colorScheme.onSurfaceVariant else HijauLime,
                    )
                }
            }
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { fokus.clearFocus() }),
        shape = CircleShape,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = PermukaanKartu,
            unfocusedContainerColor = PermukaanKartu,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedPlaceholderColor = TeksRedup,
            unfocusedPlaceholderColor = TeksRedup,
        ),
        modifier = modifier.fillMaxWidth(),
    )

    if (bukaUrutan) {
        ModalBottomSheet(onDismissRequest = { bukaUrutan = false }, containerColor = PermukaanKartu) {
            Column(Modifier.padding(start = 16.dp, end = 16.dp, bottom = 24.dp)) {
                Text(
                    stringResource(R.string.urutkan),
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                UrutanBerita.entries.forEach { u ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .selectable(selected = u == urutan, role = Role.RadioButton, onClick = {
                                bukaUrutan = false
                                pilihUrutan(u)
                            }),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = u == urutan, onClick = null)
                        Text(stringResource(u.label), Modifier.padding(start = 12.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun ChipSaringan(teks: String, dipilih: Boolean, tekan: () -> Unit) {
    FilterChip(
        selected = dipilih,
        onClick = tekan,
        label = { Text(teks, fontSize = 13.sp) },
        leadingIcon = if (dipilih) {
            { Icon(painterResource(R.drawable.ic_centang), null, Modifier.size(16.dp)) }
        } else null,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = ChipAktif,
            selectedLabelColor = DiAtasChipAktif,
            selectedLeadingIconColor = DiAtasChipAktif,
        ),
        border = FilterChipDefaults.filterChipBorder(enabled = true, selected = dipilih, borderColor = GarisChip),
    )
}
