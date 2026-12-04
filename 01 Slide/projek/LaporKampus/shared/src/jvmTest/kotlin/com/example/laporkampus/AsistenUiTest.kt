package com.example.laporkampus

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.v2.runComposeUiTest
import com.example.laporkampus.ai.AsistenPalsu
import com.example.laporkampus.ui.asisten.AsistenUiState
import com.example.laporkampus.ui.asisten.AsistenViewModel
import com.example.laporkampus.ui.asisten.LayarAsisten
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AsistenUiTest {

    @Test
    fun kartuSaranAiMunculSetelahMintaSaranDanHilangSaatMenekanAbaikan() = runComposeUiTest {
        val viewModel = AsistenViewModel(AsistenPalsu())

        setContent {
            MaterialTheme {
                LayarAsisten(viewModel = viewModel)
            }
        }

        onNodeWithTag("kartu_saran_ai").assertDoesNotExist()

        onNodeWithTag("input_deskripsi_asisten").performTextInput("Proyektor GKU 1 mati total")
        onNodeWithTag("tombol_minta_saran").performClick()

        waitUntil(timeoutMillis = 3_000) {
            viewModel.uiState.value is AsistenUiState.Saran
        }

        onNodeWithTag("kartu_saran_ai").assertIsDisplayed()
        onNodeWithText("Saran AI").assertIsDisplayed()

        onNodeWithTag("tombol_abaikan_saran").performClick()
        waitForIdle()

        onNodeWithTag("kartu_saran_ai").assertDoesNotExist()
    }
}
