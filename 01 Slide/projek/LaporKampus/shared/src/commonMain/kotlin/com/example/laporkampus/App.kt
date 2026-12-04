package com.example.laporkampus

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.laporkampus.data.PenyimpananLaporan
import com.example.laporkampus.nav.RuteAsisten
import com.example.laporkampus.nav.RuteBeranda
import com.example.laporkampus.nav.RuteDetail
import com.example.laporkampus.nav.RuteForm
import com.example.laporkampus.nav.RuteProfil
import com.example.laporkampus.ui.asisten.LayarAsisten
import com.example.laporkampus.ui.daftar.LayarDaftar
import com.example.laporkampus.ui.detail.LayarDetail
import com.example.laporkampus.ui.form.FormLaporanScreen
import com.example.laporkampus.ui.form.FormLaporanViewModel
import com.example.laporkampus.ui.profil.LayarProfil

@Preview
@Composable
fun App() {
    MaterialTheme {
        val nav = rememberNavController()

        NavHost(
            navController = nav,
            startDestination = RuteBeranda,
        ) {
            composable<RuteBeranda> {
                val daftarLaporan by PenyimpananLaporan
                    .pantauSemua()
                    .collectAsStateWithLifecycle(initialValue = emptyList())

                LayarDaftar(
                    daftarLaporan = daftarLaporan,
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
                LayarDetail(
                    id = rute.id,
                    onKembali = { nav.popBackStack() },
                )
            }

            composable<RuteForm> {
                val formViewModel: FormLaporanViewModel = viewModel {
                    FormLaporanViewModel(PenyimpananLaporan)
                }

                FormLaporanScreen(
                    viewModel = formViewModel,
                    onKembali = { nav.popBackStack() },
                    onBerhasilKirim = {
                        formViewModel.bersihkanPesan()
                        nav.popBackStack()
                    },
                )
            }

            composable<RuteAsisten> {
                LayarAsisten()
            }

            composable<RuteProfil> {
                LayarProfil()
            }
        }
    }
}
