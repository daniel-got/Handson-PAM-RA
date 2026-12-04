package com.example.laporkampus

import com.example.laporkampus.ai.AsistenGagal
import com.example.laporkampus.ai.AsistenLaporan
import com.example.laporkampus.data.PenyimpanDraf
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.di.uiModule
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.ui.asisten.AsistenUiState
import com.example.laporkampus.ui.asisten.AsistenViewModel
import com.example.laporkampus.ui.daftar.DaftarUiState
import com.example.laporkampus.ui.daftar.DaftarViewModel
import com.example.laporkampus.ui.detail.DetailUiState
import com.example.laporkampus.ui.detail.DetailViewModel
import com.example.laporkampus.ui.form.FormLaporanViewModel
import com.example.laporkampus.ui.profil.ProfilViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.parameter.parametersOf
import org.koin.test.KoinTest
import org.koin.test.get
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class ModulAplikasiTest : KoinTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun teardown() {
        stopKoin()
        Dispatchers.resetMain()
    }

    @Test
    fun modulUjiDanUiModuleMerakitSemuaViewModelDanParameterDetail() = runTest {
        val sumberUji = SumberUji()
        val drafUji = DrafUji()
        startKoin {
            modules(buatModulUji(sumber = sumberUji, draf = drafUji), uiModule)
        }

        val daftarVm: DaftarViewModel = get()
        val formVm: FormLaporanViewModel = get()
        val asistenVm: AsistenViewModel = get()
        val profilVm: ProfilViewModel = get()
        val detailVm: DetailViewModel = get { parametersOf(1) }

        assertNotNull(profilVm)
        advanceUntilIdle()

        val daftarState = assertIs<DaftarUiState.Berhasil>(daftarVm.uiState.value)
        assertEquals(2, daftarState.laporan.size)

        val detailState = assertIs<DetailUiState.Ada>(detailVm.uiState.first { it !is DetailUiState.Memuat })
        assertEquals(1, detailState.laporan.id)

        formVm.ubahJudul("Lampu Labtek 1 mati")
        formVm.ubahLokasi("Labtek 1 R104")
        formVm.kirim()
        advanceUntilIdle()
        assertEquals(1, sumberUji.terkirim.size)
        assertTrue(drafUji.jumlahHapus >= 1)

        asistenVm.ubahDeskripsi("Proyektor GKU 1 tidak tampil")
        asistenVm.mintaSaran()
        advanceUntilIdle()
        assertIs<AsistenUiState.Saran>(asistenVm.uiState.value)
    }

    @Test
    fun modulUjiStandarMenyediakanFakeSiapPakaiUntukSemuaViewModel() = runTest {
        startKoin {
            modules(modulUji, uiModule)
        }
        val sumber: Sumber<Laporan> = get()
        val draf: PenyimpanDraf = get()
        assertIs<SumberUji>(sumber)
        assertIs<DrafUji>(draf)
        assertNotNull(get<DaftarViewModel>())
    }

    @Test
    fun sumberUjiDanAsistenGagalDapatMengsimulasikanKegagalanTerkendali() = runTest {
        val sumberUji = SumberUji(gagal = true)
        startKoin {
            modules(
                buatModulUji(
                    sumber = sumberUji,
                    asisten = AsistenGagal(pesan = "Simulasi AI gagal"),
                ),
                uiModule,
            )
        }

        val daftarVm: DaftarViewModel = get()
        val asistenVm: AsistenViewModel = get()
        val asisten: AsistenLaporan = get()
        assertTrue(asisten.sarankan("tes").isFailure)

        advanceUntilIdle()
        // Karena SumberUji memiliki cache awal 2 item, daftar tetap tampil dengan banner offline.
        val state = assertIs<DaftarUiState.Berhasil>(daftarVm.uiState.value)
        assertEquals(DaftarViewModel.PESAN_OFFLINE, state.pesanOffline)

        asistenVm.ubahDeskripsi("AC mati")
        asistenVm.mintaSaran()
        advanceUntilIdle()
        val gagal = assertIs<AsistenUiState.Gagal>(asistenVm.uiState.value)
        assertEquals("Simulasi AI gagal", gagal.pesan)
    }
}
