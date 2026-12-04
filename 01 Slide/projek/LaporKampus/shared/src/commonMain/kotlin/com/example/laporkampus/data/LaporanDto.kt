package com.example.laporkampus.data

import com.example.laporkampus.model.Laporan
import com.example.laporkampus.model.StatusLaporan
import com.example.laporkampus.model.URGENSI
import kotlinx.serialization.Serializable

@Serializable
data class LaporanDto(
    val id: Int,
    val title: String,
    val body: String = "",
    val userId: Int = 1,
    val urgensi: String? = null,
)

@Serializable
data class LaporanBaruDto(
    val title: String,
    val body: String,
    val userId: Int = 1,
)

private data class TemplateKampus(
    val judul: String,
    val lokasi: String,
    val kategori: String,
    val urgensi: String,
)

private val TEMPLATE_KAMPUS = listOf(
    TemplateKampus("Proyektor mati total", "GKU 1 R201", "Proyektor", "Tinggi"),
    TemplateKampus("AC meneteskan air", "GKU 2 R305", "AC", "Sedang"),
    TemplateKampus("Keran air bocor terus", "Perpustakaan Lt 1", "Air & Sanitasi", "Rendah"),
    TemplateKampus("Lampu kelas padam 3 titik", "Labtek 1 R104", "Listrik", "Sedang"),
    TemplateKampus("Stopkontak longgar dan percik", "Labtek 2 R208", "Listrik", "Tinggi"),
    TemplateKampus("Wi-Fi kampus sering putus", "Gedung C Lt 2", "Jaringan", "Sedang"),
    TemplateKampus("Engsel pintu kelas lepas", "GKU 1 R108", "Bangunan", "Rendah"),
    TemplateKampus("AC tidak dingin sama sekali", "Labtek 3 R302", "AC", "Sedang"),
    TemplateKampus("Kabel HDMI podium rusak", "GKU 2 Aula", "Proyektor", "Tinggi"),
    TemplateKampus("Kaca jendela retak", "Gedung D R102", "Bangunan", "Tinggi"),
    TemplateKampus("Papan tulis retak", "Labtek 1 R203", "Bangunan", "Rendah"),
    TemplateKampus("Saklar lampu macet", "Gedung C R105", "Listrik", "Sedang"),
)

private val PETUGAS_KAMPUS = listOf("Pak Agus", "Pak Hendra", "Mas Rizky")

fun LaporanDto.keLaporan(): Laporan {
    val indeks = ((id - 1).coerceAtLeast(0)) % TEMPLATE_KAMPUS.size
    val template = TEMPLATE_KAMPUS[indeks]
    val status = when (id.mod(3)) {
        1 -> StatusLaporan.Baru
        2 -> StatusLaporan.Diproses(PETUGAS_KAMPUS[(id / 3).mod(PETUGAS_KAMPUS.size)])
        else -> StatusLaporan.Selesai("Perbaikan selesai")
    }
    return Laporan(
        id = id,
        judul = template.judul,
        lokasi = template.lokasi,
        fotoUrl = null,
        status = status,
        kategori = template.kategori,
        urgensi = urgensi?.let { konversiKodeUrgensi(it) } ?: template.urgensi,
        deskripsi = body.replace('\n', ' ').trim(),
    )
}

fun parseIdAman(
    teks: String?,
    cadangan: Int = 0,
): Int = teks?.trim()?.toIntOrNull() ?: cadangan

fun konversiKodeUrgensi(kode: String?): String = when (kode?.trim()?.toIntOrNull()) {
    1 -> URGENSI[0]
    2 -> URGENSI[1]
    3 -> URGENSI[2]
    else -> "Sedang"
}

fun Laporan.keLaporanBaruDto(): LaporanBaruDto {
    val isiBody = buildString {
        append("Lokasi: $lokasi")
        append("\nKategori: $kategori")
        append("\nUrgensi: $urgensi")
        if (deskripsi.isNotBlank()) {
            append("\n$deskripsi")
        }
    }
    return LaporanBaruDto(title = judul, body = isiBody)
}
