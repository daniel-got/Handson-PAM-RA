package com.example.laporkampus

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.laporkampus.ui.form.FormLaporanScreen
import com.example.laporkampus.ui.form.FormLaporanViewModel
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FormLaporanUiTest {

    @Test
    fun tombolKirimNonaktifSaatKosongAktifSaatTerisiDanMenampilkanKonfirmasiSetelahKirim() = runComposeUiTest {
        val sumberUji = SumberUji()
        val viewModel = FormLaporanViewModel(sumberUji)

        setContent {
            MaterialTheme {
                FormLaporanScreen(viewModel = viewModel)
            }
        }

        onNodeWithTag("tombol_kirim").performScrollTo().assertIsNotEnabled()

        onNodeWithTag("input_judul").performTextInput("Proyektor mati")
        onNodeWithTag("input_lokasi").performTextInput("GKU 1 R201")
        waitForIdle()

        onNodeWithTag("tombol_kirim").performScrollTo().assertIsEnabled()
        onNodeWithTag("tombol_kirim").performClick()

        waitUntil(timeoutMillis = 3_000) {
            sumberUji.terkirim.size == 1
        }
        onNodeWithTag("pesan_form").performScrollTo().assertIsDisplayed()
        onNodeWithText("Laporan terkirim").assertIsDisplayed()
        assertEquals("Proyektor mati", sumberUji.terkirim.single().judul)
    }
}
