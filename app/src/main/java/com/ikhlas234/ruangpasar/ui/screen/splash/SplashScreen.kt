package com.ikhlas234.ruangpasar.ui.screen.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolGaris
import com.ikhlas234.ruangpasar.ui.screen.komponen.TombolUtama
import com.ikhlas234.ruangpasar.ui.theme.DiAtasLime
import com.ikhlas234.ruangpasar.ui.theme.HijauLime

// Layar 1 mockup USER, rute splash (REQ-1). Tombol disembunyikan selama sesi tersimpan diperiksa.
@Composable
fun SplashScreen(
    memeriksaSesi: Boolean,
    sedangProses: Boolean,
    keLogin: () -> Unit,
    keDaftar: () -> Unit,
    masukGoogle: () -> Unit,
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier.widthIn(max = 480.dp).fillMaxSize().padding(horizontal = 16.dp).padding(bottom = 32.dp),
        ) {
            Column(
                Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Box(
                    Modifier.size(80.dp).background(HijauLime, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(painterResource(R.drawable.ic_tren_naik), null, Modifier.size(48.dp), tint = DiAtasLime)
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.splash_judul),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    stringResource(R.string.splash_subjudul),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (memeriksaSesi) {
                CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally).padding(bottom = 48.dp))
                return@Column
            }
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                TombolUtama(stringResource(R.string.masuk), keLogin)
                TombolGaris(stringResource(R.string.splash_daftar), keDaftar)
                TombolGaris(stringResource(R.string.splash_google), masukGoogle, aktif = !sedangProses, ikonGoogle = true)
            }
        }
    }
}
