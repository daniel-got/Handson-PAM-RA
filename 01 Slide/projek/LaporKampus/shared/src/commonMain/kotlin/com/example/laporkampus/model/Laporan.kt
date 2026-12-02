package com.example.laporkampus.model

sealed class StatusLaporan {
    data object Baru : StatusLaporan()
    data class Diproses(val petugas: String) : StatusLaporan()
    data class Selesai(val catatan: String) : StatusLaporan()
    data class Ditolak(val alasan: String) : StatusLaporan()
}

fun StatusLaporan.label(): String = when (this) {
    StatusLaporan.Baru -> "Menunggu petugas"
    is StatusLaporan.Diproses -> "Ditangani $petugas"
    is StatusLaporan.Selesai -> "Selesai: $catatan"
    is StatusLaporan.Ditolak -> "Ditolak: $alasan"
}

data class Laporan(
    val id: Int,
    val judul: String,
    val lokasi: String,
    val fotoUrl: String? = null,
    val status: StatusLaporan = StatusLaporan.Baru,
    val kategori: String = "Umum",
    val urgensi: String = "Sedang",
    val deskripsi: String = "",
    val fotoBytes: ByteArray? = null,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is Laporan) return false
        return id == other.id &&
            judul == other.judul &&
            lokasi == other.lokasi &&
            fotoUrl == other.fotoUrl &&
            status == other.status &&
            kategori == other.kategori &&
            urgensi == other.urgensi &&
            deskripsi == other.deskripsi &&
            fotoBytes.contentEquals(other.fotoBytes)
    }

    override fun hashCode(): Int {
        var result = id
        result = 31 * result + judul.hashCode()
        result = 31 * result + lokasi.hashCode()
        result = 31 * result + (fotoUrl?.hashCode() ?: 0)
        result = 31 * result + status.hashCode()
        result = 31 * result + kategori.hashCode()
        result = 31 * result + urgensi.hashCode()
        result = 31 * result + deskripsi.hashCode()
        result = 31 * result + (fotoBytes?.contentHashCode() ?: 0)
        return result
    }
}

fun Laporan.ringkas(): String = "#$id $judul, $lokasi"

fun Laporan.adaFoto(): Boolean =
    !fotoUrl.isNullOrBlank() || fotoBytes != null

data class Ruang(
    val kode: String,
    val nama: String,
    val gedung: String,
)
