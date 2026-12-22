package com.ikhlas234.ruangpasar.ui.screen.komponen

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.GarisField
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.FieldKonten
import com.ikhlas234.ruangpasar.ui.viewmodel.FormKontenViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.FormUiState
import com.ikhlas234.ruangpasar.util.EdisiJurnal

// Kerangka Form Berita (A2, A4) dan Form Jurnal (A6): judul layar, isi, tombol Publikasikan/Simpan Perubahan.
@Composable
fun KerangkaFormKonten(judul: String, state: FormUiState, kembali: () -> Unit, kirim: () -> Unit, isi: @Composable ColumnScope.() -> Unit) {
    val fokus = LocalFocusManager.current
    KerangkaForm {
        BarisAtas(kembali, judul)
        if (state.memuat) {
            Box(Modifier.fillMaxSize().padding(48.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            return@KerangkaForm
        }
        Column(Modifier.padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = isi)
        Spacer(Modifier.height(16.dp))
        TombolUtama(
            stringResource(if (state.edit) R.string.simpan_perubahan else R.string.publikasikan),
            onClick = { fokus.clearFocus(); kirim() },
            sedangProses = state.menyimpan,
        )
        Spacer(Modifier.height(24.dp))
    }
}

// Field teks dengan petunjuk atau galat di kiri bawah dan penghitung karakter di kanan bawah.
@Composable
fun KolomKonten(
    nilai: String,
    ubah: (String) -> Unit,
    @StringRes label: Int,
    state: FormUiState,
    field: FieldKonten,
    @StringRes petunjuk: Int? = null,
    maksimal: Int? = null,
    hitung: Boolean = false,
    baris: Int = 1,
    url: Boolean = false,
) {
    val galat = state.galat[field]?.baca(LocalContext.current)
    val bawah = galat ?: petunjuk?.let { stringResource(it) }
    OutlinedTextField(
        value = nilai,
        onValueChange = ubah,
        label = { Text(stringResource(label)) },
        placeholder = if (url) ({ Text("https://") }) else null,
        leadingIcon = if (url) ({ Icon(painterResource(R.drawable.ic_buka_tautan), null, Modifier.size(20.dp)) }) else null,
        isError = galat != null,
        supportingText = if (bawah == null && !hitung) null else ({
            Row {
                Text(bawah.orEmpty(), Modifier.weight(1f))
                if (hitung) Text(if (maksimal != null) "${nilai.trim().length}/$maksimal" else "${nilai.trim().length}")
            }
        }),
        singleLine = baris == 1,
        minLines = baris,
        enabled = !state.menyimpan,
        keyboardOptions = KeyboardOptions(
            capitalization = if (url) KeyboardCapitalization.None else KeyboardCapitalization.Sentences,
            keyboardType = if (url) KeyboardType.Uri else KeyboardType.Text,
            imeAction = if (baris == 1) ImeAction.Next else ImeAction.Default,
        ),
        shape = RoundedCornerShape(8.dp),
        colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = GarisField),
        modifier = Modifier.fillMaxWidth(),
    )
}

// Dropdown kategori: pilihan = kode kategori ke label (Tabel B.3)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilihKategori(pilihan: List<Pair<String, Int>>, state: FormUiState, vm: FormKontenViewModel) {
    var buka by remember { mutableStateOf(false) }
    val galat = state.galat[FieldKonten.KATEGORI]?.baca(LocalContext.current)
    val aktif = pilihan.find { it.first == state.isian.kategori }
    ExposedDropdownMenuBox(expanded = buka, onExpandedChange = { if (!state.menyimpan) buka = it }) {
        OutlinedTextField(
            value = aktif?.let { stringResource(it.second) }.orEmpty(),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.kategori)) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(buka) },
            isError = galat != null,
            supportingText = galat?.let { { Text(it) } },
            shape = RoundedCornerShape(8.dp),
            colors = OutlinedTextFieldDefaults.colors(unfocusedBorderColor = GarisField),
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
        )
        ExposedDropdownMenu(expanded = buka, onDismissRequest = { buka = false }) {
            pilihan.forEach { (kode, label) ->
                DropdownMenuItem(
                    text = { Text(stringResource(label)) },
                    onClick = {
                        buka = false
                        vm.ubah(FieldKonten.KATEGORI) { it.copy(kategori = kode) }
                    },
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PilihEdisi(state: FormUiState, vm: FormKontenViewModel) {
    Text(stringResource(R.string.edisi_label), fontSize = 12.sp, color = TeksRedup)
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        EdisiJurnal.entries.forEachIndexed { i, e ->
            SegmentedButton(
                selected = state.isian.edisi == e,
                onClick = { vm.ubah(FieldKonten.EDISI) { it.copy(edisi = e) } },
                enabled = !state.menyimpan,
                shape = SegmentedButtonDefaults.itemShape(i, EdisiJurnal.entries.size),
                colors = SegmentedButtonDefaults.colors(activeContainerColor = ChipAktif, activeContentColor = DiAtasChipAktif),
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text(stringResource(e.label)) }
        }
    }
}

@Composable
fun SakelarUnggulan(@StringRes judul: Int, @StringRes keterangan: Int, state: FormUiState, vm: FormKontenViewModel) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .toggleable(state.isian.unggulan, enabled = !state.menyimpan, role = Role.Switch) { v -> vm.ubah(null) { it.copy(unggulan = v) } },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(judul), fontSize = 14.sp, color = MaterialTheme.colorScheme.onBackground)
            Text(stringResource(keterangan), fontSize = 12.sp, color = TeksRedup)
        }
        Switch(checked = state.isian.unggulan, onCheckedChange = null)
    }
}
