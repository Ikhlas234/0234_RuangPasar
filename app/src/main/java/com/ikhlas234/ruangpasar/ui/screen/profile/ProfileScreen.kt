package com.ikhlas234.ruangpasar.ui.screen.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.local.PenggunaSesi
import com.ikhlas234.ruangpasar.ui.theme.MerahDestruktif
import com.ikhlas234.ruangpasar.ui.theme.TeksRedup

// Layar 12 mockup USER, rute profile. Baru berisi nama, email, dan Logout (REQ-12);
// kartu profil, preferensi, dan keamanan dibuat pada tahap Profil.
@Composable
fun ProfileScreen(pengguna: PenggunaSesi?, sedangProses: Boolean, keluar: () -> Unit) {
    var tanya by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.widthIn(max = 480.dp).fillMaxSize().padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp)) { // ruang untuk tombol Alya AI
        Text(stringResource(R.string.tab_profil), fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onBackground)
        Text(pengguna?.nama.orEmpty(), fontSize = 18.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onBackground, modifier = Modifier.padding(top = 20.dp))
        Text(pengguna?.email.orEmpty(), fontSize = 14.sp, color = TeksRedup)
        Spacer(Modifier.weight(1f))
        Button(
            onClick = { tanya = true },
            enabled = !sedangProses,
            colors = ButtonDefaults.buttonColors(containerColor = MerahDestruktif, contentColor = Color.White),
            modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        ) { Text(stringResource(R.string.keluar_akun)) }
    }

    if (tanya) {
        AlertDialog(
            onDismissRequest = { tanya = false },
            title = { Text(stringResource(R.string.keluar_tanya)) },
            text = { Text(stringResource(R.string.keluar_isi)) },
            confirmButton = {
                TextButton(onClick = {
                    tanya = false
                    keluar()
                }) { Text(stringResource(R.string.keluar), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { tanya = false }) { Text(stringResource(R.string.batal)) } },
        )
    }
}
