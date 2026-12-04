package com.example.laporkampus

import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.ui.daftar.DaftarUiState
import com.example.laporkampus.ui.daftar.DaftarViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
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
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DaftarViewModelTest {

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
    fun daftarViewModelMemuatDariSumberHinggaBerhasil() = runTest {
        val sumber = SumberLaporanPalsu()
        val viewModel = DaftarViewModel(sumber)

        assertEquals(DaftarUiState.Memuat, viewModel.uiState.value)

        advanceUntilIdle()

        val state = assertIs<DaftarUiState.Berhasil>(viewModel.uiState.value)
        assertTrue(state.laporan.size >= 10)
        assertNull(state.pesanOffline)
    }

    @Test
    fun cacheKosongSaatSegarkanGagalMenampilkanGagalLaluBerhasilSaatCobaLagi() = runTest {
        var harusGagal = true
        var gerbang: CompletableDeferred<Unit>? = null
        val aliran = MutableStateFlow(emptyList<Laporan>())
        val sumber = buatSumber(aliran) {
            if (harusGagal) throw IllegalStateException("offline")
            gerbang?.await()
            aliran.value = listOf(Laporan(id = 1, judul = "AC mati", lokasi = "GKU 1"))
        }
        val viewModel = DaftarViewModel(sumber)
        advanceUntilIdle()

        val gagal = assertIs<DaftarUiState.Gagal>(viewModel.uiState.value)
        assertEquals("Tidak bisa terhubung. Periksa internet.", gagal.pesan)

        harusGagal = false
        gerbang = CompletableDeferred()
        viewModel.muat()
        runCurrent()
        assertEquals(DaftarUiState.Memuat, viewModel.uiState.value)

        gerbang.complete(Unit)
        advanceUntilIdle()
        val berhasil = assertIs<DaftarUiState.Berhasil>(viewModel.uiState.value)
        assertEquals(1, berhasil.laporan.size)
        assertNull(berhasil.pesanOffline)
    }

    @Test
    fun cacheAdaSaatSegarkanGagalTetapMenampilkanDataTerakhirDenganBannerOffline() = runTest {
        var harusGagal = true
        val aliran = MutableStateFlow(
            listOf(Laporan(id = 1, judul = "Proyektor mati", lokasi = "GKU 1 R201")),
        )
        val sumber = buatSumber(aliran) {
            if (harusGagal) throw IllegalStateException("offline")
            aliran.value = listOf(
                Laporan(id = 2, judul = "AC bocor", lokasi = "GKU 2 R305"),
                Laporan(id = 1, judul = "Proyektor mati", lokasi = "GKU 1 R201"),
            )
        }
        val viewModel = DaftarViewModel(sumber)
        advanceUntilIdle()

        val offlineState = assertIs<DaftarUiState.Berhasil>(viewModel.uiState.value)
        assertEquals(1, offlineState.laporan.size)
        assertEquals(DaftarViewModel.PESAN_OFFLINE, offlineState.pesanOffline)

        harusGagal = false
        viewModel.muat()
        advanceUntilIdle()

        val onlineState = assertIs<DaftarUiState.Berhasil>(viewModel.uiState.value)
        assertEquals(2, onlineState.laporan.size)
        assertNull(onlineState.pesanOffline)
    }

    @Test
    fun daftarViewModelMemperbaruiDaftarSaatLaporanBaruMasukKeSumber() = runTest {
        val sumber = SumberLaporanPalsu()
        val viewModel = DaftarViewModel(sumber)
        advanceUntilIdle()

        val awal = assertIs<DaftarUiState.Berhasil>(viewModel.uiState.value).laporan.size
        sumber.kirim(Laporan(id = 0, judul = "Lampu padam", lokasi = "Labtek 2"))
        advanceUntilIdle()

        val terbaru = assertIs<DaftarUiState.Berhasil>(viewModel.uiState.value).laporan.size
        assertEquals(awal + 1, terbaru)
    }

    @Test
    fun segarkanTidakMenelanCancellationException() = runTest {
        val sumberBatal = buatSumber { throw CancellationException("Dibatalkan") }
        val viewModel = DaftarViewModel(sumberBatal)

        assertFailsWith<CancellationException> {
            viewModel.segarkanAman()
        }
    }

    private fun buatSumber(
        aliran: Flow<List<Laporan>> = emptyFlow(),
        saatSegarkan: suspend () -> Unit,
    ): Sumber<Laporan> = object : Sumber<Laporan> {
        override suspend fun semua(): List<Laporan> = emptyList()
        override suspend fun ambil(id: Int): Laporan = throw NoSuchElementException()
        override fun pantau(id: Int): Flow<Laporan> = emptyFlow()
        override fun pantauSemua(): Flow<List<Laporan>> = aliran
        override suspend fun kirim(baru: Laporan): Laporan = baru
        override suspend fun segarkan() = saatSegarkan()
    }
}
