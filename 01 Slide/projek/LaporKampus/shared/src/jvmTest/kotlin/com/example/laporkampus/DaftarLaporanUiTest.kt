package com.example.laporkampus

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.ui.daftar.DaftarScreen
import com.example.laporkampus.ui.daftar.DaftarUiState
import com.example.laporkampus.ui.daftar.DaftarViewModel
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class DaftarLaporanUiTest {

    @Test
    fun layarDaftarMerenderJudulLaporKampusKartuDanBadgeStatus() = runComposeUiTest {
        val viewModel = DaftarViewModel(SumberLaporanPalsu())

        setContent {
            MaterialTheme {
                DaftarScreen(viewModel = viewModel)
            }
        }

        waitUntil(timeoutMillis = 3_000) {
            viewModel.uiState.value is DaftarUiState.Berhasil
        }

        onNodeWithText("LaporKampus").assertIsDisplayed()
        onNodeWithText("Kaca jendela retak").assertIsDisplayed()
        onAllNodesWithText("Menunggu petugas")[0].assertIsDisplayed()
    }

    @Test
    fun layarDaftarMenampilkanPesanGalatDanTombolCobaLagiSaatStateGagal() = runComposeUiTest {
        val viewModel = DaftarViewModel(SumberUji(awal = emptyList(), gagal = true))

        setContent {
            MaterialTheme {
                DaftarScreen(viewModel = viewModel)
            }
        }

        waitUntil(timeoutMillis = 3_000) {
            viewModel.uiState.value is DaftarUiState.Gagal
        }

        onNodeWithTag("pesan_gagal_daftar").assertIsDisplayed()
        onNodeWithTag("tombol_coba_lagi").assertIsDisplayed()
        onNodeWithText("Coba lagi").assertIsDisplayed()
    }
}
