package com.example.laporkampus

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.laporkampus.data.PengaturanAplikasi
import com.example.laporkampus.data.PengaturanSumber
import com.example.laporkampus.di.dataModule
import com.example.laporkampus.di.modulPreview
import com.example.laporkampus.di.uiModule
import com.example.laporkampus.nav.RuteAsisten
import com.example.laporkampus.nav.RuteBeranda
import com.example.laporkampus.nav.RuteDetail
import com.example.laporkampus.nav.RuteForm
import com.example.laporkampus.nav.RuteProfil
import com.example.laporkampus.nav.TAB
import com.example.laporkampus.nav.pindahTab
import com.example.laporkampus.ui.asisten.LayarAsisten
import com.example.laporkampus.ui.daftar.DaftarScreen
import com.example.laporkampus.ui.detail.DetailViewModel
import com.example.laporkampus.ui.detail.LayarDetail
import com.example.laporkampus.ui.form.FormLaporanScreen
import com.example.laporkampus.ui.form.FormLaporanViewModel
import com.example.laporkampus.ui.profil.LayarProfil
import org.koin.compose.KoinApplication
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.module.Module
import org.koin.core.parameter.parametersOf
import org.koin.dsl.koinConfiguration

@Preview
@Composable
fun App(modulPlatform: Module? = null) {
    val daftarModul = if (modulPlatform != null) {
        listOf(modulPlatform, dataModule, uiModule)
    } else {
        listOf(modulPreview, uiModule)
    }

    KoinApplication(
        configuration = koinConfiguration {
            modules(daftarModul)
        },
    ) {
        LaporKampusKonten()
    }
}

@Composable
private fun LaporKampusKonten() {
    val pengaturanSumber: PengaturanSumber = koinInject()
    val pengaturan by pengaturanSumber.pantau().collectAsStateWithLifecycle(
        initialValue = PengaturanAplikasi(),
    )

    MaterialTheme(
        colorScheme = if (pengaturan.temaGelap) darkColorScheme() else lightColorScheme(),
    ) {
        val nav = rememberNavController()
        val entryAktif by nav.currentBackStackEntryAsState()
        val tampilkanBottomBar = TAB.any { tab ->
            entryAktif?.destination?.hasRoute(tab.rute::class) == true
        }

        Scaffold(
            bottomBar = {
                if (tampilkanBottomBar) {
                    NavigationBar {
                        TAB.forEach { tab ->
                            NavigationBarItem(
                                selected = entryAktif?.destination?.hasRoute(tab.rute::class) == true,
                                onClick = { pindahTab(nav, tab.rute) },
                                icon = { Icon(tab.ikon, contentDescription = null) },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            val bottomPadding = PaddingValues(bottom = innerPadding.calculateBottomPadding())
            NavHost(
                navController = nav,
                startDestination = RuteBeranda,
                modifier = Modifier
                    .padding(bottomPadding)
                    .consumeWindowInsets(bottomPadding),
            ) {
                composable<RuteBeranda> {
                    DaftarScreen(
                        onPilihLaporan = { laporan ->
                            nav.navigate(RuteDetail(laporan.id))
                        },
                        onTambahLaporan = {
                            nav.navigate(RuteForm())
                        },
                    )
                }

                composable<RuteDetail> { entry ->
                    val rute = entry.toRoute<RuteDetail>()
                    val detailViewModel: DetailViewModel = koinViewModel(
                        parameters = { parametersOf(rute.id) },
                    )
                    val state by detailViewModel.uiState.collectAsStateWithLifecycle()

                    LayarDetail(
                        state = state,
                        onKembali = { nav.popBackStack() },
                    )
                }

                composable<RuteForm> { entry ->
                    val rute = entry.toRoute<RuteForm>()
                    val formViewModel: FormLaporanViewModel = koinViewModel()

                    LaunchedEffect(rute) {
                        formViewModel.terapkanSaranDariRute(
                            kategori = rute.kategori,
                            lokasi = rute.lokasi,
                            urgensi = rute.urgensi,
                            deskripsi = rute.deskripsi,
                        )
                    }

                    FormLaporanScreen(
                        viewModel = formViewModel,
                        onKembali = { nav.popBackStack() },
                        onBerhasilKirim = { idBaru ->
                            formViewModel.bersihkanPesan()
                            nav.navigate(RuteDetail(idBaru)) {
                                popUpTo<RuteBeranda>()
                                launchSingleTop = true
                            }
                        },
                    )
                }

                composable<RuteAsisten> {
                    LayarAsisten(
                        onPakaiSaran = { saran, deskripsiInput ->
                            nav.navigate(
                                RuteForm(
                                    kategori = saran.kategori,
                                    lokasi = saran.gedung,
                                    urgensi = saran.urgensi,
                                    deskripsi = deskripsiInput.trim().ifBlank { saran.alasan },
                                ),
                            )
                        },
                    )
                }

                composable<RuteProfil> {
                    LayarProfil()
                }
            }
        }
    }
}
