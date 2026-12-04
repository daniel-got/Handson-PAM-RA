package com.example.laporkampus

import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.ui.daftar.DaftarUiState
import com.example.laporkampus.ui.daftar.DaftarViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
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
    }

    @Test
    fun daftarViewModelMenampilkanGagalLaluBerhasilSaatCobaLagi() = runTest {
        var harusGagal = true
        val aliran = MutableStateFlow(emptyList<Laporan>())
        val sumber = buatSumber(aliran) {
            if (harusGagal) throw IllegalStateException("offline")
            val data = listOf(Laporan(id = 1, judul = "AC mati", lokasi = "GKU 1"))
            aliran.value = data
            data
        }
        val viewModel = DaftarViewModel(sumber)
        advanceUntilIdle()

        val gagal = assertIs<DaftarUiState.Gagal>(viewModel.uiState.value)
        assertEquals("Tidak bisa terhubung. Periksa internet.", gagal.pesan)

        harusGagal = false
        viewModel.muat()
        assertEquals(DaftarUiState.Memuat, viewModel.uiState.value)

        advanceUntilIdle()
        val berhasil = assertIs<DaftarUiState.Berhasil>(viewModel.uiState.value)
        assertEquals(1, berhasil.laporan.size)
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
    fun muatTidakMenelanCancellationException() = runTest {
        val sumberBatal = buatSumber { throw CancellationException("Dibatalkan") }
        val viewModel = DaftarViewModel(sumberBatal)

        assertFailsWith<CancellationException> {
            viewModel.ambilDataAman()
        }
    }

    private fun buatSumber(
        aliran: Flow<List<Laporan>> = emptyFlow(),
        saatSemua: suspend () -> List<Laporan>,
    ): Sumber<Laporan> = object : Sumber<Laporan> {
        override suspend fun semua(): List<Laporan> = saatSemua()
        override suspend fun ambil(id: Int): Laporan = throw NoSuchElementException()
        override fun pantau(id: Int): Flow<Laporan> = emptyFlow()
        override fun pantauSemua(): Flow<List<Laporan>> = aliran
        override suspend fun kirim(baru: Laporan): Laporan = baru
        override suspend fun segarkan() {}
    }
}
