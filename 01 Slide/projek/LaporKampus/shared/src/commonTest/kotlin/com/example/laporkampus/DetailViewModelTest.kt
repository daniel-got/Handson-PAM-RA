package com.example.laporkampus

import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import com.example.laporkampus.ui.detail.DetailUiState
import com.example.laporkampus.ui.detail.DetailViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs

@OptIn(ExperimentalCoroutinesApi::class)
class DetailViewModelTest {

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
    fun detailViewModelMemuatLaporanYangDitemukanBerdasarkanId() = runTest {
        val sumber = SumberLaporanPalsu()
        val viewModel = DetailViewModel(id = 1, sumber = sumber)

        assertEquals(DetailUiState.Memuat, viewModel.uiState.value)

        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        val state = assertIs<DetailUiState.Ada>(viewModel.uiState.value)
        assertEquals(1, state.laporan.id)
        collector.cancel()
    }

    @Test
    fun detailViewModelMengembalikanTidakDitemukanSaatIdTidakAda() = runTest {
        val sumber = SumberLaporanPalsu()
        val viewModel = DetailViewModel(id = 9999, sumber = sumber)

        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()

        assertEquals(DetailUiState.TidakDitemukan, viewModel.uiState.value)
        collector.cancel()
    }

    @Test
    fun detailViewModelBereaksiSaatStatusLaporanDiubah() = runTest {
        val aliran = MutableStateFlow(
            listOf(Laporan(id = 7, judul = "Engsel pintu lepas", lokasi = "GKU 1 R108")),
        )
        val sumber = object : Sumber<Laporan> {
            override suspend fun semua(): List<Laporan> = aliran.value
            override suspend fun ambil(id: Int): Laporan = aliran.value.first { it.id == id }
            override fun pantau(id: Int): Flow<Laporan> = emptyFlow()
            override fun pantauSemua(): Flow<List<Laporan>> = aliran
            override suspend fun kirim(baru: Laporan): Laporan = baru
            override suspend fun segarkan() {}
        }
        val viewModel = DetailViewModel(id = 7, sumber = sumber)

        val collector = launch { viewModel.uiState.collect {} }
        advanceUntilIdle()
        assertEquals(StatusLaporan.Baru, assertIs<DetailUiState.Ada>(viewModel.uiState.value).laporan.status)

        aliran.update { daftar ->
            daftar.map { if (it.id == 7) it.copy(status = StatusLaporan.Diproses("Pak Budi")) else it }
        }
        advanceUntilIdle()

        val stateTerbaru = assertIs<DetailUiState.Ada>(viewModel.uiState.value)
        assertEquals(StatusLaporan.Diproses("Pak Budi"), stateTerbaru.laporan.status)
        collector.cancel()
    }
}
