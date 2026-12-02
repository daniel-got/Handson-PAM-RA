package com.example.laporkampus

import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.Ruang
import com.example.laporkampus.model.StatusLaporan
import com.example.laporkampus.model.adaFoto
import com.example.laporkampus.model.label
import com.example.laporkampus.model.ringkas
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class ModelDomainTest {

    @Test
    fun statusLaporanMenghasilkanLabelBahasaIndonesia() {
        assertEquals("Menunggu petugas", StatusLaporan.Baru.label())
        assertEquals("Ditangani Budi", StatusLaporan.Diproses("Budi").label())
        assertEquals("Selesai: Kabel diganti", StatusLaporan.Selesai("Kabel diganti").label())
        assertEquals("Ditolak: Foto tidak jelas", StatusLaporan.Ditolak("Foto tidak jelas").label())
    }

    @Test
    fun laporanRingkasMengikutiFormatStandar() {
        val laporan = Laporan(
            id = 7,
            judul = "Proyektor mati",
            lokasi = "GKU 1 R201",
            fotoUrl = null,
        )
        assertEquals("#7 Proyektor mati, GKU 1 R201", laporan.ringkas())
    }

    @Test
    fun laporanDenganFotoBytesSamaMemilikiKesetaraanNilai() {
        val satu = Laporan(
            id = 1,
            judul = "AC bocor",
            lokasi = "GKU 2 R305",
            fotoBytes = byteArrayOf(1, 2, 3),
        )
        val dua = Laporan(
            id = 1,
            judul = "AC bocor",
            lokasi = "GKU 2 R305",
            fotoBytes = byteArrayOf(1, 2, 3),
        )
        val beda = satu.copy(fotoBytes = byteArrayOf(4, 5, 6))

        assertEquals(satu, dua)
        assertEquals(satu.hashCode(), dua.hashCode())
        assertNotEquals(satu, beda)
    }

    @Test
    fun entitasRuangMenyimpanInfoRuangDanGedung() {
        val ruang = Ruang(kode = "R201", nama = "Ruang Kuliah 201", gedung = "GKU 1")
        assertEquals("R201", ruang.kode)
        assertEquals("Ruang Kuliah 201", ruang.nama)
        assertEquals("GKU 1", ruang.gedung)
    }

    @Test
    fun adaFotoMemeriksaFotoUrlAtauFotoBytesTanpaNullPointer() {
        val tanpaFoto = Laporan(id = 1, judul = "Lampu mati", lokasi = "GKU 1", fotoUrl = "   ")
        val denganUrl = Laporan(id = 2, judul = "Lampu mati", lokasi = "GKU 1", fotoUrl = "https://contoh.id/foto.jpg")
        val denganBytes = Laporan(id = 3, judul = "Lampu mati", lokasi = "GKU 1", fotoBytes = byteArrayOf(1, 2))

        assertFalse(tanpaFoto.adaFoto())
        assertTrue(denganUrl.adaFoto())
        assertTrue(denganBytes.adaFoto())
    }
}
