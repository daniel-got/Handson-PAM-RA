package com.example.laporkampus.ai

import com.example.laporkampus.logKampus
import com.example.laporkampus.model.GEDUNG
import com.example.laporkampus.model.KATEGORI
import com.example.laporkampus.model.URGENSI
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.ClientRequestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ServerResponseException
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

class AsistenGemini(
    private val client: HttpClient,
    private val kunci: String = KonfigAi.GEMINI_API_KEY,
    private val model: String = MODEL_DEFAULT,
) : AsistenLaporan {

    override val modeDemo: Boolean = false

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun sarankan(isi: String): Result<SaranLaporan> {
        if (isi.isBlank()) {
            return Result.failure(IllegalArgumentException("Deskripsi masalah tidak boleh kosong."))
        }
        if (kunci.isBlank()) {
            return Result.failure(IllegalStateException("Kunci API Gemini belum dikonfigurasi."))
        }

        return try {
            val url = "$BASE_URL/$model:generateContent?key=${kunci.trim()}"
            val permintaan = GeminiRequest(
                contents = listOf(GeminiContent(listOf(GeminiPart(susunPrompt(isi))))),
                generationConfig = GeminiGenerationConfig(
                    responseMimeType = "application/json",
                    responseSchema = SKEMA_SARAN,
                ),
            )
            val respons = client.post(url) {
                contentType(ContentType.Application.Json)
                setBody(permintaan)
            }.body<GeminiResponse>()

            val teksJson = respons.candidates
                ?.firstOrNull()
                ?.content
                ?.parts
                ?.firstOrNull()
                ?.text
                ?.trim()

            if (teksJson.isNullOrBlank()) {
                return Result.failure(
                    IllegalStateException("AI tidak memberikan saran. Coba jelaskan masalah lebih rinci."),
                )
            }

            val mentah = json.decodeFromString<SaranLaporan>(teksJson)
            val hasil = normalisasiSaran(mentah)
            logKampus("AI", "Gemini menyarankan ${hasil.kategori}/${hasil.gedung}/${hasil.urgensi}")
            Result.success(hasil)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val pesan = petakanGalat(e)
            logKampus("AI", "Gagal memanggil Gemini: $pesan")
            Result.failure(IllegalStateException(pesan, e))
        }
    }

    private fun normalisasiSaran(saran: SaranLaporan): SaranLaporan = saran.copy(
        kategori = pilihAtauDefault(saran.kategori, KATEGORI, "Lainnya"),
        gedung = pilihAtauDefault(saran.gedung, GEDUNG, "Lainnya"),
        urgensi = pilihAtauDefault(saran.urgensi, URGENSI, "Sedang"),
        alasan = saran.alasan.trim(),
    )

    private fun pilihAtauDefault(
        nilai: String,
        pilihan: List<String>,
        cadangan: String,
    ): String = pilihan.firstOrNull { it.equals(nilai.trim(), ignoreCase = true) } ?: cadangan

    private fun petakanGalat(e: Exception): String = when (e) {
        is HttpRequestTimeoutException -> "Permintaan ke asisten AI terlalu lama. Coba lagi."
        is ClientRequestException -> when (e.response.status) {
            HttpStatusCode.TooManyRequests -> "Kuota permintaan AI sedang penuh. Tunggu sebentar lalu coba lagi."
            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden ->
                "Kunci API Gemini tidak valid atau tidak memiliki akses."
            HttpStatusCode.BadRequest -> "Permintaan tidak dapat diproses oleh asisten AI."
            else -> "Permintaan ke asisten AI gagal (${e.response.status.value})."
        }
        is ServerResponseException -> "Layanan AI sedang bermasalah. Coba lagi nanti."
        is SerializationException -> "Format saran AI tidak sesuai. Coba lagi."
        else -> "Gagal terhubung ke asisten AI. Periksa koneksi internet."
    }

    companion object {
        const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models"
        const val MODEL_DEFAULT = "gemini-2.5-flash"
    }
}
