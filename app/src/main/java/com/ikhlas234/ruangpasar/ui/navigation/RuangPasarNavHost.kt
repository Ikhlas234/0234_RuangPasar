package com.ikhlas234.ruangpasar.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.ui.screen.home.HomeScreen
import com.ikhlas234.ruangpasar.ui.screen.komponen.aksiMasukGoogle
import com.ikhlas234.ruangpasar.ui.screen.login.LoginScreen
import com.ikhlas234.ruangpasar.ui.screen.register.RegisterInterestScreen
import com.ikhlas234.ruangpasar.ui.screen.register.RegisterScreen
import com.ikhlas234.ruangpasar.ui.screen.splash.SplashScreen
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.HomeViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.PabrikViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.TujuanAuth

// Nama rute mengikuti SRS Tabel 4.1.
object Rute {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val REGISTER_INTEREST = "register_interest"
    const val HOME = "home"
}

@Composable
fun RuangPasarNavHost(nav: NavHostController = rememberNavController()) {
    // Dibuat di tingkat Activity supaya isian Daftar Akun bertahan di langkah 1 dan 2.
    val vm: AuthViewModel = viewModel(factory = PabrikViewModel)
    val state by vm.state.collectAsStateWithLifecycle()
    val akun by vm.akunTersimpan.collectAsStateWithLifecycle()
    val masukGoogle = aksiMasukGoogle(vm)
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(state.tujuan) {
        when (state.tujuan) {
            null -> return@LaunchedEffect
            TujuanAuth.LOGIN -> nav.navigate(Rute.LOGIN) { popUpTo(Rute.SPLASH) }
            TujuanAuth.REGISTER -> if (!nav.popBackStack(Rute.REGISTER, inclusive = false)) nav.navigate(Rute.REGISTER)
            TujuanAuth.PILIH_MINAT -> nav.navigate(Rute.REGISTER_INTEREST) { launchSingleTop = true }
            // Back stack dibersihkan supaya tombol kembali tidak membuka layar login lagi.
            TujuanAuth.LOGIN_BERSIH -> nav.navigate(Rute.LOGIN) { popUpTo(nav.graph.id) { inclusive = true } }
            TujuanAuth.BERANDA -> nav.navigate(Rute.HOME) { popUpTo(nav.graph.id) { inclusive = true } }
        }
        vm.tujuanDicapai()
    }
    LaunchedEffect(state.pesan) {
        val pesan = state.pesan ?: return@LaunchedEffect
        val hasil = snackbar.showSnackbar(
            pesan.teks.baca(context),
            actionLabel = if (pesan.bisaCobaLagi) context.getString(R.string.coba_lagi) else null,
        )
        vm.pesanSudahTampil()
        if (hasil == SnackbarResult.ActionPerformed) vm.cobaLagi()
    }

    // Selama permintaan diproses, tombol kembali dan tautan ditahan supaya hasilnya tidak muncul di layar lain.
    val mundur: () -> Unit = {
        if (!state.sedangProses) {
            vm.tinggalkanForm()
            nav.popBackStack()
        }
    }
    val pindah: (String) -> Unit = { rute ->
        if (!state.sedangProses) {
            vm.tinggalkanForm()
            if (!nav.popBackStack(rute, inclusive = false)) nav.navigate(rute) { popUpTo(Rute.SPLASH) }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar, Modifier.imePadding()) },
    ) { tepi ->
        NavHost(nav, Rute.SPLASH, Modifier.padding(tepi).consumeWindowInsets(tepi).imePadding()) {
            composable(Rute.SPLASH) {
                SplashScreen(state.memeriksaSesi, state.sedangProses, { pindah(Rute.LOGIN) }, { pindah(Rute.REGISTER) }, masukGoogle)
            }
            composable(Rute.LOGIN) {
                // Setelah sesi berakhir, Login menjadi layar pertama dan tidak punya tombol kembali.
                val adaSebelumnya = nav.previousBackStackEntry != null
                BackHandler(enabled = adaSebelumnya, onBack = mundur)
                LoginScreen(state, akun, vm, mundur.takeIf { adaSebelumnya }, { pindah(Rute.REGISTER) }, masukGoogle)
            }
            composable(Rute.REGISTER) {
                BackHandler(onBack = mundur)
                RegisterScreen(state, vm, mundur, { pindah(Rute.LOGIN) }, masukGoogle)
            }
            composable(Rute.REGISTER_INTEREST) {
                // Dari Daftar Akun: kembali ke langkah 1 dengan isian tetap ada. Dari Google: form ditinggalkan.
                val kembali: () -> Unit = {
                    if (state.namaGoogleBaru != null) mundur() else if (!state.sedangProses) nav.popBackStack()
                }
                BackHandler(onBack = kembali)
                RegisterInterestScreen(state, vm, kembali)
            }
            composable(Rute.HOME) {
                HomeScreen(viewModel<HomeViewModel>(factory = PabrikViewModel))
            }
        }
    }
}
