package com.example.laporkampus.ai

import io.ktor.client.HttpClient
import kotlinx.serialization.Serializable

@Serializable
data class SaranLaporan(
    val kategori: String,
    val gedung: String,
    val urgensi: String,
    val alasan: String = "",
)

interface AsistenLaporan {
    val modeDemo: Boolean
    suspend fun sarankan(isi: String): Result<SaranLaporan>
}

fun buatAsistenDefault(
    client: HttpClient,
    kunci: String = KonfigAi.GEMINI_API_KEY,
): AsistenLaporan = if (kunci.isNotBlank()) {
    AsistenGemini(client = client, kunci = kunci)
} else {
    AsistenPalsu(modeDemo = true)
}
