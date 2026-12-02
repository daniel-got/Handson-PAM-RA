package com.example.laporkampus

import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.data.muatAman
import com.example.laporkampus.model.Laporan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class MuatAmanTest {

    @Test
    fun muatAmanMenolakIdTidakPositif() = runTest {
        val sumber = SumberLaporanPalsu()
        val hasilNol = muatAman(id = 0, sumber = sumber)
        val hasilNegatif = muatAman(id = -3, sumber = sumber)

        assertTrue(hasilNol.isFailure)
        assertEquals("ID laporan harus lebih dari 0", hasilNol.exceptionOrNull()?.message)
        assertTrue(hasilNegatif.isFailure)
    }

    @Test
    fun muatAmanMengembalikanLaporanSaatIdValid() = runTest {
        val sumber = SumberLaporanPalsu()
        val hasil = muatAman(id = 1, sumber = sumber)

        assertTrue(hasil.isSuccess)
        assertEquals(1, hasil.getOrThrow().id)
    }

    @Test
    fun muatAmanSelaluMelemparUlangCancellationException() = runTest {
        val sumberBatal = sumberDenganError(CancellationException("Dibatalkan"))

        assertFailsWith<CancellationException> {
            muatAman(id = 1, sumber = sumberBatal)
        }
    }

    @Test
    fun muatAmanMengubahPengecualianLainMenjadiPesanBahasaIndonesia() = runTest {
        val sumberGagal = sumberDenganError(IllegalStateException("network down"))
        val hasil = muatAman(id = 2, sumber = sumberGagal)

        assertTrue(hasil.isFailure)
        assertEquals("Gagal memuat laporan #2", hasil.exceptionOrNull()?.message)
    }

    private fun sumberDenganError(error: Throwable): Sumber<Laporan> = object : Sumber<Laporan> {
        override suspend fun semua(): List<Laporan> = emptyList()
        override suspend fun ambil(id: Int): Laporan = throw error
        override fun pantau(id: Int): Flow<Laporan> = emptyFlow()
        override fun pantauSemua(): Flow<List<Laporan>> = emptyFlow()
        override suspend fun kirim(baru: Laporan): Laporan = baru
        override suspend fun segarkan() {}
    }
}
