package com.example.laporkampus

import com.example.laporkampus.ai.AsistenLaporan
import com.example.laporkampus.ai.AsistenPalsu
import com.example.laporkampus.ai.SaranLaporan
import com.example.laporkampus.ui.asisten.AsistenUiState
import com.example.laporkampus.ui.asisten.AsistenViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class AsistenViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun stateAwalKosongDanModeDemoMengikutiAsisten() {
        val viewModel = AsistenViewModel(AsistenPalsu(modeDemo = true))

        assertEquals(AsistenUiState.Kosong, viewModel.uiState.value)
        assertEquals("", viewModel.deskripsi.value)
        assertTrue(viewModel.modeDemo)
    }

    @Test
    fun mintaSaranDenganDeskripsiKosongMenghasilkanGagal() {
        val viewModel = AsistenViewModel(AsistenPalsu())

        viewModel.mintaSaran("   ")

        val state = assertIs<AsistenUiState.Gagal>(viewModel.uiState.value)
        assertTrue(state.pesan.isNotBlank())
    }

    @Test
    fun mintaSaranMenampilkanMemuatLaluSaranDanAbaikanMengembalikanKeKosong() = runTest {
        val gerbang = CompletableDeferred<Unit>()
        val asistenTertunda = object : AsistenLaporan {
            override val modeDemo: Boolean = false
            override suspend fun sarankan(isi: String): Result<SaranLaporan> {
                gerbang.await()
                return AsistenPalsu(modeDemo = false).sarankan(isi)
            }
        }
        val viewModel = AsistenViewModel(asistenTertunda)
        assertFalse(viewModel.modeDemo)

        viewModel.ubahDeskripsi("Proyektor GKU 1 mati total")
        viewModel.mintaSaran()
        runCurrent()

        assertEquals(AsistenUiState.Memuat, viewModel.uiState.value)

        gerbang.complete(Unit)
        advanceUntilIdle()

        val stateSaran = assertIs<AsistenUiState.Saran>(viewModel.uiState.value)
        assertEquals("Proyektor", stateSaran.isi.kategori)
        assertEquals("GKU 1", stateSaran.isi.gedung)

        viewModel.abaikan()
        assertEquals(AsistenUiState.Kosong, viewModel.uiState.value)
    }

    @Test
    fun mintaSaranGagalMenghasilkanAsistenUiStateGagal() = runTest {
        val asistenGagal = object : AsistenLaporan {
            override val modeDemo: Boolean = false
            override suspend fun sarankan(isi: String): Result<SaranLaporan> =
                Result.failure(IllegalStateException("Kuota permintaan AI sedang penuh."))
        }
        val viewModel = AsistenViewModel(asistenGagal)

        viewModel.ubahDeskripsi("AC bocor di GKU 2")
        viewModel.mintaSaran()
        advanceUntilIdle()

        val stateGagal = assertIs<AsistenUiState.Gagal>(viewModel.uiState.value)
        assertEquals("Kuota permintaan AI sedang penuh.", stateGagal.pesan)
    }
}
