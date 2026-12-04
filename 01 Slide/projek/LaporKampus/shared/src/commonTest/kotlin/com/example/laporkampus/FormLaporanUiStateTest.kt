package com.example.laporkampus

import com.example.laporkampus.ui.form.FormLaporanUiState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class FormLaporanUiStateTest {

    @Test
    fun formKosongTidakBisaDikirim() {
        val state = FormLaporanUiState()

        assertFalse(state.bisaKirim)
        assertNull(state.pesanGalatJudul)
    }

    @Test
    fun judulKurangDariTigaHurufAtauHanyaSpasiMenampilkanGalatDanTidakBisaDikirim() {
        val judulSpasi = FormLaporanUiState(judul = "   ", lokasi = "GKU 1 R201")
        val judulPendek = FormLaporanUiState(judul = "AC", lokasi = "GKU 1 R201")
        val lokasiSpasi = FormLaporanUiState(judul = "AC bocor", lokasi = " \t\n ")

        assertFalse(judulSpasi.bisaKirim)
        assertEquals("Judul minimal 3 karakter", judulSpasi.pesanGalatJudul)
        assertFalse(judulPendek.bisaKirim)
        assertEquals("Judul minimal 3 karakter", judulPendek.pesanGalatJudul)
        assertFalse(lokasiSpasi.bisaKirim)
    }

    @Test
    fun judulMinimalTigaHurufDanLokasiTerisiBisaDikirim() {
        val state = FormLaporanUiState(judul = "AC bocor", lokasi = "GKU 1 R201")

        assertTrue(state.bisaKirim)
        assertNull(state.pesanGalatJudul)
    }

    @Test
    fun sedangMengirimMenonaktifkanKirimMeskipunIsianValid() {
        val state = FormLaporanUiState(
            judul = "AC bocor",
            lokasi = "GKU 1 R201",
            sedangMengirim = true,
        )

        assertFalse(state.bisaKirim)
    }

    @Test
    fun izinKameraDitolakTetapMembolehkanKirimDanFotoTerdeteksiDenganBenar() {
        val stateTanpaFoto = FormLaporanUiState(
            judul = "Kran bocor",
            lokasi = "GKU 1",
            izinKameraDitolak = true,
        )
        assertTrue(stateTanpaFoto.bisaKirim)
        assertFalse(stateTanpaFoto.adaFoto)

        val stateA = FormLaporanUiState(
            judul = "Kran bocor",
            lokasi = "GKU 1",
            fotoBytes = byteArrayOf(1, 2, 3),
        )
        val stateB = FormLaporanUiState(
            judul = "Kran bocor",
            lokasi = "GKU 1",
            fotoBytes = byteArrayOf(1, 2, 3),
        )
        assertTrue(stateA.adaFoto)
        assertEquals(stateA, stateB)
        assertEquals(stateA.hashCode(), stateB.hashCode())
    }
}
