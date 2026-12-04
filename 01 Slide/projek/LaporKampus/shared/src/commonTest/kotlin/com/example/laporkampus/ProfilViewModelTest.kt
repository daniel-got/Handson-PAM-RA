package com.example.laporkampus

import com.example.laporkampus.data.PengaturanAplikasi
import com.example.laporkampus.data.PengaturanSumber
import com.example.laporkampus.ui.profil.ProfilViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ProfilViewModelTest {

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
    fun profilViewModelMenyimpanNamaPelaporDanMengubahTemaGelap() = runTest {
        val aliran = MutableStateFlow(PengaturanAplikasi())
        val sumber = object : PengaturanSumber {
            override fun pantau(): Flow<PengaturanAplikasi> = aliran
            override suspend fun simpanNama(nama: String) {
                aliran.update { it.copy(namaPelapor = nama) }
            }
            override suspend fun ubahTemaGelap(gelap: Boolean) {
                aliran.update { it.copy(temaGelap = gelap) }
            }
        }
        val viewModel = ProfilViewModel(sumber)
        advanceUntilIdle()

        viewModel.ubahNamaInput("Siti Aminah")
        viewModel.simpanNama()
        viewModel.ubahTemaGelap(true)
        advanceUntilIdle()

        assertEquals("Siti Aminah", aliran.value.namaPelapor)
        assertTrue(aliran.value.temaGelap)
        assertEquals("Nama pelapor tersimpan", viewModel.uiState.value.pesan)
        assertTrue(viewModel.uiState.value.temaGelap)
    }
}

