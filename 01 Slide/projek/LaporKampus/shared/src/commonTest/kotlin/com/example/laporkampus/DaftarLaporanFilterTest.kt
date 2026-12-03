package com.example.laporkampus

import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import com.example.laporkampus.ui.daftar.FilterStatus
import com.example.laporkampus.ui.daftar.hitungLaporanAktif
import com.example.laporkampus.ui.daftar.saringDanUrutkan
import kotlin.test.Test
import kotlin.test.assertEquals

class DaftarLaporanFilterTest {

    private val contoh = listOf(
        Laporan(id = 1, judul = "Proyektor mati", lokasi = "GKU 1 R201", status = StatusLaporan.Baru),
        Laporan(id = 2, judul = "AC bocor", lokasi = "GKU 2 R305", status = StatusLaporan.Diproses("Pak Agus")),
        Laporan(id = 3, judul = "Keran bocor", lokasi = "Perpustakaan", status = StatusLaporan.Selesai("Diganti")),
        Laporan(id = 4, judul = "Lampu padam", lokasi = "Labtek 1", status = StatusLaporan.Baru),
        Laporan(id = 5, judul = "Duplikat laporan", lokasi = "Labtek 2", status = StatusLaporan.Ditolak("Duplikat")),
    )

    @Test
    fun filterSemuaMengurutkanLaporanTerbaruDiAtas() {
        val hasil = saringDanUrutkan(contoh, FilterStatus.SEMUA)

        assertEquals(listOf(5, 4, 3, 2, 1), hasil.map { it.id })
    }

    @Test
    fun filterStatusHanyaMengembalikanStatusSesuaiDanTerurutTerbaru() {
        assertEquals(listOf(4, 1), saringDanUrutkan(contoh, FilterStatus.BARU).map { it.id })
        assertEquals(listOf(2), saringDanUrutkan(contoh, FilterStatus.DIPROSES).map { it.id })
        assertEquals(listOf(3), saringDanUrutkan(contoh, FilterStatus.SELESAI).map { it.id })
    }

    @Test
    fun hitungLaporanAktifHanyaMenghitungBaruDanDiproses() {
        assertEquals(3, hitungLaporanAktif(contoh))
    }
}
