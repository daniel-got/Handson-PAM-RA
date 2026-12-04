package com.example.laporkampus

import com.example.laporkampus.data.DrafFormulir
import com.example.laporkampus.data.PenyimpanDraf
import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.ui.form.FormLaporanUiState
import com.example.laporkampus.ui.form.FormLaporanViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class FormLaporanViewModelTest {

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
    fun ubahJudulMembatasiInputMaksimalEmpatPuluhKarakter() {
        val viewModel = FormLaporanViewModel(SumberLaporanPalsu())
        val judulPanjang = "A".repeat(55)

        viewModel.ubahJudul(judulPanjang)

        assertEquals("A".repeat(40), viewModel.uiState.value.judul)
    }

    @Test
    fun kirimTidakMengirimSaatFormBelumValid() = runTest {
        val sumber = SumberLaporanPalsu()
        val jumlahAwal = sumber.semua().size
        val viewModel = FormLaporanViewModel(sumber)

        viewModel.ubahJudul("AC")
        viewModel.ubahLokasi("GKU 1")
        viewModel.kirim()
        advanceUntilIdle()

        assertEquals(jumlahAwal, sumber.semua().size)
        assertEquals("AC", viewModel.uiState.value.judul)
    }

    @Test
    fun kirimBerhasilMenyimpanKeSumberMengosongkanFormDanMenampilkanPesan() = runTest {
        val sumber = SumberLaporanPalsu()
        val jumlahAwal = sumber.semua().size
        val viewModel = FormLaporanViewModel(sumber)

        viewModel.ubahJudul("  AC bocor di kelas  ")
        viewModel.ubahLokasi("  GKU 1 R202  ")
        viewModel.ubahKategori("AC")
        viewModel.ubahUrgensi("Tinggi")
        viewModel.ubahDeskripsi("Air menetes ke lantai")
        viewModel.kirim()
        advanceUntilIdle()

        val daftarTerbaru = sumber.pantauSemua().first()
        assertEquals(jumlahAwal + 1, daftarTerbaru.size)
        val tersimpan = daftarTerbaru.last()
        assertEquals("AC bocor di kelas", tersimpan.judul)
        assertEquals("GKU 1 R202", tersimpan.lokasi)
        assertEquals("AC", tersimpan.kategori)
        assertEquals("Tinggi", tersimpan.urgensi)
        assertEquals("Air menetes ke lantai", tersimpan.deskripsi)

        assertEquals(
            FormLaporanUiState(
                pengirimanBerhasil = true,
                idLaporanBaru = tersimpan.id,
                pesan = "Laporan terkirim",
            ),
            viewModel.uiState.value,
        )
    }

    @Test
    fun kirimGagalMempertahankanIsianPelaporDanMenampilkanPesanGalat() = runTest {
        val sumberGagal = buatSumberKirim { throw IllegalStateException("Koneksi gagal") }
        val viewModel = FormLaporanViewModel(sumberGagal)

        viewModel.ubahJudul("Lampu padam")
        viewModel.ubahLokasi("Labtek 1 R104")
        viewModel.ubahKategori("Listrik")
        viewModel.ubahUrgensi("Tinggi")
        viewModel.ubahDeskripsi("3 lampu mati")
        viewModel.kirim()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertFalse(state.sedangMengirim)
        assertFalse(state.pengirimanBerhasil)
        assertEquals("Lampu padam", state.judul)
        assertEquals("Labtek 1 R104", state.lokasi)
        assertEquals("Listrik", state.kategori)
        assertEquals("Tinggi", state.urgensi)
        assertEquals("3 lampu mati", state.deskripsi)
        assertEquals("Tidak bisa terhubung. Periksa internet.", state.pesan)
    }

    @Test
    fun sedangMengirimAktifSelamaKirimBerjalanDanMencegahKirimGanda() = runTest {
        val gerbang = CompletableDeferred<Unit>()
        var jumlahPanggilan = 0
        val sumberTertunda = buatSumberKirim { baru ->
            jumlahPanggilan += 1
            gerbang.await()
            baru.copy(id = 99)
        }
        val viewModel = FormLaporanViewModel(sumberTertunda)

        viewModel.ubahJudul("Keran bocor")
        viewModel.ubahLokasi("Perpustakaan")
        viewModel.kirim()
        runCurrent()

        assertTrue(viewModel.uiState.value.sedangMengirim)
        assertFalse(viewModel.uiState.value.bisaKirim)

        viewModel.kirim()
        runCurrent()
        assertEquals(1, jumlahPanggilan)

        gerbang.complete(Unit)
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.sedangMengirim)
        assertTrue(viewModel.uiState.value.pengirimanBerhasil)
        assertEquals(99, viewModel.uiState.value.idLaporanBaru)
        assertEquals("Laporan terkirim", viewModel.uiState.value.pesan)

        viewModel.bersihkanPesan()
        assertFalse(viewModel.uiState.value.pengirimanBerhasil)
        assertEquals(null, viewModel.uiState.value.idLaporanBaru)
        assertEquals(null, viewModel.uiState.value.pesan)
    }

    @Test
    fun drafDipulihkanDisimpanOtomatisSetelahDebounceDanDihapusSaatKirimBerhasil() = runTest {
        val drafUji = object : PenyimpanDraf {
            var tersimpan: DrafFormulir? = DrafFormulir(
                judul = "Kran bocor",
                lokasi = "Labtek 1",
                kategori = "Air & Sanitasi",
                urgensi = "Sedang",
                deskripsi = "Draf lama",
            )
            var jumlahSimpan = 0
            var jumlahHapus = 0

            override suspend fun muat(): DrafFormulir? = tersimpan
            override suspend fun simpan(draf: DrafFormulir) {
                jumlahSimpan += 1
                tersimpan = draf
            }
            override suspend fun hapus() {
                jumlahHapus += 1
                tersimpan = null
            }
        }
        val viewModel = FormLaporanViewModel(SumberLaporanPalsu(), drafUji)
        runCurrent()

        assertEquals("Kran bocor", viewModel.uiState.value.judul)
        assertEquals("Labtek 1", viewModel.uiState.value.lokasi)

        viewModel.ubahJudul("Kran patah")
        advanceTimeBy(499)
        runCurrent()
        assertEquals(0, drafUji.jumlahSimpan)

        advanceTimeBy(1)
        runCurrent()
        assertEquals(1, drafUji.jumlahSimpan)
        assertEquals("Kran patah", drafUji.tersimpan?.judul)

        viewModel.kirim()
        advanceUntilIdle()
        assertTrue(drafUji.jumlahHapus >= 1)
        assertNull(drafUji.tersimpan)
    }

    @Test
    fun lampirkanGantiHapusDanKirimFotoBerhasilMenyimpanFotoBytesKeSumber() = runTest {
        val sumber = SumberLaporanPalsu()
        val viewModel = FormLaporanViewModel(sumber)
        val fotoAwal = byteArrayOf(1, 2, 3)
        val fotoPengganti = byteArrayOf(9, 8, 7, 6)

        viewModel.lampirkanFoto(fotoAwal)
        assertTrue(fotoAwal.contentEquals(viewModel.uiState.value.fotoBytes))
        assertTrue(viewModel.uiState.value.adaFoto)

        // Pembatalan picker (null) tidak menghapus foto yang sudah terlampir.
        viewModel.lampirkanFoto(null)
        assertTrue(fotoAwal.contentEquals(viewModel.uiState.value.fotoBytes))

        viewModel.lampirkanFoto(fotoPengganti)
        assertTrue(fotoPengganti.contentEquals(viewModel.uiState.value.fotoBytes))

        viewModel.hapusFoto()
        assertNull(viewModel.uiState.value.fotoBytes)
        assertFalse(viewModel.uiState.value.adaFoto)

        viewModel.ubahJudul("Proyektor buram")
        viewModel.ubahLokasi("GKU 2 R101")
        viewModel.lampirkanFoto(fotoPengganti)
        viewModel.kirim()
        advanceUntilIdle()

        val tersimpan = sumber.pantauSemua().first().last()
        assertTrue(fotoPengganti.contentEquals(tersimpan.fotoBytes))
        assertNull(viewModel.uiState.value.fotoBytes)
    }

    @Test
    fun izinKameraDitolakTidakMenghalangiKirimLaporanDanTerhapusSaatFotoDilampirkan() = runTest {
        val sumber = SumberLaporanPalsu()
        val viewModel = FormLaporanViewModel(sumber)
        val jumlahAwal = sumber.semua().size

        viewModel.ubahJudul("Keran air patah")
        viewModel.ubahLokasi("Labtek 3 Lt 1")
        viewModel.tandaiIzinKameraDitolak()

        assertTrue(viewModel.uiState.value.izinKameraDitolak)
        assertTrue(viewModel.uiState.value.bisaKirim)

        viewModel.kirim()
        advanceUntilIdle()

        assertEquals(jumlahAwal + 1, sumber.semua().size)
        assertEquals("Laporan terkirim", viewModel.uiState.value.pesan)
        assertFalse(viewModel.uiState.value.izinKameraDitolak)

        // Jika sebelumnya ditolak lalu pengguna memilih/mengambil foto, status ditolak ikut dibersihkan.
        viewModel.tandaiIzinKameraDitolak()
        viewModel.lampirkanFoto(byteArrayOf(4, 5))
        assertFalse(viewModel.uiState.value.izinKameraDitolak)
        assertTrue(viewModel.uiState.value.adaFoto)
    }

    @Test
    fun terapkanSaranMengisiFormDariAsistenTanpaTertimpaDrafDanTetapBisaDiedit() = runTest {
        val drafLama = object : PenyimpanDraf {
            override suspend fun muat(): DrafFormulir = DrafFormulir(
                judul = "Draf lama",
                lokasi = "Gedung C",
                kategori = "Bangunan",
                urgensi = "Rendah",
                deskripsi = "Draf lama deskripsi",
            )
            override suspend fun simpan(draf: DrafFormulir) {}
            override suspend fun hapus() {}
        }
        val viewModel = FormLaporanViewModel(SumberLaporanPalsu(), drafLama)

        viewModel.terapkanSaran(
            kategori = "Proyektor",
            lokasi = "GKU 1",
            urgensi = "Tinggi",
            deskripsi = "Proyektor ruang 201 tidak menyala",
        )
        runCurrent()

        val state = viewModel.uiState.value
        assertEquals("", state.judul)
        assertEquals("GKU 1", state.lokasi)
        assertEquals("Proyektor", state.kategori)
        assertEquals("Tinggi", state.urgensi)
        assertEquals("Proyektor ruang 201 tidak menyala", state.deskripsi)

        // Tetap dapat disunting sebelum dikirim manual
        viewModel.ubahJudul("Proyektor R201 mati")
        viewModel.ubahLokasi("GKU 1 R201")
        assertEquals("GKU 1 R201", viewModel.uiState.value.lokasi)
        assertTrue(viewModel.uiState.value.bisaKirim)
    }

    private fun buatSumberKirim(
        saatKirim: suspend (Laporan) -> Laporan,
    ): Sumber<Laporan> = object : Sumber<Laporan> {
        override suspend fun semua(): List<Laporan> = emptyList()
        override suspend fun ambil(id: Int): Laporan = throw NoSuchElementException()
        override fun pantau(id: Int): Flow<Laporan> = emptyFlow()
        override fun pantauSemua(): Flow<List<Laporan>> = emptyFlow()
        override suspend fun kirim(baru: Laporan): Laporan = saatKirim(baru)
        override suspend fun segarkan() {}
    }
}
