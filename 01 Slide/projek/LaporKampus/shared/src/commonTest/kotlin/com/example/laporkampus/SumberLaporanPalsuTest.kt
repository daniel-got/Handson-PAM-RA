package com.example.laporkampus

import com.example.laporkampus.data.Sumber
import com.example.laporkampus.data.SumberLaporanPalsu
import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class SumberLaporanPalsuTest {

    @Test
    fun sumberMenyediakanMinimalSepuluhLaporanRealistisItera() = runTest {
        val sumber: Sumber<Laporan> = SumberLaporanPalsu()
        val semua = sumber.semua()

        assertTrue(semua.size >= 10, "Minimal 10 laporan contoh, ditemukan ${semua.size}")
    }

    @Test
    fun ambilMengembalikanLaporanSesuaiIdAtauGagalJikaTidakAda() = runTest {
        val sumber = SumberLaporanPalsu()
        val pertama = sumber.semua().first()

        assertEquals(pertama, sumber.ambil(pertama.id))
        assertFailsWith<NoSuchElementException> {
            sumber.ambil(9999)
        }
    }

    @Test
    fun kirimMenambahkanLaporanDanMemancarkanKeFlow() = runTest {
        val sumber = SumberLaporanPalsu()
        val jumlahAwal = sumber.pantauSemua().first().size

        val tersimpan = sumber.kirim(
            Laporan(
                id = 0,
                judul = "Kran wastafel patah",
                lokasi = "Labtek 3 Lt 2",
            ),
        )

        val daftarTerbaru = sumber.pantauSemua().first()
        assertEquals(jumlahAwal + 1, daftarTerbaru.size)
        assertEquals(tersimpan, sumber.pantau(tersimpan.id).first())
    }

    @Test
    fun pantauMemancarkanTigaStatusDenganCopy() = runTest {
        val sumber = SumberLaporanPalsu()
        val hasil = sumber.pantau(id = 1).toList()

        assertEquals(3, hasil.size)
        assertEquals(StatusLaporan.Baru, hasil[0].status)
        assertTrue(hasil[1].status is StatusLaporan.Diproses)
        assertTrue(hasil[2].status is StatusLaporan.Selesai)
    }

    @Test
    fun pantauStatusMemancarkanTransisiBaruDiprosesSelesai() = runTest {
        val sumber = SumberLaporanPalsu()
        val transisi = sumber.pantauStatus(id = 1).toList()

        assertEquals(3, transisi.size)
        assertEquals(StatusLaporan.Baru, transisi[0])
        assertTrue(transisi[1] is StatusLaporan.Diproses)
        assertTrue(transisi[2] is StatusLaporan.Selesai)
    }
}
