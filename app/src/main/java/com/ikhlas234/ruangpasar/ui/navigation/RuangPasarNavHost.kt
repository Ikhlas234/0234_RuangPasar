package com.ikhlas234.ruangpasar.ui.navigation

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ikhlas234.ruangpasar.R
import com.ikhlas234.ruangpasar.data.repository.JenisKonten
import com.ikhlas234.ruangpasar.data.repository.KunciKonten
import com.ikhlas234.ruangpasar.data.repository.ModeAlya
import com.ikhlas234.ruangpasar.ui.screen.ai.AiAssistantScreen
import com.ikhlas234.ruangpasar.ui.screen.ai.AiDetailScreen
import com.ikhlas234.ruangpasar.ui.screen.collection.CollectionScreen
import com.ikhlas234.ruangpasar.ui.screen.collection.SubTabKoleksi
import com.ikhlas234.ruangpasar.ui.screen.explore.ExploreScreen
import com.ikhlas234.ruangpasar.ui.screen.file.LocalFileViewerScreen
import com.ikhlas234.ruangpasar.ui.screen.help.HelpCenterScreen
import com.ikhlas234.ruangpasar.ui.screen.home.HomeScreen
import com.ikhlas234.ruangpasar.ui.screen.journal.JournalDetailScreen
import com.ikhlas234.ruangpasar.ui.screen.journal.JournalFormScreen
import com.ikhlas234.ruangpasar.ui.screen.journal.JournalScreen
import com.ikhlas234.ruangpasar.ui.screen.komponen.DialogEkspor
import com.ikhlas234.ruangpasar.ui.screen.komponen.LembarBookmark
import com.ikhlas234.ruangpasar.ui.screen.komponen.LocalStatusBookmark
import com.ikhlas234.ruangpasar.ui.screen.komponen.MintaIzinNotifikasi
import com.ikhlas234.ruangpasar.ui.screen.komponen.aksiMasukGoogle
import com.ikhlas234.ruangpasar.ui.screen.komponen.dokumen
import com.ikhlas234.ruangpasar.ui.screen.login.LoginScreen
import com.ikhlas234.ruangpasar.ui.screen.news.NewsDetailScreen
import com.ikhlas234.ruangpasar.ui.screen.news.NewsFormScreen
import com.ikhlas234.ruangpasar.ui.screen.notification.NotificationScreen
import com.ikhlas234.ruangpasar.ui.screen.profile.EditProfileScreen
import com.ikhlas234.ruangpasar.ui.screen.profile.ProfileScreen
import com.ikhlas234.ruangpasar.ui.screen.profile.SecurityScreen
import com.ikhlas234.ruangpasar.ui.screen.register.RegisterInterestScreen
import com.ikhlas234.ruangpasar.ui.screen.register.RegisterScreen
import com.ikhlas234.ruangpasar.ui.screen.splash.SplashScreen
import com.ikhlas234.ruangpasar.ui.theme.ChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasChipAktif
import com.ikhlas234.ruangpasar.ui.theme.DiAtasLime
import com.ikhlas234.ruangpasar.ui.theme.HijauLime
import com.ikhlas234.ruangpasar.ui.theme.PermukaanKartu
import com.ikhlas234.ruangpasar.ui.viewmodel.AiDetailViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.AuthViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.BookmarkViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.CollectionViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.EditProfileViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.ExploreViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.FileViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.HistoryViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.HomeViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.JournalDetailViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.JournalFormViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.JournalViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.NewsDetailViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.NewsFormViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.NotificationViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.PabrikViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.PesanAuth
import com.ikhlas234.ruangpasar.ui.viewmodel.ProfileViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.RealtimeViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.SecurityViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.SettingsViewModel
import com.ikhlas234.ruangpasar.ui.viewmodel.TujuanAuth
import com.ikhlas234.ruangpasar.util.AlertBerita
import com.ikhlas234.ruangpasar.util.Teks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

// Nama rute mengikuti SRS Tabel 4.1.
object Rute {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val REGISTER_INTEREST = "register_interest"
    const val HOME = "home"
    const val EXPLORE = "explore"
    const val COLLECTION = "collection?tab={tab}"
    const val FILE_VIEWER = "file_viewer/{name}"
    const val JOURNAL = "journal"
    const val PROFILE = "profile"
    const val EDIT_PROFILE = "edit_profile"
    const val SECURITY = "security"
    const val HELP_CENTER = "help_center"
    const val NOTIFICATIONS = "notifications"
    const val NEWS_DETAIL = "news_detail/{id}"
    const val JOURNAL_DETAIL = "journal_detail/{id}"

    const val NEWS_FORM = "news_form?id={id}"
    const val JOURNAL_FORM = "journal_form?id={id}"

    const val AI_ASSISTANT = "ai_assistant?newsId={newsId}&journalId={journalId}&mode={mode}"
    const val AI_DETAIL = "ai_detail/{id}"

    fun alya(konten: KunciKonten?, mode: ModeAlya) = when (konten?.jenis) {
        null -> "ai_assistant"
        JenisKonten.BERITA -> "ai_assistant?newsId=${konten.id}&mode=$mode"
        JenisKonten.JURNAL -> "ai_assistant?journalId=${konten.id}&mode=$mode"
    }
    fun koleksi(tab: SubTabKoleksi? = null) = if (tab == null) "collection" else "collection?tab=${tab.kode}"
    fun bacaFile(nama: String) = "file_viewer/${Uri.encode(nama)}"
    fun detailRiwayat(id: Long) = "ai_detail/$id"
    fun formBerita(id: Long? = null) = if (id == null) "news_form" else "news_form?id=$id"
    fun formJurnal(id: Long? = null) = if (id == null) "journal_form" else "journal_form?id=$id"
    fun detailBerita(id: Long) = "news_detail/$id"
    fun detailJurnal(id: Long) = "journal_detail/$id"
}

private const val ANIMASI_LAYAR_MS = 200

// Layar yang bisa dibuka tanpa login (Tabel 4.1, akses Publik)
private val RUTE_PUBLIK = setOf(Rute.SPLASH, Rute.LOGIN, Rute.REGISTER, Rute.REGISTER_INTEREST)

// Bottom Navigation 5 tab (SRS 4.1)
private enum class Tab(val rute: String, @StringRes val label: Int, @DrawableRes val ikon: Int, val alya: Boolean = true) {
    BERANDA(Rute.HOME, R.string.tab_beranda, R.drawable.ic_beranda),
    JELAJAHI(Rute.EXPLORE, R.string.tab_jelajahi, R.drawable.ic_jelajahi),
    KOLEKSI(Rute.COLLECTION, R.string.tab_koleksi, R.drawable.ic_bookmark, alya = false),
    JURNAL(Rute.JOURNAL, R.string.tab_jurnal, R.drawable.ic_jurnal),
    PROFIL(Rute.PROFILE, R.string.tab_profil, R.drawable.ic_orang),
}

@Composable
fun RuangPasarNavHost(
    pengaturan: SettingsViewModel,
    // true = notifikasi HP baru saja diketuk
    bukaNotifikasi: Boolean,
    notifikasiDibuka: () -> Unit,
    nav: NavHostController = rememberNavController(),
) {
    // Dibuat di tingkat Activity supaya isian Daftar Akun bertahan di langkah 1 dan 2.
    val vm: AuthViewModel = viewModel(factory = PabrikViewModel)
    val state by vm.state.collectAsStateWithLifecycle()
    val akun by vm.akunTersimpan.collectAsStateWithLifecycle()
    val masukGoogle = aksiMasukGoogle(vm)
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    val lingkup = rememberCoroutineScope()
    val ruteAktif = nav.currentBackStackEntryAsState().value?.destination?.route
    val tabAktif = Tab.entries.find { it.rute == ruteAktif }
    val tampilkan: (Int) -> Unit = { id ->
        lingkup.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(context.getString(id))
        }
    }
    val pengguna by vm.pengguna.collectAsStateWithLifecycle()
    val admin = pengguna?.role == "ADMIN"
    val bukaBerita: (Long) -> Unit = { nav.navigate(Rute.detailBerita(it)) { launchSingleTop = true } }
    val bukaJurnal: (Long) -> Unit = { nav.navigate(Rute.detailJurnal(it)) { launchSingleTop = true } }
    val bookmark: BookmarkViewModel = viewModel(factory = PabrikViewModel)
    val statusBookmark by bookmark.status.collectAsStateWithLifecycle()
    val bookmarkState by bookmark.state.collectAsStateWithLifecycle()
    // Selama BottomSheet terbuka, pesannya ditampilkan di dalam BottomSheet.
    TampilkanPesan(bookmarkState.pesan.takeIf { bookmarkState.akanDisimpan == null }, snackbar, bookmark::pesanSudahTampil) {}
    val bukaKonten: (KunciKonten) -> Unit = { if (it.jenis == JenisKonten.BERITA) bukaBerita(it.id) else bukaJurnal(it.id) }
    val tanyaAlya: (KunciKonten?, ModeAlya) -> Unit = { konten, mode -> nav.navigate(Rute.alya(konten, mode)) { launchSingleTop = true } }
    val file: FileViewModel = viewModel(factory = PabrikViewModel)
    val eksporState by file.ekspor.collectAsStateWithLifecycle()
    val bukaFile: (String) -> Unit = { nav.navigate(Rute.bacaFile(it)) { launchSingleTop = true } }
    TampilkanPesan(eksporState.pesan, snackbar, file::pesanSudahTampil) { eksporState.fileBaru?.let(bukaFile) }
    val daftarFile by file.daftar.collectAsStateWithLifecycle()
    TampilkanPesan(daftarFile.pesan, snackbar, file::pesanDaftarSudahTampil) {}
    // 3.2.2: setelah menulis, detail konten baru dibuka; setelah mengedit, kembali ke detail yang sudah diperbarui.
    fun setelahDisimpan(edit: Boolean, pola: String, detail: String) {
        if (edit) nav.popBackStack() else nav.navigate(detail) { popUpTo(pola) { inclusive = true } }
    }
    val suaraTidakAda = { tampilkan(R.string.cari_suara_tidak_ada) }
    val bukaTab: (Tab) -> Unit = { tab ->
        nav.navigate(if (tab == Tab.KOLEKSI) Rute.koleksi() else tab.rute) {
            popUpTo(Rute.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }
    // Pindah akun: isi tab milik pengguna sebelumnya tidak boleh dipulihkan.
    fun bukaBersih(rute: String) {
        bookmark.pindahAkun()
        nav.navigate(rute) { popUpTo(nav.graph.id) { inclusive = true } }
        Tab.entries.forEach { nav.clearBackStack(it.rute) }
    }

    LaunchedEffect(state.tujuan) {
        when (state.tujuan) {
            null -> return@LaunchedEffect
            TujuanAuth.LOGIN -> nav.navigate(Rute.LOGIN) { popUpTo(Rute.SPLASH) }
            TujuanAuth.REGISTER -> if (!nav.popBackStack(Rute.REGISTER, inclusive = false)) nav.navigate(Rute.REGISTER)
            TujuanAuth.PILIH_MINAT -> nav.navigate(Rute.REGISTER_INTEREST) { launchSingleTop = true }
            // Back stack dibersihkan supaya tombol kembali tidak membuka layar login lagi.
            TujuanAuth.BERANDA -> bukaBersih(Rute.HOME)
            TujuanAuth.LOGIN_BERSIH -> bukaBersih(Rute.LOGIN)
        }
        vm.tujuanDicapai()
    }
    TampilkanPesan(state.pesan, snackbar, vm::pesanSudahTampil, vm::cobaLagi)

    // REQ-77: WebSocket tersambung selama aplikasi di foreground.
    val realtime: RealtimeViewModel = viewModel(factory = PabrikViewModel)
    val pemilik = LocalLifecycleOwner.current
    LaunchedEffect(pemilik) { pemilik.repeatOnLifecycle(Lifecycle.State.STARTED) { realtime.jalankan() } }

    // REQ-68: riwayat dibuka setelah sesi selesai diperiksa dan pindah layarnya selesai. Tanpa itu, layar yang
    // dipulihkan Android setelah aplikasi dimatikan akan ditimpa lagi oleh Beranda.
    val sesiSiap = !state.memeriksaSesi && state.tujuan == null
    LaunchedEffect(bukaNotifikasi, ruteAktif, sesiSiap) {
        if (!bukaNotifikasi || !sesiSiap || ruteAktif == null || ruteAktif in RUTE_PUBLIK) return@LaunchedEffect
        notifikasiDibuka()
        nav.navigate(Rute.NOTIFICATIONS) { popUpTo(Rute.NOTIFICATIONS) { inclusive = true } }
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
        bottomBar = { if (tabAktif != null) BilahTab(tabAktif, bukaTab) },
        floatingActionButton = {
            // SRS 4.1, REQ-45: tombol melayang Alya AI di Beranda, Jelajahi, Jurnal, dan Profil.
            if (tabAktif?.alya == true) {
                FloatingActionButton({ tanyaAlya(null, ModeAlya.TANYA) }, containerColor = HijauLime, contentColor = DiAtasLime) {
                    Icon(painterResource(R.drawable.ic_alya), stringResource(R.string.alya_ai))
                }
            }
        },
    ) { tepi ->
        CompositionLocalProvider(LocalStatusBookmark provides statusBookmark) {
        LembarBookmark(bookmark)
        DialogEkspor(file)
        // Animasi bawaan 700 ms dipersingkat supaya layar tampil dalam batas waktu SRS 5.1.
        NavHost(
            nav, Rute.SPLASH, Modifier.padding(tepi).consumeWindowInsets(tepi).imePadding(),
            enterTransition = { fadeIn(tween(ANIMASI_LAYAR_MS)) },
            exitTransition = { fadeOut(tween(ANIMASI_LAYAR_MS)) },
        ) {
            composable(Rute.SPLASH) {
                SplashScreen(state.memeriksaSesi, state.sedangProses, { pindah(Rute.LOGIN) }, { pindah(Rute.REGISTER) }, masukGoogle)
            }
            composable(Rute.LOGIN) {
                // Setelah logout atau sesi berakhir, Login menjadi layar pertama dan tidak punya tombol kembali.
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
                val beranda = viewModel<HomeViewModel>(factory = PabrikViewModel)
                val berandaState by beranda.state.collectAsStateWithLifecycle()
                TampilkanPesan(berandaState.pesan, snackbar, beranda::pesanSudahTampil, beranda::cobaLagi)
                MintaIzinNotifikasi(pengaturan)
                HomeScreen(
                    vm = beranda,
                    bukaProfil = { bukaTab(Tab.PROFIL) },
                    bukaJelajahi = { bukaTab(Tab.JELAJAHI) },
                    bukaBerita = bukaBerita,
                    suaraTidakAda = suaraTidakAda,
                    tekanBookmark = bookmark::ketuk,
                    bukaNotifikasi = { nav.navigate(Rute.NOTIFICATIONS) { launchSingleTop = true } },
                )
            }
            composable(Rute.EXPLORE) {
                val jelajahi = viewModel<ExploreViewModel>(factory = PabrikViewModel)
                val daftar by jelajahi.daftar.collectAsStateWithLifecycle()
                TampilkanPesan(daftar.pesan, snackbar, jelajahi::pesanSudahTampil, jelajahi::cobaLagi)
                ExploreScreen(jelajahi, admin, bukaBerita, suaraTidakAda, bookmark::ketuk, { nav.navigate(Rute.formBerita()) }, tanyaAlya)
            }
            composable(Rute.JOURNAL) {
                val jurnal = viewModel<JournalViewModel>(factory = PabrikViewModel)
                val daftar by jurnal.daftar.collectAsStateWithLifecycle()
                TampilkanPesan(daftar.pesan, snackbar, jurnal::pesanSudahTampil, jurnal::cobaLagi)
                JournalScreen(jurnal, admin, bukaJurnal, bookmark::ketuk, { nav.navigate(Rute.formJurnal()) }, tanyaAlya)
            }
            composable(Rute.COLLECTION, listOf(navArgument("tab") { nullable = true })) { entri ->
                val koleksi = viewModel<CollectionViewModel>(factory = PabrikViewModel)
                val daftar by koleksi.daftar.collectAsStateWithLifecycle()
                TampilkanPesan(daftar.pesan, snackbar, koleksi::pesanSudahTampil, koleksi::cobaLagi)
                val riwayat = viewModel<HistoryViewModel>(factory = PabrikViewModel)
                val daftarRiwayat by riwayat.daftar.collectAsStateWithLifecycle()
                TampilkanPesan(daftarRiwayat.pesan, snackbar, riwayat::pesanSudahTampil, riwayat::cobaLagi)
                CollectionScreen(
                    koleksi, bookmark::ketuk, bukaKonten, riwayat,
                    bukaRiwayat = { nav.navigate(Rute.detailRiwayat(it)) { launchSingleTop = true } },
                    ekspor = { file.mintaEkspor(it.dokumen(context)) },
                    file = file,
                    bukaFile = bukaFile,
                    tabAwal = entri.arguments?.getString("tab"),
                )
            }
            composable(Rute.FILE_VIEWER) { LocalFileViewerScreen(viewModel(factory = PabrikViewModel)) { nav.popBackStack() } }
            composable(Rute.AI_ASSISTANT, listOf("newsId", "journalId", "mode").map { navArgument(it) { nullable = true } }) {
                AiAssistantScreen(viewModel(factory = PabrikViewModel), { nav.popBackStack() }, { file.mintaEkspor(it.dokumen(context)) })
            }
            composable(Rute.AI_DETAIL) {
                val detail = viewModel<AiDetailViewModel>(factory = PabrikViewModel)
                val s by detail.state.collectAsStateWithLifecycle()
                TampilkanPesan(s.pesan, snackbar, detail::pesanSudahTampil, detail::muat)
                SetelahDihapus(s.selesaiDihapus, snackbar, lingkup) { nav.popBackStack() }
                AiDetailScreen(detail, { nav.popBackStack() }, bukaKonten, { file.mintaEkspor(it.dokumen(context)) })
            }
            composable(Rute.NEWS_FORM, listOf(navArgument("id") { nullable = true })) {
                val form = viewModel<NewsFormViewModel>(factory = PabrikViewModel)
                val s by form.state.collectAsStateWithLifecycle()
                TampilkanPesan(s.pesan, snackbar, form::pesanSudahTampil, form::cobaLagi)
                LaunchedEffect(s.tersimpan) { s.tersimpan?.let { setelahDisimpan(s.edit, Rute.NEWS_FORM, Rute.detailBerita(it)) } }
                NewsFormScreen(form) { nav.popBackStack() }
            }
            composable(Rute.JOURNAL_FORM, listOf(navArgument("id") { nullable = true })) {
                val form = viewModel<JournalFormViewModel>(factory = PabrikViewModel)
                val s by form.state.collectAsStateWithLifecycle()
                TampilkanPesan(s.pesan, snackbar, form::pesanSudahTampil, form::cobaLagi)
                LaunchedEffect(s.tersimpan) { s.tersimpan?.let { setelahDisimpan(s.edit, Rute.JOURNAL_FORM, Rute.detailJurnal(it)) } }
                JournalFormScreen(form) { nav.popBackStack() }
            }
            composable(Rute.NEWS_DETAIL) {
                val detail = viewModel<NewsDetailViewModel>(factory = PabrikViewModel)
                val s by detail.state.collectAsStateWithLifecycle()
                TampilkanPesan(s.pesan, snackbar, detail::pesanSudahTampil, detail::cobaLagi)
                SetelahDihapus(s.selesaiDihapus, snackbar, lingkup) { nav.popBackStack() }
                NewsDetailScreen(detail, admin, { nav.popBackStack() }, { tampilkan(R.string.sumber_tidak_bisa_dibuka) }, bookmark::ketuk, { nav.navigate(Rute.formBerita(it)) }, tanyaAlya)
            }
            composable(Rute.JOURNAL_DETAIL) {
                val detail = viewModel<JournalDetailViewModel>(factory = PabrikViewModel)
                val s by detail.state.collectAsStateWithLifecycle()
                TampilkanPesan(s.pesan, snackbar, detail::pesanSudahTampil, detail::cobaLagi)
                SetelahDihapus(s.selesaiDihapus, snackbar, lingkup) { nav.popBackStack() }
                JournalDetailScreen(detail, admin, { nav.popBackStack() }, bookmark::ketuk, { nav.navigate(Rute.formJurnal(it)) }, tanyaAlya)
            }
            composable(Rute.PROFILE) {
                val profil = viewModel<ProfileViewModel>(factory = PabrikViewModel)
                val pesan by profil.pesan.collectAsStateWithLifecycle()
                TampilkanPesan(pesan, snackbar, profil::pesanSudahTampil, profil::muat)
                ProfileScreen(
                    profil,
                    pengaturan,
                    sedangKeluar = state.sedangProses,
                    edit = { nav.navigate(Rute.EDIT_PROFILE) { launchSingleTop = true } },
                    // REQ-64: 'Lihat' membuka Koleksi pada sub-tab Riwayat AI.
                    lihatAnalisis = {
                        nav.navigate(Rute.koleksi(SubTabKoleksi.RIWAYAT_AI)) {
                            popUpTo(Rute.HOME) { saveState = true }
                            launchSingleTop = true
                        }
                    },
                    keamanan = { nav.navigate(Rute.SECURITY) { launchSingleTop = true } },
                    bantuan = { nav.navigate(Rute.HELP_CENTER) { launchSingleTop = true } },
                    izinDitolak = { tampilkan(R.string.alert_ditolak) },
                    keluar = vm::keluar,
                )
            }
            composable(Rute.EDIT_PROFILE) {
                val edit = viewModel<EditProfileViewModel>(factory = PabrikViewModel)
                val s by edit.state.collectAsStateWithLifecycle()
                TampilkanPesan(s.pesan, snackbar, edit::pesanSudahTampil, edit::muat)
                LaunchedEffect(s.selesai) {
                    if (s.selesai) {
                        nav.popBackStack()
                        tampilkan(R.string.profil_disimpan)
                    }
                }
                EditProfileScreen(edit) { nav.popBackStack() }
            }
            composable(Rute.SECURITY) {
                val keamanan = viewModel<SecurityViewModel>(factory = PabrikViewModel)
                val s by keamanan.state.collectAsStateWithLifecycle()
                TampilkanPesan(s.pesan, snackbar, keamanan::pesanSudahTampil, keamanan::muat)
                LaunchedEffect(s.akunTerhapus) { if (s.akunTerhapus) vm.akunDihapus() }
                SecurityScreen(keamanan, pengaturan) { nav.popBackStack() }
            }
            composable(Rute.NOTIFICATIONS) {
                val riwayat = viewModel<NotificationViewModel>(factory = PabrikViewModel)
                val s by riwayat.daftar.collectAsStateWithLifecycle()
                TampilkanPesan(s.pesan, snackbar, riwayat::pesanSudahTampil, riwayat::cobaLagi)
                // Notifikasi HP untuk berita yang sama tidak diperlukan lagi.
                LaunchedEffect(Unit) { AlertBerita.hapusNotifikasi(context) }
                NotificationScreen(riwayat, { nav.popBackStack() }, bukaBerita)
            }
            composable(Rute.HELP_CENTER) { HelpCenterScreen(viewModel(factory = PabrikViewModel)) { nav.popBackStack() } }
        }
        }
    }
}

// 3.2.2, REQ-78: setelah dihapus, kembali ke daftar lalu tampilkan Snackbar. lingkup berasal dari RuangPasarNavHost,
// karena lingkup milik layar detail ikut berhenti begitu layarnya ditutup.
@Composable
private fun SetelahDihapus(pesan: Teks?, snackbar: SnackbarHostState, lingkup: CoroutineScope, kembali: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(pesan) {
        if (pesan == null) return@LaunchedEffect
        kembali()
        lingkup.launch { snackbar.showSnackbar(pesan.baca(context)) }
    }
}

@Composable
private fun TampilkanPesan(pesan: PesanAuth?, snackbar: SnackbarHostState, selesai: () -> Unit, cobaLagi: () -> Unit) {
    val context = LocalContext.current
    LaunchedEffect(pesan) {
        if (pesan == null) return@LaunchedEffect
        val hasil = snackbar.showSnackbar(
            pesan.teks.baca(context),
            actionLabel = (pesan.aksi ?: R.string.coba_lagi.takeIf { pesan.bisaCobaLagi })?.let(context::getString),
            // 'Coba Lagi' tetap tampil sampai ditekan; pesan lain hilang sendiri.
            duration = if (pesan.bisaCobaLagi) SnackbarDuration.Indefinite else if (pesan.aksi != null) SnackbarDuration.Long else SnackbarDuration.Short,
        )
        selesai()
        if (hasil == SnackbarResult.ActionPerformed) cobaLagi()
    }
}

@Composable
private fun BilahTab(aktif: Tab, buka: (Tab) -> Unit) {
    NavigationBar(containerColor = PermukaanKartu) {
        Tab.entries.forEach { tab ->
            NavigationBarItem(
                selected = tab == aktif,
                onClick = { if (tab != aktif) buka(tab) },
                icon = { Icon(painterResource(tab.ikon), null) },
                label = { Text(stringResource(tab.label), fontSize = 11.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = ChipAktif,
                    selectedIconColor = DiAtasChipAktif,
                    selectedTextColor = DiAtasChipAktif,
                ),
            )
        }
    }
}
