package com.ikhlas234.ruangpasar.ui.splash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.google.GoogleSignIn
import com.ikhlas234.ruangpasar.ui.theme.GarisAbu
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.LatarGelap
import com.ikhlas234.ruangpasar.ui.theme.TeksAbuTerang
import kotlinx.coroutines.launch

// Layar 1 mockup USER: Splash (REQ-1). Logo, subjudul, tombol Masuk, Daftar Akun Baru,
// dan Masuk cepat dengan Google.
@Composable
fun SplashScreen(viewModel: SplashViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.pesan) {
        state.pesan?.let {
            snackbar.showSnackbar(it)
            viewModel.pesanSudahTampil()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(88.dp)
                    .background(HijauLime, RoundedCornerShape(20.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_tren_naik),
                    contentDescription = null,
                    tint = LatarGelap,
                    modifier = Modifier.size(48.dp),
                )
            }
            Spacer(Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.splash_judul),
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.splash_subjudul),
                color = TeksAbuTerang,
            )
            Spacer(Modifier.weight(1.4f))

            // Layar Login dan Daftar Akun dibuat di tahap berikutnya.
            Button(
                onClick = { },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(50),
            ) {
                Text(stringResource(R.string.splash_masuk), fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            TombolGaris(teks = stringResource(R.string.splash_daftar), onClick = { })
            Spacer(Modifier.height(12.dp))
            TombolGaris(
                teks = stringResource(R.string.splash_google),
                ikonGoogle = true,
                sedangProses = state.sedangMasuk,
                onClick = {
                    viewModel.mulaiMasuk()
                    scope.launch {
                        try {
                            val idToken = GoogleSignIn.ambilIdToken(context)
                            viewModel.masukDenganGoogle(idToken)
                        } catch (e: GoogleSignIn.GagalGoogle) {
                            viewModel.gagalMasuk(e.message ?: "Masuk dengan Google gagal")
                        }
                    }
                },
            )
        }
    }
}

@Composable
private fun TombolGaris(
    teks: String,
    onClick: () -> Unit,
    ikonGoogle: Boolean = false,
    sedangProses: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = !sedangProses,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, GarisAbu),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (sedangProses) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
            } else if (ikonGoogle) {
                Box(
                    modifier = Modifier.size(24.dp).background(Color.White, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("G", color = LatarGelap, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                }
                Spacer(Modifier.width(12.dp))
            }
            Text(teks, color = MaterialTheme.colorScheme.onBackground, fontWeight = FontWeight.SemiBold)
        }
    }
}
