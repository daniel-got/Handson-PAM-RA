package com.example.laporkampus

import com.example.laporkampus.data.LaporanDto
import com.example.laporkampus.data.keLaporan
import com.example.laporkampus.data.konversiKodeUrgensi
import com.example.laporkampus.data.parseIdAman
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LoggingDanParsingTest {

    @Test
    fun formatLogKampusSelaluMemakaiPrefiksLaporKampus() {
        val log = formatLogKampus("Jaringan", "Segarkan 12 laporan berhasil")

        assertTrue(log.startsWith("LaporKampus: "))
        assertEquals("LaporKampus: [Jaringan] Segarkan 12 laporan berhasil", log)
    }

    @Test
    fun parseIdAmanMemakaiToIntOrNullDenganCadanganAman() {
        assertEquals(42, parseIdAman("42"))
        assertEquals(15, parseIdAman(" 15 "))
        assertEquals(0, parseIdAman("bukan-angka"))
        assertEquals(0, parseIdAman(""))
        assertEquals(0, parseIdAman(null))
        assertEquals(1, parseIdAman("xyz", cadangan = 1))
    }

    @Test
    fun konversiKodeUrgensiMengubahKodeAngkaAtauFallbackAmanKeSedang() {
        assertEquals("Rendah", konversiKodeUrgensi("1"))
        assertEquals("Sedang", konversiKodeUrgensi("2"))
        assertEquals("Tinggi", konversiKodeUrgensi("3"))
        assertEquals("Sedang", konversiKodeUrgensi("99"))
        assertEquals("Sedang", konversiKodeUrgensi("tinggi"))
        assertEquals("Sedang", konversiKodeUrgensi(null))
        assertEquals("Tinggi", LaporanDto(id = 1, title = "x", urgensi = "3").keLaporan().urgensi)
    }
}
