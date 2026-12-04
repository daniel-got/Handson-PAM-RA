package com.example.laporkampus

import com.example.laporkampus.ai.AsistenGemini
import com.example.laporkampus.ai.AsistenPalsu
import com.example.laporkampus.ai.SKEMA_SARAN
import com.example.laporkampus.ai.SaranLaporan
import com.example.laporkampus.ai.buatAsistenDefault
import com.example.laporkampus.data.buatClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.content.TextContent
import io.ktor.http.headersOf
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertTrue

class AsistenLaporanTest {

    private val jsonHeaders = headersOf(HttpHeaders.ContentType, ContentType.Application.Json.toString())

    @Test
    fun asistenGeminiMemanggilGenerateContentDenganSchemaDanMendecodeSaran() = runTest {
        var methodDipanggil = ""
        var urlDipanggil = ""
        var bodyTeks = ""
        val engine = MockEngine { request ->
            methodDipanggil = request.method.value
            urlDipanggil = request.url.toString()
            bodyTeks = (request.body as? TextContent)?.text.orEmpty()
            respond(
                content = """
                    {
                      "candidates": [
                        {
                          "content": {
                            "parts": [
                              {
                                "text": "{\"kategori\":\"Proyektor\",\"gedung\":\"GKU 1\",\"urgensi\":\"Tinggi\",\"alasan\":\"Proyektor mati menghambat ujian kelas.\"}"
                              }
                            ]
                          }
                        }
                      ]
                    }
                """.trimIndent(),
                status = HttpStatusCode.OK,
                headers = jsonHeaders,
            )
        }

        val asisten = AsistenGemini(
            client = buatClient(engine),
            kunci = "kunci-uji-rahasia",
            model = "gemini-2.5-flash",
        )
        assertFalse(asisten.modeDemo)

        val hasil = asisten.sarankan("Proyektor GKU 1 mati saat ujian")

        assertEquals(HttpMethod.Post.value, methodDipanggil)
        assertTrue(urlDipanggil.contains("models/gemini-2.5-flash:generateContent"))
        assertTrue(urlDipanggil.contains("key=kunci-uji-rahasia"))

        val payload = Json.parseToJsonElement(bodyTeks).jsonObject
        val promptTerkirim = payload["contents"]!!
            .jsonArray[0].jsonObject["parts"]!!
            .jsonArray[0].jsonObject["text"]!!.jsonPrimitive.content
        assertTrue(promptTerkirim.contains("Proyektor GKU 1 mati saat ujian"))

        val genConfig = payload["generationConfig"]!!.jsonObject
        assertEquals("application/json", genConfig["responseMimeType"]!!.jsonPrimitive.content)
        assertEquals(SKEMA_SARAN, genConfig["responseSchema"]!!.jsonObject)

        assertTrue(hasil.isSuccess)
        assertEquals(
            SaranLaporan(
                kategori = "Proyektor",
                gedung = "GKU 1",
                urgensi = "Tinggi",
                alasan = "Proyektor mati menghambat ujian kelas.",
            ),
            hasil.getOrThrow(),
        )
    }

    @Test
    fun asistenGeminiMemetakanKuotaServerTimeoutDanJsonKosongKePesanRamah() = runTest {
        val engineKuota = MockEngine {
            respond("""{"error":{"message":"Quota exceeded"}}""", HttpStatusCode.TooManyRequests, jsonHeaders)
        }
        val hasilKuota = AsistenGemini(buatClient(engineKuota), "kunci-uji").sarankan("AC mati")
        assertTrue(hasilKuota.isFailure)
        val pesanKuota = hasilKuota.exceptionOrNull()?.message.orEmpty()
        assertTrue(pesanKuota.contains("kuota", ignoreCase = true))
        assertFalse(pesanKuota.contains("kunci-uji"))

        val engineKosong = MockEngine {
            respond("""{"candidates":[]}""", HttpStatusCode.OK, jsonHeaders)
        }
        val hasilKosong = AsistenGemini(buatClient(engineKosong), "kunci-uji").sarankan("AC mati")
        assertTrue(hasilKosong.isFailure)
        assertTrue(hasilKosong.exceptionOrNull()?.message.orEmpty().isNotBlank())

        val engineJsonRusak = MockEngine {
            respond(
                content = """{"candidates":[{"content":{"parts":[{"text":"bukan-json"}]}}]}""",
                status = HttpStatusCode.OK,
                headers = jsonHeaders,
            )
        }
        val hasilRusak = AsistenGemini(buatClient(engineJsonRusak), "kunci-uji").sarankan("AC mati")
        assertTrue(hasilRusak.isFailure)
        assertTrue(hasilRusak.exceptionOrNull()?.message.orEmpty().contains("Format", ignoreCase = true))

        val engineTimeout = MockEngine {
            throw HttpRequestTimeoutException("https://generativelanguage.googleapis.com", 10_000L)
        }
        val hasilTimeout = AsistenGemini(buatClient(engineTimeout), "kunci-uji").sarankan("AC mati")
        assertTrue(hasilTimeout.isFailure)
        assertTrue(hasilTimeout.exceptionOrNull()?.message.orEmpty().contains("lama", ignoreCase = true))

        var terpanggil = false
        val engineTanpaKunci = MockEngine {
            terpanggil = true
            respond("{}", HttpStatusCode.OK, jsonHeaders)
        }
        val hasilTanpaKunci = AsistenGemini(buatClient(engineTanpaKunci), "").sarankan("AC mati")
        assertTrue(hasilTanpaKunci.isFailure)
        assertFalse(terpanggil)
    }

    @Test
    fun asistenGeminiMelemparUlangCancellationException() = runTest {
        val engineBatal = MockEngine {
            throw CancellationException("dibatalkan oleh caller")
        }
        val asisten = AsistenGemini(buatClient(engineBatal), "kunci-uji")

        assertFailsWith<CancellationException> {
            asisten.sarankan("Lampu rusak")
        }
    }

    @Test
    fun asistenPalsuMenghasilkanSaranDeterministikDanMenandaiModeDemo() = runTest {
        val asisten = AsistenPalsu()
        assertTrue(asisten.modeDemo)

        val listrikBahaya = asisten.sarankan("Kabel listrik di Labtek 2 korsleting dan bau asap").getOrThrow()
        assertEquals("Listrik", listrikBahaya.kategori)
        assertEquals("Labtek 2", listrikBahaya.gedung)
        assertEquals("Tinggi", listrikBahaya.urgensi)
        assertTrue(listrikBahaya.alasan.isNotBlank())

        // Deterministik untuk masukan yang sama
        assertEquals(listrikBahaya, asisten.sarankan("Kabel listrik di Labtek 2 korsleting dan bau asap").getOrThrow())

        val proyektor = asisten.sarankan("Proyektor GKU 1 R201 tidak tampil").getOrThrow()
        assertEquals("Proyektor", proyektor.kategori)
        assertEquals("GKU 1", proyektor.gedung)

        val air = asisten.sarankan("Keran toilet Perpustakaan bocor").getOrThrow()
        assertEquals("Air & Sanitasi", air.kategori)
        assertEquals("Perpustakaan", air.gedung)
    }

    @Test
    fun buatAsistenDefaultMemilihFallbackDemoSaatKunciKosongDanGeminiSaatTerisi() {
        val client = buatClient(MockEngine { respond("{}", HttpStatusCode.OK, jsonHeaders) })

        val fallback = buatAsistenDefault(client, kunci = "")
        assertIs<AsistenPalsu>(fallback)
        assertTrue(fallback.modeDemo)

        val gemini = buatAsistenDefault(client, kunci = "AIzaContohKunci")
        assertIs<AsistenGemini>(gemini)
        assertFalse(gemini.modeDemo)
    }
}
