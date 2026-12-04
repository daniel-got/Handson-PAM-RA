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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.laporkampus.ai.buatAsistenDefault
import com.example.laporkampus.data.DriverFactory
import com.example.laporkampus.data.LaporanApi
import com.example.laporkampus.data.PengaturanAplikasi
import com.example.laporkampus.data.PengaturanSqlDelight
import com.example.laporkampus.data.PengaturanSumber
import com.example.laporkampus.data.PenyimpanDraf
import com.example.laporkampus.data.PenyimpanDrafSqlDelight
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.SumberLaporanOffline
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.data.buatClient
import com.example.laporkampus.db.LaporKampusDb
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.nav.RuteAsisten
import com.example.laporkampus.nav.RuteBeranda
import com.example.laporkampus.nav.RuteDetail
import com.example.laporkampus.nav.RuteForm
import com.example.laporkampus.nav.RuteProfil
import com.example.laporkampus.nav.TAB
import com.example.laporkampus.nav.pindahTab
import com.example.laporkampus.ui.asisten.AsistenViewModel
import com.example.laporkampus.ui.asisten.LayarAsisten
import com.example.laporkampus.ui.daftar.DaftarScreen
import com.example.laporkampus.ui.daftar.DaftarViewModel
import com.example.laporkampus.ui.detail.DetailViewModel
import com.example.laporkampus.ui.detail.LayarDetail
import com.example.laporkampus.ui.form.FormLaporanScreen
import com.example.laporkampus.ui.form.FormLaporanViewModel
import com.example.laporkampus.ui.profil.LayarProfil
import com.example.laporkampus.ui.profil.ProfilViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

private class PengaturanMemori : PengaturanSumber {
    private val aliran = MutableStateFlow(PengaturanAplikasi())
    override fun pantau(): Flow<PengaturanAplikasi> = aliran
    override suspend fun simpanNama(nama: String) {
        aliran.update { it.copy(namaPelapor = nama.trim().ifBlank { IdentitasPembuat.NAMA }) }
    }
    override suspend fun ubahTemaGelap(gelap: Boolean) {
        aliran.update { it.copy(temaGelap = gelap) }
    }
}

@Preview
@Composable
fun App(driverFactory: DriverFactory? = null) {
    val db = remember(driverFactory) { driverFactory?.let { LaporKampusDb(it.createDriver()) } }
    val httpClient = remember { buatClient() }
    val asistenLaporan = remember(httpClient) { buatAsistenDefault(httpClient) }
    val sumber: Sumber<Laporan> = remember(db, httpClient) {
        if (db != null) {
            SumberLaporanOffline(db, LaporanApi(httpClient))
        } else {
            SumberLaporanPalsu()
        }
    }
    val penyimpanDraf: PenyimpanDraf? = remember(db) {
        db?.let { PenyimpanDrafSqlDelight(it.drafQueries) }
    }
    val pengaturanSumber: PengaturanSumber = remember(db) {
        if (db != null) PengaturanSqlDelight(db.pengaturanQueries) else PengaturanMemori()
    }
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
                    val daftarViewModel: DaftarViewModel = viewModel {
                        DaftarViewModel(sumber)
                    }

                    DaftarScreen(
                        viewModel = daftarViewModel,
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
                    val detailViewModel: DetailViewModel = viewModel {
                        DetailViewModel(rute.id, sumber)
                    }
                    val state by detailViewModel.uiState.collectAsStateWithLifecycle()

                    LayarDetail(
                        state = state,
                        onKembali = { nav.popBackStack() },
                    )
                }

                composable<RuteForm> { entry ->
                    val rute = entry.toRoute<RuteForm>()
                    val formViewModel: FormLaporanViewModel = viewModel {
                        FormLaporanViewModel(sumber, penyimpanDraf).apply {
                            terapkanSaran(
                                kategori = rute.kategori,
                                lokasi = rute.lokasi,
                                urgensi = rute.urgensi,
                                deskripsi = rute.deskripsi,
                            )
                        }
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
                    val asistenViewModel: AsistenViewModel = viewModel {
                        AsistenViewModel(asistenLaporan)
                    }
                    LayarAsisten(
                        viewModel = asistenViewModel,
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
                    val profilViewModel: ProfilViewModel = viewModel {
                        ProfilViewModel(pengaturanSumber)
                    }
                    LayarProfil(viewModel = profilViewModel)
                }
            }
        }
    }
}
