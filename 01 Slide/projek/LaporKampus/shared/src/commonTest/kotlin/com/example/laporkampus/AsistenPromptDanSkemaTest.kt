package com.example.laporkampus

import com.example.laporkampus.ai.SKEMA_SARAN
import com.example.laporkampus.ai.susunPrompt
import com.example.laporkampus.model.GEDUNG
import com.example.laporkampus.model.KATEGORI
import com.example.laporkampus.model.URGENSI
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AsistenPromptDanSkemaTest {

    @Test
    fun susunPromptMemuatEmpatBagianDeskripsiDiAkhirDanBebasDataPribadi() {
        val deskripsi = "Lampu kelas kedip-kedip dan bau hangus di GKU 1 R201"
        val prompt = susunPrompt(deskripsi)

        // 1. Peran admin fasilitas ITERA
        assertTrue(prompt.contains("ITERA", ignoreCase = true))
        assertTrue(prompt.contains("fasilitas", ignoreCase = true))

        // 2. Konteks daftar gedung, kategori, urgensi + aturan urgensi Tinggi
        GEDUNG.forEach { assertTrue(prompt.contains(it), "Prompt harus memuat gedung $it") }
        KATEGORI.forEach { assertTrue(prompt.contains(it), "Prompt harus memuat kategori $it") }
        URGENSI.forEach { assertTrue(prompt.contains(it), "Prompt harus memuat urgensi $it") }
        assertTrue(prompt.contains("Tinggi"))
        assertTrue(prompt.contains("keselamatan", ignoreCase = true))

        // 3. Instruksi format JSON ketat
        assertTrue(prompt.contains("JSON", ignoreCase = true))
        assertTrue(prompt.contains("kategori"))
        assertTrue(prompt.contains("gedung"))
        assertTrue(prompt.contains("urgensi"))
        assertTrue(prompt.contains("alasan"))

        // 4. Contoh few-shot dan deskripsi pelapor di akhir
        assertTrue(prompt.contains("Contoh", ignoreCase = true))
        assertTrue(prompt.trimEnd().endsWith(deskripsi))

        // Tidak pernah mengirimkan data pribadi pembuat/pelapor
        assertFalse(prompt.contains(IdentitasPembuat.NAMA))
        assertFalse(prompt.contains(IdentitasPembuat.NIM))
        assertFalse(prompt.contains("nomor telepon", ignoreCase = true))
    }

    @Test
    fun skemaSaranMenggunakanKonstantaKampusDanFieldWajibYangTepat() {
        assertEquals("OBJECT", SKEMA_SARAN["type"]?.jsonPrimitive?.content)

        val properties = SKEMA_SARAN["properties"]!!.jsonObject
        val enumKategori = properties["kategori"]!!.jsonObject["enum"]!!.jsonArray.map { it.jsonPrimitive.content }
        val enumGedung = properties["gedung"]!!.jsonObject["enum"]!!.jsonArray.map { it.jsonPrimitive.content }
        val enumUrgensi = properties["urgensi"]!!.jsonObject["enum"]!!.jsonArray.map { it.jsonPrimitive.content }

        assertEquals(KATEGORI, enumKategori)
        assertEquals(GEDUNG, enumGedung)
        assertEquals(URGENSI, enumUrgensi)
        assertEquals("STRING", properties["alasan"]!!.jsonObject["type"]?.jsonPrimitive?.content)

        val required = SKEMA_SARAN["required"]!!.jsonArray.map { it.jsonPrimitive.content }
        assertEquals(listOf("kategori", "gedung", "urgensi"), required)
    }
}
