package com.example.laporkampus

import com.example.laporkampus.platform.apakahBerkasGambarDidukung
import com.example.laporkampus.platform.bacaByteGambarAman
import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AmbilFotoJvmTest {

    @Test
    fun filterEkstensiHanyaMenerimaJpgJpegDanPng() {
        assertTrue(apakahBerkasGambarDidukung("bukti.jpg"))
        assertTrue(apakahBerkasGambarDidukung("BUKTI.JPEG"))
        assertTrue(apakahBerkasGambarDidukung("foto.Png"))
        assertFalse(apakahBerkasGambarDidukung("dokumen.pdf"))
        assertFalse(apakahBerkasGambarDidukung("catatan.txt"))
        assertFalse(apakahBerkasGambarDidukung("tanpaekstensi"))
    }

    @Test
    fun bacaByteGambarAmanMengembalikanByteUntukGambarDanNullSaatBatalAtauTidakValid() {
        val dir = createTempDirectory("laporkampus-foto-test").toFile()
        try {
            val fileGambar = File(dir, "bukti.jpg").apply { writeBytes(byteArrayOf(10, 20, 30)) }
            val fileKebesaran = File(dir, "besar.png").apply { writeBytes(ByteArray(32)) }
            val fileNonGambar = File(dir, "catatan.txt").apply { writeText("bukan gambar") }
            val fileHilang = File(dir, "tidak-ada.png")

            assertContentEquals(byteArrayOf(10, 20, 30), bacaByteGambarAman(fileGambar))
            assertNull(bacaByteGambarAman(fileKebesaran, batasBytes = 16L))
            assertNull(bacaByteGambarAman(null))
            assertNull(bacaByteGambarAman(fileNonGambar))
            assertNull(bacaByteGambarAman(fileHilang))
        } finally {
            dir.deleteRecursively()
        }
    }
}
