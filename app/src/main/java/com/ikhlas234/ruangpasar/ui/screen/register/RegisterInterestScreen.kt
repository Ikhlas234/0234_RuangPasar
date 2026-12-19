package com.ikhlas234.ruangpasar.ui.screen.register

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.komponen.BarisAtas
import com.ikhlas234.ruangpasar.ui.screen.komponen.KerangkaForm
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.GarisChip
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthUiState
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.FieldAkun
import com.ikhlas234.ruangpasar.util.KategoriBerita

// Layar 4 mockup USER, rute register_interest: Pilih Minat langkah 2/2 (REQ-3).
@Composable
fun RegisterInterestScreen(state: AuthUiState, vm: AuthViewModel, kembali: () -> Unit) {
    val galat = state.galat[FieldAkun.MINAT]
    KerangkaForm(bawah = {
        TombolUtama(stringResource(R.string.daftar_sekarang), vm::daftarSekarang, sedangProses = state.sedangProses)
        Spacer(Modifier.height(24.dp))
    }) {
        BarisAtas(kembali, stringResource(R.string.pilih_minat), stringResource(R.string.langkah_2), progres = 1f)
        Spacer(Modifier.height(16.dp))
        Text(
            stringResource(R.string.minat_judul),
            fontSize = 24.sp,
            lineHeight = 30.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            AnnotatedString.fromHtml(stringResource(R.string.minat_keterangan)),
            fontSize = 14.sp,
            lineHeight = 20.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 6.dp, bottom = 12.dp),
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            KategoriBerita.entries.forEach { kategori ->
                val dipilih = kategori in state.minat
                FilterChip(
                    selected = dipilih,
                    onClick = { vm.pilihMinat(kategori) },
                    enabled = !state.sedangProses,
                    label = { Text(stringResource(kategori.label), Modifier.padding(vertical = 8.dp), fontSize = 14.sp) },
                    leadingIcon = if (dipilih) {
                        { Icon(painterResource(R.drawable.ic_centang), null, Modifier.size(18.dp)) }
                    } else null,
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = ChipAktif,
                        selectedLabelColor = DiAtasChipAktif,
                        selectedLeadingIconColor = DiAtasChipAktif,
                    ),
                    border = FilterChipDefaults.filterChipBorder(enabled = true, selected = dipilih, borderColor = GarisChip),
                )
            }
        }
        Text(
            galat?.baca(LocalContext.current) ?: stringResource(R.string.minat_jumlah, state.minat.size),
            fontSize = 12.sp,
            color = if (galat != null) MaterialTheme.colorScheme.error else TeksRedup,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp),
        )
    }
}
